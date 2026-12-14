package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.view.home.HOME_ENTRANCE_TAG_PREFIX
import cl.duoc.pizzeriaapp.ui.view.home.HomeEntranceVisible
import cl.duoc.pizzeriaapp.ui.motion.MotionTokens
import cl.duoc.pizzeriaapp.ui.state.HomeUiState
import cl.duoc.pizzeriaapp.ui.view.home.HomeScreen
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import org.junit.Before
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de la entrada de Inicio con el reloj de Compose controlado por la prueba. Usan createComposeRule
 * y componen la pantalla de Inicio directamente: así la prueba toma el reloj antes del primer frame. La
 * transición Fade entre Activities es de ventana (tema), no del reloj de Compose, y no se prueba aquí.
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
        composeRule.setContent { PizzeriaAppTheme { HomeScreen(state = HomeUiState(), animateEntrance = true) } }
    }

    @Test
    fun elSaludoApareceConFadeInAlIniciar() {
        // Frame 0: el bloque existe con alpha 0 (assertIsDisplayed no considera el alpha).
        composeRule.onNodeWithTag(greetingBlock).assert(SemanticsMatcher.expectValue(HomeEntranceVisible, false))

        composeRule.mainClock.advanceTimeBy(homeEntranceMillis)

        composeRule.onNodeWithTag(greetingBlock).assert(SemanticsMatcher.expectValue(HomeEntranceVisible, true))
        composeRule.onNodeWithText(greeting).assertIsDisplayed()
    }
}
