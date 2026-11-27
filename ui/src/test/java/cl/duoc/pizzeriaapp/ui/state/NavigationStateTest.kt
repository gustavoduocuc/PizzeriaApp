package cl.duoc.pizzeriaapp.ui.state

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.SavedStateHandle
import cl.duoc.pizzeriaapp.data.repository.PizzeriaRepository
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.NavigationTarget
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.state.PizzeriaViewModel.Companion.KEY_DESTINATION
import cl.duoc.pizzeriaapp.ui.state.PizzeriaViewModel.Companion.KEY_INTRO_PLAYED
import cl.duoc.pizzeriaapp.ui.state.PizzeriaViewModel.Companion.KEY_SECTION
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Pruebas del estado de navegación de [PizzeriaViewModel] y su restauración desde SavedStateHandle. */
@OptIn(ExperimentalCoroutinesApi::class)
class NavigationStateTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val dispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) =
        PizzeriaViewModel(PizzeriaRepository(dispatcher), handle)

    @Test
    fun `sin estado guardado abre en Inicio`() {
        assertEquals(NavigationTarget(AppDestination.HOME), viewModel().navigationTarget.value)
    }

    @Test
    fun `navigateTo actualiza el destino y lo guarda en el handle`() {
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle)
        viewModel.navigateTo(NavigationTarget(AppDestination.ORDERS, ScreenSection.FORM))
        assertEquals(NavigationTarget(AppDestination.ORDERS, ScreenSection.FORM), viewModel.navigationTarget.value)
        assertEquals("ORDERS", handle.get<String>(KEY_DESTINATION))
        assertEquals("FORM", handle.get<String>(KEY_SECTION))
    }

    @Test
    fun `restaura el destino guardado`() {
        val handle = SavedStateHandle(mapOf(KEY_DESTINATION to "ORDERS", KEY_SECTION to "LIST"))
        assertEquals(NavigationTarget(AppDestination.ORDERS, ScreenSection.LIST), viewModel(handle).navigationTarget.value)
    }

    @Test
    fun `un viewModel recreado con el mismo handle conserva el destino`() {
        val handle = SavedStateHandle()
        viewModel(handle).navigateTo(NavigationTarget(AppDestination.CONCEPTS))
        assertEquals(NavigationTarget(AppDestination.CONCEPTS), viewModel(handle).navigationTarget.value)
    }

    @Test
    fun `un destino guardado invalido vuelve a Inicio`() {
        val handle = SavedStateHandle(mapOf(KEY_DESTINATION to "SETTINGS", KEY_SECTION to "LIST"))
        assertEquals(NavigationTarget(AppDestination.HOME), viewModel(handle).navigationTarget.value)
    }

    @Test
    fun `una seccion guardada invalida vuelve al inicio de la pantalla`() {
        val handle = SavedStateHandle(mapOf(KEY_DESTINATION to "CUSTOMERS", KEY_SECTION to "FOOTER"))
        assertEquals(NavigationTarget(AppDestination.CUSTOMERS), viewModel(handle).navigationTarget.value)
    }

    @Test
    fun `onSectionShown conserva la pantalla y deja la seccion en TOP`() {
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle)
        viewModel.navigateTo(NavigationTarget(AppDestination.CUSTOMERS, ScreenSection.LIST))
        viewModel.onSectionShown()
        assertEquals(NavigationTarget(AppDestination.CUSTOMERS), viewModel.navigationTarget.value)
        assertEquals("TOP", handle.get<String>(KEY_SECTION))
    }

    @Test
    fun `la animacion de entrada se marca una vez y se restaura`() {
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle)
        assertFalse(viewModel.introPlayed)
        viewModel.onIntroPlayed()
        assertTrue(viewModel.introPlayed)
        assertTrue(viewModel(SavedStateHandle(mapOf(KEY_INTRO_PLAYED to true))).introPlayed)
    }

    @Test
    fun `refreshData navega a Inicio y recarga lo que cambio en el repositorio`() = runTest(dispatcher) {
        val repository = PizzeriaRepository(dispatcher)
        val viewModel = PizzeriaViewModel(repository, SavedStateHandle())
        viewModel.navigateTo(NavigationTarget(AppDestination.ORDERS))
        advanceUntilIdle()
        // Un cambio que no pasa por el ViewModel.
        repository.registerCustomer("Ana Pérez", "Av. Siempre Viva 742", "569123456789", null)
        assertEquals(3, viewModel.summary.value?.totalCustomers)

        viewModel.refreshData()
        advanceUntilIdle()

        assertEquals(NavigationTarget(AppDestination.HOME), viewModel.navigationTarget.value)
        assertEquals(PizzeriaSummary(4, 3, "Ana Pérez"), viewModel.summary.value)
    }
}
