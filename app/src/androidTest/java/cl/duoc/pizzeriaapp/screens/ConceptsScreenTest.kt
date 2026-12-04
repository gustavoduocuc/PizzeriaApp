package cl.duoc.pizzeriaapp.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.report.ReportSection
import cl.duoc.pizzeriaapp.ui.components.MenuItem
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.concepts.ConceptsScreen
import cl.duoc.pizzeriaapp.ui.view.concepts.HomeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de [ConceptsScreen] sin ViewModel: contenido y contenido vacío. */
@RunWith(AndroidJUnit4::class)
class ConceptsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun conContenidoMuestraElMenuYLosResumenes() {
        val content = HomeContent(
            menu = listOf(MenuItem("Cuatro Quesos", "Pizza", "$9990.00", "Pizza destacada del mes")),
            orderSummaries = listOf(ReportSection("RESUMEN DEL PEDIDO #4", listOf("Estado: En camino"))),
            integratedSummary = emptyList()
        )
        composeRule.setContent { PizzeriaAppTheme { ConceptsScreen(content) } }
        composeRule.onNodeWithText("Cuatro Quesos").assertIsDisplayed()
        composeRule.onNodeWithText("Promocionable: Pizza destacada del mes").assertIsDisplayed()
        composeRule.onNodeWithText("RESUMEN DEL PEDIDO #4").assertIsDisplayed()
    }

    @Test
    fun sinContenidoMuestraSoloLosTitulos() {
        composeRule.setContent { PizzeriaAppTheme { ConceptsScreen(HomeContent(emptyList(), emptyList(), emptyList())) } }
        composeRule.onNodeWithText("Menú").assertIsDisplayed()
    }
}
