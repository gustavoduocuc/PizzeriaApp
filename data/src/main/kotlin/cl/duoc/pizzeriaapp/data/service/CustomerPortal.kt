package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import java.time.LocalDate

/** Lo que un cliente puede ver: solo sus propios pedidos. Sin cliente en la sesión no ve nada. */
fun ordersOfCustomer(orders: List<OrderSnapshot>, customerId: Long?): List<OrderSnapshot> =
    if (customerId == null) emptyList() else orders.filter { it.customerId == customerId }

/** En qué momento de su vida está una promoción. */
enum class PromotionStatus(val label: String) { ACTIVE("Vigentes"), SCHEDULED("Programadas"), EXPIRED("Vencidas"), DRAFT("Sin publicar") }

/** Situación de una promoción en la fecha indicada. */
fun promotionStatus(promotion: Promotion, today: LocalDate): PromotionStatus = when {
    today.isAfter(promotion.validUntil) -> PromotionStatus.EXPIRED
    !promotion.isPublished -> PromotionStatus.DRAFT
    today.isBefore(promotion.validFrom) -> PromotionStatus.SCHEDULED
    else -> PromotionStatus.ACTIVE
}
