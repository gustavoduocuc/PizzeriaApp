package cl.duoc.pizzeriaapp.ui.state

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import cl.duoc.pizzeriaapp.data.repository.PizzeriaRepository
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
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
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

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
}
