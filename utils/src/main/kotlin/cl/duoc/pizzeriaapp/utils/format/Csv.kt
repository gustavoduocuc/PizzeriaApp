package cl.duoc.pizzeriaapp.utils.format

/**
 * Convierte [rows] a texto CSV (una fila por línea, separada por `\n`). Una celda que contiene coma, comillas
 * o salto de línea se encierra entre comillas y sus comillas se duplican, como indica RFC 4180.
 */
fun toCsv(rows: List<List<String>>): String =
    rows.joinToString("\n") { row -> row.joinToString(",") { escapeCsvCell(it) } }

private fun escapeCsvCell(cell: String): String =
    if (cell.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"${cell.replace("\"", "\"\"")}\"" else cell
