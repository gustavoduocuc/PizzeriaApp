package cl.duoc.pizzeriaapp.utils.validation

import java.time.LocalDate
import java.time.format.DateTimeParseException

// Validaciones genéricas de datos de entrada; no leen de ninguna fuente ni conocen el negocio.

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

/** Indica si el texto tiene al menos un carácter que no sea espacio. */
fun isNotBlankText(text: String): Boolean = text.isNotBlank()

/** Indica si la cantidad está dentro de [QUANTITY_RANGE]. */
fun isValidQuantity(quantity: Int): Boolean = quantity in QUANTITY_RANGE

/**
 * Convierte un texto en un número mayor que 0, aceptando coma o punto decimal (por ejemplo "9490" o "9490,5").
 * Retorna null si el texto no es un número o si no es mayor que 0.
 */
fun parsePositiveNumber(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 && it.isFinite() }

/** Convierte un texto con formato AAAA-MM-DD en fecha, o retorna null si no es una fecha válida. */
fun parseIsoDate(text: String): LocalDate? = try {
    LocalDate.parse(text.trim())
} catch (e: DateTimeParseException) {
    null
}

/** Indica si [value] está dentro de [range], ambos extremos incluidos (por ejemplo, una fecha en un periodo). */
fun <T : Comparable<T>> isWithinRange(value: T, range: ClosedRange<T>): Boolean = value in range
