package cl.duoc.pizzeriaapp

import androidx.compose.runtime.Composable
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.view.customers.CustomersRoute

/**
 * Pantalla de Clientes. Solo aloja [CustomersRoute] (ver [ScreenActivity]).
 *
 * **Manifest:** `exported="false"` porque solo la abre la propia app con [AppIntents.customers]; declara a Inicio
 * como Activity padre (`parentActivityName`), así que "Arriba" y la flecha atrás regresan a Inicio.
 */
class CustomersActivity : ScreenActivity() {

    override val destination = AppDestination.CUSTOMERS

    @Composable
    override fun Content() {
        CustomersRoute(sectionRequest = sectionRequest, onMenuOption = ::onMenuOption, onBack = ::finish)
    }
}
