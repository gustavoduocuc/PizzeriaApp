package cl.duoc.pizzeriaapp

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.service.orderShareText
import cl.duoc.pizzeriaapp.ui.view.portal.PortalActions
import cl.duoc.pizzeriaapp.ui.view.portal.PortalRoute

/** Portal del cliente: sus pedidos, su historial, las promociones y su perfil. */
class CustomerPortalActivity : AuthenticatedActivity() {

    override val allowedRoles = setOf(Role.CUSTOMER)

    override fun onAuthenticated(savedInstanceState: Bundle?) {
        setAppContent {
            PortalRoute(
                actions = PortalActions(
                    onOpenOrder = { startActivity(AppIntents.orderDetail(this, it)) },
                    onNotifications = { startActivity(Intent(this, NotificationsActivity::class.java)) },
                    onChangePassword = { startActivity(AppIntents.changePassword(this)) },
                    onSignOut = ::signOut
                ),
                onShare = ::share,
                shareText = ::orderShareText
            )
        }
    }

    private fun share(text: String): Boolean = try {
        startActivity(AppIntents.share(text))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
