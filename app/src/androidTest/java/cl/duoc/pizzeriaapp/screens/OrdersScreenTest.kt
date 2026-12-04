package cl.duoc.pizzeriaapp.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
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
import cl.duoc.pizzeriaapp.data.service.calculateOrderTotals
import cl.duoc.pizzeriaapp.ui.state.OrderField
import cl.duoc.pizzeriaapp.ui.state.OrderFormUiState
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.orders.CONFIRM_ORDER_BUTTON_TAG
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
        onAdvance: (Int) -> Unit = {}
    ) = composeRule.setContent {
        PizzeriaAppTheme {
            OrdersScreen(
                customers = listOf(customer), products = listOf(pizza), orders = orders, form = form,
                onCustomerSelected = {}, onDateChanged = {}, onProductSelected = {}, onQuantityChanged = {},
                onNotesChanged = {}, onAddToCart = {}, onRemoveFromCart = {}, onConfirm = onConfirm,
                onAdvanceStatus = onAdvance
            )
        }
    }

    private val filled get() = OrderFormUiState(
        customerIndex = 0, date = date.toString(), cart = cart, totals = calculateOrderTotals(cart.products(), date)
    )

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
        composeRule.onNodeWithText("Avanzar estado").assertIsNotEnabled()
    }

    @Test
    fun avanzarUnPedidoEmiteSuId_ySiVaEnCaminoSeDeshabilita() {
        val advanced = mutableListOf<Int>()
        show(
            OrderFormUiState(date = date.toString()),
            orders = listOf(readyOrder),
            onAdvance = { advanced += it }
        )
        composeRule.onNodeWithText("Avanzar estado").assertIsEnabled().performClick()
        assertEquals(listOf(8), advanced)
    }

    @Test
    fun unPedidoEnCaminoNoSePuedeAvanzar() {
        show(OrderFormUiState(date = date.toString()), orders = listOf(readyOrder.copy(status = OrderStatus.ON_THE_WAY)))
        composeRule.onNodeWithText("Avanzar estado").assertIsNotEnabled()
    }
}
