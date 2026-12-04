package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.view.home.HOME_ENTRANCE_TAG_PREFIX
import cl.duoc.pizzeriaapp.ui.view.home.HomeEntranceVisible
import cl.duoc.pizzeriaapp.ui.motion.MotionTokens
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaApp
import cl.duoc.pizzeriaapp.ui.navigation.destinationTag
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import org.junit.Before
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de las animaciones con el reloj de Compose controlado por la prueba. Usan createComposeRule
 * en vez de lanzar MainActivity: así la prueba toma el reloj antes del primer frame de la app.
 */
@RunWith(AndroidJUnit4::class)
class MotionTest {

    private val composeRule = createComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private val greeting = "Bienvenidos a la mejor pizzería de la ciudad"
    private val greetingBlock = "${HOME_ENTRANCE_TAG_PREFIX}0"

    /** Lo que tarda la entrada completa de Inicio: el retraso del último bloque (2 × SHORT) más su fade (MEDIUM). */
    private val homeEntranceMillis = (2 * MotionTokens.SHORT + MotionTokens.MEDIUM).toLong()

    @Before
    fun setUp() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { PizzeriaAppTheme { PizzeriaApp() } }
    }

    @Test
    fun elSaludoApareceConFadeInAlIniciar() {
        // Frame 0: el bloque existe con alpha 0 (assertIsDisplayed no considera el alpha).
        composeRule.onNodeWithTag(greetingBlock).assert(SemanticsMatcher.expectValue(HomeEntranceVisible, false))

        composeRule.mainClock.advanceTimeBy(homeEntranceMillis)

        composeRule.onNodeWithTag(greetingBlock).assert(SemanticsMatcher.expectValue(HomeEntranceVisible, true))
        composeRule.onNodeWithText(greeting).assertIsDisplayed()
    }

    @Test
    fun alCambiarDeInicioAPedidosInicioSaleYPedidosQuedaVisible() {
        composeRule.mainClock.advanceTimeBy(homeEntranceMillis)
        composeRule.onNodeWithText(greeting).assertIsDisplayed()

        composeRule.onNodeWithTag(destinationTag(AppDestination.ORDERS)).performClick()
        // Un frame para recomponer con el destino nuevo, la duración del fade y un frame para quitar la saliente.
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(MotionTokens.MEDIUM.toLong())
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithText(greeting).assertDoesNotExist()
        composeRule.onNodeWithText("Nuevo pedido").assertIsDisplayed()
    }
}
