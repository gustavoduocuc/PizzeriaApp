package cl.duoc.pizzeriaapp.ui.state

import cl.duoc.pizzeriaapp.data.service.NAME_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.EMAIL_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.PHONE_ERROR_MESSAGE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de la validación del formulario de cliente. */
class CustomerFormUiStateTest {

    private val valid = CustomerFormUiState()
        .update(CustomerField.NAME, "Ana Pérez")
        .update(CustomerField.ADDRESS, "Av. Siempre Viva 742")
        .update(CustomerField.PHONE, "+56 912 345 6789")

    @Test
    fun `un formulario sin tocar no muestra errores pero no es válido`() {
        val state = CustomerFormUiState()
        CustomerField.entries.forEach { assertNull(state.visibleError(it)) }
        assertFalse(state.isValid)
    }

    @Test
    fun `al tocar un campo se muestra su error`() {
        val state = CustomerFormUiState().update(CustomerField.PHONE, "12345").update(CustomerField.NAME, " ")
        assertEquals(PHONE_ERROR_MESSAGE, state.visibleError(CustomerField.PHONE))
        assertEquals(NAME_REQUIRED_MESSAGE, state.visibleError(CustomerField.NAME))
        assertNull(state.visibleError(CustomerField.ADDRESS))
    }

    @Test
    fun `datos completos con correo vacío son válidos`() {
        assertTrue(valid.isValid)
        assertTrue(valid.update(CustomerField.EMAIL, "").isValid)
    }

    @Test
    fun `un correo con contenido inválido muestra su error`() {
        val state = valid.update(CustomerField.EMAIL, "juan@")
        assertEquals(EMAIL_ERROR_MESSAGE, state.visibleError(CustomerField.EMAIL))
        assertFalse(state.isValid)
        assertTrue(valid.update(CustomerField.EMAIL, "ana@mail.com").isValid)
    }
}
