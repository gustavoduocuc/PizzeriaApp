package cl.duoc.pizzeriaapp.data.auth

import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.repository.Clock

/** La sesión expira tras un tiempo sin actividad. */
object SessionPolicy {
    const val TIMEOUT_MILLIS: Long = 15 * 60 * 1000L

    fun isExpired(session: Session, nowMillis: Long): Boolean = nowMillis - session.lastActivityMillis >= TIMEOUT_MILLIS
}

/**
 * Sesión vigente de la app. Guarda una copia en memoria para que las Activities puedan comprobarla sin esperar
 * al almacenamiento ([isLoaded] y [cached]).
 */
class SessionManager(private val store: SessionStore, private val clock: Clock) {

    /** true cuando la sesión guardada ya se leyó. */
    @Volatile
    var isLoaded: Boolean = false
        private set

    @Volatile
    private var session: Session? = null

    /** Sesión en memoria, o null si no hay o ya expiró. */
    val cached: Session?
        get() = session?.takeUnless { SessionPolicy.isExpired(it, clock.nowMillis()) }

    /** Sesión vigente, leyendo la guardada la primera vez. Una sesión expirada se borra. */
    suspend fun current(): Session? {
        if (!isLoaded) {
            session = store.read()
            isLoaded = true
        }
        val stored = session
        if (stored != null && SessionPolicy.isExpired(stored, clock.nowMillis())) end()
        return session
    }

    suspend fun start(userId: Long, role: Role) {
        val started = Session(userId, role, clock.nowMillis())
        session = started
        isLoaded = true
        store.save(started)
    }

    /** Registra actividad del usuario. Solo escribe si pasaron más de 30 s, para no escribir en cada toque. */
    suspend fun touch() {
        val active = cached ?: return
        val now = clock.nowMillis()
        if (now - active.lastActivityMillis < TOUCH_INTERVAL_MILLIS) return
        val touched = active.copy(lastActivityMillis = now)
        session = touched
        store.save(touched)
    }

    suspend fun end() {
        session = null
        isLoaded = true
        store.clear()
    }

    private companion object {
        const val TOUCH_INTERVAL_MILLIS = 30_000L
    }
}
