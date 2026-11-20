package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.DeliveryPerson
import cl.duoc.pizzeriaapp.data.sample.createDeliveryPeople
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.data.sample.createMenu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

/** Pruebas del inventario de ingredientes y la asignación de repartidor. */
class InventoryTest {

    private val menu = createMenu()

    @Test
    fun `los ingredientes requeridos se suman por producto`() {
        assertEquals(
            mapOf("dough" to 4, "sauce" to 4, "cheese" to 16),
            calculateRequiredIngredients(List(4) { menu[1] })
        )
    }

    @Test
    fun `los faltantes son solo los que superan el inventario`() {
        val required = calculateRequiredIngredients(List(11) { menu[0] })
        assertEquals(mapOf("cheese" to 2, "pepperoni" to 12), findMissingIngredients(required, createInitialInventory()))
    }

    @Test
    fun `descontar y reabastecer modifican el inventario`() {
        val inventory = createInitialInventory()
        deductFromInventory(mapOf("cheese" to 5), inventory)
        restock(inventory, "cheese", 3)
        assertEquals(18, inventory["cheese"])
    }

    @Test
    fun `reabastecer una cantidad no positiva falla sin cambiar el inventario`() {
        val inventory = createInitialInventory()
        for (quantity in listOf(-5, 0)) {
            val error = assertThrows(IllegalArgumentException::class.java) { restock(inventory, "cheese", quantity) }
            assertEquals("La cantidad a reabastecer debe ser mayor que 0", error.message)
        }
        assertEquals(createInitialInventory(), inventory)
    }

    @Test
    fun `se asigna el repartidor disponible más cercano`() {
        assertEquals("Matías", assignNearestDeliveryPerson(createDeliveryPeople())?.name)
    }

    @Test
    fun `sin repartidores disponibles no se asigna ninguno`() {
        assertNull(assignNearestDeliveryPerson(listOf(DeliveryPerson("Valentina", "+56 (922) 222-2222", null, 2.0, false))))
    }

    @Test
    fun `los ingredientes se muestran en español`() {
        assertEquals("queso", ingredientLabel("cheese"))
        assertEquals("verduras", ingredientLabel("vegetables"))
        assertEquals("oregano", ingredientLabel("oregano"))
    }
}
