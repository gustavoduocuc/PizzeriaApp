package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.navigation.NavigationTarget
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.state.LoadingState
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.QueuedMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages

/**
 * ViewModel del cascarón de la app: el destino actual, la sección y el flag de la animación de entrada, que
 * se guardan en [savedStateHandle] (sobreviven a la rotación y a la recreación del proceso), y lo global que
 * muestra la barra superior y el Snackbar: el progreso ([ProgressTracker]) y los mensajes ([UserMessages]).
 * Toda navegación pasa por [navigateTo].
 */
class AppNavigationViewModel(
    private val progressTracker: ProgressTracker,
    private val userMessages: UserMessages,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    private val _navigationTarget = MutableLiveData(restoreNavigationTarget())

    /** Pantalla y sección que la interfaz debe mostrar. */
    val navigationTarget: LiveData<NavigationTarget> = _navigationTarget

    /** Operación en curso más reciente, para la barra de progreso global. */
    val loadingState: LiveData<LoadingState> = progressTracker.loadingState.asLiveData()

    /** Mensaje pendiente de mostrar en el Snackbar, o null. */
    val message: LiveData<QueuedMessage?> = userMessages.current.asLiveData()

    /** true si la animación de entrada de Inicio ya se reprodujo en este inicio de la app. */
    val introPlayed: Boolean
        get() = savedStateHandle[KEY_INTRO_PLAYED] ?: false

    /** Navega a [target]. La barra de navegación y el menú usan esta misma función. */
    fun navigateTo(target: NavigationTarget) {
        savedStateHandle[KEY_DESTINATION] = target.destination.name
        savedStateHandle[KEY_SECTION] = target.section.name
        _navigationTarget.value = target
    }

    /**
     * La pantalla llama a esta función después de desplazarse a la sección pedida: la sección vuelve a
     * [ScreenSection.TOP] para que una rotación no repita el desplazamiento.
     */
    fun onSectionShown() {
        val current = _navigationTarget.value ?: return
        if (current.section != ScreenSection.TOP) navigateTo(current.copy(section = ScreenSection.TOP))
    }

    /** Marca la animación de entrada de Inicio como reproducida. */
    fun onIntroPlayed() {
        savedStateHandle[KEY_INTRO_PLAYED] = true
    }

    /** La interfaz llama a esta función después de mostrar el mensaje, para no mostrarlo de nuevo. */
    fun onMessageShown() = userMessages.consume()

    /** Destino guardado en [savedStateHandle]; Inicio si no hay ninguno o no es válido. */
    private fun restoreNavigationTarget(): NavigationTarget {
        val destination = savedStateHandle.get<String>(KEY_DESTINATION)
            ?.let { name -> AppDestination.entries.find { it.name == name } }
            ?: return NavigationTarget(AppDestination.HOME)
        val section = savedStateHandle.get<String>(KEY_SECTION)
            ?.let { name -> ScreenSection.entries.find { it.name == name } }
            ?: ScreenSection.TOP
        return NavigationTarget(destination, section)
    }

    companion object {

        /** Claves del estado guardado. */
        const val KEY_DESTINATION = "navigation_destination"
        const val KEY_SECTION = "navigation_section"
        const val KEY_INTRO_PLAYED = "intro_played"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                AppNavigationViewModel(container.progressTracker, container.userMessages, createSavedStateHandle())
            }
        }
    }
}
