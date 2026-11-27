package cl.duoc.pizzeriaapp.data.repository

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Latencia artificial del repositorio, que simula el tiempo de respuesta de una fuente de datos real
 * (una API en red o una base de datos). [read] se aplica a la carga inicial y al resumen generado;
 * [write] a las operaciones que modifican datos. No cambia ningún resultado.
 */
data class SimulatedLatency(val read: Duration, val write: Duration) {

    companion object {
        /** Sin latencia: el valor por defecto y el de las pruebas. */
        val NONE = SimulatedLatency(Duration.ZERO, Duration.ZERO)

        /** Latencia de las compilaciones debug, para que el progreso se perciba en el emulador. */
        val DEBUG = SimulatedLatency(read = 1200.milliseconds, write = 600.milliseconds)
    }
}
