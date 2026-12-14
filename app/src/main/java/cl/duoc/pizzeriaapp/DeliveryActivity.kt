package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.delivery.DeliveryRoute

/**
 * Seguimiento de repartidores. Solo aloja [DeliveryRoute].
 *
 * **Manifest:** `exported="false"` porque solo la abre la propia app con [AppIntents.delivery]; su Activity
 * padre es Inicio (`parentActivityName`).
 */
class DeliveryActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                DeliveryRoute(
                    onMenuOption = { startActivity(AppIntents.forMenuOption(this, it)) },
                    onBack = ::finish
                )
            }
        }
    }
}
