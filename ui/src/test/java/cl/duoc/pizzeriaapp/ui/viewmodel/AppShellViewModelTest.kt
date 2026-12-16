package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import cl.duoc.pizzeriaapp.ui.fakes.FakeDataInitializer
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.ui.viewmodel.AppShellViewModel.Companion.KEY_INTRO_PLAYED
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

/** Pruebas de [AppShellViewModel]: animación de entrada, progreso global y mensajes. */
class AppShellViewModelTest : ViewModelTestBase() {

    private val progress = ProgressTracker()
    private val messages = UserMessages()
    private val initializer = FakeDataInitializer()

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) = AppShellViewModel(progress, messages, initializer, handle)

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

    @Test
    fun `ensureDataLoaded carga los datos iniciales una sola vez`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.ensureDataLoaded()
        viewModel.ensureDataLoaded()
        advanceUntilIdle()
        assertEquals(1, initializer.loadCalls)
    }

    @Test
    fun `si la carga inicial falla se muestra el mensaje de error`() = runTest(dispatcher) {
        initializer.failLoad = true
        val message = viewModel().apply { ensureDataLoaded() }.message.observe()
        advanceUntilIdle()
        assertTrue(message.value != null)
    }

    @Test
    fun `reintentar vuelve a cargar y limpia el error`() = runTest(dispatcher) {
        initializer.failLoad = true
        val viewModel = viewModel()
        val error = viewModel.loadError.observe()
        viewModel.ensureDataLoaded()
        advanceUntilIdle()
        assertTrue(error.value != null)

        initializer.failLoad = false
        viewModel.retryLoad()
        advanceUntilIdle()
        assertEquals(null, error.value)
        assertEquals(2, initializer.loadCalls)
    }
}
