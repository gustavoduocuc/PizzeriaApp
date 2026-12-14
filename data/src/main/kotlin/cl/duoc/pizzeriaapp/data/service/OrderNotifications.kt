package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.OrderStatus

/** Notificación que corresponde a un cambio de estado. El texto y el id del pedido los compone quien la muestra. */
enum class OrderNotification { ON_THE_WAY, DELIVERED }

/**
 * Decide qué notificación corresponde cuando un pedido pasa de [previous] a [current]: solo si hubo un cambio
 * real hacia En camino o Entregado. Sin estado anterior (aún no se observó una transición, por ejemplo al
 * iniciar el seguimiento con pedidos ya en camino), sin cambio o con cualquier otro estado, retorna null.
 */
fun notificationFor(previous: OrderStatus?, current: OrderStatus): OrderNotification? {
    if (previous == null || previous == current) return null
    return when (current) {
        OrderStatus.ON_THE_WAY -> OrderNotification.ON_THE_WAY
        OrderStatus.DELIVERED -> OrderNotification.DELIVERED
        else -> null
    }
}
