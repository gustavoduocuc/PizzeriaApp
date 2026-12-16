package cl.duoc.pizzeriaapp.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import cl.duoc.pizzeriaapp.DatabaseErrorScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DatabaseErrorScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private var retries = 0
    private var resets = 0

    private fun show(failedAgain: Boolean = false) =
        compose.setContent { DatabaseErrorScreen(failedAgain, onRetry = { retries++ }, onReset = { resets++ }) }

    @Test
    fun retryIsImmediate() {
        show()

        compose.onNodeWithText("Reintentar").performClick()

        assertEquals(1, retries)
    }

    @Test
    fun resetAsksForConfirmation() {
        show()

        compose.onNodeWithText("Restablecer datos").performClick()
        assertEquals(0, resets)
        compose.onNodeWithText("Borrar y restablecer").performClick()

        assertEquals(1, resets)
    }

    @Test
    fun aSecondFailureIsShown() {
        show(failedAgain = true)

        compose.onNodeWithText("Sigue sin poder abrirse.").assertIsDisplayed()
    }
}
