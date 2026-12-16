package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.OrderStatus

/**
 * Máquina de estados del pedido:
 * - reparto: En preparación → Listo → En camino → Entregado;
 * - retiro en local: En preparación → Listo → Entregado;
 * - cancelar solo desde En preparación o Listo (antes de salir a reparto).
 * Entregado y Cancelado son estados finales.
 */
object OrderTransitions {

    /** Estados a los que puede pasar un pedido que está en [from], según su forma de entrega. */
    fun allowedFrom(from: OrderStatus, type: DeliveryType = DeliveryType.DELIVERY): Set<OrderStatus> = when (from) {
        OrderStatus.IN_PREPARATION -> setOf(OrderStatus.READY, OrderStatus.CANCELLED)
        OrderStatus.READY -> when (type) {
            DeliveryType.DELIVERY -> setOf(OrderStatus.ON_THE_WAY, OrderStatus.CANCELLED)
            DeliveryType.PICKUP -> setOf(OrderStatus.DELIVERED, OrderStatus.CANCELLED)
        }
        OrderStatus.ON_THE_WAY -> if (type == DeliveryType.DELIVERY) setOf(OrderStatus.DELIVERED) else emptySet()
        OrderStatus.DELIVERED, OrderStatus.CANCELLED -> emptySet()
    }

    /** Indica si el cambio de [from] a [to] está permitido. */
    fun isAllowed(from: OrderStatus, to: OrderStatus, type: DeliveryType = DeliveryType.DELIVERY): Boolean =
        to in allowedFrom(from, type)

    /** Siguiente estado del camino normal (sin cancelar), o null si [from] es final. */
    fun nextStatus(from: OrderStatus, type: DeliveryType = DeliveryType.DELIVERY): OrderStatus? =
        allowedFrom(from, type).firstOrNull { it != OrderStatus.CANCELLED }
}
