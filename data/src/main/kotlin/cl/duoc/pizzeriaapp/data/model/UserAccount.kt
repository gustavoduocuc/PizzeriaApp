package cl.duoc.pizzeriaapp.data.model

/**
 * Cuenta de acceso a la app. No confundir con [User], la persona (cliente o repartidor) del negocio: una cuenta
 * puede apuntar a su perfil con [customerId] o [deliveryPersonId].
 *
 * [passwordHash] es el resultado de `PasswordHasher.hash`; la contraseña nunca se guarda en texto plano.
 * [failedAttempts] y [lockedUntilMillis] sostienen el bloqueo por intentos fallidos.
 */
data class UserAccount(
    val id: Long = 0,
    val email: String,
    val displayName: String,
    val passwordHash: String,
    val role: Role,
    val isActive: Boolean = true,
    val mustChangePassword: Boolean = false,
    val failedAttempts: Int = 0,
    val lockedUntilMillis: Long? = null,
    val customerId: Long? = null,
    val deliveryPersonId: Long? = null
)
