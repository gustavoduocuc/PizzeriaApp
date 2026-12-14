package cl.duoc.pizzeriaapp

import androidx.compose.runtime.Composable
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.view.orders.OrdersRoute

/**
 * Pantalla de Pedidos. Solo aloja [OrdersRoute] (ver [ScreenActivity]).
 *
 * Abre el detalle de un pedido con un Intent explícito y comparte con uno implícito ([AppIntents.share]).
 *
 * **Manifest:** `exported="false"` porque solo la abre la propia app con [AppIntents.orders]; declara a Inicio
 * como Activity padre (`parentActivityName`), así que "Arriba" y la flecha atrás regresan a Inicio.
 */
class OrdersActivity : ScreenActivity() {

    override val destination = AppDestination.ORDERS

    @Composable
    override fun Content() {
        OrdersRoute(
            sectionRequest = sectionRequest,
            onMenuOption = ::onMenuOption,
            onBack = ::finish,
            onOpenDetail = { startActivity(AppIntents.orderDetail(this, it)) },
            onShare = { startActivityOrFalse(AppIntents.share(it)) }
        )
    }
}
