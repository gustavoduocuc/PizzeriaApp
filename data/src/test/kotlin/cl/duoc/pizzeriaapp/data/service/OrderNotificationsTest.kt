package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Pruebas de [notificationFor]. */
class OrderNotificationsTest {

    @Test
    fun `pasar a En camino notifica En camino`() {
        assertEquals(OrderNotification.ON_THE_WAY, notificationFor(OrderStatus.READY, OrderStatus.ON_THE_WAY))
    }

    @Test
    fun `pasar a Entregado notifica Entregado`() {
        assertEquals(OrderNotification.DELIVERED, notificationFor(OrderStatus.ON_THE_WAY, OrderStatus.DELIVERED))
    }

    @Test
    fun `los demás cambios no notifican`() {
        assertNull(notificationFor(OrderStatus.IN_PREPARATION, OrderStatus.READY))
        assertNull(notificationFor(OrderStatus.IN_PREPARATION, OrderStatus.CANCELLED))
        assertNull(notificationFor(OrderStatus.READY, OrderStatus.CANCELLED))
    }

    @Test
    fun `sin cambio o sin estado anterior no notifica`() {
        OrderStatus.entries.forEach { status ->
            assertNull("sin cambio en $status", notificationFor(status, status))
            assertNull("sin anterior hacia $status", notificationFor(null, status))
        }
    }
}
