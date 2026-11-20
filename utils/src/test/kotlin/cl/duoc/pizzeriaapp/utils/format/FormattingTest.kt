package cl.duoc.pizzeriaapp.utils.format

import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas del formato de textos y montos. */
class FormattingTest {

    @Test
    fun `normalizeText quita espacios en los bordes y pasa a minúsculas`() {
        assertEquals("luis rojas", normalizeText("  Luis ROJAS "))
    }

    @Test
    fun `formatAmount usa signo, dos decimales y punto`() {
        assertEquals("$38513.16", formatAmount(38513.16))
        assertEquals("$0.00", formatAmount(0.0))
    }
}
