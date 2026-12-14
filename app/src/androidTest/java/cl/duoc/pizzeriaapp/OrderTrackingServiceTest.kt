package cl.duoc.pizzeriaapp

import android.content.ContentUris
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.provider.OrdersContract
import cl.duoc.pizzeriaapp.notification.NotificationHelper
import cl.duoc.pizzeriaapp.receiver.OrderEvents
import cl.duoc.pizzeriaapp.receiver.OrderEventsReceiver
import cl.duoc.pizzeriaapp.data.service.OrderStatusChange
import cl.duoc.pizzeriaapp.service.OrderTrackingService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas del seguimiento: el cambio de estado de un pedido emite el evento, el receiver inicia el servicio, el
 * servicio notifica y entrega el pedido, y el provider refleja el estado. Reducen la demora de la entrega simulada.
 */
@RunWith(AndroidJUnit4::class)
class OrderTrackingServiceTest {

    @get:Rule
    val freshState = FreshStateRule()

    @Before
    fun setUp() {
        OrderTrackingService.deliveryDelayMillis = 1_500
        clearNotifications()
    }

    @After
    fun tearDown() {
        OrderTrackingService.deliveryDelayMillis = OrderTrackingService.DEFAULT_DELIVERY_DELAY_MS
        appContext().stopService(android.content.Intent(appContext(), OrderTrackingService::class.java))
        clearNotifications()
    }

    private fun orders(): List<OrderSnapshot> = runBlocking { testContainer().repositories.orders.orders.first() }

    private fun statusOf(id: Int): OrderStatus = orders().first { it.id == id }.status

    @Test
    fun unPedidoQuePasaAEnCaminoSeNotificaYSeEntrega() {
        val id = preloadedOrderId("Marta Silva")
        runBlocking { testContainer().repositories.orders.advanceStatus(id) }

        assertEquals("El provider refleja el nuevo estado", "En camino", queryStatus(id))
        assertTrue("Debe iniciarse el servicio", waitUntil { isTrackingForeground() })
        assertTrue("Va en camino", waitUntil { "Tu pedido #$id va en camino" in activeNotificationTexts() })
        assertTrue("Se entrega a los pocos segundos", waitUntil { statusOf(id) == OrderStatus.DELIVERED })
        assertTrue("Llegó", waitUntil { "Tu pedido #$id llegó" in activeNotificationTexts() })
        assertEquals("Entregado", queryStatus(id))
    }

    @Test
    fun elServicioSeDetieneCuandoNoQuedanPedidosEnCamino() {
        val id = preloadedOrderId("Marta Silva")
        runBlocking {
            val repositories = testContainer().repositories
            // Entrega primero el pedido que ya venía en camino, para que el de Marta sea el único.
            repositories.orders.markDelivered(preloadedOrderId("Pedro Soto"))
            repositories.orders.advanceStatus(id)
        }
        assertTrue(waitUntil { isTrackingForeground() })
        assertTrue("Se entrega el pedido", waitUntil { statusOf(id) == OrderStatus.DELIVERED })
        assertTrue("El servicio se detiene", waitUntil { !isTrackingServiceRunning() })
    }

    @Test
    fun elReceiverSoloIniciaElServicioConEnCamino() {
        OrderTrackingService.deliveryDelayMillis = 60_000
        val context = appContext()
        preloadedOrderId("Pedro Soto") // carga los datos: el pedido de Pedro ya está en camino y mantiene vivo el servicio
        val ready = OrderStatusChange(1, OrderStatus.IN_PREPARATION, OrderStatus.READY)
        OrderEventsReceiver().onReceive(context, OrderEvents.intent(context, ready))
        Thread.sleep(1_000)
        assertFalse("Listo no inicia el servicio", isTrackingServiceRunning())

        val onTheWay = OrderStatusChange(1, OrderStatus.READY, OrderStatus.ON_THE_WAY)
        OrderEventsReceiver().onReceive(context, OrderEvents.intent(context, onTheWay))
        assertTrue("En camino inicia el servicio", waitUntil { isTrackingForeground() })
    }

    @Test
    fun elIntentDelEventoEsExplicitoYLlevaLosDatos() {
        val intent = OrderEvents.intent(appContext(), OrderStatusChange(7, OrderStatus.READY, OrderStatus.ON_THE_WAY))
        assertEquals(OrderEvents.ACTION_ORDER_STATUS_CHANGED, intent.action)
        assertEquals(OrderEventsReceiver::class.java.name, intent.component?.className)
        assertEquals(7, intent.getIntExtra(OrderEvents.EXTRA_ORDER_ID, -1))
        assertEquals(OrderStatus.ON_THE_WAY, OrderEvents.statusExtra(intent, OrderEvents.EXTRA_STATUS))
    }

    @Test
    fun laNotificacionDeUnPedidoAbreSuDetalle() {
        val pending = NotificationHelper.orderDetailPendingIntent(appContext(), 5)
        assertTrue(pending != null)
    }

    private fun queryStatus(id: Int): String =
        appContext().contentResolver.query(ContentUris.withAppendedId(OrdersContract.CONTENT_URI, id.toLong()), null, null, null, null)!!.use {
            it.moveToFirst()
            it.getString(it.getColumnIndexOrThrow(OrdersContract.COLUMN_STATUS))
        }
}
