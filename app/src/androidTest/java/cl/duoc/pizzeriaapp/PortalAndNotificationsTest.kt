package cl.duoc.pizzeriaapp

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.service.RuleSettings
import cl.duoc.pizzeriaapp.ui.view.portal.PORTAL_SAVE_TAG
import cl.duoc.pizzeriaapp.ui.view.portal.PortalTab
import cl.duoc.pizzeriaapp.ui.view.portal.portalTabTag
import cl.duoc.pizzeriaapp.work.RemindersWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import java.time.LocalDate

/** Portal del cliente (incluido su aislamiento), bandeja de avisos y el trabajo que evalúa las reglas. */
@RunWith(AndroidJUnit4::class)
class PortalAndNotificationsTest {

    private val composeRule = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private val repositories get() = testContainer().repositories

    private fun exists(text: String) =
        runCatching { composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)

    private fun waitFor(text: String) = composeRule.waitUntil(timeoutMillis = 15_000) { exists(text) }

    /** Carga los datos iniciales antes de consultarlos sin haber abierto ninguna pantalla. */
    private fun marta() = runBlocking {
        repositories.initializer.loadInitialData()
        repositories.users.findByEmail("marta@mail.com")!!
    }

    private fun signInAsMarta() = runBlocking { testContainer().auth.sessions.start(marta().id, Role.CUSTOMER) }

    private fun orderOf(name: String) = runBlocking { repositories.orders.orders.first().first { it.customerName == name }.id }

    private fun openLink(orderId: Int) = launchScreen<OrderDetailActivity>(
        Intent(Intent.ACTION_VIEW, Uri.parse("pizzeriaapp://pedido/$orderId"), appContext(), OrderDetailActivity::class.java)
    )

    @Test
    fun unClienteNoVeElPedidoDeOtroNiConElEnlace() {
        signInAsMarta()
        openLink(orderOf("Luis Rojas"))
        waitFor("Pedido no encontrado")
        assertTrue(!exists("Luis Rojas"))
    }

    @Test
    fun unClienteVeSuPedidoConElEnlace() {
        signInAsMarta()
        openLink(orderOf("Marta Silva"))
        waitFor("Cliente: Marta Silva")
    }

    @Test
    fun elPortalMuestraSoloLoPropioYPermiteEditarElPerfil() {
        signInAsMarta()
        launchScreen<CustomerPortalActivity>()
        waitFor("Pedido #${orderOf("Marta Silva")}")
        assertTrue(!exists("Pedido #${orderOf("Luis Rojas")}"))
        composeRule.onNodeWithTag(portalTabTag(PortalTab.PROFILE)).performClick()
        waitFor("Guardar")
        composeRule.onNodeWithTag(PORTAL_SAVE_TAG).performScrollTo().performClick()
        waitFor("Perfil actualizado")
    }

    @Test
    fun elTrabajoEntregaLaPromocionPublicadaUnaSolaVezYLaBandejaLaMuestra() {
        runBlocking {
            repositories.initializer.loadInitialData()
            val cliente = repositories.customers.customers.first().first { it.name == "Marta Silva" }
            repositories.customers.update(
                cl.duoc.pizzeriaapp.data.model.Customer(
                    cliente.name, cliente.phone, cliente.email, cliente.address, cliente.id,
                    cliente.preferences.copy(acceptsPromotions = true), cliente.isActive
                )
            )
            repositories.promotions.save(
                Promotion(0, "Martes 2x1", "Solo hoy", 50, null, LocalDate.now(), LocalDate.now(), isPublished = true)
            )
            val worker = TestListenableWorkerBuilder<RemindersWorker>(appContext()).build()
            assertEquals(ListenableWorker.Result.success(), worker.doWork())
            testContainer().dispatcher.dispatch(RuleSettings())
            val inbox = repositories.notifications.notificationsFor(marta().id).first()
            assertEquals(1, inbox.count { it.title == "Martes 2x1" })
        }
        signInAsMarta()
        launchScreen<NotificationsActivity>()
        waitFor("Martes 2x1")
        composeRule.onNodeWithText("Marcar todas como leídas").performClick()
        waitFor("Sin leer: 0")
    }

    @Test
    fun laBarraSuperiorAbreLaBandejaDelAdministrador() {
        launchScreen<OrdersActivity>()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            runCatching { composeRule.onNodeWithContentDescription("Notificaciones").performClick() }.isSuccess
        }
        waitFor("Sin leer:")
    }
}
