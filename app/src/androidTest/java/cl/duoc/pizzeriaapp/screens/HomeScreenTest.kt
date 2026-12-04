package cl.duoc.pizzeriaapp.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.ui.state.HomeUiState
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation
import cl.duoc.pizzeriaapp.ui.state.SummaryCardState
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.home.HomeScreen
import cl.duoc.pizzeriaapp.ui.view.home.SUMMARY_RETRY_BUTTON_TAG
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Pruebas de [HomeScreen] sin ViewModel: una por variante de su [HomeUiState]. */
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val order = OrderSnapshot(7, LocalDate.of(2026, 11, 20), "Luis Rojas", "Pepperoni x1", 9990.0, OrderStatus.READY, null)

    private fun show(state: HomeUiState, onRetry: () -> Unit = {}) = composeRule.setContent {
        PizzeriaAppTheme { HomeScreen(state = state, onRetry = onRetry, animateEntrance = false) }
    }

    @Test
    fun contenidoMuestraElResumenYLosUltimosPedidos() {
        show(HomeUiState(SummaryCardState.Content(PizzeriaSummary(3, 5, "Pedro Soto")), listOf(order)))
        composeRule.onNodeWithText("Clientes registrados: 3", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Pedidos realizados: 5", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Pedro Soto", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("#7 · Luis Rojas").assertIsDisplayed()
    }

    @Test
    fun sinClientesMuestraElAvisoVacio() {
        show(HomeUiState(SummaryCardState.Content(PizzeriaSummary(0, 0, null))))
        composeRule.onNodeWithText("Aún no hay clientes registrados").assertIsDisplayed()
        composeRule.onNodeWithText("Aún no hay pedidos").assertIsDisplayed()
    }

    @Test
    fun conErrorMuestraReintentarYElBotonLlamaAlCallback() {
        var retries = 0
        show(HomeUiState(SummaryCardState.Error), onRetry = { retries++ })
        composeRule.onNodeWithText("No se pudieron cargar los datos").assertIsDisplayed()
        composeRule.onNodeWithTag(SUMMARY_RETRY_BUTTON_TAG).performClick()
        assertEquals(1, retries)
    }

    @Test
    fun cargandoMuestraElMensajeDeLaOperacion() {
        show(HomeUiState(SummaryCardState.Loading(LoadingOperation.GENERATING_SUMMARY)))
        // El indicador aparece solo tras el retraso anti-parpadeo (150 ms).
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Generando resumen...").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Generando resumen...").assertIsDisplayed()
    }
}
