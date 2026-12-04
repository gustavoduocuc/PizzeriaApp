package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.view.home.SUMMARY_RETRY_BUTTON_TAG
import cl.duoc.pizzeriaapp.ui.view.home.SummaryCard
import cl.duoc.pizzeriaapp.ui.state.SummaryCardState
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba de UI del estado de error de la tarjeta de resumen. Renderiza [SummaryCard] directamente, sin
 * ViewModel ni latencia, así que no depende de la velocidad del dispositivo.
 */
@RunWith(AndroidJUnit4::class)
class SummaryRetryTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun conErrorSeMuestraElMensajeYReintentarLlamaAlCallback() {
        var retries = 0
        composeRule.setContent {
            PizzeriaAppTheme { SummaryCard(card = SummaryCardState.Error, onRetry = { retries++ }) }
        }

        composeRule.onNodeWithText("No se pudieron cargar los datos").assertIsDisplayed()
        composeRule.onNodeWithTag(SUMMARY_RETRY_BUTTON_TAG).assertIsDisplayed().performClick()

        assertEquals(1, retries)
    }
}
