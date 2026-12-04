package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Pruebas de [InMemoryProductRepository] con el almacén real. */
class ProductRepositoryTest {

    @Before
    fun resetIds() = resetOrderIds()

    @Test
    fun `agregar un producto crea la clase de su categoría y actualiza el flujo`() = runTest {
        val fixture = loadedFixture()
        val product = fixture.products.add("Hawaiana", 9490.0, ProductCategory.PIZZA).value()
        assertTrue(product is Pizza)
        assertEquals(7, fixture.productList().size)
        assertEquals("Hawaiana", fixture.productList().last().name)
    }

    @Test
    fun `un producto duplicado o con precio inválido se rechaza`() = runTest {
        val fixture = loadedFixture()
        assertEquals(
            OperationResult.Failure("Producto ya registrado: pepperoni (Pizza)"),
            fixture.products.add("pepperoni", 5000.0, ProductCategory.PIZZA)
        )
        assertEquals(OperationResult.Failure("el precio debe ser mayor que 0"), fixture.products.add("Nueva", 0.0, ProductCategory.BEVERAGE))
        assertEquals(6, fixture.productList().size)
    }

    @Test
    fun `el listado marca como promocionables exactamente Cuatro Quesos y Combo Familiar`() = runTest {
        val listing = loadedFixture().products.products.first()
        val promotional = listing.filter { it.isPromotional }
        assertEquals(listOf("Cuatro Quesos", "Combo Familiar"), promotional.map { it.product.name })
        assertEquals(
            listOf("Pizza destacada del mes", "Combo familiar con precio especial"),
            promotional.map { it.promotionDescription }
        )
    }

    @Test
    fun `un producto nuevo corriente no es promocionable`() = runTest {
        val fixture = loadedFixture()
        fixture.products.add("Hawaiana", 9490.0, ProductCategory.PIZZA).value()
        val added = fixture.products.products.first().last()
        assertFalse(added.isPromotional)
        assertNull(added.promotionDescription)
    }
}
