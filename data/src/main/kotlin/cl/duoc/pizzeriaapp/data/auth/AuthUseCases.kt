package cl.duoc.pizzeriaapp.data.auth

import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.model.UserAccount
import cl.duoc.pizzeriaapp.data.repository.Clock
import cl.duoc.pizzeriaapp.data.repository.EventRecorder
import cl.duoc.pizzeriaapp.data.repository.UserRepository
import cl.duoc.pizzeriaapp.data.security.PasswordHasher
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import java.security.SecureRandom

/** Único mensaje ante un correo o contraseña incorrectos: no revela si la cuenta existe. */
const val INVALID_CREDENTIALS_MESSAGE: String = "Correo o contraseña incorrectos"
const val DELIVERY_NOT_SUPPORTED_MESSAGE: String = "Las cuentas de repartidor no tienen acceso en esta versión"
const val MAX_LOGIN_ATTEMPTS: Int = 5
const val LOCK_MILLIS: Long = 5 * 60 * 1000L
const val CODE_VALIDITY_MILLIS: Long = 10 * 60 * 1000L
const val CODE_ATTEMPTS: Int = 3
private const val USER_ENTITY = "user"

/** Resultado de intentar iniciar sesión. */
sealed interface LoginResult {
    data class Success(val user: UserAccount) : LoginResult
    data class Rejected(val message: String) : LoginResult

    /** La cuenta está bloqueada hasta [untilMillis]. */
    data class Locked(val untilMillis: Long) : LoginResult
}

/** Inicia sesión: 5 fallos seguidos bloquean la cuenta 5 minutos. */
class LoginUseCase(
    private val users: UserRepository,
    private val hasher: PasswordHasher,
    private val sessions: SessionManager,
    private val events: EventRecorder,
    private val clock: Clock
) {
    suspend fun login(email: String, password: String): LoginResult {
        val user = users.findByEmail(email.trim())
        if (user == null || !user.isActive) {
            events.record(EventType.LOGIN_FAILED, "Intento de ingreso fallido", EventSeverity.WARNING)
            return LoginResult.Rejected(INVALID_CREDENTIALS_MESSAGE)
        }
        val now = clock.nowMillis()
        user.lockedUntilMillis?.let { if (now < it) return LoginResult.Locked(it) }
        if (!hasher.verify(password, user.passwordHash)) return registerFailure(user, now)
        if (user.role == Role.DELIVERY) return LoginResult.Rejected(DELIVERY_NOT_SUPPORTED_MESSAGE)
        users.update(user.copy(failedAttempts = 0, lockedUntilMillis = null))
        sessions.start(user.id, user.role)
        events.record(EventType.LOGIN_SUCCESS, "Ingreso de ${user.displayName}", actorUserId = user.id, entityType = USER_ENTITY, entityId = user.id)
        return LoginResult.Success(user)
    }

    private suspend fun registerFailure(user: UserAccount, now: Long): LoginResult {
        // Un bloqueo ya vencido no deja la cuenta a un fallo de volver a bloquearse.
        val previous = if (user.lockedUntilMillis != null) 0 else user.failedAttempts
        val failures = previous + 1
        events.record(EventType.LOGIN_FAILED, "Contraseña incorrecta para ${user.displayName}", EventSeverity.WARNING, entityType = USER_ENTITY, entityId = user.id)
        if (failures < MAX_LOGIN_ATTEMPTS) {
            users.update(user.copy(failedAttempts = failures, lockedUntilMillis = null))
            return LoginResult.Rejected(INVALID_CREDENTIALS_MESSAGE)
        }
        val until = now + LOCK_MILLIS
        users.update(user.copy(failedAttempts = 0, lockedUntilMillis = until))
        events.record(EventType.ACCOUNT_LOCKED, "Cuenta de ${user.displayName} bloqueada 5 minutos", EventSeverity.ALERT, entityType = USER_ENTITY, entityId = user.id)
        return LoginResult.Locked(until)
    }
}

/** Resultado de comprobar un código de recuperación. */
sealed interface CodeCheck {
    data object Valid : CodeCheck
    data class Wrong(val attemptsLeft: Int) : CodeCheck

    /** Venció o se agotaron los intentos: hay que pedir otro. */
    data object Expired : CodeCheck
}

/** Recuperación de contraseña: pedir código, verificarlo y restablecer. */
class RecoveryUseCase(
    private val users: UserRepository,
    private val codes: RecoveryCodeStore,
    private val sender: () -> RecoveryCodeSender,
    private val hasher: PasswordHasher,
    private val events: EventRecorder,
    private val clock: Clock,
    private val random: SecureRandom = SecureRandom()
) {
    /** Envía un código si la cuenta existe. La respuesta es siempre la misma, para no revelar cuentas. */
    suspend fun requestCode(email: String) {
        val user = users.findByEmail(email.trim())?.takeIf { it.isActive } ?: return
        val code = "%06d".format(random.nextInt(1_000_000))
        codes.save(key(email), RecoveryCode(hasher.hash(code), clock.nowMillis() + CODE_VALIDITY_MILLIS, CODE_ATTEMPTS))
        sender().send(user.email, code)
        events.record(EventType.PASSWORD_RESET_REQUESTED, "Código de recuperación solicitado", entityType = USER_ENTITY, entityId = user.id)
    }

    /** Comprueba el código; cada error gasta un intento. */
    suspend fun verifyCode(email: String, code: String): CodeCheck {
        val pending = codes.read(key(email)) ?: return CodeCheck.Expired
        if (clock.nowMillis() >= pending.expiresAtMillis || pending.attemptsLeft <= 0) {
            codes.clear(key(email))
            return CodeCheck.Expired
        }
        if (hasher.verify(code.trim(), pending.codeHash)) return CodeCheck.Valid
        val left = pending.attemptsLeft - 1
        if (left <= 0) {
            codes.clear(key(email))
            return CodeCheck.Expired
        }
        codes.save(key(email), pending.copy(attemptsLeft = left))
        return CodeCheck.Wrong(left)
    }

    /** Cambia la contraseña con un código válido, quita el bloqueo y cierra la sesión. */
    suspend fun reset(email: String, code: String, newPassword: String, sessions: SessionManager): OperationResult<Unit> {
        if (verifyCode(email, code) != CodeCheck.Valid) return OperationResult.Failure("El código venció. Pide uno nuevo.")
        val user = users.findByEmail(email.trim()) ?: return OperationResult.Failure(INVALID_CREDENTIALS_MESSAGE)
        PasswordPolicy.violations(newPassword, user.email).firstOrNull()?.let { return OperationResult.Failure(it) }
        users.update(user.copy(passwordHash = hasher.hash(newPassword), failedAttempts = 0, lockedUntilMillis = null, mustChangePassword = false))
        codes.clear(key(email))
        sessions.end()
        events.record(EventType.PASSWORD_RESET_COMPLETED, "Contraseña restablecida", entityType = USER_ENTITY, entityId = user.id)
        return OperationResult.Success(Unit)
    }

    private fun key(email: String) = email.trim().lowercase()
}

/** Cambio de contraseña con la sesión iniciada. */
class ChangePasswordUseCase(
    private val users: UserRepository,
    private val hasher: PasswordHasher,
    private val events: EventRecorder
) {
    suspend fun change(userId: Long, currentPassword: String, newPassword: String): OperationResult<Unit> {
        val user = users.findById(userId) ?: return OperationResult.Failure("La sesión ya no es válida")
        if (!hasher.verify(currentPassword, user.passwordHash)) return OperationResult.Failure("La contraseña actual no es correcta")
        PasswordPolicy.violations(newPassword, user.email).firstOrNull()?.let { return OperationResult.Failure(it) }
        users.update(user.copy(passwordHash = hasher.hash(newPassword), mustChangePassword = false))
        events.record(EventType.PASSWORD_CHANGED, "Contraseña cambiada", actorUserId = user.id, entityType = USER_ENTITY, entityId = user.id)
        return OperationResult.Success(Unit)
    }
}
