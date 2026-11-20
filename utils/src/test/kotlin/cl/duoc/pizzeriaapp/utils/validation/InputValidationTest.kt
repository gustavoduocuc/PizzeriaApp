package cl.duoc.pizzeriaapp.utils.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Pruebas de las validaciones genéricas de entrada. */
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
    fun `isNotBlankText rechaza textos vacíos o solo con espacios`() {
        assertTrue(isNotBlankText("Ana"))
        assertFalse(isNotBlankText(""))
        assertFalse(isNotBlankText("   "))
    }

    @Test
    fun `parsePositiveNumber acepta coma o punto y rechaza 0, negativos y letras`() {
        assertEquals(9490.0, parsePositiveNumber("9490")!!, 0.001)
        assertEquals(9490.5, parsePositiveNumber(" 9490,5 ")!!, 0.001)
        assertEquals(0.5, parsePositiveNumber("0.5")!!, 0.001)
        assertNull(parsePositiveNumber("0"))
        assertNull(parsePositiveNumber("-10"))
        assertNull(parsePositiveNumber("abc"))
        assertNull(parsePositiveNumber(""))
    }

    @Test
    fun `parseIsoDate acepta AAAA-MM-DD y rechaza fechas inválidas`() {
        assertEquals(LocalDate.of(2026, 11, 20), parseIsoDate("2026-11-20"))
        assertNull(parseIsoDate("2026-13-40"))
        assertNull(parseIsoDate("20/11/2026"))
        assertNull(parseIsoDate(""))
    }

    @Test
    fun `isWithinRange incluye ambos extremos`() {
        val range = 1..10
        assertTrue(isWithinRange(1, range))
        assertTrue(isWithinRange(10, range))
        assertFalse(isWithinRange(0, range))
        assertFalse(isWithinRange(11, range))
    }

    @Test
    fun `formatPhone acepta 12 dígitos en distintos formatos`() {
        for (input in listOf("+52 555 123 4567", "525551234567", "+52 (555) 123-4567", "+52-555-123-4567")) {
            assertEquals("+52 (555) 123-4567", formatPhone(input))
        }
    }

    @Test
    fun `formatPhone usa exactamente los dígitos de la entrada`() {
        for (input in listOf("+56 (944) 444-4444", "019876543210", "+44 20 7946 0958", "56 9 1234 5678 0")) {
            val result = formatPhone(input)
            assertEquals(input.filter(Char::isDigit), result?.filter(Char::isDigit))
        }
        assertEquals("+01 (987) 654-3210", formatPhone("019876543210"))
    }

    @Test
    fun `formatPhone rechaza 9, 11 y 13 dígitos`() {
        assertNull(formatPhone("930815676"))
        assertNull(formatPhone("+56 9 3081 5676"))
        assertNull(formatPhone("52555123456"))
        assertNull(formatPhone("+52 555 123 456"))
        assertNull(formatPhone("5255512345678"))
    }

    @Test
    fun `formatPhone rechaza letras, otros separadores, vacío y nulo`() {
        assertNull(formatPhone("+52 555 ABC 4567"))
        assertNull(formatPhone("52.555.123.4567"))
        assertNull(formatPhone("12345"))
        assertNull(formatPhone(""))
        assertNull(formatPhone("   "))
        assertNull(formatPhone(null))
    }

    @Test
    fun `el teléfono por defecto cumple el formato`() {
        assertEquals(DEFAULT_PHONE, formatPhone(DEFAULT_PHONE))
        assertEquals("+00 (000) 000-0000", DEFAULT_PHONE)
    }

    @Test
    fun `el mensaje de error describe el formato esperado`() {
        assertEquals(
            "el teléfono debe incluir código de país (2 dígitos) y 10 dígitos (ej. +52 555 123 4567)",
            PHONE_ERROR_MESSAGE
        )
    }
}
