package cl.duoc.pizzeriaapp.domain.service

import java.time.LocalDate

// Validaciones puras de los datos de entrada; no leen de ninguna fuente.

/** Indica si el correo tiene el formato nombre@dominio.ext. */
fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email)

/**
 * Quita espacios, guiones, paréntesis y "+", y valida que queden 12 dígitos (2 de código de país y 10 de número).
 * Si es válido retorna "+CC (AAA) BBB-CCCC" usando siempre los dígitos originales, sin agregar prefijos; si no, null.
 */
fun formatPhone(input: String?): String? {
    val digits = (input ?: "").replace(PHONE_SEPARATORS_REGEX, "")
    if (!PHONE_REGEX.matches(digits)) {
        return null
    }
    return "+${digits.substring(0, 2)} (${digits.substring(2, 5)}) ${digits.substring(5, 8)}-${digits.substring(8)}"
}

/** Indica si la cantidad está dentro de [QUANTITY_RANGE]. */
fun isValidQuantity(quantity: Int): Boolean = quantity in QUANTITY_RANGE

/** Indica si la fecha está dentro de [PROMOTION_PERIOD]. */
fun isWithinPromotionPeriod(date: LocalDate): Boolean = date in PROMOTION_PERIOD
