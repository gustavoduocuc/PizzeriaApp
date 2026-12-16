package cl.duoc.pizzeriaapp

import android.os.Bundle
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.ui.view.auth.ChangePasswordRoute

/** Cambio de contraseña con la sesión iniciada. */
class ChangePasswordActivity : AuthenticatedActivity() {

    override val allowedRoles = setOf(Role.ADMIN, Role.CUSTOMER)

    override fun onAuthenticated(savedInstanceState: Bundle?) {
        secureWindow()
        setAppContent { ChangePasswordRoute(onBack = ::finish) }
    }
}
