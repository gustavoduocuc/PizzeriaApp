package cl.duoc.pizzeriaapp.ui.viewmodel

import kotlinx.coroutines.launch
import cl.duoc.pizzeriaapp.data.repository.Removal
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.repository.ProductListing
import cl.duoc.pizzeriaapp.data.repository.ProductRepository
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation
import cl.duoc.pizzeriaapp.ui.state.ProductField
import cl.duoc.pizzeriaapp.ui.state.ProductFormUiState
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.ui.state.report
import cl.duoc.pizzeriaapp.ui.state.toUiMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

/**
 * Equivale a ConsultaViewModel: consulta y gestión de Productos. Expone el menú con la marca de promocionable
 * que calcula el Model y el formulario de un producto nuevo.
 */
class CatalogViewModel(
    private val productRepository: ProductRepository,
    private val progress: ProgressTracker,
    private val messages: UserMessages
) : ViewModel() {

    private val form = MutableStateFlow(ProductFormUiState())

    /** Productos del menú, con su marca de promocionable. */
    val products: LiveData<List<ProductListing>> = productRepository.products.asLiveData()

    /** Estado del formulario de producto; `busy` mientras se agrega uno. */
    val productForm: LiveData<ProductFormUiState> = combine(form, progress.activeOperations) { state, active ->
        state.copy(busy = LoadingOperation.ADDING_PRODUCT in active)
    }.asLiveData()

    fun onNameChanged(value: String) = form.update { it.update(ProductField.NAME, value) }

    fun onPriceChanged(value: String) = form.update { it.update(ProductField.PRICE, value) }

    fun onCategorySelected(category: ProductCategory) = form.update { it.copy(category = category) }

    /** Agrega el producto del formulario; si es válido, lo limpia al terminar con éxito. */
    fun onAddClicked() {
        val state = form.value
        val price = state.priceValue?.takeIf { state.isValid } ?: return
        progress.launch(viewModelScope, LoadingOperation.ADDING_PRODUCT, { messages.show(it.toUiMessage()) }) {
            productRepository.add(state.name, price, state.category)
                .report(messages, { UiMessage.ProductAdded(it.name) }) { form.value = ProductFormUiState() }
        }
    }

    fun onAvailabilityChanged(id: Long, available: Boolean) = manage {
        productRepository.setAvailable(id, available).report(messages, { UiMessage.Done("Disponibilidad actualizada") })
    }

    fun onEdit(id: Long, name: String, price: String) = manage {
        val value = price.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
        productRepository.update(id, name, value).report(messages, { UiMessage.Done("Producto ${it.name} actualizado") })
    }

    fun onDelete(id: Long, name: String) = manage {
        productRepository.delete(id).report(messages, {
            UiMessage.Done(
                if (it == Removal.DELETED) "Producto $name eliminado" else "$name quedó no disponible porque está en pedidos"
            )
        })
    }

    private fun manage(block: suspend () -> Unit) {
        launchSafely(messages) { block() }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                CatalogViewModel(container.repositories.products, container.progressTracker, container.userMessages)
            }
        }
    }
}
