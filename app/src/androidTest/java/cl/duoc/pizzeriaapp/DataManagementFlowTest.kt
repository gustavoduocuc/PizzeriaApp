package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.onFirst
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.components.DELETE_CONFIRM_TAG
import cl.duoc.pizzeriaapp.ui.components.UNDO_BUTTON_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.orderDeleteTag
import cl.duoc.pizzeriaapp.ui.view.orders.orderCardTag
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/** Gestión de datos en las pantallas reales: eliminar y deshacer un pedido, y filtrar y editar clientes. */
@RunWith(AndroidJUnit4::class)
class DataManagementFlowTest {

    private val composeRule = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private fun exists(text: String) = composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()

    private fun waitFor(text: String) = composeRule.waitUntil(timeoutMillis = 15_000) { exists(text) }

    private fun scrollTo(matcher: androidx.compose.ui.test.SemanticsMatcher) =
        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(matcher)

    @Test
    fun eliminarUnPedidoPideConfirmacionYSePuedeDeshacer() {
        launchScreen<OrdersActivity>()
        composeRule.waitUntil(timeoutMillis = 15_000) { runCatching { scrollTo(hasTestTag(orderCardTag(1))) }.isSuccess }
        composeRule.onNodeWithTag(orderDeleteTag(1)).performClick()
        composeRule.onNodeWithTag(DELETE_CONFIRM_TAG).performClick()
        waitFor("Pedido #1 eliminado")
        composeRule.onNodeWithTag(UNDO_BUTTON_TAG).performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) { !exists("Pedido #1 eliminado") }
        scrollTo(hasTestTag(orderCardTag(1)))
    }

    @Test
    fun editarUnClienteGuardaElCambio() {
        launchScreen<CustomersActivity>()
        waitFor("Luis Rojas")
        scrollTo(hasText("Luis Rojas"))
        composeRule.onNodeWithContentDescription("Editar Luis Rojas").performClick()
        composeRule.onNodeWithText("Pizza favorita (opcional)").performTextInput("Pepperoni")
        composeRule.onNodeWithText("Guardar").performClick()
        waitFor("Cliente Luis Rojas actualizado")
    }
}
