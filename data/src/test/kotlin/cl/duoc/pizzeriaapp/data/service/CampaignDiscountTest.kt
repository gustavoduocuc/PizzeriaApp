package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.Beverage
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.FeaturedPizza
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.Promotion
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Promociones del administrador sobre un producto: se aplica solo el mayor descuento, sin acumular. */
class CampaignDiscountTest {

    private val pepperoni = Pizza("Pepperoni", 10000.0, emptyMap())
    private val featured = FeaturedPizza("Cuatro Quesos", 10000.0, emptyMap())
    private val cola = Beverage("Cola", 2000.0)
    private val outside = LocalDate.of(2026, 12, 10)
    private val inPeriod = LocalDate.of(2026, 11, 10)
    private val customer = Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100")

    private fun promotion(id: Long, productId: Long?, percent: Int, published: Boolean = true, from: LocalDate = LocalDate.of(2026, 12, 1), to: LocalDate = LocalDate.of(2026, 12, 31)) =
        Promotion(id, "Promo $id", "", percent, productId, from, to, published)

    private val byId = mapOf(1L to pepperoni, 2L to featured, 3L to cola)

    @Test
    fun `solo cuentan las promociones publicadas y vigentes con producto`() {
        val promotions = listOf(
            promotion(1, 1, 20),
            promotion(2, 2, 30, published = false),
            promotion(3, 3, 40, from = LocalDate.of(2027, 1, 1), to = LocalDate.of(2027, 1, 31)),
            promotion(4, null, 50)
        )
        assertEquals(mapOf(pepperoni to 20), activePromotionPercents(promotions, byId, outside))
    }

    @Test
    fun `con varias promociones del mismo producto se queda con la mayor`() {
        val promotions = listOf(promotion(1, 1, 10), promotion(2, 1, 25), promotion(3, 1, 15))
        assertEquals(25, activePromotionPercents(promotions, byId, outside).getValue(pepperoni))
    }

    @Test
    fun `sin otro descuento se aplica el porcentaje completo a cada unidad`() {
        val discount = campaignDiscountOf(listOf(pepperoni, pepperoni), mapOf(pepperoni to 20), outside)
        assertEquals(4000.0, discount, 0.001)
    }

    @Test
    fun `solo se descuentan las unidades del producto con promocion`() {
        val discount = campaignDiscountOf(listOf(pepperoni, cola), mapOf(pepperoni to 20), outside)
        assertEquals(2000.0, discount, 0.001)
    }

    @Test
    fun `si el periodo ya da 15 por ciento y la promocion es menor no se aplica nada`() {
        assertEquals(0.0, campaignDiscountOf(listOf(featured), mapOf(featured to 10), inPeriod), 0.001)
        assertEquals(0.0, campaignDiscountOf(listOf(featured), mapOf(featured to 15), inPeriod), 0.001)
    }

    @Test
    fun `si la promocion supera al periodo solo se agrega la diferencia y no se acumula`() {
        val totals = calculateOrderTotals(listOf(featured), inPeriod, campaignDiscountOf(listOf(featured), mapOf(featured to 25), inPeriod))
        assertEquals(1000.0, totals.campaignDiscount, 0.001)
        assertEquals(1500.0, totals.promotionDiscount, 0.001)
        // 25 % en total (1500 + 1000), no 40 %.
        assertEquals(10000.0 * 0.75 * (1 + TAX_RATE), totals.total, 0.001)
    }

    @Test
    fun `el descuento por cantidad compite con la promocion de la misma forma`() {
        val four = List(4) { pepperoni }
        assertEquals(0.0, campaignDiscountOf(four, mapOf(pepperoni to 5), outside), 0.001)
        assertEquals(0.0, campaignDiscountOf(four, mapOf(pepperoni to 10), outside), 0.001)
        // 30 % - 10 % por cantidad = 20 % extra por unidad.
        assertEquals(8000.0, campaignDiscountOf(four, mapOf(pepperoni to 30), outside), 0.001)
        val totals = calculateOrderTotals(four, outside, 8000.0)
        assertEquals(40000.0 * 0.70 * (1 + TAX_RATE), totals.total, 0.001)
    }

    @Test
    fun `sin promociones el total es el de siempre`() {
        val products = List(2) { pepperoni }
        assertEquals(calculateOrderTotals(products, outside).total, calculateOrderTotals(products, outside, campaignDiscountOf(products, emptyMap(), outside)).total, 0.0)
    }

    @Test
    fun `el pedido guarda el descuento y no se recalcula`() {
        val products = listOf(pepperoni)
        val saved = Order(1, customer, products, null, outside, campaignDiscount = 2000.0)
        val plain = Order(2, customer, products, null, outside)
        assertEquals(2000.0, saved.calculateCampaignDiscount(), 0.0)
        assertEquals(plain.calculateTotal() - 2000.0 * (1 + TAX_RATE), saved.calculateTotal(), 0.001)
    }

    @Test
    fun `el porcentaje que se muestra omite la promocion que pierde contra el periodo`() {
        assertEquals(25, displayedPromotionPercent(featured, mapOf(featured to 25), inPeriod))
        assertNull(displayedPromotionPercent(featured, mapOf(featured to 10), inPeriod))
        assertEquals(10, displayedPromotionPercent(featured, mapOf(featured to 10), outside))
        assertNull(displayedPromotionPercent(cola, mapOf(featured to 10), outside))
    }
}
