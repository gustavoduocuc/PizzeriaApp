package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.NavigationTarget
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.ui.viewmodel.AppNavigationViewModel.Companion.KEY_DESTINATION
import cl.duoc.pizzeriaapp.ui.viewmodel.AppNavigationViewModel.Companion.KEY_INTRO_PLAYED
import cl.duoc.pizzeriaapp.ui.viewmodel.AppNavigationViewModel.Companion.KEY_SECTION
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import cl.duoc.pizzeriaapp.ui.fakes.observe
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation
import cl.duoc.pizzeriaapp.ui.state.LoadingState
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import kotlinx.coroutines.CoroutineScope

/** Pruebas de [AppNavigationViewModel]: navegación, sección, animación de entrada y restauración desde SavedStateHandle. */
class AppNavigationViewModelTest : ViewModelTestBase() {

    private val progress = ProgressTracker()
    private val messages = UserMessages()

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) = AppNavigationViewModel(progress, messages, handle)

    @Test
    fun `sin estado guardado abre en Inicio`() {
        assertEquals(NavigationTarget(AppDestination.HOME), viewModel().navigationTarget.value)
    }

    @Test
    fun `navigateTo actualiza el destino y lo guarda en el handle`() {
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle)
        viewModel.navigateTo(NavigationTarget(AppDestination.ORDERS, ScreenSection.FORM))
        assertEquals(NavigationTarget(AppDestination.ORDERS, ScreenSection.FORM), viewModel.navigationTarget.value)
        assertEquals("ORDERS", handle.get<String>(KEY_DESTINATION))
        assertEquals("FORM", handle.get<String>(KEY_SECTION))
    }

    @Test
    fun `restaura el destino guardado`() {
        val handle = SavedStateHandle(mapOf(KEY_DESTINATION to "ORDERS", KEY_SECTION to "LIST"))
        assertEquals(NavigationTarget(AppDestination.ORDERS, ScreenSection.LIST), viewModel(handle).navigationTarget.value)
    }

    @Test
    fun `un viewModel recreado con el mismo handle conserva el destino`() {
        val handle = SavedStateHandle()
        viewModel(handle).navigateTo(NavigationTarget(AppDestination.CONCEPTS))
        assertEquals(NavigationTarget(AppDestination.CONCEPTS), viewModel(handle).navigationTarget.value)
    }

    @Test
    fun `un destino guardado invalido vuelve a Inicio`() {
        val handle = SavedStateHandle(mapOf(KEY_DESTINATION to "SETTINGS", KEY_SECTION to "LIST"))
        assertEquals(NavigationTarget(AppDestination.HOME), viewModel(handle).navigationTarget.value)
    }

    @Test
    fun `una seccion guardada invalida vuelve al inicio de la pantalla`() {
        val handle = SavedStateHandle(mapOf(KEY_DESTINATION to "CUSTOMERS", KEY_SECTION to "FOOTER"))
        assertEquals(NavigationTarget(AppDestination.CUSTOMERS), viewModel(handle).navigationTarget.value)
    }

    @Test
    fun `onSectionShown conserva la pantalla y deja la seccion en TOP`() {
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle)
        viewModel.navigateTo(NavigationTarget(AppDestination.CUSTOMERS, ScreenSection.LIST))
        viewModel.onSectionShown()
        assertEquals(NavigationTarget(AppDestination.CUSTOMERS), viewModel.navigationTarget.value)
        assertEquals("TOP", handle.get<String>(KEY_SECTION))
    }

    @Test
    fun `la animacion de entrada se marca una vez y se restaura`() {
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle)
        assertFalse(viewModel.introPlayed)
        viewModel.onIntroPlayed()
        assertTrue(viewModel.introPlayed)
        assertTrue(viewModel(SavedStateHandle(mapOf(KEY_INTRO_PLAYED to true))).introPlayed)
    }

    @Test
    fun `expone el progreso global y los mensajes del contenedor`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val loading = viewModel.loadingState.observe()
        val message = viewModel.message.observe()
        advanceUntilIdle()
        assertEquals(LoadingState.Idle, loading.value)

        progress.launch(CoroutineScope(dispatcher), LoadingOperation.PROCESSING_ORDER) { kotlinx.coroutines.delay(100) }
        advanceTimeBy(50)
        assertEquals(LoadingState.Loading(LoadingOperation.PROCESSING_ORDER), loading.value)
        advanceUntilIdle()
        assertEquals(LoadingState.Idle, loading.value)

        messages.show(UiMessage.OrderCreated(5))
        advanceUntilIdle()
        assertEquals(UiMessage.OrderCreated(5), message.value?.message)
        viewModel.onMessageShown()
        advanceUntilIdle()
        assertEquals(null, message.value)
    }
}
