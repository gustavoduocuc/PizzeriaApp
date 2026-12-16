package cl.duoc.pizzeriaapp.ui.view

import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.view.home.homeButtonColumns
import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas de [homeButtonColumns]: 4 columnas solo si cada botón mide al menos 180 dp. */
class HomeButtonColumnsTest {

    @Test
    fun `un ancho compacto usa dos columnas`() {
        assertEquals(2, homeButtonColumns(328.dp))
    }

    @Test
    fun `un telefono horizontal sigue usando dos columnas porque 4 botones quedarian de menos de 180 dp`() {
        assertEquals(2, homeButtonColumns(608.dp))
    }

    @Test
    fun `desde 4 botones de 180 dp con sus separaciones usa cuatro columnas`() {
        assertEquals(2, homeButtonColumns(743.dp))
        assertEquals(4, homeButtonColumns(744.dp))
        assertEquals(4, homeButtonColumns(808.dp))
    }
}
