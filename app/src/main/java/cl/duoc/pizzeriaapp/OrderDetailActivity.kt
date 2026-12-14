package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.orderdetail.OrderDetailRoute

/**
 * Detalle de un pedido. Solo aloja [OrderDetailRoute]; el id llega en [AppIntents.EXTRA_ORDER_ID].
 *
 * **Manifest:** por ahora `exported="false"`, porque solo la abre la propia app con [AppIntents.orderDetail].
 * La Fase 3 la exportará con el filtro del enlace `pizzeriaapp://pedido/{id}`. Su Activity padre es Inicio.
 */
class OrderDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val orderId = AppIntents.orderIdOf(intent)
        setContent {
            PizzeriaAppTheme {
                OrderDetailRoute(
                    orderId = orderId,
                    onMenuOption = { startActivity(AppIntents.forMenuOption(this, it)) },
                    onBack = ::finish
                )
            }
        }
    }
}
