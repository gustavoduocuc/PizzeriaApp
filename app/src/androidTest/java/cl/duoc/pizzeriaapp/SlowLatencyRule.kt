package cl.duoc.pizzeriaapp

import cl.duoc.pizzeriaapp.data.model.Role
import org.junit.rules.ExternalResource

/**
 * Alarga la latencia simulada de debug mientras dura la prueba, para que los estados de progreso duren lo
 * suficiente como para observarlos en cualquier dispositivo, incluso en un emulador lento. Debe aplicarse
 * antes de abrir la actividad (como regla externa de un RuleChain). Cambiar la latencia en el contenedor
 * también reinicia el estado, así que reemplaza a [FreshStateRule] en las pruebas que la usan.
 */
class SlowLatencyRule(
    private val readMillis: Long = 8_000,
    private val writeMillis: Long = 6_000
) : ExternalResource() {

    override fun before() {
        grantNotificationPermission()
        testContainer().overrideDebugLatency(readMillis, writeMillis)
        signInForTest(Role.ADMIN)
    }

    override fun after() {
        OpenScreens.closeAll()
        testContainer().resetDebugLatency()
    }
}
