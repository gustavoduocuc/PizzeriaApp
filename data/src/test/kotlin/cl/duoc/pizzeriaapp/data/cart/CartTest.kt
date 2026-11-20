package cl.duoc.pizzeriaapp.data.cart

import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas del carrito de un pedido. */
class CartTest {

    private val menu = createMenu()
    private val pepperoni = menu[0]
    private val beverage = menu[4]

    private fun OperationResult<Cart>.cart(): Cart = (this as OperationResult.Success).value

    @Test
    fun `un carrito nuevo está vacío`() {
        assertTrue(Cart().isEmpty)
        assertEquals(emptyList<Any>(), Cart().products())
    }

    @Test
    fun `agregar el mismo producto agrupa la cantidad en una línea`() {
        val cart = Cart().add(pepperoni, 2).cart().add(pepperoni, 3).cart()
        assertEquals(listOf(CartLine(pepperoni, 5)), cart.lines)
        assertFalse(cart.isEmpty)
    }

    @Test
    fun `productos distintos quedan en líneas distintas en orden`() {
        val cart = Cart().add(pepperoni, 2).cart().add(beverage, 1).cart()
        assertEquals(listOf(CartLine(pepperoni, 2), CartLine(beverage, 1)), cart.lines)
    }

    @Test
    fun `cantidades fuera de rango fallan y el carrito no cambia`() {
        val cart = Cart().add(pepperoni, 60).cart()
        assertEquals(OperationResult.Failure(QUANTITY_ERROR_MESSAGE), cart.add(pepperoni, 50))
        assertEquals(OperationResult.Failure(QUANTITY_ERROR_MESSAGE), cart.add(beverage, 0))
        assertEquals(OperationResult.Failure(QUANTITY_ERROR_MESSAGE), cart.add(beverage, 101))
        assertEquals(listOf(CartLine(pepperoni, 60)), cart.lines)
        assertTrue(Cart().add(pepperoni, 100) is OperationResult.Success)
    }

    @Test
    fun `quitar elimina la línea completa y conserva las demás`() {
        val cart = Cart().add(pepperoni, 2).cart().add(beverage, 1).cart()
        assertEquals(listOf(CartLine(beverage, 1)), cart.remove(pepperoni).lines)
    }

    @Test
    fun `los productos del pedido repiten cada producto según su cantidad`() {
        val cart = Cart().add(pepperoni, 2).cart().add(beverage, 1).cart()
        assertEquals(listOf(pepperoni, pepperoni, beverage), cart.products())
    }
}
