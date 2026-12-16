package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/** Con un guardado lento: tocar dos veces y recrear la pantalla (como al rotar) no duplica ni pierde datos. */
@RunWith(AndroidJUnit4::class)
class SaveDuringRotationTest {

    private val composeRule = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(SlowLatencyRule(readMillis = 0, writeMillis = 4_000)).around(composeRule)

    private fun saved() = runBlocking {
        testContainer().repositories.customers.customers.first().filter { it.name == "Ana Rotada" }
    }

    @Test
    fun guardarDosVecesYRecrearLaPantallaCreaUnSoloCliente() {
        val scenario = launchScreen<CustomersActivity>()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            runCatching { composeRule.onNodeWithText("Nombre").assertExists() }.isSuccess
        }
        composeRule.onNodeWithText("Nombre").performTextInput("Ana Rotada")
        composeRule.onNodeWithText("Dirección").performTextInput("Calle Larga 123")
        composeRule.onNodeWithText("Teléfono").performTextInput("569876543210")
        val register = composeRule.onNodeWithText("Registrar")
        register.performScrollTo().performClick()
        register.performClick()

        scenario.recreate()

        composeRule.waitUntil(timeoutMillis = 20_000) { saved().isNotEmpty() }
        composeRule.waitForIdle()
        assertEquals(1, saved().size)
        assertEquals("Calle Larga 123", saved().single().address)
    }
}
