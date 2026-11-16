package cl.duoc.pizzeriaapp.domain.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Pruebas de las validaciones puras de entrada. */
class InputValidationTest {

    @Test
    fun `correo con formato nombre@dominio_ext es válido`() {
        assertTrue(isValidEmail("juan@mail.com"))
        assertTrue(isValidEmail("ana.perez+pizza@correo.cl"))
    }

    @Test
    fun `correo sin dominio es inválido`() {
        assertFalse(isValidEmail("juan@"))
        assertFalse(isValidEmail("juan.mail.com"))
        assertFalse(isValidEmail(""))
    }

    @Test
    fun `cantidades en los extremos del rango son válidas`() {
        assertTrue(isValidQuantity(1))
        assertTrue(isValidQuantity(100))
    }

    @Test
    fun `cantidades fuera del rango son inválidas`() {
        assertFalse(isValidQuantity(0))
        assertFalse(isValidQuantity(101))
    }

    @Test
    fun `los extremos del periodo de promoción están dentro`() {
        assertTrue(isWithinPromotionPeriod(LocalDate.of(2026, 11, 1)))
        assertTrue(isWithinPromotionPeriod(LocalDate.of(2026, 11, 30)))
    }

    @Test
    fun `las fechas vecinas al periodo están fuera`() {
        assertFalse(isWithinPromotionPeriod(LocalDate.of(2026, 10, 31)))
        assertFalse(isWithinPromotionPeriod(LocalDate.of(2026, 12, 1)))
    }

    @Test
    fun `formatPhone acepta celulares chilenos en distintos formatos`() {
        for (input in listOf("930815676", "+56 9 3081 5676", "56930815676")) {
            assertEquals("+56 (930) 815-676", formatPhone(input))
        }
    }

    @Test
    fun `formatPhone rechaza teléfonos que no son celulares chilenos`() {
        assertNull(formatPhone("12345"))
        assertNull(formatPhone("812345678"))
        assertNull(formatPhone(null))
        assertNull(formatPhone(""))
    }
}
