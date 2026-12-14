package cl.duoc.pizzeriaapp

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider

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
