package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.OrderStatus.CANCELLED
import cl.duoc.pizzeriaapp.data.model.OrderStatus.DELIVERED
import cl.duoc.pizzeriaapp.data.model.OrderStatus.IN_PREPARATION
import cl.duoc.pizzeriaapp.data.model.OrderStatus.ON_THE_WAY
import cl.duoc.pizzeriaapp.data.model.OrderStatus.READY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderTransitionsTest {

    /** Las únicas transiciones válidas, por forma de entrega; todo lo demás debe rechazarse. */
    private val validDelivery = setOf(
        IN_PREPARATION to READY, IN_PREPARATION to CANCELLED,
        READY to ON_THE_WAY, READY to CANCELLED,
        ON_THE_WAY to DELIVERED
    )
    private val validPickup = setOf(
        IN_PREPARATION to READY, IN_PREPARATION to CANCELLED,
        READY to DELIVERED, READY to CANCELLED
    )

    @Test
    fun cadaParDeEstadosDeRepartoSeAceptaSoloSiEsValido() {
        for (from in OrderStatus.entries) for (to in OrderStatus.entries) {
            assertEquals("$from -> $to", (from to to) in validDelivery, OrderTransitions.isAllowed(from, to, DeliveryType.DELIVERY))
        }
    }

    @Test
    fun cadaParDeEstadosDeRetiroSeAceptaSoloSiEsValido() {
        for (from in OrderStatus.entries) for (to in OrderStatus.entries) {
            assertEquals("$from -> $to", (from to to) in validPickup, OrderTransitions.isAllowed(from, to, DeliveryType.PICKUP))
        }
    }

    @Test
    fun elRepartoPorDefectoNoPermiteSaltarseEnCamino() {
        assertFalse(OrderTransitions.isAllowed(READY, DELIVERED))
        assertTrue(OrderTransitions.isAllowed(READY, ON_THE_WAY))
    }

    @Test
    fun noSePuedeCancelarUnPedidoEnCaminoNiTerminado() {
        listOf(ON_THE_WAY, DELIVERED, CANCELLED).forEach {
            assertFalse(it.name, OrderTransitions.isAllowed(it, CANCELLED, DeliveryType.DELIVERY))
            assertFalse(it.name, OrderTransitions.isAllowed(it, CANCELLED, DeliveryType.PICKUP))
        }
    }

    @Test
    fun losEstadosFinalesNoTienenSalida() {
        listOf(DELIVERED, CANCELLED).forEach { assertTrue(OrderTransitions.allowedFrom(it).isEmpty()) }
    }

    @Test
    fun elSiguienteEstadoSigueElCaminoNormal() {
        assertEquals(READY, OrderTransitions.nextStatus(IN_PREPARATION))
        assertEquals(ON_THE_WAY, OrderTransitions.nextStatus(READY, DeliveryType.DELIVERY))
        assertEquals(DELIVERED, OrderTransitions.nextStatus(READY, DeliveryType.PICKUP))
        assertEquals(DELIVERED, OrderTransitions.nextStatus(ON_THE_WAY))
        assertNull(OrderTransitions.nextStatus(DELIVERED))
        assertNull(OrderTransitions.nextStatus(CANCELLED))
    }
}
