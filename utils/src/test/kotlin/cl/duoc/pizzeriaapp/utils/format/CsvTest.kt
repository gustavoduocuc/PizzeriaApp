package cl.duoc.pizzeriaapp.utils.format

import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas de [toCsv]. */
class CsvTest {

    @Test
    fun `une las celdas con comas y las filas con saltos de linea`() {
        assertEquals("a,b\n1,2", toCsv(listOf(listOf("a", "b"), listOf("1", "2"))))
    }

    @Test
    fun `una lista vacia da un texto vacio`() {
        assertEquals("", toCsv(emptyList()))
    }

    @Test
    fun `encierra entre comillas las celdas con coma, comillas o salto de linea`() {
        assertEquals("\"Rojas, Luis\"", toCsv(listOf(listOf("Rojas, Luis"))))
        assertEquals("\"dijo \"\"hola\"\"\"", toCsv(listOf(listOf("dijo \"hola\""))))
        assertEquals("\"a\nb\"", toCsv(listOf(listOf("a\nb"))))
    }

    @Test
    fun `una celda vacia se conserva`() {
        assertEquals("a,,c", toCsv(listOf(listOf("a", "", "c"))))
    }
}
