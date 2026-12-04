package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.destinationTag
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_ADDRESS_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_NAME_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_PHONE_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.REGISTER_CUSTOMER_BUTTON_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.ADD_TO_CART_BUTTON_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.CONFIRM_ORDER_BUTTON_TAG
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/**
 * De punta a punta con la app real: registra un cliente desde la UI, crea un pedido con dos productos,
 * vuelve a Inicio y verifica el resumen actualizado (Vista → ViewModel → Repositorio → Vista).
 */
@RunWith(AndroidJUnit4::class)
class EndToEndTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private fun waitForText(text: String) = composeRule.waitUntil(timeoutMillis = 10_000) {
        composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    /** Abre el selector con etiqueta [label] y elige la opción [option]. */
    private fun select(label: String, option: String) {
        composeRule.onNodeWithText(label).performScrollTo().performClick()
        composeRule.onNodeWithText(option).performClick()
    }

    private fun addToCart(product: String) {
        select("Producto", product)
        composeRule.onNodeWithTag(ADD_TO_CART_BUTTON_TAG).performScrollTo().performClick()
        waitForText("$product x1")
    }

    @Test
    fun registrarClienteCrearPedidoConDosProductosYVerElResumenActualizado() {
        waitForText("Clientes registrados: 3\nPedidos realizados: 3\nÚltimo cliente registrado: Pedro Soto")

        composeRule.onNodeWithTag(destinationTag(AppDestination.CUSTOMERS)).performClick()
        composeRule.onNodeWithTag(CUSTOMER_NAME_FIELD_TAG).performTextInput("Ana Pérez")
        composeRule.onNodeWithTag(CUSTOMER_ADDRESS_FIELD_TAG).performTextInput("Av. Siempre Viva 742")
        composeRule.onNodeWithTag(CUSTOMER_PHONE_FIELD_TAG).performTextInput("569123456789")
        composeRule.onNodeWithTag(REGISTER_CUSTOMER_BUTTON_TAG).assertIsEnabled().performClick()
        waitForText("Cliente registrado: Ana Pérez")

        composeRule.onNodeWithTag(destinationTag(AppDestination.ORDERS)).performClick()
        select("Cliente", "Ana Pérez")
        addToCart("Bebida 1.5L")
        addToCart("Vegetariana")
        composeRule.onNodeWithText("Vista previa").performScrollTo().assertIsDisplayed()
        // El Snackbar del registro tapa el botón mientras está visible: se espera a que desaparezca.
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Cliente registrado: Ana Pérez").fetchSemanticsNodes().isEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(CONFIRM_ORDER_BUTTON_TAG).performScrollTo().assertIsEnabled()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(CONFIRM_ORDER_BUTTON_TAG).performClick()
        // La confirmación se nota en que el carrito se vacía.
        waitForText("El carrito está vacío")

        val expected = "Clientes registrados: 4\nPedidos realizados: 4\nÚltimo cliente registrado: Ana Pérez"
        composeRule.onNodeWithTag(destinationTag(AppDestination.HOME)).performClick()
        waitForText(expected)
        composeRule.onNodeWithText(expected).assertIsDisplayed()
    }
}
