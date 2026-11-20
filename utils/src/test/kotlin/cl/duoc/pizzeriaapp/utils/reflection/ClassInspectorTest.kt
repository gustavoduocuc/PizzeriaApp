package cl.duoc.pizzeriaapp.utils.reflection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas del inspector de clases con clases propias, sin depender del negocio. */
class ClassInspectorTest {

    /** Anotación de ejemplo con retención en tiempo de ejecución. */
    @Retention(AnnotationRetention.RUNTIME)
    annotation class Sample(val note: String)

    /** Clase de ejemplo con propiedades públicas y privadas, y un método propio. */
    @Sample("ejemplo")
    class Box(val width: Int, val height: Int, private val secret: String) {
        fun area(scale: Int): Int = width * height * scale
    }

    private val lines = describeClassStructure(Box::class).lines()

    @Test
    fun `describe nombre, anotaciones, propiedades públicas y métodos`() {
        assertEquals("$CLASS_HEADER: Box", lines.first())
        assertTrue("$ANNOTATIONS_HEADER:" in lines)
        assertTrue(lines.any { it.contains("Sample") && it.contains("ejemplo") })
        assertTrue("  height: kotlin.Int" in lines)
        assertTrue("  width: kotlin.Int" in lines)
        assertFalse(lines.any { it.contains("secret") })
        assertTrue("  area(scale: kotlin.Int)" in lines)
    }

    @Test
    fun `marca los métodos heredados`() {
        assertTrue(lines.any { it.startsWith("  toString(") && it.endsWith(INHERITED_MARKER) })
    }

    @Test
    fun `una clase sin anotaciones no muestra esa sección`() {
        assertFalse("$ANNOTATIONS_HEADER:" in describeClassStructure(String::class).lines())
    }
}
