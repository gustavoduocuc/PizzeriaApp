package cl.duoc.pizzeriaapp

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.ui.view.activity.ACTIVITY_EXPORT_TAG
import cl.duoc.pizzeriaapp.ui.view.activity.resolveEventTag
import cl.duoc.pizzeriaapp.ui.view.orders.AUTO_ASSIGN_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.orderAssignTag
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/** Asignación de repartidor, línea de tiempo y registro de actividad con la app real. */
@RunWith(AndroidJUnit4::class)
class DeliveryAndActivityTest {

    private val composeRule = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private val repositories get() = testContainer().repositories

    private fun waitFor(text: String) = composeRule.waitUntil(timeoutMillis = 15_000) {
        runCatching { composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
    }

    @Test
    fun asignarUnPedidoListoLoDejaEnCaminoYApareceEnLaLineaDeTiempo() {
        launchScreen<OrdersActivity>()
        composeRule.scrollListTo(orderAssignTag(2))
        composeRule.onNodeWithTag(orderAssignTag(2)).performClick()
        composeRule.onNodeWithTag(AUTO_ASSIGN_TAG).performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            runBlocking { repositories.orders.orders.first().first { it.id == 2 }.status == OrderStatus.ON_THE_WAY }
        }
        launchScreen<OrderDetailActivity>(AppIntents.orderDetail(appContext(), 2))
        waitFor("Línea de tiempo")
        waitFor("en camino con")
    }

    @Test
    fun unaAlertaSeResuelveYLaActividadSeExporta() {
        val alert = runBlocking {
            repositories.events.record(
                ActivityEvent(
                    timestampMillis = System.currentTimeMillis(), type = EventType.SYSTEM_ERROR,
                    severity = EventSeverity.ALERT, message = "Alerta de prueba"
                )
            )
        }
        val id = (alert as cl.duoc.pizzeriaapp.utils.result.OperationResult.Success).value.id
        launchScreen<ActivityLogActivity>()
        waitFor("Alerta de prueba")
        composeRule.scrollListTo(resolveEventTag(id))
        composeRule.onNodeWithTag(resolveEventTag(id)).performClick()
        waitFor("Resuelta")
        assertEquals(false, runBlocking { repositories.events.events.first().first { it.id == id }.status.name == "OPEN" })

        Intents.init()
        try {
            Intents.intending(hasAction(Intent.ACTION_CHOOSER))
                .respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, null))
            composeRule.onNodeWithTag(ACTIVITY_EXPORT_TAG).performClick()
            Intents.intended(hasAction(Intent.ACTION_CHOOSER))
        } finally {
            Intents.release()
        }
    }
}
