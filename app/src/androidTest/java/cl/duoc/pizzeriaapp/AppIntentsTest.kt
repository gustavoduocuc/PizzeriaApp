package cl.duoc.pizzeriaapp

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.navigation.menuOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de [AppIntents]: componente destino y extras de cada Intent explícito (necesitan Android, por eso son instrumentadas). */
@RunWith(AndroidJUnit4::class)
class AppIntentsTest {

    private val context = appContext()

    private fun Intent.target(): String? = component?.className

    @Test
    fun cadaIntentApuntaALaClaseDeSuActivity() {
        assertEquals(MainActivity::class.java.name, AppIntents.home(context).target())
        assertEquals(OrdersActivity::class.java.name, AppIntents.orders(context).target())
        assertEquals(CustomersActivity::class.java.name, AppIntents.customers(context).target())
        assertEquals(ProductsActivity::class.java.name, AppIntents.products(context).target())
        assertEquals(DeliveryActivity::class.java.name, AppIntents.delivery(context).target())
        assertEquals(OrderDetailActivity::class.java.name, AppIntents.orderDetail(context, 1).target())
    }

    @Test
    fun losIntentsSonExplicitosYNoTienenAccion() {
        AppDestination.entries.forEach {
            val intent = AppIntents.forDestination(context, it)
            assertTrue(it.name, intent.component != null)
            assertEquals(null, intent.action)
        }
    }

    @Test
    fun lasSeccionesViajanComoExtraYSeLeenDeVuelta() {
        ScreenSection.entries.forEach {
            assertEquals(it, AppIntents.sectionOf(AppIntents.customers(context, it)))
        }
        assertEquals(ScreenSection.TOP, AppIntents.sectionOf(Intent()))
        assertEquals(ScreenSection.TOP, AppIntents.sectionOf(Intent().putExtra(AppIntents.EXTRA_SECTION, "BOTTOM")))
    }

    @Test
    fun elDetalleLlevaElIdDelPedido() {
        assertEquals(5, AppIntents.orderIdOf(AppIntents.orderDetail(context, 5)))
        assertEquals(-1, AppIntents.orderIdOf(Intent()))
    }

    @Test
    fun inicioConCleartopYRecargaSoloParaActualizarResumen() {
        val refresh = AppIntents.home(context, refresh = true)
        assertTrue(refresh.flags and Intent.FLAG_ACTIVITY_CLEAR_TOP != 0)
        assertTrue(refresh.flags and Intent.FLAG_ACTIVITY_SINGLE_TOP != 0)
        assertTrue(refresh.getBooleanExtra(AppIntents.EXTRA_REFRESH, false))
        menuOptions().forEach {
            val intent = AppIntents.forMenuOption(context, it)
            assertEquals(it.id, it.refreshesData, intent.getBooleanExtra(AppIntents.EXTRA_REFRESH, false))
        }
    }

    @Test
    fun lasOpcionesDelMenuLlevanASuPantallaYSeccion() {
        menuOptions().filter { it.target.destination != AppDestination.HOME }.forEach {
            val intent = AppIntents.forMenuOption(context, it)
            assertEquals(it.id, it.target.section, AppIntents.sectionOf(intent))
            assertTrue(it.id, intent.flags and Intent.FLAG_ACTIVITY_CLEAR_TOP != 0)
        }
    }
}
