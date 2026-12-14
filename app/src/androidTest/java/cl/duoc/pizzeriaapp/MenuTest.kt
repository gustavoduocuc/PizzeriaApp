package cl.duoc.pizzeriaapp

import android.app.Instrumentation
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.pizzeriaapp.ui.navigation.MENU_OPTION_TAG_PREFIX
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.navigation.menuOptions
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/** Pruebas de UI del menú desplegable de la barra superior y de las Activities a las que lleva. */
@RunWith(AndroidJUnit4::class)
class MenuTest {

    private val composeRule = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private fun openMenu() = composeRule.onNodeWithContentDescription("Abrir menú").performClick()

    private fun option(id: String) = composeRule.onNodeWithTag("$MENU_OPTION_TAG_PREFIX$id")

    /** Elige [id] en el menú y espera a que se abra la Activity [name]; falla si no llega a abrirse. */
    private fun chooseAndAwait(id: String, name: String) {
        val monitor: Instrumentation.ActivityMonitor =
            InstrumentationRegistry.getInstrumentation().addMonitor(name, null, false)
        openMenu()
        option(id).performClick()
        assertNotNull("No se abrió $name", monitor.waitForActivityWithTimeout(5_000))
        InstrumentationRegistry.getInstrumentation().removeMonitor(monitor)
    }

    @Test
    fun abrirElMenuMuestraLasSieteOpciones() {
        launchScreen<MainActivity>()
        openMenu()
        menuOptions().forEach { option(it.id).assertIsDisplayed() }
        listOf(
            "Registrar cliente", "Ver clientes", "Agregar producto", "Ver menú",
            "Nuevo pedido", "Ver pedidos", "Actualizar resumen"
        ).forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun enInicioLaOpcionActualEsActualizarResumen() {
        launchScreen<MainActivity>()
        openMenu()
        option("refresh_summary").assertIsSelected()
        option("view_customers").assertIsNotSelected()
    }

    @Test
    fun nuevoPedidoAbreLaActivityDePedidos() {
        launchScreen<MainActivity>()
        chooseAndAwait("new_order", OrdersActivity::class.java.name)
    }

    @Test
    fun verClientesAbreLaActivityDeClientes() {
        launchScreen<MainActivity>()
        chooseAndAwait("view_customers", CustomersActivity::class.java.name)
    }

    @Test
    fun clientesAbiertaConLaSeccionListadoSeDesplazaAClientesRegistrados() {
        launchScreen<CustomersActivity>(AppIntents.customers(appContext(), ScreenSection.LIST))
        composeRule.onNodeWithText("Clientes registrados").assertIsDisplayed()
    }

    @Test
    fun elBotonAtrasCierraElMenuSinSalirDeLaPantalla() {
        launchScreen<ProductsActivity>()
        openMenu()
        option("view_menu").assertIsSelected()
        Espresso.pressBack()
        option("view_menu").assertDoesNotExist()
        composeRule.onNodeWithText("Productos").assertIsDisplayed()
    }
}
