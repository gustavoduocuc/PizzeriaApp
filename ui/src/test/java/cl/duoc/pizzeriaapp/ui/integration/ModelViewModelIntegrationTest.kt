package cl.duoc.pizzeriaapp.ui.integration

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.data.repository.inmemory.createInMemoryRepositories
import cl.duoc.pizzeriaapp.ui.fakes.observe
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.SummaryCardState
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.ui.viewmodel.CatalogViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.MainViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.RegistrationViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.ViewModelTestBase
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Integración Model ↔ ViewModel: repositorios en memoria reales (sin latencia) y ViewModels reales, que
 * comparten repositorios, progreso y mensajes igual que con `AppContainer`. Los ids de pedido salen de un
 * generador global, así que las pruebas no dependen de su valor absoluto.
 */
class ModelViewModelIntegrationTest : ViewModelTestBase() {

    // Se crean al usarse (después de que ViewModelTestBase fija Dispatchers.Main).
    private val repositories by lazy { createInMemoryRepositories(dispatcher = dispatcher) }
    private val progress = ProgressTracker()
    private val messages = UserMessages()

    private val main by lazy {
        MainViewModel(repositories.initializer, repositories.customers, repositories.orders, progress, messages)
    }
    private val registration by lazy {
        RegistrationViewModel(repositories.customers, repositories.products, repositories.orders, progress, messages)
    }
    private val catalog by lazy { CatalogViewModel(repositories.products, progress, messages) }

    /** Inicia Inicio (carga los datos de ejemplo) y deja el estado de las tres pantallas observado. */
    private fun TestScope.start() {
        main.onStart()
        advanceUntilIdle()
    }

    private fun summary(card: SummaryCardState) = (card as SummaryCardState.Content).summary

    private fun RegistrationViewModel.registerAna() {
        onNameChanged("Ana Pérez")
        onAddressChanged("Av. Siempre Viva 742")
        onPhoneChanged("569123456789")
        onEmailChanged("ana@mail.com")
        onRegisterClicked()
    }

    /** Elige al primer cliente y agrega [quantity] unidades del producto [name] al carrito. */
    private fun RegistrationViewModel.addToCart(productNames: List<String>, name: String, quantity: Int) {
        onCustomerSelected(0)
        onProductSelected(productNames.indexOf(name))
        onQuantityChanged(quantity.toString())
        onAddToCartClicked()
    }

    @Test
    fun `registrar un cliente actualiza el resumen de Inicio con el nuevo ultimo cliente`() = runTest(dispatcher) {
        val state = main.uiState.observe()
        start()
        assertEquals(PizzeriaSummary(3, 3, "Pedro Soto"), summary(state.value.card))

        registration.registerAna()
        advanceUntilIdle()

        assertEquals(PizzeriaSummary(4, 3, "Ana Pérez"), summary(state.value.card))
        assertEquals(UiMessage.CustomerRegistered("Ana Pérez"), messages.current.value?.message)
    }

    @Test
    fun `un producto agregado en el catalogo aparece en Pedidos y se puede usar en un pedido`() = runTest(dispatcher) {
        val products = registration.products.observe()
        val orders = registration.orders.observe()
        val form = registration.orderForm.observe()
        start()

        catalog.onCategorySelected(ProductCategory.PIZZA)
        catalog.onNameChanged("Hawaiana")
        catalog.onPriceChanged("9490")
        catalog.onAddClicked()
        advanceUntilIdle()
        val names = products.value.map { it.name }
        assertTrue("Hawaiana" in names)

        val before = orders.value.size
        registration.addToCart(names, "Hawaiana", 2)
        advanceUntilIdle()
        assertEquals(2, form.value.cart.lines.single().quantity)
        registration.onConfirmOrderClicked()
        advanceUntilIdle()

        assertEquals(before + 1, orders.value.size)
        assertEquals("Hawaiana x2", orders.value.first().products)
    }

    @Test
    fun `crear un pedido suma un pedido en Inicio y consume stock del siguiente`() = runTest(dispatcher) {
        val state = main.uiState.observe()
        val products = registration.products.observe()
        val orders = registration.orders.observe()
        start()
        val names = products.value.map { it.name }

        // 4 Pepperoni consumen 8 de los 10 de "pepperoni": quedan 2, suficientes para una sola pizza más.
        registration.addToCart(names, "Pepperoni", 4)
        advanceUntilIdle()
        registration.onConfirmOrderClicked()
        advanceUntilIdle()
        assertEquals(4, summary(state.value.card).totalOrders)
        assertEquals(4, orders.value.size)
        // La cola entrega primero el mensaje del pedido creado; se consume para ver el siguiente.
        assertEquals(UiMessage.OrderCreated(orders.value.first().id), messages.current.value?.message)
        messages.consume()

        registration.addToCart(names, "Pepperoni", 2)
        advanceUntilIdle()
        registration.onConfirmOrderClicked()
        advanceUntilIdle()
        assertEquals(4, orders.value.size)
        assertTrue((messages.current.value?.message as UiMessage.Failure).reason.startsWith("No hay ingredientes suficientes"))
    }

    @Test
    fun `sin stock suficiente nada cambia y el stock queda intacto para un pedido menor`() = runTest(dispatcher) {
        val state = main.uiState.observe()
        val products = registration.products.observe()
        val orders = registration.orders.observe()
        val form = registration.orderForm.observe()
        start()
        val names = products.value.map { it.name }
        val summaryBefore = summary(state.value.card)

        registration.addToCart(names, "Pepperoni", 11)
        advanceUntilIdle()
        registration.onConfirmOrderClicked()
        advanceUntilIdle()

        assertEquals(3, orders.value.size)
        assertEquals(summaryBefore, summary(state.value.card))
        assertTrue((messages.current.value?.message as UiMessage.Failure).reason.startsWith("No hay ingredientes suficientes"))
        assertEquals(11, form.value.cart.lines.single().quantity)

        // El stock no se tocó: 5 Pepperoni (los 10 de "pepperoni") todavía caben.
        registration.onQuantityChanged("5")
        registration.onRemoveFromCartClicked(form.value.cart.lines.single().product)
        advanceUntilIdle()
        registration.addToCart(names, "Pepperoni", 5)
        advanceUntilIdle()
        registration.onConfirmOrderClicked()
        advanceUntilIdle()
        assertEquals(4, orders.value.size)
    }

    @Test
    fun `avanzar el estado de un pedido se refleja en Pedidos y en los ultimos pedidos de Inicio`() = runTest(dispatcher) {
        val state = main.uiState.observe()
        val orders = registration.orders.observe()
        start()
        val order = orders.value.first { it.status == OrderStatus.IN_PREPARATION }

        registration.onAdvanceStatusClicked(order.id)
        advanceUntilIdle()

        assertEquals(OrderStatus.READY, orders.value.first { it.id == order.id }.status)
        assertEquals(OrderStatus.READY, state.value.recentOrders.first { it.id == order.id }.status)
        assertEquals(UiMessage.OrderAdvanced(order.id, OrderStatus.READY), messages.current.value?.message)
    }

    @Test
    fun `un cliente nuevo puede hacer un pedido con dos productos distintos`() = runTest(dispatcher) {
        val state = main.uiState.observe()
        val products = registration.products.observe()
        val customers = registration.customers.observe()
        val orders = registration.orders.observe()
        val form = registration.orderForm.observe()
        start()
        registration.registerAna()
        advanceUntilIdle()
        messages.consume()
        val names = products.value.map { it.name }

        registration.onCustomerSelected(customers.value.indexOfFirst { it.name == "Ana Pérez" })
        for (name in listOf("Bebida 1.5L", "Vegetariana")) {
            registration.onProductSelected(names.indexOf(name))
            registration.onAddToCartClicked()
            advanceUntilIdle()
        }
        assertEquals(2, form.value.cart.lines.size)
        registration.onConfirmOrderClicked()
        advanceUntilIdle()

        assertEquals(UiMessage.OrderCreated(orders.value.first().id), messages.current.value?.message)
        assertEquals(PizzeriaSummary(4, 4, "Ana Pérez"), summary(state.value.card))
    }
}
