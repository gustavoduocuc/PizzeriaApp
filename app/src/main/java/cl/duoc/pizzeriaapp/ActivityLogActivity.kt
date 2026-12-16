package cl.duoc.pizzeriaapp

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.ui.view.activity.ActivityRoute

/** Registro de actividad, solo para el administrador. Tocar un evento abre lo que lo originó. */
class ActivityLogActivity : AuthenticatedActivity() {

    override fun onAuthenticated(savedInstanceState: Bundle?) {
        setAppContent {
            ActivityRoute(
                onMenuOption = { startActivity(AppIntents.forMenuOption(this, it)) },
                onBack = ::finish,
                onOpen = ::openEntity,
                onExport = ::export
            )
        }
    }

    private fun openEntity(event: ActivityEvent) {
        val id = event.entityId?.toInt()
        val target = when (event.entityType) {
            "order" -> id?.let { AppIntents.orderDetail(this, it) }
            "customer" -> Intent(this, CustomersActivity::class.java)
            "product" -> Intent(this, ProductsActivity::class.java)
            "delivery_person" -> Intent(this, DeliveryActivity::class.java)
            else -> null
        }
        target?.let(::startActivity)
    }

    private fun export(csv: String): Boolean {
        val send = Intent(Intent.ACTION_SEND).setType("text/csv")
            .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.activity_export_subject))
            .putExtra(Intent.EXTRA_TEXT, csv)
        return try {
            startActivity(Intent.createChooser(send, null))
            true
        } catch (e: ActivityNotFoundException) {
            false
        }
    }
}
