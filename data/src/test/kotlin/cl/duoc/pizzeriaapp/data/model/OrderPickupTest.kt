package cl.duoc.pizzeriaapp.data.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class OrderPickupTest {

    private val customer = Customer("Ana", "+56 (912) 345-6789", "ana@mail.com", "Calle 1")
    private val pizza = Pizza("Pepperoni", 8990.0, emptyMap())
    private val date = LocalDate.of(2026, 12, 1)

    @Test
    fun unPedidoDeRetiroPasaDeListoAEntregado() {
        val order = Order(1, customer, listOf(pizza), null, date, deliveryType = DeliveryType.PICKUP)
        order.changeStatus(OrderStatus.READY)
        order.changeStatus(OrderStatus.DELIVERED)
        assertEquals(OrderStatus.DELIVERED, order.status)
    }

    @Test
    fun unPedidoDeRepartoNoSaltaDeListoAEntregado() {
        val order = Order(1, customer, listOf(pizza), null, date)
        order.changeStatus(OrderStatus.READY)
        assertThrows(IllegalStateException::class.java) { order.changeStatus(OrderStatus.DELIVERED) }
    }

    @Test
    fun unPedidoReconstruidoConservaSuEstado() {
        val order = Order(1, customer, listOf(pizza), null, date, initialStatus = OrderStatus.ON_THE_WAY)
        assertEquals(OrderStatus.ON_THE_WAY, order.status)
        order.changeStatus(OrderStatus.DELIVERED)
        assertEquals(OrderStatus.DELIVERED, order.status)
    }
}
