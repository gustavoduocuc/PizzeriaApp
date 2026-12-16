package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class NotificationRulesTest {

    private val today = LocalDate.of(2026, 3, 10)
    private val now = today.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli() + 3_600_000
    private val demo = RuleSettings(demoTimes = true)

    private fun order(status: OrderStatus, age: Long = 0, type: DeliveryType = DeliveryType.DELIVERY) = OrderSnapshot(
        7, today, "Ana", "Pepperoni x1", 1000.0, status, null, customerId = 3, deliveryType = type,
        createdAtMillis = now - age, dispatchedAtMillis = now - age, readyAtMillis = now - age
    )

    private fun keys(vararg orders: OrderSnapshot, promotions: List<Promotion> = emptyList()) =
        NotificationRules.evaluate(now, orders.toList(), promotions, demo, ZoneOffset.UTC).map { it.key }

    @Test
    fun elCambioDeEstadoAvisaAlCliente() {
        val intent = NotificationRules.evaluate(now, listOf(order(OrderStatus.IN_PREPARATION)), emptyList(), demo, ZoneOffset.UTC).single()
        assertEquals(Recipient.CustomerAccount(3), intent.recipient)
        assertEquals(NotificationChannelType.ORDERS, intent.channel)
        assertTrue(keys(order(OrderStatus.CANCELLED)).isEmpty())
    }

    @Test
    fun preparacionDemoradaYListoSinRepartidorAlertanAlAdministrador() {
        assertTrue("preparation:7" in keys(order(OrderStatus.IN_PREPARATION, age = 31_000)))
        assertTrue("preparation:7" !in keys(order(OrderStatus.IN_PREPARATION, age = 29_000)))
        assertEquals(listOf("unassigned:7"), keys(order(OrderStatus.READY, age = 31_000)))
        assertTrue(keys(order(OrderStatus.READY, age = 31_000, type = DeliveryType.PICKUP)).isEmpty())
    }

    @Test
    fun porLlegarYAtrasadoSegunElEta() {
        assertTrue("arriving:7" in keys(order(OrderStatus.ON_THE_WAY, age = 50_000)))
        assertTrue("arriving:7" !in keys(order(OrderStatus.ON_THE_WAY, age = 10_000)))
        val late = keys(order(OrderStatus.ON_THE_WAY, age = 61_000))
        assertTrue("overdue:7" in late && "arriving:7" !in late)
    }

    @Test
    fun soloLasPromocionesPublicadasYVigentesAvisan() {
        val active = Promotion(1, "2x1", "", 50, null, today.minusDays(1), today, isPublished = true)
        val others = listOf(active.copy(id = 2, isPublished = false), active.copy(id = 3, validFrom = today.plusDays(1), validUntil = today.plusDays(2)))
        assertEquals(listOf("promotion:1"), keys(promotions = others + active))
        assertEquals(PromotionStatus.DRAFT, promotionStatus(others[0], today))
        assertEquals(PromotionStatus.SCHEDULED, promotionStatus(others[1], today))
        assertEquals(PromotionStatus.EXPIRED, promotionStatus(active, today.plusDays(1)))
    }

    @Test
    fun unClienteSoloVeSusPedidos() {
        val mine = order(OrderStatus.READY)
        assertEquals(listOf(mine), ordersOfCustomer(listOf(mine, mine.copy(id = 8, customerId = 4)), 3))
        assertTrue(ordersOfCustomer(listOf(mine), null).isEmpty())
    }
}
