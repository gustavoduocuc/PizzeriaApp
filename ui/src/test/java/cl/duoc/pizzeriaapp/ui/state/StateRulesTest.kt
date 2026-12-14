package cl.duoc.pizzeriaapp.ui.state

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.ui.fakes.snapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de las reglas de presentación que viven en los estados de UI. */
class StateRulesTest {

    @Test
    fun `un pedido en camino ya no puede avanzar`() {
        assertTrue(snapshot(1, OrderStatus.IN_PREPARATION).canAdvance)
        assertTrue(snapshot(1, OrderStatus.READY).canAdvance)
        assertFalse(snapshot(1, OrderStatus.ON_THE_WAY).canAdvance)
        assertFalse(snapshot(1, OrderStatus.DELIVERED).canAdvance)
        assertFalse(snapshot(1, OrderStatus.CANCELLED).canAdvance)
    }

    @Test
    fun `solo un pedido que no salió a reparto se puede cancelar`() {
        assertTrue(snapshot(1, OrderStatus.IN_PREPARATION).canCancel)
        assertTrue(snapshot(1, OrderStatus.READY).canCancel)
        assertFalse(snapshot(1, OrderStatus.ON_THE_WAY).canCancel)
        assertFalse(snapshot(1, OrderStatus.DELIVERED).canCancel)
        assertFalse(snapshot(1, OrderStatus.CANCELLED).canCancel)
    }

    @Test
    fun `sin clientes no hay ultimo cliente`() {
        assertNull(SummaryCardState.Content(PizzeriaSummary(0, 0, null)).lastCustomerName)
        assertNull(SummaryCardState.Content(PizzeriaSummary(0, 2, "Ana")).lastCustomerName)
    }

    @Test
    fun `con clientes el ultimo cliente es el del resumen`() {
        assertEquals("Ana", SummaryCardState.Content(PizzeriaSummary(2, 1, "Ana")).lastCustomerName)
    }
}
