package cl.duoc.pizzeriaapp.ui.state

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.repository.CustomerRepository
import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.data.repository.inmemory.InMemoryRepositories
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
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
import java.io.IOException

/** Pruebas del indicador de fallo del resumen ([PizzeriaViewModel.summaryFailed]) y del reintento. */
@OptIn(ExperimentalCoroutinesApi::class)
class SummaryErrorTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val dispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    /**
     * Dobles que fallan mientras [failLoad] (carga inicial) o [failSummary] (lectura de los clientes para el
     * resumen) sean true; el resto delega en los repositorios reales.
     */
    private class Flaky(private val real: InMemoryRepositories) {
        var failLoad = true
        var failSummary = false

        val initializer = object : DataInitializer {
            override suspend fun loadInitialData() {
                if (failLoad) throw IOException("Sin conexión")
                real.initializer.loadInitialData()
            }
        }

        val customers = object : CustomerRepository by real.customers {
            override val customers: Flow<List<Customer>> = flow {
                if (failSummary) throw IOException("Sin conexión")
                emitAll(real.customers.customers)
            }
        }
    }

    private fun repositories() = testRepositories(dispatcher)

    private fun viewModel(repositories: InMemoryRepositories, flaky: Flaky) =
        testViewModel(repositories, customers = flaky.customers, initializer = flaky.initializer)

    @Test
    fun `si falla la carga inicial se activa el error y el reintento lo desactiva con el resumen cargado`() =
        runTest(dispatcher) {
            val repositories = repositories()
            val flaky = Flaky(repositories)
            val viewModel = viewModel(repositories, flaky)
            advanceUntilIdle()
            assertTrue(viewModel.summaryFailed.value == true)
            assertEquals("Sin conexión", viewModel.message.value)
            assertNull(viewModel.summary.value)

            flaky.failLoad = false
            viewModel.refreshData()
            advanceUntilIdle()

            assertFalse(viewModel.summaryFailed.value == true)
            assertEquals(PizzeriaSummary(3, 3, "Pedro Soto"), viewModel.summary.value)
            assertEquals(LoadingState.Idle, viewModel.loadingState.value)
        }

    @Test
    fun `si falla la generacion del resumen se activa el error y un reintento exitoso lo desactiva`() =
        runTest(dispatcher) {
            val repositories = repositories()
            val flaky = Flaky(repositories).apply { failLoad = false }
            val viewModel = viewModel(repositories, flaky)
            advanceUntilIdle()
            assertFalse(viewModel.summaryFailed.value == true)

            flaky.failSummary = true
            viewModel.refreshData()
            advanceUntilIdle()
            assertTrue(viewModel.summaryFailed.value == true)

            flaky.failSummary = false
            viewModel.refreshData()
            advanceUntilIdle()
            assertFalse(viewModel.summaryFailed.value == true)
        }

    @Test
    fun `el fallo de otra operacion no activa el error del resumen`() = runTest(dispatcher) {
        val repositories = repositories()
        val viewModel = viewModel(repositories, Flaky(repositories).apply { failLoad = false })
        advanceUntilIdle()

        // Un nombre duplicado: el registro falla con un Failure, sin excepción.
        viewModel.registerCustomer("Luis Rojas", "Otra dirección 1", "569123456789", "")
        advanceUntilIdle()

        assertFalse(viewModel.summaryFailed.value == true)
    }
}
