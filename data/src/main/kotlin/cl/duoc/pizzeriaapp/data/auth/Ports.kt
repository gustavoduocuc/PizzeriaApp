package cl.duoc.pizzeriaapp.data.auth

import cl.duoc.pizzeriaapp.data.model.Role

/** Sesión iniciada: quién es, con qué rol y cuándo actuó por última vez. */
data class Session(val userId: Long, val role: Role, val lastActivityMillis: Long)

/** Puerto que guarda la sesión y el correo recordado entre ejecuciones. */
interface SessionStore {
    suspend fun read(): Session?
    suspend fun save(session: Session)
    suspend fun clear()
    suspend fun rememberedEmail(): String?

    /** Recuerda [email] para el próximo inicio de sesión; null lo olvida. */
    suspend fun rememberEmail(email: String?)
}

/** Código de recuperación pendiente: solo su hash, cuándo vence y cuántos intentos quedan. */
data class RecoveryCode(val codeHash: String, val expiresAtMillis: Long, val attemptsLeft: Int)

/** Puerto que guarda los códigos de recuperación pendientes, por correo. */
interface RecoveryCodeStore {
    suspend fun read(email: String): RecoveryCode?
    suspend fun save(email: String, code: RecoveryCode)
    suspend fun clear(email: String)
}

/** Puerto que entrega el código al dueño de la cuenta (hoy, una notificación; mañana podría ser un correo). */
fun interface RecoveryCodeSender {
    fun send(email: String, code: String)
}
