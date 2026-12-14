package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Pruebas de [OrderStatusWatcher], [onTheWayIds] y [trackingSummaryText]. */
class OrderTrackingTest {

    private fun order(id: Int, status: OrderStatus) =
        OrderSnapshot(id, LocalDate.of(2025, 1, 1), "Cliente $id", "Pepperoni x1", 8990.0, status, null)

    @Test
    fun `la primera observacion solo registra los pedidos`() {
        val watcher = OrderStatusWatcher()
        assertTrue(watcher.observe(listOf(order(1, OrderStatus.ON_THE_WAY), order(2, OrderStatus.READY))).isEmpty())
    }

    @Test
    fun `informa solo los pedidos cuyo estado cambio`() {
        val watcher = OrderStatusWatcher()
        watcher.observe(listOf(order(1, OrderStatus.READY), order(2, OrderStatus.READY)))
        val changes = watcher.observe(listOf(order(1, OrderStatus.ON_THE_WAY), order(2, OrderStatus.READY)))
        assertEquals(listOf(OrderStatusChange(1, OrderStatus.READY, OrderStatus.ON_THE_WAY)), changes)
    }

    @Test
    fun `un cambio se informa una sola vez`() {
        val watcher = OrderStatusWatcher()
        watcher.observe(listOf(order(1, OrderStatus.READY)))
        watcher.observe(listOf(order(1, OrderStatus.ON_THE_WAY)))
        assertTrue(watcher.observe(listOf(order(1, OrderStatus.ON_THE_WAY))).isEmpty())
    }

    @Test
    fun `un pedido nuevo no es un cambio`() {
        val watcher = OrderStatusWatcher()
        watcher.observe(listOf(order(1, OrderStatus.READY)))
        assertTrue(watcher.observe(listOf(order(1, OrderStatus.READY), order(2, OrderStatus.IN_PREPARATION))).isEmpty())
    }

    @Test
    fun `un estado sembrado se compara con la primera observacion`() {
        val watcher = OrderStatusWatcher()
        watcher.seed(5, OrderStatus.READY)
        val changes = watcher.observe(listOf(order(5, OrderStatus.ON_THE_WAY)))
        assertEquals(OrderNotification.ON_THE_WAY, notificationFor(changes.single().previous, changes.single().current))
    }

    @Test
    fun `los ids en camino respetan el orden de la lista`() {
        val orders = listOf(order(3, OrderStatus.ON_THE_WAY), order(1, OrderStatus.READY), order(2, OrderStatus.ON_THE_WAY))
        assertEquals(listOf(3, 2), onTheWayIds(orders))
    }

    @Test
    fun `el texto del seguimiento concuerda en singular y plural`() {
        assertEquals("Siguiendo 1 pedido en camino", trackingSummaryText(1))
        assertEquals("Siguiendo 2 pedidos en camino", trackingSummaryText(2))
        assertEquals("Siguiendo 0 pedidos en camino", trackingSummaryText(0))
    }
}
