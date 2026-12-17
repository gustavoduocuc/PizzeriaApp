package cl.duoc.pizzeriaapp.screens

import androidx.compose.ui.test.hasText
import cl.duoc.pizzeriaapp.ui.view.activity.ActivityScreen
import cl.duoc.pizzeriaapp.ui.view.activity.ActivityActions
import cl.duoc.pizzeriaapp.ui.viewmodel.ActivityUiState
import cl.duoc.pizzeriaapp.ui.view.notifications.NotificationsScreen
import cl.duoc.pizzeriaapp.ui.viewmodel.NotificationsUiState
import cl.duoc.pizzeriaapp.ui.view.promotions.PromotionsScreen
import cl.duoc.pizzeriaapp.ui.viewmodel.PromotionsUiState
import cl.duoc.pizzeriaapp.ui.view.portal.PortalScreen
import cl.duoc.pizzeriaapp.ui.view.portal.PortalActions
import cl.duoc.pizzeriaapp.ui.viewmodel.PortalUiState
import cl.duoc.pizzeriaapp.ui.components.LoadError
import cl.duoc.pizzeriaapp.ui.components.RETRY_BUTTON_TAG
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.DarkMode
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.data.cart.CartLine
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.state.HomeUiState
import cl.duoc.pizzeriaapp.ui.state.OrderFormUiState
import cl.duoc.pizzeriaapp.ui.state.SummaryCardState
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.delivery.DeliveryScreen
import cl.duoc.pizzeriaapp.ui.view.delivery.confirmDeliveryTag
import cl.duoc.pizzeriaapp.ui.view.home.HOME_BUTTON_TAG_PREFIX
import cl.duoc.pizzeriaapp.ui.view.home.HomeScreen
import cl.duoc.pizzeriaapp.ui.view.orders.EXPORT_ORDERS_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.OrdersScreen
import cl.duoc.pizzeriaapp.ui.view.orders.orderAdvanceTag
import cl.duoc.pizzeriaapp.ui.view.orders.orderCancelTag
import cl.duoc.pizzeriaapp.ui.view.orders.orderShareTag
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * Adaptabilidad de Inicio, Pedidos y Repartidores: se muestran en tamaño compacto (360 × 640 dp), compacto horizontal
 * (640 × 360 dp) y expandido (1280 × 800 dp) forzando el tamaño con [DeviceConfigurationOverride], y Inicio en modo oscuro. Comprueban que
 * los botones son alcanzables y que ningún texto visible queda cortado.
 */
@RunWith(AndroidJUnit4::class)
class AdaptiveLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val compact = DpSize(360.dp, 640.dp)
    private val compactLandscape = DpSize(640.dp, 360.dp)
    private val expanded = DpSize(1280.dp, 800.dp)

    private val date = LocalDate.of(2026, 11, 20)
    private val pizza = Pizza("Pepperoni", 8990.0, emptyMap())
    private val customer = Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100")
    private val readyOrder = OrderSnapshot(8, date, "Luis Rojas", "Pepperoni x2, Vegetariana x1", 21396.2, OrderStatus.READY, null)
    private val onTheWay = OrderSnapshot(3, date, "Pedro Soto", "Pepperoni x2", 21396.2, OrderStatus.ON_THE_WAY, "Valentina")
    private val homeState = HomeUiState(SummaryCardState.Content(PizzeriaSummary(3, 5, "Pedro Soto")), listOf(readyOrder))

    private fun show(size: DpSize, dark: Boolean = false, content: @Composable () -> Unit) = composeRule.setContent {
        DeviceConfigurationOverride(DeviceConfigurationOverride.DarkMode(dark)) {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(size)) {
                PizzeriaAppTheme { Box { content() } }
            }
        }
    }

    /** True si el texto se recortó: alguna línea termina en puntos suspensivos o no cupieron todas las líneas. */
    private fun TextLayoutResult.isCut(): Boolean =
        multiParagraph.didExceedMaxLines || (0 until lineCount).any { isLineEllipsized(it) }

    /** Falla si algún texto visible en pantalla no cabe en su espacio (recortado con puntos suspensivos o cortado). */
    private fun assertNoTextOverflow() {
        val overflowing = composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult))
            .fetchSemanticsNodes()
            .mapNotNull { node ->
                val results = mutableListOf<TextLayoutResult>()
                node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
                results.firstOrNull()?.takeIf { it.isCut() }?.layoutInput?.text?.text
            }
        assertTrue("Textos cortados: $overflowing", overflowing.isEmpty())
    }

    private fun showOrders(size: DpSize) = show(size) {
        OrdersScreen(
            customers = listOf(customer), products = listOf(pizza), orders = listOf(readyOrder),
            form = OrderFormUiState(customerIndex = 0, date = date.toString(), cart = Cart(listOf(CartLine(pizza, 2)))),
            onCustomerSelected = {}, onDateChanged = {}, onProductSelected = {}, onQuantityChanged = {},
            onNotesChanged = {}, onAddToCart = {}, onRemoveFromCart = {}, onConfirm = {}, onAdvanceStatus = {},
            onCancel = {}, onShare = {}, onOpenDetail = {}, onExport = {}
        )
    }

    private fun showDelivery(size: DpSize) = show(size) {
        DeliveryScreen(
            deliveryPeople = listOf(
                DeliveryStatus("Carlos", "+56 (911) 111-1111", 5.0, true, null),
                DeliveryStatus("Valentina", "+56 (922) 222-2222", 2.0, false, onTheWay)
            ),
            onConfirmDelivery = {}
        )
    }

    private fun checkHome(size: DpSize, dark: Boolean = false) {
        show(size, dark) { HomeScreen(state = homeState, animateEntrance = false) }
        listOf(AppDestination.ORDERS, AppDestination.CUSTOMERS, AppDestination.PRODUCTS, AppDestination.DELIVERY).forEach {
            composeRule.onNodeWithTag("$HOME_BUTTON_TAG_PREFIX${it.name.lowercase()}").performScrollTo().assertIsDisplayed()
        }
        composeRule.onNodeWithText("Bienvenidos a la mejor pizzería de la ciudad").assertIsDisplayed()
        composeRule.onNodeWithText("Clientes registrados: 3", substring = true).performScrollTo().assertIsDisplayed()
        assertNoTextOverflow()
    }

    private fun checkOrders(size: DpSize) {
        showOrders(size)
        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasTestTag(orderAdvanceTag(8)))
        listOf(orderAdvanceTag(8), orderCancelTag(8), orderShareTag(8), EXPORT_ORDERS_TAG).forEach {
            composeRule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasTestTag(it))
            composeRule.onNodeWithTag(it).assertIsDisplayed()
        }
        assertNoTextOverflow()
    }

    private fun checkDelivery(size: DpSize) {
        showDelivery(size)
        composeRule.onNodeWithText("Valentina").assertIsDisplayed()
        composeRule.onNodeWithTag(confirmDeliveryTag(3)).performScrollTo().assertIsDisplayed()
        assertNoTextOverflow()
    }

    private fun checkNewScreen(size: DpSize, dark: Boolean, text: String, content: @Composable () -> Unit) {
        show(size, dark, content)
        composeRule.onAllNodes(hasText(text, substring = true)).onFirst().assertExists()
        assertNoTextOverflow()
    }

    private fun checkActivity(size: DpSize, dark: Boolean = false) {
        show(size, dark) { ActivityScreen(ActivityUiState(), ActivityActions()) }
        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("No hay actividad", substring = true))
        assertNoTextOverflow()
    }

    private fun checkNotifications(size: DpSize, dark: Boolean = false) = checkNewScreen(size, dark, "Sin leer") {
        NotificationsScreen(NotificationsUiState(), {}, {}, {}, { _, _ -> })
    }

    private fun checkPromotions(size: DpSize, dark: Boolean = false) =
        checkNewScreen(size, dark, "promociones") { PromotionsScreen(PromotionsUiState(), {}, {}, {}, {}) }

    private fun checkPortal(size: DpSize, dark: Boolean = false) = checkNewScreen(size, dark, "Mis pedidos") {
        PortalScreen(PortalUiState(), 0, emptyMap(), PortalActions(), remember { SnackbarHostState() })
    }

    @Test
    fun pantallasNuevasCompactas() = checkActivity(compact)

    @Test
    fun avisosEnHorizontal() = checkNotifications(compactLandscape)

    @Test
    fun promocionesExpandidas() = checkPromotions(expanded)

    @Test
    fun portalEnModoOscuro() = checkPortal(compact, dark = true)

    @Test
    fun errorDeCargaPermiteReintentar() {
        var retries = 0
        show(compact) { LoadError("No se pudo acceder a los datos", { retries++ }) }
        composeRule.onNodeWithTag(RETRY_BUTTON_TAG).performClick()
        assertEquals(1, retries)
    }

    @Test
    fun inicioCompacto() = checkHome(compact)

    @Test
    fun inicioCompactoHorizontal() = checkHome(compactLandscape)

    @Test
    fun inicioExpandido() = checkHome(expanded)

    @Test
    fun inicioEnModoOscuro() = checkHome(compact, dark = true)

    @Test
    fun pedidosCompacto() = checkOrders(compact)

    @Test
    fun pedidosExpandido() = checkOrders(expanded)

    @Test
    fun repartidoresCompacto() = checkDelivery(compact)

    @Test
    fun repartidoresExpandido() = checkDelivery(expanded)
}
