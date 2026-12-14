package cl.duoc.pizzeriaapp

import androidx.compose.runtime.Composable
import cl.duoc.pizzeriaapp.provider.exportOrdersCsv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.view.orders.OrdersRoute

/**
 * Pantalla de Pedidos. Solo aloja [OrdersRoute] (ver [ScreenActivity]).
 *
 * Abre el detalle de un pedido con un Intent explícito y comparte con uno implícito ([AppIntents.share]);
 * "Exportar pedidos" lee los pedidos desde `OrdersProvider` y comparte el CSV por el mismo Intent.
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
            onShare = { startActivityOrFalse(AppIntents.share(it)) },
            onExport = ::exportOrders
        )
    }

    /** Lee los pedidos del provider (fuera del hilo principal) y comparte el CSV; false si ninguna app puede recibirlo. */
    private suspend fun exportOrders(): Boolean {
        val csv = withContext(Dispatchers.IO) { exportOrdersCsv(contentResolver) }
        return startActivityOrFalse(AppIntents.share(csv))
    }
}
