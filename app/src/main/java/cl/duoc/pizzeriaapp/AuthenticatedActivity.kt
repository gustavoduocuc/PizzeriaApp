package cl.duoc.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.lifecycleScope
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.ui.container.AppContainer
import cl.duoc.pizzeriaapp.ui.container.AppContainerProvider
import cl.duoc.pizzeriaapp.ui.navigation.AccountActions
import cl.duoc.pizzeriaapp.ui.navigation.LocalAccountActions
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import kotlinx.coroutines.launch

/**
 * Base de las Activities que exigen sesión y rol. Sin sesión, con la sesión expirada o con otro rol, redirige a
 * [LoginActivity] limpiando la pila; el pedido que se iba a abrir ([pendingOrderId]) se retoma tras ingresar.
 * Las subclases dibujan en [onAuthenticated] con [setAppContent], que agrega el menú de cuenta.
 */
abstract class AuthenticatedActivity : ComponentActivity() {

    /** Roles que pueden ver esta pantalla. */
    protected open val allowedRoles: Set<Role> = setOf(Role.ADMIN)

    protected val container: AppContainer get() = (application as AppContainerProvider).container
    private val sessions get() = container.auth.sessions
    private var entered = false

    final override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (sessions.isLoaded) {
            enter(savedInstanceState)
        } else {
            lifecycleScope.launch {
                sessions.current()
                enter(savedInstanceState)
            }
        }
    }

    private fun enter(savedInstanceState: Bundle?) {
        if (!isAllowed()) return redirectToLogin()
        entered = true
        onAuthenticated(savedInstanceState)
    }

    protected abstract fun onAuthenticated(savedInstanceState: Bundle?)

    /** Id del pedido que esta pantalla muestra, para retomarlo después de ingresar. */
    protected open fun pendingOrderId(): Int? = null

    override fun onResume() {
        super.onResume()
        if (entered && !isAllowed()) redirectToLogin()
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        lifecycleScope.launch { sessions.touch() }
    }

    protected fun setAppContent(content: @Composable () -> Unit) {
        val account = AccountActions(
            onChangePassword = { startActivity(AppIntents.changePassword(this)) },
            onSignOut = ::signOut,
            onActivity = if (sessions.cached?.role == Role.ADMIN) {
                { startActivity(Intent(this, ActivityLogActivity::class.java)) }
            } else null
        )
        setContent { PizzeriaAppTheme { CompositionLocalProvider(LocalAccountActions provides account) { content() } } }
    }

    protected fun signOut() {
        lifecycleScope.launch {
            sessions.end()
            redirectToLogin()
        }
    }

    private fun isAllowed(): Boolean = sessions.cached?.role in allowedRoles

    private fun redirectToLogin() {
        if (isFinishing) return
        startActivity(AppIntents.login(this, pendingOrderId()))
        finish()
    }
}
