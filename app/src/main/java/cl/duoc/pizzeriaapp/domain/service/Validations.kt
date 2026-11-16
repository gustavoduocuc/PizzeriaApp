package cl.duoc.pizzeriaapp.domain.service

import java.time.LocalDate

// Validaciones puras de los datos de entrada; no leen de ninguna fuente.

/** Indica si el correo tiene el formato nombre@dominio.ext. */
fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email)

/**
 * Quita espacios, guiones, paréntesis, "+" y el prefijo "56", y valida que queden 9 dígitos
 * que empiecen con 9. Si es válido retorna "+56 (9XX) XXX-XXX"; si no, null.
 */
fun formatPhone(input: String?): String? {
    val digits = (input ?: "").replace(PHONE_SEPARATORS_REGEX, "").removePrefix(PHONE_COUNTRY_PREFIX)
    if (!PHONE_REGEX.matches(digits)) {
        return null
    }
    return "+$PHONE_COUNTRY_PREFIX (${digits.substring(0, 3)}) ${digits.substring(3, 6)}-${digits.substring(6)}"
}

/** Indica si la cantidad está dentro de [QUANTITY_RANGE]. */
fun isValidQuantity(quantity: Int): Boolean = quantity in QUANTITY_RANGE

/** Indica si la fecha está dentro de [PROMOTION_PERIOD]. */
fun isWithinPromotionPeriod(date: LocalDate): Boolean = date in PROMOTION_PERIOD
