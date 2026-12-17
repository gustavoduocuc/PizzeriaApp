package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.annotations.Promotional
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.Promotion
import java.time.LocalDate
import kotlin.reflect.full.findAnnotation

// Detección dinámica de productos promocionables mediante reflection.

/** Indica si la clase del producto está marcada con @Promotional. */
fun isPromotional(product: Product): Boolean = product::class.findAnnotation<Promotional>() != null

/** Retorna la descripción de la promoción, o null si el producto no es promocionable. */
fun promotionDescription(product: Product): String? =
    product::class.findAnnotation<Promotional>()?.description

/** Filtra los productos promocionables leyendo la anotación, sin listas fijas de nombres. */
fun findPromotionalProducts(products: List<Product>): List<Product> =
    products.filter(::isPromotional)

/**
 * Porcentaje de descuento vigente en [date] de cada producto con promoción del administrador publicada.
 * [productsById] traduce el `productId` de la promoción al producto; si un producto tiene varias promociones
 * vigentes, se queda con la mayor. Los productos sin promoción no aparecen.
 */
fun activePromotionPercents(promotions: List<Promotion>, productsById: Map<Long, Product>, date: LocalDate): Map<Product, Int> =
    promotions
        .filter { it.productId != null && it.discountPercent > 0 && it.isActiveOn(date) }
        .mapNotNull { promotion -> productsById[promotion.productId]?.let { it to promotion.discountPercent } }
        .groupBy({ it.first }, { it.second })
        .mapValues { (_, percents) -> percents.max() }

/**
 * Descuento por las promociones del administrador sobre [products] (una entrada por unidad, con su precio ya
 * ajustado por tamaño y extras). Por cada unidad promocionada se compara el porcentaje de la promoción con lo que
 * ese producto ya recibe por las reglas existentes (descuento por cantidad y descuento del periodo de
 * promoción) y se aplica solo el mayor: aquí se calcula únicamente lo que falta para llegar al de la promoción,
 * nunca se acumulan.
 */
fun campaignDiscountOf(products: List<Product>, percents: Map<Product, Int>, date: LocalDate): Double {
    if (percents.isEmpty()) return 0.0
    val quantityRate = if (countPizzas(products) > DISCOUNT_THRESHOLD) DISCOUNT_RATE else 0.0
    val periodRate = if (isWithinPromotionPeriod(date)) PROMOTION_DISCOUNT_RATE else 0.0
    return products.sumOf { product ->
        val promoRate = (percents[product] ?: 0) / 100.0
        val existing = quantityRate + if (isPromotional(product)) periodRate else 0.0
        product.price * maxOf(0.0, promoRate - existing)
    }
}

/** Porcentaje que se muestra al elegir un producto solo (sin carrito): la promoción cuenta si supera la regla del periodo. */
fun displayedPromotionPercent(product: Product, percents: Map<Product, Int>, date: LocalDate): Int? {
    val percent = percents[product] ?: return null
    val existing = if (isPromotional(product) && isWithinPromotionPeriod(date)) PROMOTION_DISCOUNT_RATE else 0.0
    return percent.takeIf { it / 100.0 > existing }
}
