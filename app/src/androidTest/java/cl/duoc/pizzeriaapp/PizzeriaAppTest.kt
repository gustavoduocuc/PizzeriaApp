package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_ADDRESS_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_EMAIL_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_NAME_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_PHONE_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.REGISTER_CUSTOMER_BUTTON_TAG
import cl.duoc.pizzeriaapp.ui.view.concepts.CONCEPTS_LIST_TAG
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.destinationTag
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba de UI de la app completa en un dispositivo o emulador. */
@RunWith(AndroidJUnit4::class)
class PizzeriaAppTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private val initialSummary = "Clientes registrados: 3\nPedidos realizados: 3\nÚltimo cliente registrado: Pedro Soto"

    /** Espera a que aparezca [text]; la carga inicial tiene latencia simulada en debug. */
    private fun waitForText(text: String) = composeRule.waitUntil(timeoutMillis = 5_000) {
        composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun inicioMuestraElSaludoYElResumen() {
        composeRule.onNodeWithText("Bienvenidos a la mejor pizzería de la ciudad").assertIsDisplayed()
        composeRule.onNodeWithTag(destinationTag(AppDestination.HOME)).assertIsSelected()
        waitForText(initialSummary)
        composeRule.onNodeWithText(initialSummary).assertIsDisplayed()
    }

    @Test
    fun registrarUnClienteActualizaElResumenDeInicio() {
        waitForText(initialSummary)
        composeRule.onNodeWithTag(destinationTag(AppDestination.CUSTOMERS)).performClick()
        composeRule.onNodeWithTag(REGISTER_CUSTOMER_BUTTON_TAG).assertIsNotEnabled()
        composeRule.onNodeWithTag(CUSTOMER_NAME_FIELD_TAG).performTextInput("Ana Pérez")
        composeRule.onNodeWithTag(CUSTOMER_ADDRESS_FIELD_TAG).performTextInput("Av. Siempre Viva 742")
        composeRule.onNodeWithTag(CUSTOMER_PHONE_FIELD_TAG).performTextInput("12345")
        composeRule.onNodeWithText(
            "el teléfono debe incluir código de país (2 dígitos) y 10 dígitos (ej. +52 555 123 4567)"
        ).assertIsDisplayed()
        composeRule.onNodeWithTag(CUSTOMER_PHONE_FIELD_TAG).performTextInput("6789012")
        composeRule.onNodeWithTag(CUSTOMER_EMAIL_FIELD_TAG).performTextInput("ana@mail.com")
        composeRule.onNodeWithTag(REGISTER_CUSTOMER_BUTTON_TAG).assertIsEnabled().performClick()
        waitForText("Cliente registrado: Ana Pérez")

        val expected = "Clientes registrados: 4\nPedidos realizados: 3\nÚltimo cliente registrado: Ana Pérez"
        composeRule.onNodeWithTag(destinationTag(AppDestination.HOME)).performClick()
        waitForText(expected)
        composeRule.onNodeWithText(expected).assertIsDisplayed()
    }

    @Test
    fun conceptosContieneTodosLosBloquesYSecciones() {
        waitForText(initialSummary)
        composeRule.onNodeWithTag(destinationTag(AppDestination.CONCEPTS)).performClick()
        val texts = listOf(
            "Menú",
            "Cuatro Quesos",
            "Pedidos de ejemplo",
            "Resumen integrado",
            "PEDIDOS COMBINADOS (operador +)",
            "CLIENTE DESESTRUCTURADO",
            "PRODUCTOS PROMOCIONABLES (anotaciones + reflection)",
            "ESTRUCTURA DE CLASES (reflection)",
            "VALIDACIÓN DE IGUALDAD",
            "VALIDACIONES DE ENTRADA"
        )
        for (text in texts) {
            composeRule.onNodeWithTag(CONCEPTS_LIST_TAG).performScrollToNode(hasText(text))
            composeRule.onNodeWithText(text).assertIsDisplayed()
        }
        // Los ids dependen de cuántas pruebas ya crearon pedidos en este proceso; se busca el prefijo.
        composeRule.onNodeWithTag(CONCEPTS_LIST_TAG).performScrollToNode(hasText("RESUMEN DEL PEDIDO #", substring = true))
    }
}
