package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.repository.CustomerRepository
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.data.repository.Removal
import cl.duoc.pizzeriaapp.data.service.CustomerFilter
import cl.duoc.pizzeriaapp.data.service.CustomerSort
import cl.duoc.pizzeriaapp.data.service.filterCustomers
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Listado de clientes con su filtro.
 *
 * [Customer.equals] solo compara nombre y correo (identidad para duplicados), así que la igualdad generada por
 * `data class` consideraría igual una lista donde cambió solo el teléfono o la dirección; `observeAsState`
 * descartaría esa emisión y la pantalla no se actualizaría. Por eso la igualdad compara todos los datos.
 */
data class CustomerListUiState(val filter: CustomerFilter = CustomerFilter(), val customers: List<Customer> = emptyList()) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CustomerListUiState || filter != other.filter || customers.size != other.customers.size) return false
        return customers.indices.all { customers[it].hasSameDetails(other.customers[it]) }
    }

    override fun hashCode(): Int = 31 * filter.hashCode() + customers.map { Triple(it.id, it.phone, it.address) }.hashCode()
}

/** Búsqueda, filtros, edición y eliminación de clientes. Los criterios sobreviven a la recreación de la pantalla. */
class CustomersViewModel(
    private val saved: SavedStateHandle,
    private val repository: CustomerRepository,
    orders: OrderRepository,
    private val messages: UserMessages
) : ViewModel() {

    private val filter = MutableStateFlow(
        CustomerFilter(
            query = saved["query"] ?: "",
            onlyPromotions = saved["promotions"] ?: false,
            onlyActiveOrders = saved["activeOrders"] ?: false,
            sort = saved.get<String>("sort")?.let(CustomerSort::valueOf) ?: CustomerSort.NAME
        )
    )

    val state: LiveData<CustomerListUiState> = combine(repository.customers, orders.orders, filter) { customers, all, criteria ->
        CustomerListUiState(criteria, filterCustomers(customers, all, criteria))
    }.asLiveData()

    fun onQueryChanged(query: String) = change { copy(query = query) }
    fun onPromotionsToggled() = change { copy(onlyPromotions = !onlyPromotions) }
    fun onActiveOrdersToggled() = change { copy(onlyActiveOrders = !onlyActiveOrders) }
    fun onSortSelected(sort: CustomerSort) = change { copy(sort = sort) }

    fun onSave(customer: Customer) {
        launchSafely(messages) {
            when (val result = repository.update(customer)) {
                is OperationResult.Success -> messages.show(UiMessage.Done("Cliente ${result.value.name} actualizado"))
                is OperationResult.Failure -> messages.show(UiMessage.Failure(result.message))
            }
        }
    }

    fun onDelete(customer: Customer) {
        launchSafely(messages) {
            when (val result = repository.delete(customer.id)) {
                is OperationResult.Success -> messages.show(
                    UiMessage.Done(
                        if (result.value == Removal.DELETED) "Cliente ${customer.name} eliminado"
                        else "${customer.name} quedó inactivo porque tiene historial"
                    )
                )
                is OperationResult.Failure -> messages.show(UiMessage.Failure(result.message))
            }
        }
    }

    private fun change(transform: CustomerFilter.() -> CustomerFilter) {
        val next = filter.value.transform()
        filter.value = next
        saved["query"] = next.query
        saved["promotions"] = next.onlyPromotions
        saved["activeOrders"] = next.onlyActiveOrders
        saved["sort"] = next.sort.name
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                CustomersViewModel(
                    createSavedStateHandle(), container.repositories.customers, container.repositories.orders,
                    container.userMessages
                )
            }
        }
    }
}
