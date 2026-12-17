package cl.duoc.pizzeriaapp.ui.container

import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.data.service.NotificationDispatcher
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import cl.duoc.pizzeriaapp.data.auth.ChangePasswordUseCase
import cl.duoc.pizzeriaapp.data.auth.LoginUseCase
import cl.duoc.pizzeriaapp.data.auth.RecoveryCodeSender
import cl.duoc.pizzeriaapp.data.auth.RecoveryUseCase
import cl.duoc.pizzeriaapp.data.auth.SessionManager
import cl.duoc.pizzeriaapp.data.repository.AppRepositories
import cl.duoc.pizzeriaapp.data.repository.RepositoryEventRecorder
import cl.duoc.pizzeriaapp.data.repository.SystemTimeClock
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import cl.duoc.pizzeriaapp.ui.BuildConfig
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import kotlin.time.Duration.Companion.milliseconds

/**
 * Crea los repositorios de la app. Lo implementa el adaptador de datos (hoy Room, en `:app`), de modo que `:ui`
 * solo conoce los puertos de `:data`. Con [reset] en true, los datos empiezan de cero (solo para pruebas).
 */
fun interface RepositoriesFactory {
    fun create(latency: SimulatedLatency, reset: Boolean): AppRepositories
}

/**
 * Contenedor de dependencias de la app (inyección manual por constructor, sin librerías). Crea los
 * repositorios con [repositoriesFactory], un [ProgressTracker] y un [UserMessages], que las factories de los
 * ViewModels le piden. La latencia simulada solo se aplica en debug.
 *
 * Vive en `:ui` y no en `:app` porque las factories están en `:ui` y `:ui` no puede ver `:app`;
 * `PizzeriaApplication` lo contiene mediante [AppContainerProvider].
 */
class AppContainer(
    private val repositoriesFactory: RepositoriesFactory,
    private val simulateLatency: Boolean = BuildConfig.DEBUG
) {

    private var debugLatency = SimulatedLatency.DEBUG

    /** Los repositorios, todos sobre la misma fuente de datos. */
    var repositories: AppRepositories = createRepositories(reset = false)
        private set

    /** Ajustes guardados; `:app` los reemplaza por la versión persistente. */
    var settings: AppSettings = InMemorySettings()

    /** Entrega el código de recuperación; `:app` pone la notificación y las pruebas, un doble. */
    var recoveryCodeSender: RecoveryCodeSender = RecoveryCodeSender { _, _ -> }

    /** Sesión y casos de uso de acceso, sobre los repositorios vigentes. */
    var auth: AuthServices = createAuth()
        private set

    /** Muestra en el sistema un aviso recién guardado; `:app` decide cómo. */
    var onNotification: suspend (AppNotification) -> Unit = {}

    /** Reglas de avisos sobre los repositorios vigentes. */
    var dispatcher: NotificationDispatcher = createDispatcher()
        private set

    private fun createDispatcher() = NotificationDispatcher(
        repositories, SystemTimeClock, RepositoryEventRecorder(repositories.events, SystemTimeClock),
        { userId, channel -> settings.isChannelEnabled(userId, channel) }, { onNotification(it) }
    )

    /** Registro de las operaciones en curso. */
    var progressTracker = ProgressTracker()
        private set

    /** Cola de mensajes para el Snackbar. */
    var userMessages = UserMessages()
        private set

    private fun createAuth(): AuthServices = AuthServices(repositories, { recoveryCodeSender })

    private fun createRepositories(reset: Boolean): AppRepositories =
        repositoriesFactory.create(if (simulateLatency) debugLatency else SimulatedLatency.NONE, reset)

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
     * Solo para pruebas: borra los datos y reemplaza los repositorios, el seguimiento de progreso y los mensajes
     * por unos nuevos, para que cada prueba empiece con los datos de ejemplo y sin estado de la anterior. Debe llamarse antes de
     * abrir la actividad.
     */
    @VisibleForTesting
    fun resetState() {
        repositories = createRepositories(reset = true)
        auth = createAuth()
        dispatcher = createDispatcher()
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

/** Sesión y casos de uso de acceso. Los permisos y las reglas viven en `:data`; aquí solo se arman. */
class AuthServices(repositories: AppRepositories, sender: () -> RecoveryCodeSender) {
    private val events = RepositoryEventRecorder(repositories.events, SystemTimeClock)
    val sessions = SessionManager(repositories.sessions, SystemTimeClock)
    val login = LoginUseCase(repositories.users, repositories.passwordHasher, sessions, events, SystemTimeClock)
    val recovery = RecoveryUseCase(repositories.users, repositories.recoveryCodes, sender, repositories.passwordHasher, events, SystemTimeClock)
    val changePassword = ChangePasswordUseCase(repositories.users, repositories.passwordHasher, events)
}

/** Implementada por la `Application` que contiene el [AppContainer]; las factories lo obtienen de ella. */
interface AppContainerProvider {
    val container: AppContainer
}

/** El contenedor de la aplicación, tomado de los extras con los que se crea el ViewModel. */
internal fun CreationExtras.appContainer(): AppContainer =
    (this[APPLICATION_KEY] as AppContainerProvider).container
