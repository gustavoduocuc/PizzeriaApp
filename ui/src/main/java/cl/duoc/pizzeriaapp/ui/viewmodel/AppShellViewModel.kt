package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import cl.duoc.pizzeriaapp.data.error.appErrorOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation
import cl.duoc.pizzeriaapp.ui.state.LoadingState
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.QueuedMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.ui.state.toUiMessage

/**
 * ViewModel del cascarón de cada pantalla: lo global que muestran la barra de progreso y el Snackbar (el
 * progreso de [ProgressTracker] y los mensajes de [UserMessages], compartidos por todas las Activities
 * mediante el contenedor) y la carga de los datos iniciales para las pantallas que no son Inicio ([ensureDataLoaded]) y la marca de la animación de entrada de Inicio, que se guarda en [savedStateHandle]
 * (sobrevive a la rotación y a la recreación del proceso). Antes se llamaba `AppNavigationViewModel`; el
 * destino de navegación ya no vive aquí: lo lleva el Intent de cada Activity.
 */
class AppShellViewModel(
    private val progressTracker: ProgressTracker,
    private val userMessages: UserMessages,
    private val initializer: DataInitializer,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    /** Operación en curso más reciente, para la barra de progreso global. */
    val loadingState: LiveData<LoadingState> = progressTracker.loadingState.asLiveData()

    /** Mensaje pendiente de mostrar en el Snackbar, o null. */
    val message: LiveData<QueuedMessage?> = userMessages.current.asLiveData()

    /** true si la animación de entrada de Inicio ya se reprodujo en este inicio de la app. */
    val introPlayed: Boolean
        get() = savedStateHandle[KEY_INTRO_PLAYED] ?: false

    private var dataRequested = false

    private val _loadError = MutableLiveData<String?>(null)
    /** Motivo por el que no se cargaron los datos, o null. */
    val loadError: LiveData<String?> = _loadError

    /**
     * Asegura que los datos iniciales estén cargados, una sola vez por ViewModel. Toda Activity puede abrirse
     * directamente (enlace externo, notificación, pruebas), sin pasar por Inicio, que es quien normalmente los
     * carga. [DataInitializer.loadInitialData] se aplica una sola vez en total, así que repetirla es inofensivo.
     */
    fun ensureDataLoaded() {
        if (dataRequested) return
        dataRequested = true
        _loadError.value = null
        progressTracker.launch(viewModelScope, LoadingOperation.LOADING_DATA, onFailure = { _loadError.value = appErrorOf(it).message; userMessages.show(it.toUiMessage()) }) {
            initializer.loadInitialData()
        }
    }

    /** Vuelve a intentar la carga que falló. */
    fun retryLoad() {
        dataRequested = false
        ensureDataLoaded()
    }

    /** Marca la animación de entrada de Inicio como reproducida. */
    fun onIntroPlayed() {
        savedStateHandle[KEY_INTRO_PLAYED] = true
    }

    /** La interfaz llama a esta función después de mostrar el mensaje, para no mostrarlo de nuevo. */
    fun onMessageShown() = userMessages.consume()

    companion object {

        /** Clave del estado guardado. */
        const val KEY_INTRO_PLAYED = "intro_played"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                AppShellViewModel(
                    container.progressTracker, container.userMessages, container.repositories.initializer, createSavedStateHandle()
                )
            }
        }
    }
}
