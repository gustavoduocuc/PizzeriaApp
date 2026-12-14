package cl.duoc.pizzeriaapp.receiver

import android.content.Context
import android.content.Intent
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.service.OrderStatusChange

/** Contrato del broadcast propio que anuncia el cambio de estado de un pedido. */
object OrderEvents {

    /** Acción del broadcast; la emite `PizzeriaApplication` y la recibe [OrderEventsReceiver]. */
    const val ACTION_ORDER_STATUS_CHANGED = "cl.duoc.pizzeriaapp.action.ORDER_STATUS_CHANGED"

    const val EXTRA_ORDER_ID = "cl.duoc.pizzeriaapp.extra.EVENT_ORDER_ID"
    const val EXTRA_STATUS = "cl.duoc.pizzeriaapp.extra.EVENT_STATUS"
    const val EXTRA_PREVIOUS_STATUS = "cl.duoc.pizzeriaapp.extra.EVENT_PREVIOUS_STATUS"

    /**
     * Broadcast **explícito** (lleva la clase del receiver) para [change]. Es explícito porque Android 8+ no
     * entrega los broadcasts implícitos a receivers del manifest, y para que ninguna otra app lo reciba.
     */
    fun intent(context: Context, change: OrderStatusChange): Intent =
        Intent(ACTION_ORDER_STATUS_CHANGED)
            .setClass(context, OrderEventsReceiver::class.java)
            .putExtra(EXTRA_ORDER_ID, change.orderId)
            .putExtra(EXTRA_STATUS, change.current.name)
            .putExtra(EXTRA_PREVIOUS_STATUS, change.previous.name)

    /** Estado con el nombre guardado en [extra], o null si falta o no existe. */
    fun statusExtra(intent: Intent, extra: String): OrderStatus? =
        intent.getStringExtra(extra)?.let { name -> OrderStatus.entries.find { it.name == name } }
}
