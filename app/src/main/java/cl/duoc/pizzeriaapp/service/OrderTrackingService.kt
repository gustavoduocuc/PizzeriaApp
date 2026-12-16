package cl.duoc.pizzeriaapp.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.annotation.VisibleForTesting
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.service.OrderNotification
import cl.duoc.pizzeriaapp.data.service.OrderStatusWatcher
import cl.duoc.pizzeriaapp.data.service.notificationFor
import cl.duoc.pizzeriaapp.data.service.onTheWayIds
import cl.duoc.pizzeriaapp.data.service.trackingSummaryText
import cl.duoc.pizzeriaapp.notification.NotificationHelper
import cl.duoc.pizzeriaapp.receiver.OrderEvents
import cl.duoc.pizzeriaapp.ui.container.AppContainerProvider
import cl.duoc.pizzeriaapp.isDatabaseBroken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Servicio en primer plano que sigue los pedidos En camino: muestra la notificación persistente "Siguiendo N
 * pedidos en camino" y avisa "Tu pedido #id va en camino" y "Tu pedido #id llegó". Con tiempos de demostración
 * simula además la entrega: marca cada pedido como Entregado [DEFAULT_DELIVERY_DELAY_MS] después de que quedó En
 * camino; sin ellos la entrega la confirma una persona. Se detiene solo cuando no quedan pedidos en camino.
 *
 * **Inicio:** lo inicia `OrderEventsReceiver` con `ContextCompat.startForegroundService` cuando un pedido pasa
 * a En camino ([startIntent]); iniciarlo de nuevo con el servicio activo solo registra el pedido, sin duplicar
 * la observación. Llama a `startForeground` de inmediato en [onStartCommand], porque el sistema da pocos
 * segundos para hacerlo tras `startForegroundService`.
 *
 * **Manifest:** `exported="false"` (solo la propia app lo inicia) y `foregroundServiceType="dataSync"`, el
 * tipo que corresponde a mantener los datos de la app al día; exige los permisos `FOREGROUND_SERVICE` y
 * `FOREGROUND_SERVICE_DATA_SYNC`. Sin `POST_NOTIFICATIONS` el servicio funciona igual, pero los avisos no se ven.
 *
 * **Ciclo de vida:** [onStartCommand] devuelve `START_NOT_STICKY` (si el sistema mata el proceso, los pedidos en
 * memoria se pierden y no hay nada que retomar). Es un servicio iniciado, no enlazado ([onBind] retorna null).
 * Todo el trabajo corre en un [CoroutineScope] propio que [onDestroy] cancela, incluidas las entregas pendientes.
 */
class OrderTrackingService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val watcher = OrderStatusWatcher()
    private var observation: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showPersistent(1)
        if (isDatabaseBroken) {
            stopSelf()
            return START_NOT_STICKY
        }
        intent?.let { start ->
            val orderId = start.getIntExtra(OrderEvents.EXTRA_ORDER_ID, -1)
            val previous = OrderEvents.statusExtra(start, OrderEvents.EXTRA_PREVIOUS_STATUS)
            if (orderId > 0 && previous != null && observation == null) watcher.seed(orderId, previous)
        }
        if (observation == null) observation = scope.launch { observeOrders() }
        return START_NOT_STICKY
    }

    private suspend fun observeOrders() {
        val container = (application as AppContainerProvider).container
        val orders = container.repositories.orders
        val deliveries = mutableMapOf<Int, Job>()
        orders.orders.collect { list ->
            watcher.observe(list).forEach { change ->
                when (notificationFor(change.previous, change.current)) {
                    OrderNotification.ON_THE_WAY -> NotificationHelper.showOrderOnTheWay(this, change.orderId)
                    OrderNotification.DELIVERED -> NotificationHelper.showOrderDelivered(this, change.orderId)
                    null -> Unit
                }
            }
            val onTheWay = onTheWayIds(list)
            deliveries.keys.retainAll(onTheWay.toSet())
            onTheWay.filter { it !in deliveries }.forEach { id ->
                // Fuera de los tiempos de demostración la entrega la confirma una persona.
                if (container.settings.demoTimes) {
                    deliveries[id] = scope.launch {
                        delay(deliveryDelayMillis)
                        orders.markDelivered(id)
                    }
                }
            }
            if (onTheWay.isEmpty()) stopSelf() else showPersistent(onTheWay.size)
        }
    }

    /** Muestra (o actualiza) la notificación persistente con la cantidad [count] de pedidos en camino. */
    private fun showPersistent(count: Int) {
        val notification = NotificationHelper.trackingNotification(this, trackingSummaryText(count))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NotificationHelper.TRACKING_NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NotificationHelper.TRACKING_NOTIFICATION_ID, notification)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        /** Tiempo entre que un pedido queda En camino y su entrega simulada. */
        const val DEFAULT_DELIVERY_DELAY_MS = 60_000L

        /**
         * Tiempo de la entrega simulada. Solo las pruebas lo cambian (para no esperar 20 s); en uso normal
         * vale [DEFAULT_DELIVERY_DELAY_MS].
         */
        @VisibleForTesting
        @Volatile
        var deliveryDelayMillis = DEFAULT_DELIVERY_DELAY_MS

        /**
         * Intent para iniciar el servicio por el pedido [orderId], que acaba de pasar de [previous] a En camino
         * (con él se notifica "va en camino" aunque el servicio empiece después del cambio).
         */
        fun startIntent(context: Context, orderId: Int, previous: OrderStatus?): Intent =
            Intent(context, OrderTrackingService::class.java)
                .putExtra(OrderEvents.EXTRA_ORDER_ID, orderId)
                .putExtra(OrderEvents.EXTRA_PREVIOUS_STATUS, previous?.name)
    }
}
