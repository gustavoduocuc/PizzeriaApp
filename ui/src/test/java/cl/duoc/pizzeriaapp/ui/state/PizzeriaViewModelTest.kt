package cl.duoc.pizzeriaapp.ui.state

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import cl.duoc.pizzeriaapp.data.repository.PizzeriaRepository
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.data.cart.CartLine
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

/** Pruebas del estado observable de la pizzería. */
@OptIn(ExperimentalCoroutinesApi::class)
class PizzeriaViewModelTest {

    /** Ejecuta las tareas de LiveData en el mismo hilo de la prueba. */
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val dispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** ViewModel cuyo repositorio usa el mismo planificador que la prueba. */
    private fun viewModel() = PizzeriaViewModel(PizzeriaRepository(dispatcher))

    @Test
    fun `al crearse carga el resumen inicial`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        assertEquals(PizzeriaSummary(3, 3, "Pedro Soto"), viewModel.summary.value)
        assertEquals(3, viewModel.customers.value?.size)
        assertEquals(6, viewModel.products.value?.size)
        assertEquals(3, viewModel.orders.value?.size)
    }

    @Test
    fun `registrar un cliente actualiza el resumen y publica el mensaje`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        viewModel.registerCustomer("Ana Pérez", "Av. Siempre Viva 742", "569123456789", "ana@mail.com")
        advanceUntilIdle()
        assertEquals(PizzeriaSummary(4, 3, "Ana Pérez"), viewModel.summary.value)
        assertEquals("Ana Pérez", viewModel.customers.value?.last()?.name)
        assertEquals("Cliente registrado: Ana Pérez", viewModel.message.value)
    }

    @Test
    fun `un duplicado publica el error y el mensaje se consume una vez`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        viewModel.registerCustomer("luis rojas", "Otra calle", "569111111111", "LUIS@mail.com")
        advanceUntilIdle()
        assertEquals("Cliente ya registrado: Luis Rojas", viewModel.message.value)
        assertEquals(PizzeriaSummary(3, 3, "Pedro Soto"), viewModel.summary.value)
        viewModel.onMessageShown()
        assertNull(viewModel.message.value)
    }

    @Test
    fun `el carrito agrupa productos y rechaza cantidades fuera de rango`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        val pepperoni = viewModel.products.value!!.first { it.name == "Pepperoni" }
        viewModel.addToCart(pepperoni, 2)
        viewModel.addToCart(pepperoni, 3)
        assertEquals(listOf(CartLine(pepperoni, 5)), viewModel.cart.value?.lines)
        viewModel.addToCart(pepperoni, 96)
        assertEquals(QUANTITY_ERROR_MESSAGE, viewModel.message.value)
        assertEquals(5, viewModel.cart.value?.lines?.single()?.quantity)
        viewModel.removeFromCart(pepperoni)
        assertTrue(viewModel.cart.value!!.isEmpty)
    }

    @Test
    fun `crear un pedido aumenta el total, vacía el carrito y llama a onSuccess`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        val luis = viewModel.customers.value!!.first { it.name == "Luis Rojas" }
        val products = viewModel.products.value!!
        viewModel.addToCart(products.first { it.name == "Pepperoni" }, 2)
        viewModel.addToCart(products.first { it.name == "Bebida 1.5L" }, 1)
        var succeeded = false
        viewModel.createOrder(luis, LocalDate.of(2026, 11, 20), "Sin cebolla") { succeeded = true }
        advanceUntilIdle()
        assertTrue(succeeded)
        assertEquals(4, viewModel.summary.value?.totalOrders)
        assertTrue(viewModel.cart.value!!.isEmpty)
        val order = viewModel.orders.value!!.last()
        assertEquals("Pepperoni x2, Bebida 1.5L x1", order.products)
        assertEquals("Pedido #${order.id} creado", viewModel.message.value)
    }

    @Test
    fun `sin stock no se crea el pedido y el carrito se conserva`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        val luis = viewModel.customers.value!!.first { it.name == "Luis Rojas" }
        viewModel.addToCart(viewModel.products.value!!.first { it.name == "Pepperoni" }, 11)
        var succeeded = false
        viewModel.createOrder(luis, LocalDate.of(2026, 11, 20), null) { succeeded = true }
        advanceUntilIdle()
        assertFalse(succeeded)
        assertEquals("No hay ingredientes suficientes: queso (faltan 2), pepperoni (faltan 12)", viewModel.message.value)
        assertEquals(3, viewModel.summary.value?.totalOrders)
        assertEquals(11, viewModel.cart.value?.lines?.single()?.quantity)
    }

    @Test
    fun `onSuccess no se llama si el registro falla`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        var succeeded = false
        viewModel.registerCustomer("Luis Rojas", "Av. Central 100", "569444444444", "luis@mail.com") { succeeded = true }
        advanceUntilIdle()
        assertFalse(succeeded)
    }
}
