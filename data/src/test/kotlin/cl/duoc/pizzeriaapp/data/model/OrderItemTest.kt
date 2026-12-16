package cl.duoc.pizzeriaapp.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class OrderItemTest {

    private val pizza = Pizza("Pepperoni", 10000.0, emptyMap())
    private val cheese = ExtraIngredient("Queso extra", 1000.0, emptyMap())
    private val bacon = ExtraIngredient("Tocino", 1500.0, emptyMap())
    private val drink = Beverage("Bebida 1.5L", 2490.0)

    @Test
    fun elPrecioDeUnaPizzaCambiaConElTamano() {
        assertEquals(7000.0, OrderItem.priceOf(pizza, PizzaSize.PERSONAL, emptyList()), 0.001)
        assertEquals(10000.0, OrderItem.priceOf(pizza, PizzaSize.MEDIUM, emptyList()), 0.001)
        assertEquals(13000.0, OrderItem.priceOf(pizza, PizzaSize.LARGE, emptyList()), 0.001)
        assertEquals(16000.0, OrderItem.priceOf(pizza, PizzaSize.FAMILY, emptyList()), 0.001)
    }

    @Test
    fun losExtrasSeSumanSinMultiplicarsePorElTamano() {
        assertEquals(13000.0 + 1000.0 + 1500.0, OrderItem.priceOf(pizza, PizzaSize.LARGE, listOf(cheese, bacon)), 0.001)
    }

    @Test
    fun unaBebidaNoCambiaConElTamano() {
        assertEquals(2490.0, OrderItem.priceOf(drink, PizzaSize.FAMILY, emptyList()), 0.001)
    }

    @Test
    fun elSubtotalMultiplicaElPrecioUnitarioPorLaCantidad() {
        val item = OrderItem.of(pizza, PizzaSize.LARGE, listOf(cheese), quantity = 3)
        assertEquals(14000.0, item.unitPrice, 0.001)
        assertEquals(42000.0, item.subtotal, 0.001)
    }

    @Test
    fun elTamanoMedianoEsElPrecioBase() {
        assertEquals(1.0, PizzaSize.MEDIUM.multiplier, 0.0)
        assertEquals(pizza.price, OrderItem.of(pizza).unitPrice, 0.001)
    }

    @Test
    fun losMultiplicadoresCrecenConElTamano() {
        val multipliers = PizzaSize.entries.map { it.multiplier }
        assertEquals(multipliers.sorted(), multipliers)
    }
}
