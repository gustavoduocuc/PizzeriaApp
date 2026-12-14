package cl.duoc.pizzeriaapp

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.pizzeriaapp.ui.container.AppContainer
import cl.duoc.pizzeriaapp.ui.container.AppContainerProvider
import org.junit.rules.ExternalResource

/** Contenedor de dependencias de la aplicación que corre en la prueba. */
fun testContainer(): AppContainer =
    (ApplicationProvider.getApplicationContext<Application>() as AppContainerProvider).container

/**
 * Concede el permiso de notificaciones a la app bajo prueba, para que su explicación (un diálogo que cubre
 * Inicio) no aparezca en cada prueba y para que las notificaciones puedan comprobarse.
 */
fun grantNotificationPermission() {
    InstrumentationRegistry.getInstrumentation().uiAutomation
        .grantRuntimePermission(appContext().packageName, android.Manifest.permission.POST_NOTIFICATIONS)
}

/**
 * Reinicia el estado de la app (datos de ejemplo, progreso y mensajes) antes de cada prueba: el almacén vive
 * en el contenedor de la aplicación, que es único por proceso, así que sin esto una prueba vería los clientes
 * o pedidos que registró la anterior. Debe ser la regla más externa, antes de abrir la actividad.
 */
class FreshStateRule : ExternalResource() {

    override fun before() {
        grantNotificationPermission()
        testContainer().resetState()
    }

    override fun after() = OpenScreens.closeAll()
}
