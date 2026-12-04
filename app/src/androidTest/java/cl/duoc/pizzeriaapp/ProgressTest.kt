package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_ADDRESS_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_NAME_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_PHONE_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.REGISTER_CUSTOMER_BUTTON_TAG
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.MENU_OPTION_TAG_PREFIX
import cl.duoc.pizzeriaapp.ui.navigation.destinationTag
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/**
 * Pruebas de UI de los indicadores de progreso. La latencia simulada de debug corre en el dispatcher del
 * repositorio (tiempo real), no en el reloj de Compose: por eso esperan con waitUntil. [SlowLatencyRule]
 * la alarga antes de abrir la actividad, para que los mensajes duren lo suficiente en un dispositivo lento.
 */
@RunWith(AndroidJUnit4::class)
class ProgressTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(SlowLatencyRule()).around(composeRule)

    private val initialSummary = "Clientes registrados: 3\nPedidos realizados: 3\nÚltimo cliente registrado: Pedro Soto"

    private fun exists(text: String) = composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    private fun waitFor(timeoutMillis: Long = 10_000, condition: () -> Boolean) =
        composeRule.waitUntil(timeoutMillis = timeoutMillis, condition = condition)

    @Test
    fun alIniciarSeMuestraCargandoDatosYLuegoElResumen() {
        waitFor { exists("Cargando datos...") }
        waitFor { !exists("Cargando datos...") }
        composeRule.onNodeWithText(initialSummary).assertIsDisplayed()
    }

    @Test
    fun actualizarResumenMuestraGenerandoResumenYLuegoElResumen() {
        waitFor { exists(initialSummary) }
        composeRule.onNodeWithContentDescription("Abrir menú").performClick()
        composeRule.onNodeWithTag("${MENU_OPTION_TAG_PREFIX}refresh_summary").performClick()

        waitFor { exists("Generando resumen...") }
        composeRule.onNodeWithText("Generando resumen...").assertIsDisplayed()
        waitFor { !exists("Generando resumen...") }
        composeRule.onNodeWithText(initialSummary).assertIsDisplayed()
    }

    @Test
    fun registrarUnClienteMuestraLaBarraYDeshabilitaElBoton() {
        waitFor { exists(initialSummary) }
        composeRule.onNodeWithTag(destinationTag(AppDestination.CUSTOMERS)).performClick()
        composeRule.onNodeWithTag(CUSTOMER_NAME_FIELD_TAG).performTextInput("Ana Pérez")
        composeRule.onNodeWithTag(CUSTOMER_ADDRESS_FIELD_TAG).performTextInput("Av. Siempre Viva 742")
        composeRule.onNodeWithTag(CUSTOMER_PHONE_FIELD_TAG).performTextInput("569123456789")
        composeRule.onNodeWithTag(REGISTER_CUSTOMER_BUTTON_TAG).performClick()

        waitFor { exists("Registrando cliente...") }
        composeRule.onNodeWithText("Registrando cliente...").assertIsDisplayed()
        composeRule.onNodeWithTag(REGISTER_CUSTOMER_BUTTON_TAG).assertIsNotEnabled()
        waitFor { exists("Cliente registrado: Ana Pérez") }
        waitFor { !exists("Registrando cliente...") }
    }
}
