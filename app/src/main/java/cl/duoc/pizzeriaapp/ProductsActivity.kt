package cl.duoc.pizzeriaapp

import androidx.compose.runtime.Composable
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.view.products.ProductsRoute

/**
 * Pantalla de Productos. Solo aloja [ProductsRoute] (ver [ScreenActivity]).
 *
 * **Manifest:** `exported="false"` porque solo la abre la propia app con [AppIntents.products]; declara a Inicio
 * como Activity padre (`parentActivityName`), así que "Arriba" y la flecha atrás regresan a Inicio.
 */
class ProductsActivity : ScreenActivity() {

    override val destination = AppDestination.PRODUCTS

    @Composable
    override fun Content() {
        ProductsRoute(sectionRequest = sectionRequest, onMenuOption = ::onMenuOption, onBack = ::finish)
    }
}
