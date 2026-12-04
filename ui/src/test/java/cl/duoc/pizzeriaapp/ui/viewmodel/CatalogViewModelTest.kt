package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.repository.ProductListing
import cl.duoc.pizzeriaapp.ui.fakes.FakeProductRepository
import cl.duoc.pizzeriaapp.ui.fakes.observe
import cl.duoc.pizzeriaapp.ui.state.ProductFormUiState
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de [CatalogViewModel] con un repositorio falso. */
class CatalogViewModelTest : ViewModelTestBase() {

    private val pepperoni = ProductListing(Pizza("Pepperoni", 8990.0, emptyMap()), false, null)
    private val fourCheese = ProductListing(Pizza("Cuatro Quesos", 9990.0, emptyMap()), true, "Pizza destacada del mes")
    private val repository = FakeProductRepository(listOf(pepperoni, fourCheese))
    private val progress = ProgressTracker()
    private val messages = UserMessages()

    private fun viewModel() = CatalogViewModel(repository, progress, messages)

    private fun CatalogViewModel.fill(name: String, price: String) {
        onNameChanged(name)
        onPriceChanged(price)
    }

    @Test
    fun `el listado trae las marcas de promocionable del Model`() = runTest(dispatcher) {
        val products = viewModel().products.observe()
        advanceUntilIdle()
        assertEquals(listOf(false, true), products.value.map { it.isPromotional })
        assertEquals("Pizza destacada del mes", products.value[1].promotionDescription)
    }

    @Test
    fun `agregar un producto valido lo suma, limpia el formulario y emite un mensaje`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val products = viewModel.products.observe()
        val form = viewModel.productForm.observe()
        viewModel.fill("Hawaiana", "9490")
        viewModel.onAddClicked()
        advanceUntilIdle()
        assertEquals(3, products.value.size)
        assertEquals(ProductFormUiState(), form.value)
        assertEquals(UiMessage.ProductAdded("Hawaiana"), messages.current.value?.message)
    }

    @Test
    fun `un producto duplicado se rechaza y el formulario se conserva`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val form = viewModel.productForm.observe()
        viewModel.fill("Pepperoni", "5000")
        viewModel.onAddClicked()
        advanceUntilIdle()
        assertEquals(2, repository.state.value.size)
        assertTrue((messages.current.value?.message as UiMessage.Failure).reason.startsWith("Producto ya registrado"))
        assertEquals("Pepperoni", form.value.name)
    }

    @Test
    fun `un formulario invalido no llama al repositorio`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.fill("", "abc")
        viewModel.onAddClicked()
        advanceUntilIdle()
        assertEquals(0, repository.addCalls)
    }

    @Test
    fun `mientras se agrega el formulario esta ocupado`() = runTest(dispatcher) {
        repository.delayMillis = 100
        val viewModel = viewModel()
        val form = viewModel.productForm.observe()
        viewModel.onCategorySelected(ProductCategory.BEVERAGE)
        viewModel.fill("Hawaiana", "9490")
        viewModel.onAddClicked()
        advanceTimeBy(50)
        assertTrue(form.value.busy)
        advanceUntilIdle()
        assertTrue(form.values.any { it.busy })
        assertFalse(form.value.busy)
    }
}
