package cl.duoc.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.ui.container.AppContainerProvider
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.auth.LoginRoute
import kotlinx.coroutines.launch

/**
 * Punto de entrada de la app. Con una sesión vigente pasa directo al inicio del rol; si no, muestra el formulario.
 * Si se llegó aquí al abrir un pedido sin sesión, lo abre después de ingresar.
 */
class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectIfDatabaseBroken()) return
        secureWindow()
        enableEdgeToEdge()
        val sessions = (application as AppContainerProvider).container.auth.sessions
        lifecycleScope.launch {
            val session = sessions.current()
            if (session != null) {
                openHome(session.role)
            } else {
                setContent {
                    PizzeriaAppTheme {
                        LoginRoute(onSignedIn = ::openHome, onForgot = { startActivity(AppIntents.recovery(this@LoginActivity)) })
                    }
                }
            }
        }
    }

    /** Abre el inicio de [role] como raíz de la tarea y, si había un pedido pendiente, su detalle encima. */
    private fun openHome(role: Role) {
        val orderId = AppIntents.orderIdOf(intent).takeIf { it > 0 }
        val home = Intent(this, if (role == Role.CUSTOMER) CustomerPortalActivity::class.java else MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        val screens = if (orderId != null) arrayOf(home, AppIntents.orderDetail(this, orderId)) else arrayOf(home)
        startActivities(screens)
        finish()
    }
}
