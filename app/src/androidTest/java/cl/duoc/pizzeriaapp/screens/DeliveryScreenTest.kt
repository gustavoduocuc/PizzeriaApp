package cl.duoc.pizzeriaapp.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.delivery.DeliveryScreen
import cl.duoc.pizzeriaapp.ui.view.delivery.confirmDeliveryTag
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Pruebas de [DeliveryScreen] sin ViewModel. */
@RunWith(AndroidJUnit4::class)
class DeliveryScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val order = OrderSnapshot(3, LocalDate.of(2026, 11, 20), "Pedro Soto", "Pepperoni x2", 21396.2, OrderStatus.ON_THE_WAY, "Valentina")
    private val people = listOf(
        DeliveryStatus("Carlos", "+56 (911) 111-1111", 5.0, true, null),
        DeliveryStatus("Valentina", "+56 (922) 222-2222", 2.0, false, order)
    )

    private fun show(onConfirm: (Int) -> Unit = {}, busy: Boolean = false) = composeRule.setContent {
        PizzeriaAppTheme { DeliveryScreen(people, onConfirmDelivery = onConfirm, busy = busy) }
    }

    @Test
    fun muestraLaDisponibilidadYElPedidoAsignado() {
        show()
        composeRule.onNodeWithText("Carlos").assertIsDisplayed()
        composeRule.onNodeWithText("Disponible").assertIsDisplayed()
        composeRule.onNodeWithText("Sin pedido asignado").assertIsDisplayed()
        composeRule.onNodeWithText("Valentina").assertIsDisplayed()
        composeRule.onNodeWithText("Ocupado").assertIsDisplayed()
        composeRule.onNodeWithText("Pedido #3 · Pedro Soto").assertIsDisplayed()
    }

    @Test
    fun confirmarLaEntregaEmiteElIdDelPedido() {
        val confirmed = mutableListOf<Int>()
        show(onConfirm = { confirmed += it })
        composeRule.onNodeWithTag(confirmDeliveryTag(3)).performClick()
        assertEquals(listOf(3), confirmed)
    }

    @Test
    fun ocupadoDeshabilitaConfirmar() {
        show(busy = true)
        composeRule.onNodeWithTag(confirmDeliveryTag(3)).assertIsNotEnabled()
    }
}
