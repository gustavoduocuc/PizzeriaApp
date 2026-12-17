package cl.duoc.pizzeriaapp

import android.app.Instrumentation
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.pizzeriaapp.ui.view.delivery.confirmDeliveryTag
import cl.duoc.pizzeriaapp.ui.view.orderdetail.ORDER_NOT_FOUND_HOME_TAG
import cl.duoc.pizzeriaapp.ui.view.orderdetail.ORDER_NOT_FOUND_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.orderCardTag
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/**
 * El detalle de un pedido abierto desde un enlace externo `pizzeriaapp://pedido/{id}` o desde la lista, y
 * la confirmación de una entrega, con la app real y sus datos de ejemplo.
 */
@RunWith(AndroidJUnit4::class)
class OrderDetailActivityTest {

    private val composeRule = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private fun waitForText(text: String) = composeRule.waitUntil(timeoutMillis = 15_000) {
        // Entre una Activity y otra puede no haber ninguna jerarquía: se sigue esperando.
        runCatching { composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
    }

    private fun openLink(link: String) =
        launchScreen<OrderDetailActivity>(Intent(Intent.ACTION_VIEW, Uri.parse(link), appContext(), OrderDetailActivity::class.java))

    @Test
    fun unEnlaceValidoAbreElDetalleConLaAppRecienIniciada() {
        val id = preloadedOrderId("Luis Rojas")
        openLink("pizzeriaapp://pedido/$id")
        waitForText("Cliente: Luis Rojas")
        composeRule.onNodeWithText("Pedido #$id").assertIsDisplayed()
    }

    @Test
    fun unEnlaceConIdInexistenteMuestraNoEncontradoYVolverAbreInicio() {
        openLink("pizzeriaapp://pedido/999")
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Pedido no encontrado").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag(ORDER_NOT_FOUND_TAG).assertIsDisplayed()
        val monitor: Instrumentation.ActivityMonitor =
            InstrumentationRegistry.getInstrumentation().addMonitor(MainActivity::class.java.name, null, false)
        composeRule.onNodeWithTag(ORDER_NOT_FOUND_HOME_TAG).performClick()
        assertNotNull("No se abrió Inicio", monitor.waitForActivityWithTimeout(10_000))
        InstrumentationRegistry.getInstrumentation().removeMonitor(monitor)
        OpenScreens.closeAll()
    }

    @Test
    fun unEnlaceInvalidoMuestraNoEncontrado() {
        openLink("pizzeriaapp://pedido/abc")
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Pedido no encontrado").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun tocarUnPedidoDeLaListaAbreSuDetalle() {
        val id = preloadedOrderId("Marta Silva")
        launchScreen<OrdersActivity>()
        composeRule.scrollListTo(orderCardTag(id))
        composeRule.onNodeWithTag(orderCardTag(id)).performClick()
        waitForText("Cliente: Marta Silva")
        composeRule.onNodeWithText("Estado: Listo").assertIsDisplayed()
        composeRule.onNodeWithText("Repartidor: Sin asignar").assertIsDisplayed()
    }

    @Test
    fun confirmarLaEntregaDelPedidoPrecargadoLoDejaEntregadoYLiberaALaRepartidora() {
        val id = preloadedOrderId("Pedro Soto")
        launchScreen<DeliveryActivity>()
        waitForText("Pedido #$id · Pedro Soto")
        composeRule.onNodeWithText("Ocupado").assertIsDisplayed()
        composeRule.onNodeWithTag(confirmDeliveryTag(id)).performClick()
        waitForText("Pedido #$id entregado")
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Ocupado").fetchSemanticsNodes().isEmpty()
        }
    }
}
