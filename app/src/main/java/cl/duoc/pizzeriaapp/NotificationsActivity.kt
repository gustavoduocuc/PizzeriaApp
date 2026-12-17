package cl.duoc.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.ui.view.notifications.NotificationsRoute

/** Bandeja de notificaciones del usuario con sesión. */
class NotificationsActivity : AuthenticatedActivity() {

    override val allowedRoles = setOf(Role.ADMIN, Role.CUSTOMER)

    override fun onAuthenticated(savedInstanceState: Bundle?) {
        setAppContent {
            NotificationsRoute(
                onMenuOption = { startActivity(AppIntents.forMenuOption(this, it)) },
                onBack = ::finish,
                onOpen = ::openTarget
            )
        }
    }

    private fun openTarget(notification: AppNotification) {
        val id = notification.targetId?.toInt() ?: return
        when (notification.targetType) {
            "order" -> startActivity(AppIntents.orderDetail(this, id))
            // El administrador gestiona promociones; el cliente las ve en su portal.
            "promotion" -> startActivity(
                Intent(
                    this,
                    if (container.auth.sessions.cached?.role == Role.ADMIN) PromotionsActivity::class.java
                    else CustomerPortalActivity::class.java
                )
            )
        }
    }
}
