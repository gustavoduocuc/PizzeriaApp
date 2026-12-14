package cl.duoc.pizzeriaapp.ui.container

import androidx.annotation.VisibleForTesting
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import cl.duoc.pizzeriaapp.data.repository.inmemory.InMemoryRepositories
import cl.duoc.pizzeriaapp.data.repository.inmemory.createInMemoryRepositories
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import cl.duoc.pizzeriaapp.ui.BuildConfig
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import kotlin.time.Duration.Companion.milliseconds

/**
 * Contenedor de dependencias de la app (inyección manual por constructor, sin librerías). Crea un único
 * almacén con sus repositorios, un [ProgressTracker] y un [UserMessages], que las factories de los
 * ViewModels le piden. La latencia simulada solo se aplica en debug.
 *
 * Vive en `:ui` y no en `:app` porque las factories están en `:ui` y `:ui` no puede ver `:app`;
 * `PizzeriaApplication` lo contiene mediante [AppContainerProvider].
 */
class AppContainer(private val simulateLatency: Boolean = BuildConfig.DEBUG) {

    private var debugLatency = SimulatedLatency.DEBUG

    /** Los repositorios en memoria, todos sobre el mismo almacén. */
    var repositories: InMemoryRepositories = createRepositories()
        private set

    /** Registro de las operaciones en curso. */
    var progressTracker = ProgressTracker()
        private set

    /** Cola de mensajes para el Snackbar. */
    var userMessages = UserMessages()
        private set

    private fun createRepositories(): InMemoryRepositories =
        createInMemoryRepositories(latency = if (simulateLatency) debugLatency else SimulatedLatency.NONE)

    /**
     * Solo para pruebas: cambia la latencia simulada y reinicia el estado ([resetState]). Las pruebas
     * instrumentadas la alargan antes de abrir la app, para observar los estados de progreso sin depender de
     * la velocidad del dispositivo. En release no tiene efecto (no hay latencia). Recibe milisegundos porque
     * `:app` no depende de `:data`.
     */
    @VisibleForTesting
    fun overrideDebugLatency(readMillis: Long, writeMillis: Long) {
        debugLatency = SimulatedLatency(read = readMillis.milliseconds, write = writeMillis.milliseconds)
        resetState()
    }

    /** Solo para pruebas: vuelve a la latencia de debug por defecto ([SimulatedLatency.DEBUG]) y reinicia el estado. */
    @VisibleForTesting
    fun resetDebugLatency() {
        debugLatency = SimulatedLatency.DEBUG
        resetState()
    }

    /**
     * Solo para pruebas: reemplaza el almacén, el seguimiento de progreso y los mensajes por unos nuevos, para
     * que cada prueba empiece con los datos de ejemplo y sin estado de la anterior. Debe llamarse antes de
     * abrir la actividad.
     */
    @VisibleForTesting
    fun resetState() {
        repositories = createRepositories()
        progressTracker = ProgressTracker()
        userMessages = UserMessages()
        onStateReset?.invoke()
    }

    /**
     * Solo para pruebas: se invoca después de [resetState], para que quien observa los repositorios (como la
     * `Application`, que emite los eventos de pedidos) vuelva a observar los nuevos.
     */
    @VisibleForTesting
    var onStateReset: (() -> Unit)? = null
}

/** Implementada por la `Application` que contiene el [AppContainer]; las factories lo obtienen de ella. */
interface AppContainerProvider {
    val container: AppContainer
}

/** El contenedor de la aplicación, tomado de los extras con los que se crea el ViewModel. */
internal fun CreationExtras.appContainer(): AppContainer =
    (this[APPLICATION_KEY] as AppContainerProvider).container
