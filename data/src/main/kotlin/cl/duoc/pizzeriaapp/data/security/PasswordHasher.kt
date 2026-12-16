package cl.duoc.pizzeriaapp.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Puerto para proteger contraseñas: nunca se guardan en texto plano, solo su hash. */
interface PasswordHasher {

    /** Retorna el hash de [password], con su sal, listo para guardar. Dos llamadas con la misma clave dan hashes distintos. */
    fun hash(password: String): String

    /** Indica si [password] corresponde a [stored], un valor producido por [hash]. */
    fun verify(password: String, stored: String): Boolean
}

/**
 * [PasswordHasher] con PBKDF2-HMAC-SHA256: sal aleatoria de 16 bytes, [iterations] vueltas y comparación en tiempo
 * constante. El valor guardado es `pbkdf2$<vueltas>$<sal>$<hash>` (Base64), así que cambiar las vueltas más adelante
 * no invalida los hashes ya guardados.
 */
class Pbkdf2PasswordHasher(
    private val iterations: Int = DEFAULT_ITERATIONS,
    private val random: SecureRandom = SecureRandom()
) : PasswordHasher {

    override fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val hash = derive(password, salt, iterations)
        return listOf(PREFIX, iterations, encode(salt), encode(hash)).joinToString(SEPARATOR)
    }

    override fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(SEPARATOR)
        if (parts.size != 4 || parts[0] != PREFIX) return false
        val rounds = parts[1].toIntOrNull() ?: return false
        val salt = runCatching { Base64.getDecoder().decode(parts[2]) }.getOrNull() ?: return false
        val expected = runCatching { Base64.getDecoder().decode(parts[3]) }.getOrNull() ?: return false
        return MessageDigest.isEqual(derive(password, salt, rounds), expected)
    }

    private fun derive(password: String, salt: ByteArray, rounds: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, rounds, KEY_BITS)
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun encode(bytes: ByteArray): String = Base64.getEncoder().withoutPadding().encodeToString(bytes)

    companion object {
        const val DEFAULT_ITERATIONS: Int = 120_000
        private const val SALT_BYTES = 16
        private const val KEY_BITS = 256
        private const val ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val PREFIX = "pbkdf2"
        private const val SEPARATOR = "$"
    }
}
