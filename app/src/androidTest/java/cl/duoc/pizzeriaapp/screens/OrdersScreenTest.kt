package cl.duoc.pizzeriaapp.screens

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.data.cart.CartLine
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.service.calculateOrderTotals
import cl.duoc.pizzeriaapp.data.service.campaignDiscountOf
import cl.duoc.pizzeriaapp.ui.view.orders.PROMOTION_PRICE_TAG
import cl.duoc.pizzeriaapp.ui.state.OrderField
import cl.duoc.pizzeriaapp.ui.state.OrderFormUiState
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.orders.ADD_TO_CART_BUTTON_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.CANCEL_DIALOG_CONFIRM_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.CANCEL_DIALOG_DISMISS_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.CONFIRM_ORDER_BUTTON_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.EXPORT_ORDERS_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.orderAdvanceTag
import cl.duoc.pizzeriaapp.ui.view.orders.orderCancelTag
import cl.duoc.pizzeriaapp.ui.view.orders.orderCardTag
import cl.duoc.pizzeriaapp.ui.view.orders.orderShareTag
import cl.duoc.pizzeriaapp.ui.view.orders.OrdersScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Pruebas de [OrdersScreen] sin ViewModel: una por variante de su [OrderFormUiState]. */
@RunWith(AndroidJUnit4::class)
class OrdersScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val date = LocalDate.of(2026, 11, 20)
    private val pizza = Pizza("Pepperoni", 8990.0, emptyMap())
    private val customer = Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100")
    private val cart = Cart(listOf(CartLine(pizza, 2)))
    private val readyOrder = OrderSnapshot(8, date, "Luis Rojas", "Pepperoni x2", 21396.2, OrderStatus.READY, null)

    private fun show(
        form: OrderFormUiState,
        orders: List<OrderSnapshot> = emptyList(),
        onConfirm: () -> Unit = {},
        onAdvance: (Int) -> Unit = {},
        onCancel: (Int) -> Unit = {},
        onShare: (OrderSnapshot) -> Unit = {},
        onOpenDetail: (Int) -> Unit = {},
        onExport: () -> Unit = {}
    ) = composeRule.setContent {
        PizzeriaAppTheme {
            OrdersScreen(
                customers = listOf(customer), products = listOf(pizza), orders = orders, form = form,
                onCustomerSelected = {}, onDateChanged = {}, onProductSelected = {}, onQuantityChanged = {},
                onNotesChanged = {}, onAddToCart = {}, onRemoveFromCart = {}, onConfirm = onConfirm,
                onAdvanceStatus = onAdvance, onCancel = onCancel, onShare = onShare, onOpenDetail = onOpenDetail,
                onExport = onExport
            )
        }
    }

    private val filled get() = OrderFormUiState(
        customerIndex = 0, date = date.toString(), cart = cart, totals = calculateOrderTotals(cart.products(), date)
    )

    @Test
    fun conPromocionElPedidoMuestraPrecioTachadoConDescuentoEtiquetaYElDescuentoEnLaVistaPrevia() {
        val promo = mapOf<Product, Int>(pizza to 20)
        val discount = campaignDiscountOf(cart.products(), promo, date)
        val form = filled.copy(
            productIndex = 0, promotionPercents = promo,
            totals = calculateOrderTotals(cart.products(), date, discount)
        )
        show(form)
        composeRule.onNodeWithTag(PROMOTION_PRICE_TAG).assertIsDisplayed()
        composeRule.onNodeWithText("$8990.00").assertIsDisplayed()
        composeRule.onNodeWithText("$7192.00").assertIsDisplayed()
        composeRule.onNodeWithText("-20 %").assertIsDisplayed()
        composeRule.onNodeWithText("Descuento por promoción de producto: $3596.00", substring = true).assertIsDisplayed()
    }

    @Test
    fun sinPromocionNoSeMuestraElPrecioConDescuento() {
        show(filled.copy(productIndex = 0))
        composeRule.onAllNodesWithTag(PROMOTION_PRICE_TAG).assertCountEquals(0)
    }

    @Test
    fun sinPedidosNiCarritoMuestraElCarritoVacio() {
        show(OrderFormUiState(date = date.toString()))
        composeRule.onNodeWithText("El carrito está vacío").assertIsDisplayed()
        composeRule.onNodeWithTag(CONFIRM_ORDER_BUTTON_TAG).assertIsNotEnabled()
    }

    @Test
    fun conCarritoMuestraLaLineaConSuSubtotalYLaVistaPrevia() {
        show(filled)
        composeRule.onNodeWithText("Pepperoni x2", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Vista previa").assertIsDisplayed()
        composeRule.onNodeWithText("IVA (19%)", substring = true).assertIsDisplayed()
    }

    @Test
    fun muestraElErrorDeFechaRecibidoEnElEstado() {
        val form = OrderFormUiState(customerIndex = 0, cart = cart).update(OrderField.DATE, "2026-13-40")
        show(form)
        composeRule.onNodeWithText(form.visibleError(OrderField.DATE)!!).assertIsDisplayed()
        composeRule.onNodeWithTag(CONFIRM_ORDER_BUTTON_TAG).assertIsNotEnabled()
    }

    @Test
    fun confirmarEmiteElEventoYOcupadoLoDeshabilita() {
        var confirmed = 0
        show(filled, onConfirm = { confirmed++ })
        composeRule.onNodeWithTag(CONFIRM_ORDER_BUTTON_TAG).assertIsEnabled().performClick()
        assertEquals(1, confirmed)
    }

    @Test
    fun ocupadoDeshabilitaConfirmarYAvanzar() {
        show(filled.copy(busy = true), orders = listOf(readyOrder))
        composeRule.onNodeWithTag(CONFIRM_ORDER_BUTTON_TAG).assertIsNotEnabled()
        composeRule.onNodeWithTag(orderAdvanceTag(8)).assertIsNotEnabled()
        composeRule.onNodeWithTag(orderCancelTag(8)).assertIsNotEnabled()
    }

    @Test
    fun avanzarUnPedidoEmiteSuId_ySiVaEnCaminoSeDeshabilita() {
        val advanced = mutableListOf<Int>()
        show(
            OrderFormUiState(date = date.toString()),
            orders = listOf(readyOrder),
            onAdvance = { advanced += it }
        )
        composeRule.onNodeWithTag(orderAdvanceTag(8)).assertIsEnabled().performClick()
        assertEquals(listOf(8), advanced)
    }

    @Test
    fun unPedidoEnCaminoNoSePuedeAvanzar() {
        show(OrderFormUiState(date = date.toString()), orders = listOf(readyOrder.copy(status = OrderStatus.ON_THE_WAY)))
        composeRule.onNodeWithTag(orderAdvanceTag(8)).assertIsNotEnabled()
        composeRule.onNodeWithTag(orderCancelTag(8)).assertIsNotEnabled()
    }

    @Test
    fun laTarjetaMuestraElClienteComoTituloYElEstadoElTotalYLaFechaComoDescripcion() {
        show(OrderFormUiState(date = date.toString()), orders = listOf(readyOrder))
        val card = composeRule.onNodeWithTag(orderCardTag(8))
        card.assertTextContains("Luis Rojas")
        card.assertTextContains("Listo · ", substring = true)
        card.assertTextContains("2026-11-20", substring = true)
    }

    @Test
    fun cancelarPideConfirmacionYSoloCancelaAlConfirmar() {
        val cancelled = mutableListOf<Int>()
        show(OrderFormUiState(date = date.toString()), orders = listOf(readyOrder), onCancel = { cancelled += it })
        composeRule.onNodeWithTag(orderCancelTag(8)).assertIsEnabled().performClick()
        composeRule.onNodeWithText("¿Cancelar el pedido #8?").assertIsDisplayed()
        assertEquals(emptyList<Int>(), cancelled)
        composeRule.onNodeWithTag(CANCEL_DIALOG_CONFIRM_TAG).performClick()
        assertEquals(listOf(8), cancelled)
        composeRule.onNodeWithText("¿Cancelar el pedido #8?").assertDoesNotExist()
    }

    @Test
    fun descartarElDialogoNoCancelaElPedido() {
        val cancelled = mutableListOf<Int>()
        show(OrderFormUiState(date = date.toString()), orders = listOf(readyOrder), onCancel = { cancelled += it })
        composeRule.onNodeWithTag(orderCancelTag(8)).performClick()
        composeRule.onNodeWithTag(CANCEL_DIALOG_DISMISS_TAG).performClick()
        assertEquals(emptyList<Int>(), cancelled)
        composeRule.onNodeWithText("¿Cancelar el pedido #8?").assertDoesNotExist()
    }

    @Test
    fun unPedidoEntregadoOCanceladoNoSePuedeActualizarNiCancelarPeroSiCompartir() {
        show(
            OrderFormUiState(date = date.toString()),
            orders = listOf(readyOrder.copy(id = 1, status = OrderStatus.DELIVERED), readyOrder.copy(id = 2, status = OrderStatus.CANCELLED))
        )
        listOf(1, 2).forEach {
            composeRule.onNodeWithTag(orderAdvanceTag(it)).assertIsNotEnabled()
            composeRule.onNodeWithTag(orderCancelTag(it)).assertIsNotEnabled()
            composeRule.onNodeWithTag(orderShareTag(it)).assertIsEnabled()
        }
    }

    @Test
    fun compartirYAbrirElDetalleEmitenElPedido() {
        val shared = mutableListOf<Int>()
        val opened = mutableListOf<Int>()
        show(
            OrderFormUiState(date = date.toString()), orders = listOf(readyOrder),
            onShare = { shared += it.id }, onOpenDetail = { opened += it }
        )
        composeRule.onNodeWithTag(orderShareTag(8)).performClick()
        assertEquals(listOf(8), shared)
        assertEquals(emptyList<Int>(), opened)
        composeRule.onNodeWithTag(orderCardTag(8)).performClick()
        assertEquals(listOf(8), opened)
    }

    @Test
    fun unaCantidadFueraDeRangoMuestraElErrorYNoPermiteAgregar() {
        val form = OrderFormUiState(customerIndex = 0, productIndex = 0, date = date.toString()).update(OrderField.QUANTITY, "101")
        show(form)
        composeRule.onNodeWithText(form.visibleError(OrderField.QUANTITY)!!).assertIsDisplayed()
        composeRule.onNodeWithTag(ADD_TO_CART_BUTTON_TAG).assertIsNotEnabled()
    }

    @Test
    fun exportarPedidosSeHabilitaConPedidosYEmiteElEvento() {
        var exported = 0
        show(filled, orders = listOf(readyOrder), onExport = { exported++ })
        composeRule.onNodeWithTag(EXPORT_ORDERS_TAG).assertIsEnabled().performClick()
        assertEquals(1, exported)
    }

    @Test
    fun exportarPedidosEstaDeshabilitadoSinPedidos() {
        show(filled)
        composeRule.onNodeWithTag(EXPORT_ORDERS_TAG).assertIsNotEnabled()
    }
}
