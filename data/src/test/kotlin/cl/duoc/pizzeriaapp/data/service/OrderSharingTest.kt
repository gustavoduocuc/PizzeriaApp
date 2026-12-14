package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Pruebas de [orderShareText] y [parseOrderDeepLink]. */
class OrderSharingTest {

    private fun snapshot(status: OrderStatus, courier: String?) =
        OrderSnapshot(7, LocalDate.of(2026, 11, 20), "Luis Rojas", "Pepperoni x2", 21396.2, status, courier)

    @Test
    fun `el texto incluye número, cliente, fecha, productos, total, estado y repartidor`() {
        val text = orderShareText(snapshot(OrderStatus.ON_THE_WAY, "Matías"))
        assertEquals(
            "Pedido #7 - PizzeriaApp\nCliente: Luis Rojas\nFecha: 2026-11-20\nProductos: Pepperoni x2\n" +
                "Total: \$21396.20\nEstado: En camino\nRepartidor: Matías",
            text
        )
    }

    @Test
    fun `sin repartidor el texto no lo menciona`() {
        val text = orderShareText(snapshot(OrderStatus.IN_PREPARATION, null))
        assertTrue(text.contains("Estado: En preparación"))
        assertFalse(text.contains("Repartidor"))
    }

    @Test
    fun `un enlace válido entrega el id`() {
        assertEquals(12, parseOrderDeepLink("pizzeriaapp://pedido/12"))
        assertEquals(1, parseOrderDeepLink("pizzeriaapp://pedido/1/"))
    }

    @Test
    fun `cualquier otro texto entrega nulo`() {
        listOf(
            "", "pedido/1", "http://pedido/1", "pizzeriaapp://cliente/1", "pizzeriaapp://pedido", "pizzeriaapp://pedido/",
            "pizzeriaapp://pedido/abc", "pizzeriaapp://pedido/0", "pizzeriaapp://pedido/-3", "pizzeriaapp://pedido/1.5",
            "pizzeriaapp://pedido/99999999999", "pizzeriaapp://pedido/1/2", "pizzeriaapp://pedido/1?x=2",
            "pizzeriaapp://pedido/1#a", " pizzeriaapp://pedido/1"
        ).forEach { assertNull(it, parseOrderDeepLink(it)) }
    }
}
