package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.home.CONCEPTS_LIST_TAG
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba de UI de la app completa en un dispositivo o emulador. */
@RunWith(AndroidJUnit4::class)
class PizzeriaAppTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun inicioMuestraElSaludoYElResumen() {
        composeRule.onNodeWithText("Bienvenidos a la mejor pizzería de la ciudad").assertIsDisplayed()
        composeRule.onNodeWithText("Inicio").assertIsSelected()
        composeRule.onNodeWithText(
            "Clientes registrados: 3\nPedidos realizados: 3\nÚltimo cliente registrado: Pedro Soto"
        ).assertIsDisplayed()
    }

    @Test
    fun lasPestañasPendientesMuestranSuMarcador() {
        composeRule.onNodeWithText("Clientes").performClick()
        composeRule.onNodeWithText("Clientes: disponible próximamente").assertIsDisplayed()
    }

    @Test
    fun conceptosContieneTodosLosBloquesYSecciones() {
        composeRule.onNodeWithText("Conceptos").performClick()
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
            composeRule.onNodeWithTag(CONCEPTS_LIST_TAG).performScrollToNode(hasText(text))
            composeRule.onNodeWithText(text).assertIsDisplayed()
        }
    }
}
