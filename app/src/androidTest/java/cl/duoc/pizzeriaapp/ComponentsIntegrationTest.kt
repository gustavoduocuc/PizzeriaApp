package cl.duoc.pizzeriaapp

import android.content.ContentUris
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.provider.OrdersContract
import cl.duoc.pizzeriaapp.service.OrderTrackingService
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * Integración de los componentes: un pedido nuevo que se avanza a En camino llega al provider, dispara el
 * servicio con su notificación y aparece en Repartidores con su repartidor ocupado.
 */
@RunWith(AndroidJUnit4::class)
class ComponentsIntegrationTest {

    private val composeRule = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    @Before
    fun setUp() {
        OrderTrackingService.deliveryDelayMillis = 60_000 // el pedido no se entrega mientras se comprueba
        clearNotifications()
    }

    @After
    fun tearDown() {
        OrderTrackingService.deliveryDelayMillis = OrderTrackingService.DEFAULT_DELIVERY_DELAY_MS
        appContext().stopService(android.content.Intent(appContext(), OrderTrackingService::class.java))
        clearNotifications()
    }

    @Test
    fun unPedidoNuevoEnCaminoSeVeEnElProviderEnElServicioYEnRepartidores() {
        val repositories = testContainer().repositories
        val orderId = runBlocking {
            repositories.initializer.loadInitialData()
            val customer = repositories.customers.customers.first().first { it.name == "Luis Rojas" }
            val product = repositories.products.products.first().first().product
            val created = repositories.orders.create(customer, listOf(product), LocalDate.now(), null)
            val order = (created as OperationResult.Success).value
            assertEquals(OrderStatus.IN_PREPARATION, order.status)
            repositories.orders.advanceStatus(order.id) // Listo
            val onTheWay = repositories.orders.advanceStatus(order.id) as OperationResult.Success
            assertEquals(OrderStatus.ON_THE_WAY, onTheWay.value.status)
            order.id
        }

        // El provider refleja el estado.
        val uri = ContentUris.withAppendedId(OrdersContract.CONTENT_URI, orderId.toLong())
        appContext().contentResolver.query(uri, null, null, null, null)!!.use {
            it.moveToFirst()
            assertEquals("En camino", it.getString(it.getColumnIndexOrThrow(OrdersContract.COLUMN_STATUS)))
        }
        // El servicio se inicia y notifica.
        assertTrue("Servicio en primer plano", waitUntil { isTrackingForeground() })
        assertTrue("Aviso en camino", waitUntil { "Tu pedido #$orderId va en camino" in activeNotificationTexts() })
        // Repartidores muestra el pedido con su repartidor ocupado.
        launchScreen<DeliveryActivity>()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Pedido #$orderId · Luis Rojas").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(composeRule.onAllNodesWithText("Ocupado").fetchSemanticsNodes().size >= 2)
    }
}
