package cl.duoc.pizzeriaapp.ui.state

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import cl.duoc.pizzeriaapp.data.repository.PizzeriaDataSource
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

    /** Fuente de datos que falla mientras [failLoad] o [failSummary] sean true; el resto delega en el repositorio real. */
    private class FlakyDataSource(private val real: PizzeriaDataSource) : PizzeriaDataSource by real {
        var failLoad = true
        var failSummary = false

        override suspend fun loadInitialData() {
            if (failLoad) throw IOException("Sin conexión")
            real.loadInitialData()
        }

        override suspend fun generateSummary(): PizzeriaSummary {
            if (failSummary) throw IOException("Sin conexión")
            return real.generateSummary()
        }
    }

    private fun repository() = PizzeriaRepository(dispatcher)

    @Test
    fun `si falla la carga inicial se activa el error y el reintento lo desactiva con el resumen cargado`() =
        runTest(dispatcher) {
            val dataSource = FlakyDataSource(repository())
            val viewModel = PizzeriaViewModel(dataSource)
            advanceUntilIdle()
            assertTrue(viewModel.summaryFailed.value == true)
            assertEquals("Sin conexión", viewModel.message.value)
            assertNull(viewModel.summary.value)

            dataSource.failLoad = false
            viewModel.refreshData()
            advanceUntilIdle()

            assertFalse(viewModel.summaryFailed.value == true)
            assertEquals(PizzeriaSummary(3, 3, "Pedro Soto"), viewModel.summary.value)
            assertEquals(LoadingState.Idle, viewModel.loadingState.value)
        }

    @Test
    fun `si falla la generacion del resumen se activa el error y un reintento exitoso lo desactiva`() =
        runTest(dispatcher) {
            val dataSource = FlakyDataSource(repository()).apply { failLoad = false }
            val viewModel = PizzeriaViewModel(dataSource)
            advanceUntilIdle()
            assertFalse(viewModel.summaryFailed.value == true)

            dataSource.failSummary = true
            viewModel.refreshData()
            advanceUntilIdle()
            assertTrue(viewModel.summaryFailed.value == true)

            dataSource.failSummary = false
            viewModel.refreshData()
            advanceUntilIdle()
            assertFalse(viewModel.summaryFailed.value == true)
        }

    @Test
    fun `el fallo de otra operacion no activa el error del resumen`() = runTest(dispatcher) {
        val viewModel = PizzeriaViewModel(FlakyDataSource(repository()).apply { failLoad = false })
        advanceUntilIdle()

        // Un nombre duplicado: el registro falla con un Failure, sin excepción.
        viewModel.registerCustomer("Luis Rojas", "Otra dirección 1", "569123456789", "")
        advanceUntilIdle()

        assertFalse(viewModel.summaryFailed.value == true)
    }
}
