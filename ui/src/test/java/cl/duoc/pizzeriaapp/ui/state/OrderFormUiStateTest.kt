package cl.duoc.pizzeriaapp.ui.state

import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.data.cart.CartLine
import cl.duoc.pizzeriaapp.data.model.Beverage
import cl.duoc.pizzeriaapp.utils.validation.DATE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Pruebas de la validación del formulario de pedido. */
class OrderFormUiStateTest {

    private val state = OrderFormUiState(date = "2026-11-20")
    private val cart = Cart(listOf(CartLine(Beverage("Bebida", 1500.0), 1)))

    @Test
    fun `la fecha por defecto es hoy y es válida`() {
        assertEquals(LocalDate.now(), OrderFormUiState().dateValue)
    }

    @Test
    fun `una fecha inválida muestra su error y no permite confirmar`() {
        val invalid = state.copy(customerIndex = 0, cart = cart).update(OrderField.DATE, "2026-13-40")
        assertEquals(DATE_ERROR_MESSAGE, invalid.visibleError(OrderField.DATE))
        assertFalse(invalid.canConfirm)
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
    fun `las lineas del carrito traen su subtotal y el IVA se informa en porcentaje`() {
        val withCart = state.copy(cart = Cart(listOf(CartLine(Beverage("Bebida", 1500.0), 3))))
        assertEquals(listOf(CartLineUi(withCart.cart.lines.single().product, 3, 4500.0)), withCart.cartLines)
        assertEquals(19, state.taxPercent)
        assertTrue(state.cartLines.isEmpty())
    }

    @Test
    fun `confirmar requiere cliente, fecha válida y carrito con productos`() {
        assertFalse(state.copy(cart = cart).canConfirm)
        assertFalse(state.copy(customerIndex = 0).canConfirm)
        assertTrue(state.copy(customerIndex = 0, cart = cart).canConfirm)
        assertFalse(state.copy(customerIndex = 0, cart = cart, busy = true).canConfirm)
    }
}
