package cl.duoc.pizzeriaapp.ui.state

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

/** Pruebas de [ProgressTracker] y [UserMessages]. */
@OptIn(ExperimentalCoroutinesApi::class)
class ProgressTrackerTest {

    private val dispatcher = StandardTestDispatcher()
    private val scope = CoroutineScope(dispatcher)
    private val tracker = ProgressTracker()

    @Test
    fun `una operacion publica Loading y al terminar vuelve a Idle`() = runTest(dispatcher) {
        tracker.launch(scope, LoadingOperation.REGISTERING_CUSTOMER) { delay(100) }
        assertEquals(LoadingState.Loading(LoadingOperation.REGISTERING_CUSTOMER), tracker.loadingState.value)
        assertEquals(setOf(LoadingOperation.REGISTERING_CUSTOMER), tracker.activeOperations.value)
        advanceUntilIdle()
        assertEquals(LoadingState.Idle, tracker.loadingState.value)
        assertEquals(emptySet<LoadingOperation>(), tracker.activeOperations.value)
    }

    @Test
    fun `con operaciones concurrentes se muestra la ultima y luego la anterior`() = runTest(dispatcher) {
        tracker.launch(scope, LoadingOperation.GENERATING_SUMMARY) { delay(1200) }
        tracker.launch(scope, LoadingOperation.REGISTERING_CUSTOMER) { delay(600) }
        assertEquals(LoadingState.Loading(LoadingOperation.REGISTERING_CUSTOMER), tracker.loadingState.value)

        advanceTimeBy(700)
        runCurrent()
        assertEquals(LoadingState.Loading(LoadingOperation.GENERATING_SUMMARY), tracker.loadingState.value)

        advanceUntilIdle()
        assertEquals(LoadingState.Idle, tracker.loadingState.value)
    }

    @Test
    fun `una operacion repetida mientras sigue en curso se ignora`() = runTest(dispatcher) {
        var runs = 0
        assertNotNull(tracker.launch(scope, LoadingOperation.PROCESSING_ORDER) { runs++; delay(100) })
        assertNull(tracker.launch(scope, LoadingOperation.PROCESSING_ORDER) { runs++ })
        advanceUntilIdle()
        assertEquals(1, runs)
        // Terminada la primera, se puede volver a iniciar.
        assertNotNull(tracker.launch(scope, LoadingOperation.PROCESSING_ORDER) { runs++ })
        advanceUntilIdle()
        assertEquals(2, runs)
    }

    @Test
    fun `un error inesperado se notifica y el estado vuelve a Idle`() = runTest(dispatcher) {
        var failure: Exception? = null
        tracker.launch(scope, LoadingOperation.LOADING_DATA, onFailure = { failure = it }) { throw IOException("Sin conexión") }
        advanceUntilIdle()
        assertEquals("Sin conexión", failure?.message)
        assertEquals(LoadingState.Idle, tracker.loadingState.value)
    }

    @Test
    fun `los mensajes se muestran en orden y uno consumido no vuelve`() {
        val messages = UserMessages()
        assertNull(messages.current.value)
        messages.show(UiMessage.ProductAdded("Hawaiana"))
        messages.show(UiMessage.ProductAdded("Hawaiana"))
        assertEquals(UiMessage.ProductAdded("Hawaiana"), messages.current.value?.message)
        val first = messages.current.value
        messages.consume()
        // Igual que el anterior pero distinto mensaje de la cola: se muestra otra vez.
        assertEquals(UiMessage.ProductAdded("Hawaiana"), messages.current.value?.message)
        assertEquals(false, messages.current.value == first)
        messages.consume()
        assertNull(messages.current.value)
    }
}
