package cl.duoc.pizzeriaapp.ui.orders

import cl.duoc.pizzeriaapp.utils.validation.DATE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Pruebas de la validación del formulario de pedido. */
class OrderFormStateTest {

    private val state = OrderFormState(date = "2026-11-20")

    @Test
    fun `la fecha por defecto es hoy y es válida`() {
        assertEquals(LocalDate.now(), OrderFormState().dateValue)
    }

    @Test
    fun `una fecha inválida muestra su error y no permite confirmar`() {
        val invalid = state.copy(customerIndex = 0).update(OrderField.DATE, "2026-13-40")
        assertEquals(DATE_ERROR_MESSAGE, invalid.visibleError(OrderField.DATE))
        assertFalse(invalid.canConfirm(cartIsEmpty = false))
    }

    @Test
    fun `la cantidad debe estar entre 1 y 100 para agregar al carrito`() {
        val withProduct = state.copy(productIndex = 0)
        assertTrue(withProduct.canAddToCart)
        assertEquals(QUANTITY_ERROR_MESSAGE, withProduct.update(OrderField.QUANTITY, "101").visibleError(OrderField.QUANTITY))
        assertFalse(withProduct.update(OrderField.QUANTITY, "0").canAddToCart)
        assertFalse(withProduct.update(OrderField.QUANTITY, "abc").canAddToCart)
        assertFalse(state.canAddToCart)
        assertNull(state.visibleError(OrderField.QUANTITY))
    }

    @Test
    fun `confirmar requiere cliente, fecha válida y carrito con productos`() {
        assertFalse(state.canConfirm(cartIsEmpty = false))
        assertFalse(state.copy(customerIndex = 0).canConfirm(cartIsEmpty = true))
        assertTrue(state.copy(customerIndex = 0).canConfirm(cartIsEmpty = false))
    }
}
