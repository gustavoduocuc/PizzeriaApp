package cl.duoc.pizzeriaapp.utils.format

import java.util.Locale

// Formato de textos y montos.

/** Normaliza un texto para compararlo: sin espacios en los bordes y en minúsculas. */
fun normalizeText(text: String): String = text.trim().lowercase()

/** Formatea un monto con 2 decimales y punto decimal, por ejemplo "$12345.00". */
fun formatAmount(value: Double): String = "$" + String.format(Locale.US, "%.2f", value)
