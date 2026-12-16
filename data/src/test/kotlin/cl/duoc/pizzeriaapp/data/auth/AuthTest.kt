package cl.duoc.pizzeriaapp.data.auth

import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.model.UserAccount
import cl.duoc.pizzeriaapp.data.repository.Clock
import cl.duoc.pizzeriaapp.data.repository.EventRecorder
import cl.duoc.pizzeriaapp.data.repository.UserRepository
import cl.duoc.pizzeriaapp.data.security.Pbkdf2PasswordHasher
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeClock(var now: Long = 1_000_000L) : Clock {
    override fun nowMillis() = now
}

private class FakeUsers(initial: List<UserAccount>) : UserRepository {
    val accounts = initial.toMutableList()
    override val users: Flow<List<UserAccount>> = MutableStateFlow(initial)
    override suspend fun findByEmail(email: String) = accounts.find { it.email.equals(email, ignoreCase = true) }
    override suspend fun findById(id: Long) = accounts.find { it.id == id }
    override suspend fun create(account: UserAccount): OperationResult<UserAccount> = OperationResult.Success(account)
    override suspend fun update(account: UserAccount): OperationResult<UserAccount> {
        accounts[accounts.indexOfFirst { it.id == account.id }] = account
        return OperationResult.Success(account)
    }
}

private class FakeStore : SessionStore, RecoveryCodeStore {
    var session: Session? = null
    private val codes = mutableMapOf<String, RecoveryCode>()
    override suspend fun read() = session
    override suspend fun save(session: Session) { this.session = session }
    override suspend fun clear() { session = null }
    override suspend fun rememberedEmail(): String? = null
    override suspend fun rememberEmail(email: String?) = Unit
    override suspend fun read(email: String) = codes[email]
    override suspend fun save(email: String, code: RecoveryCode) { codes[email] = code }
    override suspend fun clear(email: String) { codes.remove(email) }
}

private class FakeEvents : EventRecorder {
    val types = mutableListOf<EventType>()
    override suspend fun record(
        type: EventType, message: String, severity: EventSeverity, actorUserId: Long?, entityType: String?, entityId: Long?
    ) { types += type }
}

class AuthTest {

    private val hasher = Pbkdf2PasswordHasher(iterations = 1_000)
    private val clock = FakeClock()
    private val store = FakeStore()
    private val events = FakeEvents()
    private val admin = UserAccount(1, "admin@pizzeria.cl", "Admin", hasher.hash("Admin#2026"), Role.ADMIN)
    private val rider = UserAccount(2, "carlos@pizzeria.cl", "Carlos", hasher.hash("Reparto#2026"), Role.DELIVERY)
    private val users = FakeUsers(listOf(admin, rider))
    private val sessions = SessionManager(store, clock)
    private val login = LoginUseCase(users, hasher, sessions, events, clock)
    private var sentCode: String? = null
    private val recovery = RecoveryUseCase(users, store, { RecoveryCodeSender { _, code -> sentCode = code } }, hasher, events, clock)

    // ---- Inicio de sesión ----

    @Test
    fun ingresoCorrectoIniciaLaSesion() = runTest {
        val result = login.login(" ADMIN@pizzeria.cl ", "Admin#2026")
        assertTrue(result is LoginResult.Success)
        assertEquals(Role.ADMIN, sessions.cached?.role)
        assertEquals(listOf(EventType.LOGIN_SUCCESS), events.types)
    }

    @Test
    fun correoDesconocidoYContrasenaMalaDanElMismoMensaje() = runTest {
        val unknown = login.login("nadie@x.cl", "Admin#2026") as LoginResult.Rejected
        val wrong = login.login("admin@pizzeria.cl", "mala") as LoginResult.Rejected
        assertEquals(unknown.message, wrong.message)
        assertNull(sessions.cached)
    }

    @Test
    fun cincoFallosBloqueanLaCuentaCincoMinutos() = runTest {
        repeat(4) { assertTrue(login.login("admin@pizzeria.cl", "mala") is LoginResult.Rejected) }
        val locked = login.login("admin@pizzeria.cl", "mala") as LoginResult.Locked
        assertEquals(clock.now + LOCK_MILLIS, locked.untilMillis)
        assertTrue(EventType.ACCOUNT_LOCKED in events.types)
        // Ni siquiera la contraseña correcta entra durante el bloqueo.
        assertTrue(login.login("admin@pizzeria.cl", "Admin#2026") is LoginResult.Locked)
        clock.now += LOCK_MILLIS
        assertTrue(login.login("admin@pizzeria.cl", "Admin#2026") is LoginResult.Success)
    }

    @Test
    fun unFalloTrasElBloqueoVencidoNoVuelveABloquear() = runTest {
        repeat(5) { login.login("admin@pizzeria.cl", "mala") }
        clock.now += LOCK_MILLIS
        assertTrue(login.login("admin@pizzeria.cl", "mala") is LoginResult.Rejected)
    }

    @Test
    fun elRepartidorNoTieneAccesoEnEstaVersion() = runTest {
        val result = login.login("carlos@pizzeria.cl", "Reparto#2026") as LoginResult.Rejected
        assertEquals(DELIVERY_NOT_SUPPORTED_MESSAGE, result.message)
        assertNull(sessions.cached)
    }

    // ---- Sesión ----

    @Test
    fun laSesionExpiraTrasQuinceMinutosSinActividad() = runTest {
        sessions.start(1, Role.ADMIN)
        clock.now += SessionPolicy.TIMEOUT_MILLIS - 1
        assertNotNull(sessions.cached)
        sessions.touch()
        clock.now += SessionPolicy.TIMEOUT_MILLIS - 1
        assertNotNull("tocar la app renueva la sesión", sessions.cached)
        clock.now += 1
        assertNull(sessions.cached)
        assertNull(sessions.current())
        assertNull(store.session)
    }

    // ---- Política de contraseñas ----

    @Test
    fun laPoliticaExigeLongitudMayusculaMinusculaNumeroYSimbolo() {
        assertTrue(PasswordPolicy.violations("Segura#2026", "admin@pizzeria.cl").isEmpty())
        listOf("Ab#1", "segura#2026", "SEGURA#2026", "Segura####", "Segura2026").forEach {
            assertFalse(it, PasswordPolicy.violations(it, "admin@pizzeria.cl").isEmpty())
        }
        assertFalse(PasswordPolicy.violations("Admin#2026", "admin@pizzeria.cl").isEmpty())
    }

    @Test
    fun laFortalezaVaDeCeroACuatro() {
        assertEquals(0, PasswordPolicy.strength(""))
        assertEquals(4, PasswordPolicy.strength("Segura#2026"))
    }

    // ---- Recuperación ----

    @Test
    fun laRecuperacionCompletaCambiaLaContrasena() = runTest {
        recovery.requestCode("admin@pizzeria.cl")
        val code = sentCode!!
        assertEquals(6, code.length)
        assertEquals(CodeCheck.Valid, recovery.verifyCode("admin@pizzeria.cl", code))
        assertTrue(recovery.reset("admin@pizzeria.cl", code, "Nueva#Clave9", sessions) is OperationResult.Success)
        assertTrue(login.login("admin@pizzeria.cl", "Nueva#Clave9") is LoginResult.Success)
        assertFalse(users.accounts[0].passwordHash.contains("Nueva#Clave9"))
        assertEquals(CodeCheck.Expired, recovery.verifyCode("admin@pizzeria.cl", code))
    }

    @Test
    fun unCorreoDesconocidoNoRecibeCodigo() = runTest {
        recovery.requestCode("nadie@x.cl")
        assertNull(sentCode)
    }

    @Test
    fun elCodigoAdmiteTresIntentos() = runTest {
        recovery.requestCode("admin@pizzeria.cl")
        val wrong = if (sentCode == "000000") "000001" else "000000"
        assertEquals(CodeCheck.Wrong(2), recovery.verifyCode("admin@pizzeria.cl", wrong))
        assertEquals(CodeCheck.Wrong(1), recovery.verifyCode("admin@pizzeria.cl", wrong))
        assertEquals(CodeCheck.Expired, recovery.verifyCode("admin@pizzeria.cl", wrong))
        assertEquals(CodeCheck.Expired, recovery.verifyCode("admin@pizzeria.cl", sentCode!!))
    }

    @Test
    fun elCodigoVenceEnDiezMinutos() = runTest {
        recovery.requestCode("admin@pizzeria.cl")
        clock.now += CODE_VALIDITY_MILLIS
        assertEquals(CodeCheck.Expired, recovery.verifyCode("admin@pizzeria.cl", sentCode!!))
    }

    // ---- Cambio con sesión ----

    @Test
    fun cambiarContrasenaExigeLaActualYCumplirLaPolitica() = runTest {
        val change = ChangePasswordUseCase(users, hasher, events)
        assertTrue(change.change(1, "mala", "Nueva#Clave9") is OperationResult.Failure)
        assertTrue(change.change(1, "Admin#2026", "corta") is OperationResult.Failure)
        assertTrue(change.change(1, "Admin#2026", "Nueva#Clave9") is OperationResult.Success)
        assertTrue(hasher.verify("Nueva#Clave9", users.accounts[0].passwordHash))
    }
}
