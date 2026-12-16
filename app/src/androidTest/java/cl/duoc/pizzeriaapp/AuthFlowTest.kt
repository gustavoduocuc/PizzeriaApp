package cl.duoc.pizzeriaapp

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.auth.RecoveryCodeSender
import cl.duoc.pizzeriaapp.data.auth.Session
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.ui.view.auth.LOGIN_BUTTON_TAG
import cl.duoc.pizzeriaapp.ui.view.auth.LOGIN_EMAIL_TAG
import cl.duoc.pizzeriaapp.ui.view.auth.LOGIN_PASSWORD_TAG
import cl.duoc.pizzeriaapp.ui.view.auth.PASSWORD_CONFIRM_TAG
import cl.duoc.pizzeriaapp.ui.view.auth.PASSWORD_NEW_TAG
import cl.duoc.pizzeriaapp.ui.view.auth.PASSWORD_SAVE_TAG
import cl.duoc.pizzeriaapp.ui.view.auth.RECOVERY_CODE_TAG
import cl.duoc.pizzeriaapp.ui.view.auth.RECOVERY_EMAIL_TAG
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/** Acceso con la app real: ingreso por rol, bloqueo, recuperación, sesión expirada, cierre y enlace profundo. */
@RunWith(AndroidJUnit4::class)
class AuthFlowTest {

    private val composeRule = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private var originalSender: RecoveryCodeSender? = null

    @After
    fun restoreSender() {
        originalSender?.let { testContainer().recoveryCodeSender = it }
    }

    private fun signOut() = runBlocking { testContainer().auth.sessions.end() }

    private fun waitForText(text: String) = composeRule.waitUntil(timeoutMillis = 15_000) {
        // Mientras una Activity reemplaza a otra puede no haber ninguna jerarquía: se sigue esperando.
        runCatching { composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
    }

    private fun waitForTag(tag: String) = composeRule.waitUntil(timeoutMillis = 15_000) {
        runCatching { composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
    }

    private fun typeInto(tag: String, text: String) {
        waitForTag(tag)
        composeRule.onNodeWithTag(tag).performScrollTo().performTextClearance()
        composeRule.onNodeWithTag(tag).performTextInput(text)
    }

    private fun logIn(email: String, password: String) {
        typeInto(LOGIN_EMAIL_TAG, email)
        typeInto(LOGIN_PASSWORD_TAG, password)
        composeRule.onNodeWithTag(LOGIN_BUTTON_TAG).performScrollTo().performClick()
    }

    @Test
    fun elAdministradorEntraAInicio() {
        signOut()
        launchScreen<LoginActivity>()
        logIn("admin@pizzeria.cl", "Admin#2026")
        waitForText("Bienvenidos a la mejor pizzería de la ciudad")
    }

    @Test
    fun elClienteEntraASuPortal() {
        signOut()
        launchScreen<LoginActivity>()
        logIn("marta@mail.com", "Cliente#2026")
        waitForText("Mis pedidos")
    }

    @Test
    fun cincoIntentosFallidosBloqueanLaCuenta() {
        signOut()
        launchScreen<LoginActivity>()
        repeat(4) {
            logIn("admin@pizzeria.cl", "incorrecta")
            waitForText("Correo o contraseña incorrectos")
        }
        logIn("admin@pizzeria.cl", "incorrecta")
        waitForText("Cuenta bloqueada")
    }

    @Test
    fun laRecuperacionCambiaLaContrasenaYPermiteIngresar() {
        signOut()
        var code: String? = null
        originalSender = testContainer().recoveryCodeSender
        testContainer().recoveryCodeSender = RecoveryCodeSender { _, sent -> code = sent }
        launchScreen<RecoveryActivity>()
        typeInto(RECOVERY_EMAIL_TAG, "admin@pizzeria.cl")
        composeRule.onNodeWithText("Enviar código").performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) { code != null }
        typeInto(RECOVERY_CODE_TAG, code!!)
        composeRule.onNodeWithText("Verificar código").performScrollTo().performClick()
        typeInto(PASSWORD_NEW_TAG, "Nueva#Clave9")
        typeInto(PASSWORD_CONFIRM_TAG, "Nueva#Clave9")
        composeRule.onNodeWithTag(PASSWORD_SAVE_TAG).performScrollTo().performClick()
        waitForText("Ya puedes iniciar sesión")

        launchScreen<LoginActivity>()
        logIn("admin@pizzeria.cl", "Nueva#Clave9")
        waitForText("Bienvenidos a la mejor pizzería de la ciudad")
    }

    @Test
    fun unaSesionExpiradaVuelveAlInicioDeSesion() {
        testContainer().resetState()
        runBlocking {
            testContainer().repositories.sessions.save(Session(1, Role.ADMIN, System.currentTimeMillis() - 20 * 60 * 1000L))
        }
        launchScreen<OrdersActivity>()
        waitForTag(LOGIN_BUTTON_TAG)
    }

    @Test
    fun cerrarSesionDesdeElMenuVuelveAlInicioDeSesion() {
        launchScreen<MainActivity>()
        composeRule.onNodeWithContentDescription("Abrir menú").performClick()
        composeRule.onNodeWithText("Cerrar sesión").performScrollTo().performClick()
        waitForTag(LOGIN_BUTTON_TAG)
    }

    @Test
    fun unEnlaceSinSesionContinuaAlPedidoDespuesDeIngresar() {
        signOut()
        launchScreen<OrderDetailActivity>(
            Intent(Intent.ACTION_VIEW, Uri.parse("pizzeriaapp://pedido/1")).setClass(appContext(), OrderDetailActivity::class.java)
        )
        logIn("admin@pizzeria.cl", "Admin#2026")
        waitForText("Cliente: Luis Rojas")
    }
}
