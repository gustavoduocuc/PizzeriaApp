package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.repository.ProductListing
import cl.duoc.pizzeriaapp.data.repository.ProductRepository
import cl.duoc.pizzeriaapp.data.repository.PromotionRepository
import cl.duoc.pizzeriaapp.data.service.PromotionStatus
import cl.duoc.pizzeriaapp.data.service.promotionStatus
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Promociones visibles y filtro aplicado. */
data class PromotionsUiState(
    val promotions: List<Promotion> = emptyList(),
    val filter: PromotionStatus? = null,
    val products: List<ProductListing> = emptyList()
)

/** Alta, edición, publicación y eliminación de promociones. */
class PromotionsViewModel(
    private val repository: PromotionRepository,
    products: ProductRepository,
    private val messages: UserMessages
) : ViewModel() {

    private val filter = MutableStateFlow<PromotionStatus?>(null)

    val state: LiveData<PromotionsUiState> = combine(repository.promotions, filter, products.products) { all, status, menu ->
        val today = LocalDate.now()
        PromotionsUiState(all.filter { status == null || promotionStatus(it, today) == status }, status, menu)
    }.asLiveData()

    fun onFilterSelected(status: PromotionStatus) { filter.value = status.takeIf { it != filter.value } }

    fun onSave(promotion: Promotion) = run(promotion, "Promoción guardada")

    fun onPublish(promotion: Promotion) = run(promotion.copy(isPublished = true), "Promoción publicada")

    fun onDelete(id: Long) {
        launchSafely(messages) {
            val result = repository.delete(id)
            if (result is OperationResult.Failure) messages.show(UiMessage.Failure(result.message))
        }
    }

    /** Guardados en curso: un segundo toque con los mismos datos crearía otra promoción. */
    private val saving = mutableSetOf<Promotion>()

    private fun run(promotion: Promotion, done: String) {
        if (!saving.add(promotion)) return
        launchSafely(messages) {
            when (val result = repository.save(promotion)) {
                is OperationResult.Success -> messages.show(UiMessage.Done(done))
                is OperationResult.Failure -> messages.show(UiMessage.Failure(result.message))
            }
        }.invokeOnCompletion { saving.remove(promotion) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                PromotionsViewModel(container.repositories.promotions, container.repositories.products, container.userMessages)
            }
        }
    }
}
