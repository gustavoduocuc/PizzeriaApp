package cl.duoc.pizzeriaapp.domain.service

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Pruebas de la secuencia de ids de pedido. */
class OrderIdGeneratorTest {

    @Before
    fun resetIds() = OrderIdGenerator.reset()

    @Test
    fun `entrega ids consecutivos desde 1`() {
        assertEquals(listOf(1, 2, 3), List(3) { OrderIdGenerator.nextId() })
    }

    @Test
    fun `reset reinicia la secuencia`() {
        OrderIdGenerator.nextId()
        OrderIdGenerator.nextId()
        OrderIdGenerator.reset()
        assertEquals(1, OrderIdGenerator.nextId())
    }

    @Test
    fun `los datos de ejemplo obtienen sus ids de la secuencia`() {
        val menu = createMenu()
        val registry = CustomerRegistry()
        val preloaded = createPreloadedOrders(menu, registry)
        assertEquals(listOf(1, 2, 3), preloaded.map { it.id })
        assertEquals(4, createSampleOrder(menu, createSampleCustomer()).id)
        assertEquals(5, createCombinationDemoOrder(menu).id)
        assertEquals(6, createDifferentDateDemoOrder(menu).id)
    }
}
