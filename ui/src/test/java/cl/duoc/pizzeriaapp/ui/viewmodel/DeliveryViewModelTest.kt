package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import cl.duoc.pizzeriaapp.ui.fakes.FakeDeliveryRepository
import cl.duoc.pizzeriaapp.ui.fakes.FakeOrderRepository
import cl.duoc.pizzeriaapp.ui.fakes.observe
import cl.duoc.pizzeriaapp.ui.fakes.snapshot
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas de [DeliveryViewModel] con repositorios falsos. */
class DeliveryViewModelTest : ViewModelTestBase() {

    private val onTheWay = snapshot(3, OrderStatus.ON_THE_WAY)
    private val people = listOf(
        DeliveryStatus("Carlos", "+56 (911) 111-1111", 5.0, true, null),
        DeliveryStatus("Valentina", "+56 (922) 222-2222", 2.0, false, onTheWay)
    )
    private val delivery = FakeDeliveryRepository(people)
    private val orders = FakeOrderRepository(listOf(onTheWay))
    private val messages = UserMessages()

    private fun viewModel() = DeliveryViewModel(delivery, orders, ProgressTracker(), messages)

    @Test
    fun `expone los repartidores del repositorio y sus cambios`() = runTest(dispatcher) {
        val list = viewModel().deliveryPeople.observe()
        advanceUntilIdle()
        assertEquals(people, list.value)
        delivery.state.value = people.take(1)
        advanceUntilIdle()
        assertEquals(1, list.value.size)
    }

    @Test
    fun `confirmar la entrega marca el pedido y emite el mensaje`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val busy = viewModel.busy.observe()
        viewModel.onConfirmDeliveryClicked(3)
        advanceUntilIdle()
        assertEquals(OrderStatus.DELIVERED, orders.state.value.single().status)
        assertEquals(UiMessage.OrderDelivered(3), messages.current.value?.message)
        assertEquals(false, busy.value)
    }

    @Test
    fun `confirmar un pedido inexistente informa el error del Model`() = runTest(dispatcher) {
        viewModel().onConfirmDeliveryClicked(99)
        advanceUntilIdle()
        assertEquals(UiMessage.Failure("Pedido no encontrado: #99"), messages.current.value?.message)
    }
}
