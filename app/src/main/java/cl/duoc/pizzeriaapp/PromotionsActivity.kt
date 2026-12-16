package cl.duoc.pizzeriaapp

import android.os.Bundle
import cl.duoc.pizzeriaapp.ui.view.promotions.PromotionsRoute

/** Gestión de promociones, solo para el administrador. */
class PromotionsActivity : AuthenticatedActivity() {

    override fun onAuthenticated(savedInstanceState: Bundle?) {
        setAppContent {
            PromotionsRoute(onMenuOption = { startActivity(AppIntents.forMenuOption(this, it)) }, onBack = ::finish)
        }
    }
}
