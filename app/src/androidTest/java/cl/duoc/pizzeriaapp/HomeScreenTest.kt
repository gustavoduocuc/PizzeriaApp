package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.home.HOME_LIST_TAG
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba de UI de la pantalla de inicio en un dispositivo o emulador. */
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun seMuestraElSaludo() {
        composeRule.onNodeWithText("Bienvenidos a la mejor pizzería de la ciudad").assertIsDisplayed()
    }

    @Test
    fun laListaContieneTodosLosBloquesYSecciones() {
        val texts = listOf(
            "Menú",
            "Cuatro Quesos",
            "Pedidos de ejemplo",
            "RESUMEN DEL PEDIDO #4",
            "Resumen integrado",
            "PEDIDOS COMBINADOS (operador +)",
            "CLIENTE DESESTRUCTURADO",
            "PRODUCTOS PROMOCIONABLES (anotaciones + reflection)",
            "ESTRUCTURA DE CLASES (reflection)",
            "VALIDACIÓN DE IGUALDAD",
            "VALIDACIONES DE ENTRADA"
        )
        for (text in texts) {
            composeRule.onNodeWithTag(HOME_LIST_TAG).performScrollToNode(hasText(text))
            composeRule.onNodeWithText(text).assertIsDisplayed()
        }
    }
}
