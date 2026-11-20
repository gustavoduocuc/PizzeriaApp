package cl.duoc.pizzeriaapp.utils.validation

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

/** Indica si [value] está dentro de [range], ambos extremos incluidos (por ejemplo, una fecha en un periodo). */
fun <T : Comparable<T>> isWithinRange(value: T, range: ClosedRange<T>): Boolean = value in range
