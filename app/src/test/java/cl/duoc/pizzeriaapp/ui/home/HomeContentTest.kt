package cl.duoc.pizzeriaapp.ui.home

import cl.duoc.pizzeriaapp.domain.service.CLASS_STRUCTURE_HEADER
import cl.duoc.pizzeriaapp.domain.service.COMBINED_ORDERS_HEADER
import cl.duoc.pizzeriaapp.domain.service.DESTRUCTURING_HEADER
import cl.duoc.pizzeriaapp.domain.service.EQUALITY_HEADER
import cl.duoc.pizzeriaapp.domain.service.INPUT_VALIDATIONS_HEADER
import cl.duoc.pizzeriaapp.domain.service.OrderIdGenerator
import cl.duoc.pizzeriaapp.domain.service.PROMOTIONAL_PRODUCTS_HEADER
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Pruebas del contenido que muestra la pantalla de inicio. */
class HomeContentTest {

    private lateinit var content: HomeContent

    @Before
    fun buildContent() {
        OrderIdGenerator.reset()
        content = buildHomeContent()
    }

    @Test
    fun `el menú tiene 6 productos y solo dos promocionables`() {
        assertEquals(6, content.menu.size)
        assertEquals(
            MenuItem("Cuatro Quesos", "Pizza", "$9990.00", "Pizza destacada del mes"),
            content.menu[1]
        )
        assertEquals(listOf("Cuatro Quesos", "Combo Familiar"), content.menu.filter { it.promotion != null }.map { it.name })
    }

    @Test
    fun `los resúmenes de pedidos son los precargados y el de ejemplo aceptado`() {
        assertEquals(
            listOf("RESUMEN DEL PEDIDO #1", "RESUMEN DEL PEDIDO #2", "RESUMEN DEL PEDIDO #3", "RESUMEN DEL PEDIDO #4"),
            content.orderSummaries.map { it.title }
        )
        val sample = content.orderSummaries.last().lines
        assertTrue("  Total: $35664.30" in sample)
        assertTrue("Estado: En camino" in sample)
        assertTrue("Repartidor: Matías" in sample)
    }

    @Test
    fun `el resumen integrado tiene sus seis secciones y el combinado #6`() {
        assertEquals(
            listOf(
                COMBINED_ORDERS_HEADER, DESTRUCTURING_HEADER, PROMOTIONAL_PRODUCTS_HEADER,
                CLASS_STRUCTURE_HEADER, EQUALITY_HEADER, INPUT_VALIDATIONS_HEADER
            ),
            content.integratedSummary.map { it.title }
        )
        assertTrue(content.integratedSummary[0].lines.any { it.startsWith("Pedido combinado (#6, Luis Rojas)") })
    }
}
