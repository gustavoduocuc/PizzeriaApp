package cl.duoc.pizzeriaapp.data.model

import java.time.LocalDate

/**
 * Promoción publicada por el administrador: [discountPercent] de descuento, opcionalmente sobre un producto
 * ([productId]), vigente entre [validFrom] y [validUntil] (ambos incluidos).
 */
data class Promotion(
    val id: Long = 0,
    val title: String,
    val description: String,
    val discountPercent: Int,
    val productId: Long? = null,
    val validFrom: LocalDate,
    val validUntil: LocalDate,
    val isPublished: Boolean = false
) {

    /** Indica si la promoción está vigente en [date]. */
    fun isActiveOn(date: LocalDate): Boolean = isPublished && date in validFrom..validUntil
}
