package cl.duoc.pizzeriaapp.ui.integration

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Evidencia automática de DIP y de "sin referencias a la UI": ningún archivo de `ui/viewmodel/` importa
 * Compose, `Context`, la clase `R` ni una implementación `InMemory*`. Solo el contenedor (`ui/container/`)
 * conoce las implementaciones.
 */
class ViewModelArchitectureTest {

    private val forbidden = listOf(
        Regex("""^import androidx\.compose\..*"""),
        Regex("""^import android\.content\.Context$"""),
        Regex("""^import cl\.duoc\.pizzeriaapp\.ui\.R(\..*)?$"""),
        Regex("""^import .*\.InMemory\w*$""")
    )

    /** Retorna los imports prohibidos de [source] como "línea". */
    private fun violations(source: String): List<String> =
        source.lines().map { it.trim() }.filter { line -> forbidden.any { it.matches(line) } }

    private fun viewModelFiles(): List<File> {
        // Gradle ejecuta las pruebas de :ui con el directorio del módulo como directorio de trabajo.
        val dir = File("src/main/java/cl/duoc/pizzeriaapp/ui/viewmodel")
        assertTrue("No se encontró ${dir.absolutePath}", dir.isDirectory)
        return dir.walkTopDown().filter { it.extension == "kt" }.toList().also {
            assertTrue("No hay archivos en ${dir.absolutePath}", it.isNotEmpty())
        }
    }

    @Test
    fun `ningun archivo de viewmodel importa la UI, Context, R ni una implementacion InMemory`() {
        val found = viewModelFiles().associate { it.name to violations(it.readText()) }.filterValues { it.isNotEmpty() }
        assertEquals("Imports prohibidos en ui/viewmodel/: $found", emptyMap<String, List<String>>(), found)
    }

    @Test
    fun `la regla detecta cada tipo de import prohibido`() {
        val source = """
            import androidx.compose.runtime.Composable
            import android.content.Context
            import cl.duoc.pizzeriaapp.ui.R
            import cl.duoc.pizzeriaapp.data.repository.inmemory.InMemoryCustomerRepository
            import androidx.lifecycle.ViewModel
        """.trimIndent()
        assertEquals(4, violations(source).size)
    }
}
