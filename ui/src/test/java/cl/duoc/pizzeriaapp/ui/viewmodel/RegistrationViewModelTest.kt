package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.repository.ProductListing
import cl.duoc.pizzeriaapp.ui.fakes.FakeCustomerRepository
import cl.duoc.pizzeriaapp.ui.fakes.FakeOrderRepository
import cl.duoc.pizzeriaapp.ui.fakes.FakeProductRepository
import cl.duoc.pizzeriaapp.ui.fakes.customer
import cl.duoc.pizzeriaapp.ui.fakes.observe
import cl.duoc.pizzeriaapp.ui.fakes.snapshot
import cl.duoc.pizzeriaapp.ui.state.CustomerFormUiState
import cl.duoc.pizzeriaapp.ui.state.LoadingState
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/** Pruebas de [RegistrationViewModel] con repositorios falsos. */
class RegistrationViewModelTest : ViewModelTestBase() {

    private val pepperoni = Pizza("Pepperoni", 8990.0, emptyMap())
    private val customers = FakeCustomerRepository(listOf(customer("Luis Rojas", "luis@mail.com")))
    private val products = FakeProductRepository(listOf(ProductListing(pepperoni, false, null)))
    private val orders = FakeOrderRepository(listOf(snapshot(1)))
    private val progress = ProgressTracker()
    private val messages = UserMessages()

    private fun viewModel() = RegistrationViewModel(customers, products, orders, progress, messages)

    private fun RegistrationViewModel.fillCustomer(name: String = "Ana Pérez", phone: String = "569123456789") {
        onNameChanged(name)
        onAddressChanged("Av. Siempre Viva 742")
        onPhoneChanged(phone)
        onEmailChanged("ana@mail.com")
    }

    /** Elige el cliente y el producto, y agrega [quantity] unidades al carrito. */
    private fun RegistrationViewModel.addToCart(quantity: String = "2") {
        onCustomerSelected(0)
        onProductSelected(0)
        onQuantityChanged(quantity)
        onAddToCartClicked()
    }

    @Test
    fun `un formulario de cliente invalido no llama al repositorio`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.fillCustomer(phone = "12345")
        viewModel.onRegisterClicked()
        advanceUntilIdle()
        assertEquals(0, customers.registerCalls)
    }

    @Test
    fun `un registro exitoso emite el mensaje una sola vez y limpia el formulario`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val form = viewModel.customerForm.observe()
        val list = viewModel.customers.observe()
        viewModel.fillCustomer()
        viewModel.onRegisterClicked()
        advanceUntilIdle()

        assertEquals(2, list.value.size)
        assertEquals(CustomerFormUiState(), form.value)
        assertEquals(UiMessage.CustomerRegistered("Ana Pérez"), messages.current.value?.message)
        messages.consume()
        assertNull(messages.current.value)
    }

    @Test
    fun `un cliente duplicado emite el error y conserva el formulario`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val form = viewModel.customerForm.observe()
        viewModel.fillCustomer(name = "Luis Rojas")
        viewModel.onEmailChanged("luis@mail.com")
        viewModel.onRegisterClicked()
        advanceUntilIdle()
        assertEquals(UiMessage.Failure("Cliente ya registrado: Luis Rojas"), messages.current.value?.message)
        assertEquals("Luis Rojas", form.value.name)
    }

    @Test
    fun `una excepcion inesperada emite un fallo y deja el formulario libre`() = runTest(dispatcher) {
        customers.failure = IOException("Sin conexión")
        val viewModel = viewModel()
        val form = viewModel.customerForm.observe()
        viewModel.fillCustomer()
        viewModel.onRegisterClicked()
        advanceUntilIdle()
        assertEquals(UiMessage.Failure("Sin conexión"), messages.current.value?.message)
        assertFalse(form.value.busy)
        assertEquals(LoadingState.Idle, progress.loadingState.value)
    }

    @Test
    fun `el formulario esta ocupado mientras se registra`() = runTest(dispatcher) {
        customers.delayMillis = 100
        val viewModel = viewModel()
        val form = viewModel.customerForm.observe()
        viewModel.fillCustomer()
        viewModel.onRegisterClicked()
        advanceTimeBy(50)
        assertTrue(form.value.busy)
        advanceUntilIdle()
        assertTrue(form.values.any { it.busy })
        assertFalse(form.value.busy)
    }

    @Test
    fun `el carrito agrupa productos, calcula la vista previa y rechaza cantidades fuera de rango`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val form = viewModel.orderForm.observe()
        advanceUntilIdle()
        assertNull(form.value.totals)

        viewModel.addToCart("2")
        viewModel.onQuantityChanged("3")
        viewModel.onAddToCartClicked()
        advanceUntilIdle()
        assertEquals(5, form.value.cart.lines.single().quantity)
        assertNotNull(form.value.totals)

        viewModel.onQuantityChanged("96")
        viewModel.onAddToCartClicked()
        advanceUntilIdle()
        assertEquals(UiMessage.Failure(QUANTITY_ERROR_MESSAGE), messages.current.value?.message)
        assertEquals(5, form.value.cart.lines.single().quantity)

        viewModel.onRemoveFromCartClicked(pepperoni)
        advanceUntilIdle()
        assertTrue(form.value.cart.isEmpty)
        assertNull(form.value.totals)
    }

    @Test
    fun `crear un pedido vacia el carrito y las notas y emite el mensaje`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val form = viewModel.orderForm.observe()
        val list = viewModel.orders.observe()
        viewModel.onNotesChanged("Sin cebolla")
        viewModel.addToCart()
        advanceUntilIdle()
        assertTrue(form.value.canConfirm)

        viewModel.onConfirmOrderClicked()
        advanceUntilIdle()
        assertEquals(2, list.value.size)
        assertEquals(listOf(pepperoni, pepperoni), orders.lastProducts)
        assertTrue(form.value.cart.isEmpty)
        assertEquals("", form.value.notes)
        assertEquals(UiMessage.OrderCreated(2), messages.current.value?.message)
    }

    @Test
    fun `sin stock no se crea el pedido y el carrito se conserva`() = runTest(dispatcher) {
        orders.nextCreateResult = OperationResult.Failure("No hay ingredientes suficientes: queso (faltan 2)")
        val viewModel = viewModel()
        val form = viewModel.orderForm.observe()
        viewModel.addToCart("11")
        advanceUntilIdle()
        viewModel.onConfirmOrderClicked()
        advanceUntilIdle()
        assertEquals(UiMessage.Failure("No hay ingredientes suficientes: queso (faltan 2)"), messages.current.value?.message)
        assertEquals(11, form.value.cart.lines.single().quantity)
        assertEquals(1, orders.state.value.size)
    }

    @Test
    fun `un pedido sin cliente o sin carrito no llama al repositorio`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onConfirmOrderClicked()
        viewModel.onProductSelected(0)
        viewModel.onAddToCartClicked()
        viewModel.onConfirmOrderClicked()
        advanceUntilIdle()
        assertEquals(0, orders.createCalls)
    }

    @Test
    fun `confirmar o registrar dos veces seguidas no crea duplicados`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val form = viewModel.orderForm.observe()
        viewModel.addToCart()
        advanceUntilIdle()
        assertTrue(form.value.canConfirm)

        viewModel.onConfirmOrderClicked()
        viewModel.onConfirmOrderClicked()
        viewModel.fillCustomer()
        viewModel.onRegisterClicked()
        viewModel.onRegisterClicked()
        advanceUntilIdle()

        assertEquals(1, orders.createCalls)
        assertEquals(1, customers.registerCalls)
    }

    @Test
    fun `los pedidos se emiten del mas reciente al mas antiguo`() = runTest(dispatcher) {
        orders.state.value = listOf(snapshot(1), snapshot(2), snapshot(3))
        val list = viewModel().orders.observe()
        advanceUntilIdle()
        assertEquals(listOf(3, 2, 1), list.value.map { it.id })
    }

    @Test
    fun `avanzar el estado de un pedido emite el mensaje con el estado nuevo`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val list = viewModel.orders.observe()
        viewModel.onAdvanceStatusClicked(1)
        advanceUntilIdle()
        assertEquals(OrderStatus.READY, list.value.single().status)
        assertEquals(UiMessage.OrderAdvanced(1, OrderStatus.READY), messages.current.value?.message)
    }

    @Test
    fun `cancelar un pedido emite el mensaje y lo deja cancelado`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val list = viewModel.orders.observe()
        viewModel.onCancelClicked(1)
        advanceUntilIdle()
        assertEquals(OrderStatus.CANCELLED, list.value.single().status)
        assertEquals(UiMessage.OrderCancelled(1), messages.current.value?.message)
    }

    @Test
    fun `cancelar un pedido inexistente informa el error del Model`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onCancelClicked(99)
        advanceUntilIdle()
        assertEquals(UiMessage.Failure("Pedido no encontrado: #99"), messages.current.value?.message)
    }
}
