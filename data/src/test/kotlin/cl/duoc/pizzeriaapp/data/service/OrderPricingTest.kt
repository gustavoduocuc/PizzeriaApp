package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.utils.format.formatAmount
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** Pruebas del cálculo de subtotal, descuentos, IVA y total. */
class OrderPricingTest {

    private val menu = createMenu()
    private val pepperoni = menu[0]
    private val fourCheese = menu[1]
    private val customer = Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100")

    private fun order(products: List<Product>, date: LocalDate) = Order(1, customer, products, null, date)

    @Test
    fun `cuatro Pepperoni fuera del periodo aplican descuento por cantidad`() {
        val order = order(List(4) { pepperoni }, LocalDate.of(2026, 12, 5))
        assertEquals("$35960.00", formatAmount(order.calculateSubtotal()))
        assertEquals("$3596.00", formatAmount(order.calculateQuantityDiscount()))
        assertEquals("$0.00", formatAmount(order.calculatePromotionDiscount()))
        assertEquals("$6149.16", formatAmount(order.calculateTax()))
        assertEquals("$38513.16", formatAmount(order.calculateTotal()))
    }

    @Test
    fun `dos Cuatro Quesos dentro del periodo aplican descuento de promoción`() {
        val order = order(List(2) { fourCheese }, LocalDate.of(2026, 11, 15))
        assertEquals("$0.00", formatAmount(order.calculateQuantityDiscount()))
        assertEquals("$2997.00", formatAmount(order.calculatePromotionDiscount()))
        assertEquals("$20209.77", formatAmount(order.calculateTotal()))
    }

    @Test
    fun `dos Cuatro Quesos fuera del periodo no tienen descuento`() {
        val order = order(List(2) { fourCheese }, LocalDate.of(2026, 12, 5))
        assertEquals("$0.00", formatAmount(order.calculatePromotionDiscount()))
        assertEquals("$23776.20", formatAmount(order.calculateTotal()))
    }

    @Test
    fun `ambos descuentos parten de su base original`() {
        val order = order(List(4) { fourCheese }, LocalDate.of(2026, 11, 10))
        assertEquals("$3996.00", formatAmount(order.calculateQuantityDiscount()))
        assertEquals("$5994.00", formatAmount(order.calculatePromotionDiscount()))
        assertEquals("$5694.30", formatAmount(order.calculateTax()))
        assertEquals("$35664.30", formatAmount(order.calculateTotal()))
    }

    @Test
    fun `solo las pizzas cuentan para el descuento por cantidad`() {
        val beverage = menu[4]
        val totals = calculateTotals(3 * pepperoni.price + beverage.price, countPizzas(List(3) { pepperoni } + beverage), 0.0)
        assertEquals(0.0, totals.quantityDiscount, 0.001)
    }

    @Test
    fun `un subtotal negativo falla`() {
        assertThrows(IllegalArgumentException::class.java) { calculateTotals(-1.0, 0, 0.0) }
    }

    @Test
    fun `formatAmount usa dos decimales y punto`() {
        assertEquals("$38513.16", formatAmount(38513.16))
        assertEquals("$0.00", formatAmount(0.0))
        assertEquals("$1234567.50", formatAmount(1234567.5))
    }

    @Test
    fun `calculateOrderTotals da lo mismo que el pedido para la misma fecha`() {
        for ((products, date) in listOf(
            List(4) { pepperoni } to LocalDate.of(2026, 12, 5),
            List(2) { fourCheese } to LocalDate.of(2026, 11, 15),
            List(4) { fourCheese } to LocalDate.of(2026, 11, 10)
        )) {
            val order = order(products, date)
            val totals = calculateOrderTotals(products, date)
            assertEquals(order.calculateSubtotal(), totals.subtotal, 0.001)
            assertEquals(order.calculatePromotionDiscount(), totals.promotionDiscount, 0.001)
            assertEquals(order.calculateTotal(), totals.total, 0.001)
        }
        assertEquals("$20209.77", formatAmount(calculateOrderTotals(List(2) { fourCheese }, LocalDate.of(2026, 11, 15)).total))
    }
}
