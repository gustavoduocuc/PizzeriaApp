package cl.duoc.pizzeriaapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.service.OrderTrackingService

/**
 * Receiver **estático** del evento propio [OrderEvents.ACTION_ORDER_STATUS_CHANGED]: si el pedido pasó a En
 * camino, inicia [OrderTrackingService] para seguirlo.
 *
 * **Manifest:** se declara con un `intent-filter` para esa acción y `exported="false"`, así que ninguna otra
 * app puede enviarle broadcasts. Android 8 (API 26) dejó de entregar a receivers del manifest la mayoría de
 * los broadcasts **implícitos** del sistema (por eso `WifiSyncReceiver` se registra en código); aquí no
 * aplica, porque la acción es propia y la app la envía como broadcast **explícito** a este componente.
 *
 * **Ciclo de vida:** [onReceive] corre en el hilo principal y debe terminar pronto (el sistema puede matar el
 * proceso tras unos segundos); por eso solo inicia el servicio y retorna. El receiver no vive entre llamadas.
 */
class OrderEventsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != OrderEvents.ACTION_ORDER_STATUS_CHANGED) return
        val orderId = intent.getIntExtra(OrderEvents.EXTRA_ORDER_ID, -1)
        val status = OrderEvents.statusExtra(intent, OrderEvents.EXTRA_STATUS)
        if (orderId <= 0 || status != OrderStatus.ON_THE_WAY) return
        val previous = OrderEvents.statusExtra(intent, OrderEvents.EXTRA_PREVIOUS_STATUS)
        try {
            ContextCompat.startForegroundService(context, OrderTrackingService.startIntent(context, orderId, previous))
        } catch (e: IllegalStateException) {
            // Android 12+ no permite iniciar un servicio en primer plano desde segundo plano.
            Log.w(TAG, "No se pudo iniciar el seguimiento del pedido #$orderId", e)
        }
    }

    private companion object {
        const val TAG = "OrderEventsReceiver"
    }
}
