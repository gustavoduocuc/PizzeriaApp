package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.ui.fakes.FakeDataInitializer
import cl.duoc.pizzeriaapp.ui.fakes.FakeOrderRepository
import cl.duoc.pizzeriaapp.ui.fakes.observe
import cl.duoc.pizzeriaapp.ui.fakes.snapshot
import cl.duoc.pizzeriaapp.ui.state.OrderDetailUiState
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas de [OrderDetailViewModel]: cargando, encontrado y "no encontrado". */
class OrderDetailViewModelTest : ViewModelTestBase() {

    private val orders = FakeOrderRepository(listOf(snapshot(1), snapshot(2, OrderStatus.READY)))
    private val initializer = FakeDataInitializer()
    private val messages = UserMessages()

    private fun viewModel(orderId: Int?) = OrderDetailViewModel(orderId, orders, initializer, messages)

    @Test
    fun `un pedido existente se muestra con sus datos`() = runTest(dispatcher) {
        val state = viewModel(2).state.observe()
        advanceUntilIdle()
        assertEquals(OrderDetailUiState.Found(snapshot(2, OrderStatus.READY)), state.value)
    }

    @Test
    fun `un id inexistente es no encontrado solo cuando terminó la carga`() = runTest(dispatcher) {
        initializer.delayMillis = 1_000
        val state = viewModel(99).state.observe()
        advanceTimeBy(500)
        assertEquals(OrderDetailUiState.Loading, state.value)
        advanceUntilIdle()
        assertEquals(OrderDetailUiState.NotFound, state.value)
    }

    @Test
    fun `sin id valido es no encontrado`() = runTest(dispatcher) {
        val state = viewModel(null).state.observe()
        advanceUntilIdle()
        assertEquals(OrderDetailUiState.NotFound, state.value)
    }

    @Test
    fun `el detalle se actualiza cuando cambia el pedido`() = runTest(dispatcher) {
        val state = viewModel(1).state.observe()
        advanceUntilIdle()
        orders.advanceStatus(1)
        advanceUntilIdle()
        assertEquals(OrderStatus.READY, (state.value as OrderDetailUiState.Found).order.status)
    }

    @Test
    fun `la carga inicial se pide una vez y un fallo se informa`() = runTest(dispatcher) {
        initializer.failLoad = true
        val state = viewModel(1).state.observe()
        advanceUntilIdle()
        assertEquals(1, initializer.loadCalls)
        assertEquals(OrderDetailUiState.Found(snapshot(1)), state.value)
        assertEquals(UiMessage.Failure("Sin conexión"), messages.current.value?.message)
    }

    @Test
    fun `avisar que no hay app emite el mensaje`() = runTest(dispatcher) {
        viewModel(1).onNoAppAvailable()
        assertEquals(UiMessage.NoAppAvailable, messages.current.value?.message)
    }
}
