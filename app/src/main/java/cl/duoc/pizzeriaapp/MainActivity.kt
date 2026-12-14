package cl.duoc.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.home.HomeRoute

/**
 * Pantalla de Inicio y punto de entrada de la app: aplica el tema y aloja [HomeRoute].
 *
 * **Ciclo de vida y manifest:** es la Activity de lanzamiento (`MAIN`/`LAUNCHER`) y la única exportada. Usa
 * `launchMode="singleTop"` para que [AppIntents.home] (con `CLEAR_TOP`) reutilice esta instancia en vez de
 * apilar otra; en ese caso llega a [onNewIntent], que recarga el resumen si el Intent lo pide. Al iniciar,
 * explica y pide el permiso de notificaciones ([NotificationPermissionPrompt]).
 */
class MainActivity : ComponentActivity() {

    /** Cantidad de recargas pedidas por Intent; [HomeRoute] recarga el resumen cada vez que aumenta. */
    private var refreshRequest by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                HomeRoute(
                    onNavigate = { startActivity(AppIntents.forDestination(this, it)) },
                    onMenuOption = { startActivity(AppIntents.forMenuOption(this, it)) },
                    refreshRequest = refreshRequest
                )
                NotificationPermissionPrompt()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(AppIntents.EXTRA_REFRESH, false)) refreshRequest++
    }
}
