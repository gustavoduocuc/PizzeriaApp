package cl.duoc.pizzeriaapp.ui.state

import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.service.INVALID_PRICE_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.INVALID_NUMBER_MESSAGE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de la validación del formulario de producto. */
class ProductFormUiStateTest {

    @Test
    fun `el precio debe ser un número mayor que 0`() {
        val state = ProductFormUiState().update(ProductField.NAME, "Hawaiana")
        assertEquals(INVALID_PRICE_MESSAGE, state.update(ProductField.PRICE, "0").visibleError(ProductField.PRICE))
        assertEquals(INVALID_NUMBER_MESSAGE, state.update(ProductField.PRICE, "abc").visibleError(ProductField.PRICE))
        assertFalse(state.update(ProductField.PRICE, "-5").isValid)
        val valid = state.update(ProductField.PRICE, "9490")
        assertTrue(valid.isValid)
        assertEquals(9490.0, valid.priceValue!!, 0.001)
    }

    @Test
    fun `sin tocar no hay errores visibles`() {
        assertNull(ProductFormUiState().visibleError(ProductField.PRICE))
        assertFalse(ProductFormUiState().isValid)
    }

    @Test
    fun `el formulario ofrece pizza, bebida e ingrediente adicional`() {
        assertEquals(
            listOf(ProductCategory.PIZZA, ProductCategory.BEVERAGE, ProductCategory.EXTRA_INGREDIENT),
            PRODUCT_FORM_CATEGORIES
        )
    }
}
