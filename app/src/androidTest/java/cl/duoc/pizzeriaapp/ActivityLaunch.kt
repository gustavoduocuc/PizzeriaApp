package cl.duoc.pizzeriaapp

import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.ComposeTestRule
import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import cl.duoc.pizzeriaapp.ui.container.AppContainerProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Id del pedido precargado del cliente [customerName]. Los ids salen de una secuencia única del proceso, así
 * que no son #1 a #3 salvo en la primera prueba: las pruebas los consultan en vez de suponerlos. Carga los
 * datos iniciales si hace falta (la carga se aplica una sola vez).
 */
fun preloadedOrderId(customerName: String): Int = runBlocking {
    val repositories = (appContext() as AppContainerProvider).container.repositories
    repositories.initializer.loadInitialData()
    repositories.orders.orders.first().first { it.customerName == customerName }.id
}

/** Contexto de la aplicación bajo prueba, para construir los Intents de [AppIntents]. */
fun appContext(): Context = ApplicationProvider.getApplicationContext()

/**
 * Lanza la Activity [A] con [intent] (por defecto, un Intent explícito sin extras). Cada pantalla es una
 * Activity: las pruebas abren directamente la que prueban, con la regla `createEmptyComposeRule()`, en lugar
 * de navegar desde Inicio con una barra inferior que ya no existe.
 */
inline fun <reified A : Activity> launchScreen(intent: Intent = Intent(appContext(), A::class.java)): ActivityScenario<A> =
    ActivityScenario.launch<A>(intent).also(OpenScreens::register)

/**
 * Activities lanzadas por las pruebas con [launchScreen]. [FreshStateRule] y [SlowLatencyRule] las cierran al
 * terminar cada prueba: una Activity que queda abierta seguiría compuesta y mostrando mensajes en la prueba siguiente.
 */
object OpenScreens {
    private val scenarios = mutableListOf<ActivityScenario<*>>()

    fun register(scenario: ActivityScenario<*>) {
        scenarios += scenario
    }

    /** Cierra todas las Activities abiertas (cerrar una ya cerrada es inofensivo). */
    fun closeAll() {
        scenarios.forEach { runCatching { it.close() } }
        scenarios.clear()
    }
}

/** Espera a que la lista cargue el elemento con [tag] y la desplaza hasta mostrarlo. */
fun ComposeTestRule.scrollListTo(tag: String) = waitUntil(timeoutMillis = 15_000) {
    runCatching { onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasTestTag(tag)) }.isSuccess
}
