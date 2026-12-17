package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import java.time.LocalDate

/** Resultado del cálculo de un pedido: subtotal, descuentos, impuesto y total. */
class OrderTotals(
    val subtotal: Double,
    val quantityDiscount: Double,
    val promotionDiscount: Double,
    val tax: Double,
    val total: Double,
    /** Descuento de las promociones del administrador sobre productos concretos (ver [campaignDiscountOf]). */
    val campaignDiscount: Double = 0.0
)

/**
 * Calcula descuentos, impuesto y total a partir del subtotal.
 * El descuento por cantidad aplica solo si [pizzaCount] supera [DISCOUNT_THRESHOLD] y se calcula sobre el subtotal.
 * El descuento por promoción es [PROMOTION_DISCOUNT_RATE] de [promotionalSubtotal], la suma de los productos
 * promocionables con derecho a promoción (0 fuera del periodo). Ambos descuentos parten de su base original
 * y el impuesto se calcula sobre el subtotal menos los dos descuentos.
 * [campaignDiscount] es el descuento ya calculado de las promociones del administrador y se resta también.
 * @throws IllegalArgumentException si el subtotal es negativo.
 */
fun calculateTotals(subtotal: Double, pizzaCount: Int, promotionalSubtotal: Double, campaignDiscount: Double = 0.0): OrderTotals {
    require(subtotal >= 0.0) { "Costo de pedido no válido: $subtotal" }
    val quantityDiscount = if (pizzaCount > DISCOUNT_THRESHOLD) subtotal * DISCOUNT_RATE else 0.0
    val promotionDiscount = promotionalSubtotal * PROMOTION_DISCOUNT_RATE
    val taxableAmount = subtotal - quantityDiscount - promotionDiscount - campaignDiscount
    val tax = taxableAmount * TAX_RATE
    return OrderTotals(subtotal, quantityDiscount, promotionDiscount, tax, taxableAmount + tax, campaignDiscount)
}

/**
 * Calcula los totales de un conjunto de productos para la fecha indicada: subtotal, descuento por cantidad,
 * descuento de promoción (solo si [date] está en el periodo de promoción), IVA y total.
 * [campaignDiscount] es el descuento de promociones del administrador (0 si no hay), calculado con [campaignDiscountOf].
 * Es la única fuente del cálculo: la usan los pedidos y la vista previa del carrito.
 */
fun calculateOrderTotals(products: List<Product>, date: LocalDate, campaignDiscount: Double = 0.0): OrderTotals {
    val promotionalSubtotal =
        if (isWithinPromotionPeriod(date)) findPromotionalProducts(products).sumOf { it.price } else 0.0
    return calculateTotals(products.sumOf { it.price }, countPizzas(products), promotionalSubtotal, campaignDiscount)
}

/** Cuenta los productos de categoría Pizza; solo ellos cuentan para el descuento por cantidad. */
fun countPizzas(products: List<Product>): Int = products.count { it.category == ProductCategory.PIZZA }
