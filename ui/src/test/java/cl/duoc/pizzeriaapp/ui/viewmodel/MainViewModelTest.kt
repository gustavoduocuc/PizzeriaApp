package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.ui.fakes.FakeCustomerRepository
import cl.duoc.pizzeriaapp.ui.fakes.FakeDataInitializer
import cl.duoc.pizzeriaapp.ui.fakes.FakeOrderRepository
import cl.duoc.pizzeriaapp.ui.fakes.customer
import cl.duoc.pizzeriaapp.ui.fakes.observe
import cl.duoc.pizzeriaapp.ui.fakes.snapshot
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation
import cl.duoc.pizzeriaapp.ui.state.LoadingState
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.SummaryCardState
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas de [MainViewModel] con repositorios falsos. */
class MainViewModelTest : ViewModelTestBase() {

    private val customers = FakeCustomerRepository(listOf(customer("Luis Rojas"), customer("Marta Silva"), customer("Pedro Soto")))
    private val orders = FakeOrderRepository(listOf(snapshot(1), snapshot(2), snapshot(3)))
    private val initializer = FakeDataInitializer()
    private val progress = ProgressTracker()
    private val messages = UserMessages()

    private fun viewModel() = MainViewModel(initializer, customers, orders, progress, messages)

    private val loadedCard = SummaryCardState.Content(PizzeriaSummary(3, 3, "Pedro Soto"))

    @Test
    fun `el estado inicial no tiene resumen ni pedidos recientes hasta cargar`() = runTest(dispatcher) {
        val state = viewModel().uiState.observe()
        advanceUntilIdle()
        assertEquals(SummaryCardState.Empty, state.value.card)
        assertEquals(3, state.value.recentOrders.size)
    }

    @Test
    fun `al iniciar pasa de Loading a Content con el resumen derivado`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val state = viewModel.uiState.observe()
        advanceUntilIdle()
        viewModel.onStart()
        advanceUntilIdle()
        val cards = state.values.map { it.card }
        assertEquals(SummaryCardState.Loading(LoadingOperation.LOADING_DATA), cards.first { it is SummaryCardState.Loading })
        assertEquals(loadedCard, state.value.card)
        assertEquals(LoadingState.Idle, progress.loadingState.value)
    }

    @Test
    fun `si la carga falla pasa a Error con el mensaje y el reintento vuelve a Content`() = runTest(dispatcher) {
        initializer.failLoad = true
        val viewModel = viewModel()
        val state = viewModel.uiState.observe()
        viewModel.onStart()
        advanceUntilIdle()
        assertEquals(SummaryCardState.Error, state.value.card)
        assertEquals("Sin conexión", (messages.current.value?.message as UiMessage.Failure).reason)

        initializer.failLoad = false
        viewModel.onRetryClicked()
        advanceUntilIdle()
        assertEquals(
            SummaryCardState.Loading(LoadingOperation.GENERATING_SUMMARY),
            state.values.last { it.card is SummaryCardState.Loading }.card
        )
        assertEquals(loadedCard, state.value.card)
    }

    @Test
    fun `el resumen y los pedidos recientes se actualizan cuando el repositorio emite`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val state = viewModel.uiState.observe()
        viewModel.onStart()
        advanceUntilIdle()

        customers.state.value = customers.state.value + customer("Ana Pérez")
        orders.state.value = orders.state.value + snapshot(4)
        advanceUntilIdle()

        assertEquals(SummaryCardState.Content(PizzeriaSummary(4, 4, "Ana Pérez")), state.value.card)
        assertEquals(listOf(4, 3, 2, 1), state.value.recentOrders.map { it.id })
    }

    @Test
    fun `solo se muestran los 5 pedidos más recientes, del más nuevo al más antiguo`() = runTest(dispatcher) {
        orders.state.value = (1..7).map { snapshot(it) }
        val state = viewModel().uiState.observe()
        advanceUntilIdle()
        assertEquals(listOf(7, 6, 5, 4, 3), state.value.recentOrders.map { it.id })
    }

    @Test
    fun `onStart se ejecuta una sola vez`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onStart()
        advanceUntilIdle()
        viewModel.onStart()
        advanceUntilIdle()
        assertEquals(1, initializer.loadCalls)
    }

    @Test
    fun `dos actualizaciones seguidas se ejecutan una sola vez`() = runTest(dispatcher) {
        initializer.delayMillis = 100
        val viewModel = viewModel()
        viewModel.onRefreshClicked()
        viewModel.onRefreshClicked()
        assertEquals(LoadingState.Loading(LoadingOperation.GENERATING_SUMMARY), progress.loadingState.value)
        advanceUntilIdle()
        assertEquals(1, initializer.refreshCalls)
        assertEquals(LoadingState.Idle, progress.loadingState.value)
    }
}
