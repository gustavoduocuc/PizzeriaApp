package cl.duoc.pizzeriaapp.ui.state

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import cl.duoc.pizzeriaapp.data.repository.PizzeriaDataSource
import cl.duoc.pizzeriaapp.data.repository.PizzeriaRepository
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.data.repository.SimulatedLatency
import cl.duoc.pizzeriaapp.ui.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

/** Pruebas del estado de carga de [PizzeriaViewModel]. */
@OptIn(ExperimentalCoroutinesApi::class)
class LoadingStateTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val dispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** Fuente de datos cuya carga inicial falla; el resto delega en un repositorio real. */
    private class FailingDataSource(real: PizzeriaDataSource) : PizzeriaDataSource by real {
        override suspend fun loadInitialData() = throw IOException("Sin conexión")
    }

    /** Fuente de datos que cuenta cuántas veces se genera el resumen. */
    private class CountingDataSource(private val real: PizzeriaDataSource) : PizzeriaDataSource by real {
        var summariesGenerated = 0

        override suspend fun generateSummary(): PizzeriaSummary {
            summariesGenerated++
            return real.generateSummary()
        }
    }

    private fun repository() = PizzeriaRepository(dispatcher)

    @Test
    fun `durante la carga inicial el estado es Cargando datos y al terminar es Idle`() = runTest(dispatcher) {
        val viewModel = PizzeriaViewModel(repository())
        assertEquals(LoadingState.Loading(R.string.progress_loading_data), viewModel.loadingState.value)
        advanceUntilIdle()
        assertEquals(LoadingState.Idle, viewModel.loadingState.value)
        assertEquals(PizzeriaSummary(3, 3, "Pedro Soto"), viewModel.summary.value)
    }

    @Test
    fun `si la fuente de datos falla el estado vuelve a Idle y se publica el error`() = runTest(dispatcher) {
        val viewModel = PizzeriaViewModel(FailingDataSource(repository()))
        advanceUntilIdle()
        assertEquals(LoadingState.Idle, viewModel.loadingState.value)
        assertEquals("Sin conexión", viewModel.message.value)
    }

    @Test
    fun `una segunda llamada concurrente no duplica la operacion`() = runTest(dispatcher) {
        val dataSource = CountingDataSource(repository())
        val viewModel = PizzeriaViewModel(dataSource)
        advanceUntilIdle()

        viewModel.refreshData()
        viewModel.refreshData()
        assertEquals(LoadingState.Loading(R.string.progress_generating_summary), viewModel.loadingState.value)
        advanceUntilIdle()

        assertEquals(1, dataSource.summariesGenerated)
        assertEquals(LoadingState.Idle, viewModel.loadingState.value)
    }

    @Test
    fun `registrar un cliente publica su progreso y luego Idle`() = runTest(dispatcher) {
        val viewModel = PizzeriaViewModel(repository())
        advanceUntilIdle()
        viewModel.registerCustomer("Ana Pérez", "Av. Siempre Viva 742", "569123456789", "")
        assertEquals(LoadingState.Loading(R.string.progress_registering_customer), viewModel.loadingState.value)
        advanceUntilIdle()
        assertEquals(LoadingState.Idle, viewModel.loadingState.value)
        assertEquals("Cliente registrado: Ana Pérez", viewModel.message.value)
    }

    @Test
    fun `con dos operaciones distintas se muestra la ultima y luego la anterior`() = runTest(dispatcher) {
        val latency = SimulatedLatency(read = 1200.milliseconds, write = 600.milliseconds)
        val viewModel = PizzeriaViewModel(PizzeriaRepository(dispatcher, latency))
        advanceUntilIdle()

        viewModel.refreshData()
        viewModel.registerCustomer("Ana Pérez", "Av. Siempre Viva 742", "569123456789", "")
        assertEquals(LoadingState.Loading(R.string.progress_registering_customer), viewModel.loadingState.value)

        // El registro (600 ms) termina antes que el resumen (1200 ms).
        advanceTimeBy(700)
        runCurrent()
        assertEquals(LoadingState.Loading(R.string.progress_generating_summary), viewModel.loadingState.value)

        advanceUntilIdle()
        assertEquals(LoadingState.Idle, viewModel.loadingState.value)
    }
}
