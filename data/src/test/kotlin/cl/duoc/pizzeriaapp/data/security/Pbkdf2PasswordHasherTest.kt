package cl.duoc.pizzeriaapp.data.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Pbkdf2PasswordHasherTest {

    // Pocas vueltas: solo se prueba el comportamiento, no la dureza.
    private val hasher = Pbkdf2PasswordHasher(iterations = 1_000)

    @Test
    fun laContrasenaCorrectaSeVerifica() {
        assertTrue(hasher.verify("Admin#2026", hasher.hash("Admin#2026")))
    }

    @Test
    fun unaContrasenaIncorrectaSeRechaza() {
        assertFalse(hasher.verify("admin#2026", hasher.hash("Admin#2026")))
    }

    @Test
    fun laContrasenaNuncaApareceEnElHash() {
        assertFalse(hasher.hash("Admin#2026").contains("Admin#2026"))
    }

    @Test
    fun laMismaContrasenaDaHashesDistintosPorLaSal() {
        assertNotEquals(hasher.hash("Admin#2026"), hasher.hash("Admin#2026"))
    }

    @Test
    fun unValorGuardadoInvalidoSeRechazaSinLanzar() {
        listOf("", "texto", "pbkdf2\$1\$a", "pbkdf2\$x\$a\$b", "otro\$1000\$AAAA\$AAAA", "pbkdf2\$1000\$%%%\$%%%")
            .forEach { assertFalse(it, hasher.verify("Admin#2026", it)) }
    }

    @Test
    fun unHashCreadoConOtrasVueltasSigueVerificandose() {
        val stored = Pbkdf2PasswordHasher(iterations = 500).hash("Reparto#2026")
        assertTrue(hasher.verify("Reparto#2026", stored))
    }
}
