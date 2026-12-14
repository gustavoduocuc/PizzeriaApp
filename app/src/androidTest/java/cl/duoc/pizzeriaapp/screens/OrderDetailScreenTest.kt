package cl.duoc.pizzeriaapp.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.ui.state.OrderDetailUiState
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.orderdetail.ORDER_DETAIL_EMAIL_TAG
import cl.duoc.pizzeriaapp.ui.view.orderdetail.ORDER_DETAIL_LOADING_TAG
import cl.duoc.pizzeriaapp.ui.view.orderdetail.ORDER_DETAIL_SHARE_TAG
import cl.duoc.pizzeriaapp.ui.view.orderdetail.ORDER_NOT_FOUND_HOME_TAG
import cl.duoc.pizzeriaapp.ui.view.orderdetail.ORDER_NOT_FOUND_TAG
import cl.duoc.pizzeriaapp.ui.view.orderdetail.OrderDetailScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Pruebas de [OrderDetailScreen] sin ViewModel: una por variante de [OrderDetailUiState]. */
@RunWith(AndroidJUnit4::class)
class OrderDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val order = OrderSnapshot(3, LocalDate.of(2026, 11, 20), "Pedro Soto", "Pepperoni x2", 21396.2, OrderStatus.ON_THE_WAY, "Valentina")

    private var shared = 0
    private var emailed = 0
    private var wentHome = 0

    private fun show(state: OrderDetailUiState) = composeRule.setContent {
        PizzeriaAppTheme {
            OrderDetailScreen(state, onShare = { shared++ }, onEmail = { emailed++ }, onBackHome = { wentHome++ })
        }
    }

    @Test
    fun muestraTodosLosDatosDelPedido() {
        show(OrderDetailUiState.Found(order))
        composeRule.onNodeWithText("Pedido #3").assertIsDisplayed()
        composeRule.onNodeWithText("Cliente: Pedro Soto").assertIsDisplayed()
        composeRule.onNodeWithText("Fecha: 2026-11-20").assertIsDisplayed()
        composeRule.onNodeWithText("Productos: Pepperoni x2").assertIsDisplayed()
        composeRule.onNodeWithText("Estado: En camino").assertIsDisplayed()
        composeRule.onNodeWithText("Repartidor: Valentina").assertIsDisplayed()
    }

    @Test
    fun sinRepartidorMuestraSinAsignar() {
        show(OrderDetailUiState.Found(order.copy(status = OrderStatus.READY, deliveryPersonName = null)))
        composeRule.onNodeWithText("Repartidor: Sin asignar").assertIsDisplayed()
    }

    @Test
    fun compartirYEnviarPorCorreoEmitenSusEventos() {
        show(OrderDetailUiState.Found(order))
        composeRule.onNodeWithTag(ORDER_DETAIL_SHARE_TAG).performClick()
        composeRule.onNodeWithTag(ORDER_DETAIL_EMAIL_TAG).performClick()
        assertEquals(1, shared)
        assertEquals(1, emailed)
    }

    @Test
    fun noEncontradoMuestraElAvisoYVolverAInicioEmiteElEvento() {
        show(OrderDetailUiState.NotFound)
        composeRule.onNodeWithTag(ORDER_NOT_FOUND_TAG).assertIsDisplayed()
        composeRule.onNodeWithText("Pedido no encontrado").assertIsDisplayed()
        composeRule.onNodeWithTag(ORDER_NOT_FOUND_HOME_TAG).performClick()
        assertEquals(1, wentHome)
    }

    @Test
    fun cargandoNoMuestraNoEncontrado() {
        show(OrderDetailUiState.Loading)
        composeRule.onNodeWithTag(ORDER_DETAIL_LOADING_TAG).assertIsDisplayed()
        composeRule.onNodeWithText("Pedido no encontrado").assertDoesNotExist()
    }
}
