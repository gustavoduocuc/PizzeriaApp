package cl.duoc.pizzeriaapp.ui.view.concepts

import cl.duoc.pizzeriaapp.data.service.CLASS_STRUCTURE_HEADER
import cl.duoc.pizzeriaapp.data.service.COMBINED_ORDERS_HEADER
import cl.duoc.pizzeriaapp.data.service.DESTRUCTURING_HEADER
import cl.duoc.pizzeriaapp.data.service.EQUALITY_HEADER
import cl.duoc.pizzeriaapp.data.service.INPUT_VALIDATIONS_HEADER
import cl.duoc.pizzeriaapp.data.service.PROMOTIONAL_PRODUCTS_HEADER
import cl.duoc.pizzeriaapp.ui.components.MenuItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas del contenido que muestra la pantalla de inicio. Los ids vienen de la secuencia global de pedidos,
 * que no se puede reiniciar desde este módulo, así que se comprueban de forma relativa al primer pedido.
 */
class HomeContentTest {

    private val content = buildHomeContent()

    /** Id del primer pedido mostrado, leído del título "RESUMEN DEL PEDIDO #<id>". */
    private val firstId = content.orderSummaries.first().title.substringAfter("#").toInt()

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
    fun `los resúmenes de pedidos son los precargados y el de ejemplo aceptado, con ids consecutivos`() {
        assertEquals(
            (firstId..firstId + 3).map { "RESUMEN DEL PEDIDO #$it" },
            content.orderSummaries.map { it.title }
        )
        val sample = content.orderSummaries.last().lines
        assertTrue("  Total: $35664.30" in sample)
        assertTrue("Estado: En camino" in sample)
        assertTrue("Repartidor: Matías" in sample)
    }

    @Test
    fun `el resumen integrado tiene sus seis secciones y el combinado es el sexto pedido`() {
        assertEquals(
            listOf(
                COMBINED_ORDERS_HEADER, DESTRUCTURING_HEADER, PROMOTIONAL_PRODUCTS_HEADER,
                CLASS_STRUCTURE_HEADER, EQUALITY_HEADER, INPUT_VALIDATIONS_HEADER
            ),
            content.integratedSummary.map { it.title }
        )
        assertTrue(content.integratedSummary[0].lines.any { it.startsWith("Pedido combinado (#${firstId + 5}, Luis Rojas)") })
    }
}
