package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.ExtraIngredient
import cl.duoc.pizzeriaapp.data.model.FeaturedPizza
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.sample.createMenu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de igualdad de productos y clientes, y de los registros sin duplicados. */
class EntityEqualityTest {

    private val pizza = Pizza("Pepperoni", 8990.0, mapOf("dough" to 1))
    private val featuredPizza = FeaturedPizza("  pepperoni ", 10990.0, mapOf("cheese" to 4))
    private val extraIngredient = ExtraIngredient("Pepperoni", 1500.0, mapOf("pepperoni" to 1))
    private val luis = Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100")
    private val luisOtherFormat = Customer("luis rojas", "+56 (911) 111-1111", "LUIS@mail.com", "Otra calle 1")
    private val luisOtherEmail = Customer("Luis Rojas", "+56 (944) 444-4444", "luis.rojas@mail.com", "Av. Central 100")

    @Test
    fun `productos con el mismo nombre normalizado y categoría son iguales`() {
        assertTrue(pizza == featuredPizza)
        assertTrue(featuredPizza == pizza)
        assertEquals(pizza.hashCode(), featuredPizza.hashCode())
    }

    @Test
    fun `productos de distinta categoría no son iguales`() {
        assertFalse(pizza == extraIngredient)
    }

    @Test
    fun `clientes con el mismo nombre y correo normalizados son iguales`() {
        assertTrue(luis == luisOtherFormat)
        assertEquals(luis.hashCode(), luisOtherFormat.hashCode())
    }

    @Test
    fun `clientes con distinto correo no son iguales`() {
        assertNotEquals(luis, luisOtherEmail)
        assertNotEquals(luis, Customer("Luis Rojas", "+56 (944) 444-4444", null, "Av. Central 100"))
    }

    @Test
    fun `igualdad no es identidad`() {
        val sameReference = pizza
        assertTrue(pizza == featuredPizza)
        assertFalse(pizza === featuredPizza)
        assertTrue(pizza === sameReference)
        assertNotSame(luis, luisOtherFormat)
    }

    @Test
    fun `un Set no guarda productos ni clientes duplicados`() {
        assertEquals(1, setOf(pizza, featuredPizza).size)
        assertEquals(2, setOf(pizza, extraIngredient).size)
        assertEquals(2, setOf(luis, luisOtherFormat, luisOtherEmail).size)
    }

    @Test
    fun `el registro de clientes retorna el cliente original si ya existe`() {
        val registry = CustomerRegistry()
        assertSame(luis, registry.register(luis))
        assertSame(luis, registry.register(luisOtherFormat))
        assertSame(luisOtherEmail, registry.register(luisOtherEmail))
        assertEquals(listOf(luis, luisOtherEmail), registry.all.toList())
    }

    @Test
    fun `el catálogo rechaza productos duplicados y conserva el orden`() {
        val catalog = ProductCatalog()
        val menu = createMenu()
        menu.forEach { assertTrue(catalog.add(it)) }
        assertFalse(catalog.add(featuredPizza))
        assertEquals(6, catalog.all.size)
        assertEquals(menu, catalog.all.toList())
    }
}
