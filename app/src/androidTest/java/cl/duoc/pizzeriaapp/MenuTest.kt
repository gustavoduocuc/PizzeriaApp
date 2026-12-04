package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.MENU_OPTION_TAG_PREFIX
import cl.duoc.pizzeriaapp.ui.navigation.destinationTag
import cl.duoc.pizzeriaapp.ui.navigation.menuOptions
import cl.duoc.pizzeriaapp.ui.view.orders.ORDER_QUANTITY_FIELD_TAG
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de UI del menú desplegable de la barra superior. */
@RunWith(AndroidJUnit4::class)
class MenuTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private fun openMenu() = composeRule.onNodeWithContentDescription("Abrir menú").performClick()

    private fun option(id: String) = composeRule.onNodeWithTag("$MENU_OPTION_TAG_PREFIX$id")

    @Test
    fun abrirElMenuMuestraLasOchoOpciones() {
        openMenu()
        menuOptions().forEach { option(it.id).assertIsDisplayed() }
        listOf(
            "Registrar cliente", "Ver clientes", "Agregar producto", "Ver menú",
            "Nuevo pedido", "Ver pedidos", "Actualizar resumen", "Conceptos de Kotlin"
        ).forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun enInicioLaOpcionActualEsActualizarResumen() {
        openMenu()
        option("refresh_summary").assertIsSelected()
        option("view_customers").assertIsNotSelected()
    }

    @Test
    fun nuevoPedidoNavegaAlFormularioDePedidosYCierraElMenu() {
        openMenu()
        option("new_order").performClick()
        option("new_order").assertDoesNotExist()
        composeRule.onNodeWithTag(destinationTag(AppDestination.ORDERS)).assertIsSelected()
        composeRule.onNodeWithTag(ORDER_QUANTITY_FIELD_TAG).assertIsDisplayed()
    }

    @Test
    fun verClientesNavegaAlListadoDeClientesYCierraElMenu() {
        openMenu()
        option("view_customers").performClick()
        option("view_customers").assertDoesNotExist()
        composeRule.onNodeWithTag(destinationTag(AppDestination.CUSTOMERS)).assertIsSelected()
        composeRule.onNodeWithText("Clientes registrados").assertIsDisplayed()
    }

    @Test
    fun elBotonAtrasCierraElMenuSinSalirDeLaPantalla() {
        composeRule.onNodeWithTag(destinationTag(AppDestination.PRODUCTS)).performClick()
        openMenu()
        option("view_menu").assertIsSelected()
        Espresso.pressBack()
        option("view_menu").assertDoesNotExist()
        composeRule.onNodeWithTag(destinationTag(AppDestination.PRODUCTS)).assertIsSelected()
    }
}
