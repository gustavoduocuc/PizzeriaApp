package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.orderdetail.OrderDetailRoute

/**
 * Detalle de un pedido. Solo aloja [OrderDetailRoute]; el id llega en [AppIntents.EXTRA_ORDER_ID] cuando la
 * abre la propia app, o en el enlace `pizzeriaapp://pedido/{id}` cuando la abre otra app o `adb`.
 *
 * **Manifest:** es la única Activity exportada además de Inicio, y solo para ese enlace (filtro `VIEW` con las
 * categorías `DEFAULT` y `BROWSABLE`, esquema `pizzeriaapp` y host `pedido`). Es de solo lectura: valida el
 * id y no ejecuta ninguna acción con efectos desde el enlace. Su Activity padre es Inicio.
 *
 * **Intents implícitos:** compartir y enviar por correo se lanzan con [startActivityOrFalse]; si ninguna app
 * los atiende, la Route avisa con un mensaje.
 */
class OrderDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val orderId = AppIntents.resolvedOrderIdOf(intent)
        setContent {
            PizzeriaAppTheme {
                OrderDetailRoute(
                    orderId = orderId,
                    onMenuOption = { startActivity(AppIntents.forMenuOption(this, it)) },
                    onBack = ::finish,
                    onBackHome = {
                        startActivity(AppIntents.home(this))
                        finish()
                    },
                    onShare = { startActivityOrFalse(AppIntents.share(it)) },
                    onEmail = { subject, body -> startActivityOrFalse(AppIntents.email(subject, body)) }
                )
            }
        }
    }
}
