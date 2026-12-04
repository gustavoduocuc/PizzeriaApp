package cl.duoc.pizzeriaapp.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.repository.ProductListing
import cl.duoc.pizzeriaapp.ui.state.ProductField
import cl.duoc.pizzeriaapp.ui.state.ProductFormUiState
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.products.ADD_PRODUCT_BUTTON_TAG
import cl.duoc.pizzeriaapp.ui.view.products.ProductsScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de [ProductsScreen] sin ViewModel: una por variante de su [ProductFormUiState]. */
@RunWith(AndroidJUnit4::class)
class ProductsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val listings = listOf(
        ProductListing(Pizza("Pepperoni", 8990.0, emptyMap()), false, null),
        ProductListing(Pizza("Cuatro Quesos", 9990.0, emptyMap()), true, "Pizza destacada del mes")
    )

    private fun show(form: ProductFormUiState, products: List<ProductListing> = listings, onAdd: () -> Unit = {}) =
        composeRule.setContent {
            PizzeriaAppTheme {
                ProductsScreen(
                    products = products, form = form,
                    onNameChanged = {}, onPriceChanged = {}, onCategorySelected = {}, onAddProduct = onAdd
                )
            }
        }

    @Test
    fun conProductosMuestraElMenuConLaMarcaDePromocion() {
        show(ProductFormUiState())
        composeRule.onNodeWithText("Pepperoni").assertIsDisplayed()
        composeRule.onNodeWithText("Promocionable: Pizza destacada del mes").assertIsDisplayed()
    }

    @Test
    fun muestraElErrorDeValidacionRecibidoEnElEstado() {
        val form = ProductFormUiState().update(ProductField.PRICE, "abc")
        show(form)
        composeRule.onNodeWithText(form.visibleError(ProductField.PRICE)!!).assertIsDisplayed()
        composeRule.onNodeWithTag(ADD_PRODUCT_BUTTON_TAG).assertIsNotEnabled()
    }

    @Test
    fun conDatosValidosElBotonEmiteElEvento() {
        var added = 0
        show(ProductFormUiState(name = "Hawaiana", price = "9490"), onAdd = { added++ })
        composeRule.onNodeWithTag(ADD_PRODUCT_BUTTON_TAG).assertIsEnabled().performClick()
        assertEquals(1, added)
    }

    @Test
    fun ocupadoDeshabilitaElBoton() {
        show(ProductFormUiState(name = "Hawaiana", price = "9490", busy = true))
        composeRule.onNodeWithTag(ADD_PRODUCT_BUTTON_TAG).assertIsNotEnabled()
    }
}
