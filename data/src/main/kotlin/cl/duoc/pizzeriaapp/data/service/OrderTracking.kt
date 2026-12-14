package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot

/** Cambio de estado de un pedido ya conocido: de [previous] a [current]. */
data class OrderStatusChange(val orderId: Int, val previous: OrderStatus, val current: OrderStatus)

/**
 * Detecta los cambios de estado entre una lista de pedidos y la siguiente. Recuerda el último estado de cada
 * pedido: la primera vez que ve un pedido solo lo registra (no es un cambio, por ejemplo al iniciar con pedidos
 * ya en camino o al crear uno nuevo), y después informa cada vez que su estado es distinto. No es seguro para
 * hilos: quien lo usa debe observar los pedidos desde un solo hilo o corrutina.
 */
class OrderStatusWatcher {

    private val known = mutableMapOf<Int, OrderStatus>()

    /** Registra [status] como el estado conocido de [orderId], para que el próximo [observe] lo compare con él. */
    fun seed(orderId: Int, status: OrderStatus) {
        known[orderId] = status
    }

    /** Compara [orders] con lo conocido, lo actualiza y retorna los pedidos cuyo estado cambió. */
    fun observe(orders: List<OrderSnapshot>): List<OrderStatusChange> {
        val changes = orders.mapNotNull { order ->
            val previous = known[order.id]
            if (previous != null && previous != order.status) OrderStatusChange(order.id, previous, order.status) else null
        }
        orders.forEach { known[it.id] = it.status }
        return changes
    }
}

/** Ids de los pedidos que están En camino, en el orden de [orders]. */
fun onTheWayIds(orders: List<OrderSnapshot>): List<Int> =
    orders.filter { it.status == OrderStatus.ON_THE_WAY }.map { it.id }

/** Texto de la notificación persistente del seguimiento, con la cantidad [count] de pedidos en camino. */
fun trackingSummaryText(count: Int): String =
    if (count == 1) "Siguiendo 1 pedido en camino" else "Siguiendo $count pedidos en camino"
