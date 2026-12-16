package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import java.time.Instant
import java.time.ZoneId

/** A quién va un aviso. */
sealed interface Recipient {
    data object Admin : Recipient
    data class CustomerAccount(val customerId: Long) : Recipient
    /** Clientes que aceptan promociones. */
    data object Subscribers : Recipient
}

/** Aviso que corresponde enviar. [key] identifica regla y entidad: cada clave se envía una sola vez. */
data class NotificationIntent(
    val key: String,
    val recipient: Recipient,
    val channel: NotificationChannelType,
    val title: String,
    val body: String,
    val targetType: String,
    val targetId: Long,
    /** true si además queda como alerta abierta en la actividad. */
    val raisesAlert: Boolean = false
)

/** Umbrales de las reglas; con [demoTimes] son de segundos. */
data class RuleSettings(val demoTimes: Boolean = false) {
    val arrivingSeconds: Long get() = if (demoTimes) 15 else 180
    val preparationLimitMillis: Long get() = if (demoTimes) 30_000 else 20 * 60_000
    val unassignedLimitMillis: Long get() = if (demoTimes) 30_000 else 10 * 60_000
}

/** Reglas de los avisos automáticos, sin efectos: solo dicen qué debería haberse avisado a esta hora. */
object NotificationRules {

    fun evaluate(
        nowMillis: Long,
        orders: List<OrderSnapshot>,
        promotions: List<Promotion>,
        settings: RuleSettings,
        zone: ZoneId = ZoneId.systemDefault()
    ): List<NotificationIntent> {
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        return orders.flatMap { forOrder(nowMillis, it, settings) } +
            promotions.filter { it.isActiveOn(today) }.map {
                NotificationIntent(
                    "promotion:${it.id}", Recipient.Subscribers, NotificationChannelType.PROMOTIONS,
                    it.title, "${it.discountPercent}% de descuento hasta el ${it.validUntil}", "promotion", it.id
                )
            }
    }

    private fun forOrder(now: Long, order: OrderSnapshot, settings: RuleSettings): List<NotificationIntent> = buildList {
        val id = order.id.toLong()
        fun toCustomer(key: String, title: String, body: String) = add(
            NotificationIntent(key, Recipient.CustomerAccount(order.customerId), NotificationChannelType.ORDERS, title, body, "order", id)
        )
        fun toAdmin(key: String, channel: NotificationChannelType, title: String, body: String) = add(
            NotificationIntent(key, Recipient.Admin, channel, title, body, "order", id, raisesAlert = true)
        )
        if (order.status in setOf(OrderStatus.IN_PREPARATION, OrderStatus.ON_THE_WAY, OrderStatus.DELIVERED)) {
            toCustomer("status:$id:${order.status}", "Pedido #$id", "Tu pedido está: ${order.status.label}")
        }
        when (order.status) {
            OrderStatus.IN_PREPARATION -> if (now - order.createdAtMillis > settings.preparationLimitMillis) {
                toAdmin("preparation:$id", NotificationChannelType.ALERTS, "Preparación demorada", "El pedido #$id sigue en preparación")
            }
            OrderStatus.READY -> if (order.deliveryType == DeliveryType.DELIVERY &&
                now - (order.readyAtMillis ?: order.createdAtMillis) > settings.unassignedLimitMillis
            ) {
                toAdmin("unassigned:$id", NotificationChannelType.REMINDERS, "Falta repartidor", "El pedido #$id está listo sin repartidor")
            }
            OrderStatus.ON_THE_WAY -> {
                val eta = etaOf(order.dispatchedAtMillis ?: order.createdAtMillis, deliveryMillis(settings.demoTimes), now)
                if (eta.isDue) {
                    toAdmin("overdue:$id", NotificationChannelType.ALERTS, "Entrega atrasada", "El pedido #$id ya debería haber llegado")
                } else if (eta.remainingSeconds <= settings.arrivingSeconds) {
                    toCustomer("arriving:$id", "Pedido #$id", "Tu pedido está por llegar")
                }
            }
            else -> Unit
        }
    }
}
