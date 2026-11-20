package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.FeaturedPizza
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.utils.reflection.INHERITED_MARKER
import cl.duoc.pizzeriaapp.utils.reflection.describeClassStructure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas del inspector de clases por reflection. */
class ClassInspectorTest {

    private val orderLines = describeClassStructure(Order::class).lines()

    @Test
    fun `la estructura de Order incluye sus propiedades`() {
        assertEquals("Clase: Order", orderLines.first())
        for (property in listOf("id", "customer", "products", "notes", "date", "status", "deliveryPerson")) {
            assertTrue("Falta $property", orderLines.any { it.startsWith("  $property: ") })
        }
    }

    @Test
    fun `la estructura de Order incluye sus métodos y marca los heredados`() {
        val methods = listOf(
            "changeStatus", "plus", "calculateTotal", "calculateSubtotal", "component1", "component2", "component3"
        )
        for (method in methods) {
            assertTrue("Falta $method", orderLines.any { it.startsWith("  $method(") && !it.endsWith(INHERITED_MARKER) })
        }
        assertTrue(orderLines.any { it.startsWith("  equals(") && it.endsWith(INHERITED_MARKER) })
    }

    @Test
    fun `las propiedades aparecen antes que los métodos y ordenadas por nombre`() {
        val properties = orderLines.subList(orderLines.indexOf("Propiedades:") + 1, orderLines.indexOf("Métodos:"))
        assertEquals(properties.sorted(), properties)
        assertEquals(7, properties.size)
    }

    @Test
    fun `una clase anotada muestra sus anotaciones`() {
        val lines = describeClassStructure(FeaturedPizza::class).lines()
        assertTrue(lines.contains("Anotaciones:"))
        assertTrue(lines.any { it.contains("Promotional") && it.contains(FEATURED_PIZZA_PROMOTION) })
    }

    @Test
    fun `las clases del dominio se describen en orden`() {
        val structures = describeDomainClassStructures()
        assertEquals(listOf("Clase: Order", "Clase: Product", "Clase: Customer"), structures.map { it.lines().first() })
    }
}
