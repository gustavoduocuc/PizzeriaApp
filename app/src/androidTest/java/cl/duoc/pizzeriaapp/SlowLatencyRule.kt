package cl.duoc.pizzeriaapp

import cl.duoc.pizzeriaapp.ui.state.PizzeriaViewModel
import org.junit.rules.ExternalResource

/**
 * Alarga la latencia simulada de debug mientras dura la prueba, para que los estados de progreso duren lo
 * suficiente como para observarlos en cualquier dispositivo, incluso en un emulador lento. Debe aplicarse
 * antes de abrir la actividad (como regla externa de un RuleChain), porque la latencia se fija al crear el ViewModel.
 */
class SlowLatencyRule(
    private val readMillis: Long = 4_000,
    private val writeMillis: Long = 3_000
) : ExternalResource() {

    override fun before() = PizzeriaViewModel.overrideDebugLatency(readMillis, writeMillis)

    override fun after() = PizzeriaViewModel.resetDebugLatency()
}
