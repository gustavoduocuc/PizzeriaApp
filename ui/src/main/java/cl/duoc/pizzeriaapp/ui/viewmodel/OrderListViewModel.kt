package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.repository.DeliveryRepository
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import cl.duoc.pizzeriaapp.data.service.bestCourier
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.auth.SessionManager
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.DeletedOrder
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.service.DateFilter
import cl.duoc.pizzeriaapp.data.service.OrderFilter
import cl.duoc.pizzeriaapp.data.service.OrderSort
import cl.duoc.pizzeriaapp.data.service.filterOrders
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Listado de pedidos visible: ya filtrado y ordenado. [total] cuenta todos los pedidos, sin filtrar. */
data class OrderListUiState(
    val filter: OrderFilter = OrderFilter(),
    val orders: List<OrderSnapshot> = emptyList(),
    val total: Int = 0,
    /** Último pedido eliminado, mientras se puede deshacer. */
    val deletedOrderId: Int? = null,
    /** Repartidores disponibles para asignar. */
    val couriers: List<DeliveryStatus> = emptyList()
)

/** Búsqueda, filtros, orden y eliminación de pedidos. Los criterios sobreviven a la recreación de la pantalla. */
class OrderListViewModel(
    private val saved: SavedStateHandle,
    private val repository: OrderRepository,
    private val sessions: SessionManager?,
    private val messages: UserMessages,
    private val delivery: DeliveryRepository? = null
) : ViewModel() {

    private val filter = MutableStateFlow(restoreFilter())
    private val deleted = MutableStateFlow<DeletedOrder?>(null)

    private val couriers = delivery?.deliveryPeople ?: flowOf(emptyList())

    val state: LiveData<OrderListUiState> = combine(repository.orders, filter, deleted, couriers) { orders, criteria, removed, people ->
        OrderListUiState(
            criteria, filterOrders(orders, criteria, LocalDate.now()), orders.size, removed?.orderId,
            people.filter { it.isActive && it.isAvailable }
        )
    }.asLiveData()

    /** Asigna el repartidor [personId] al pedido, o el que corresponda si es null. */
    fun onAssign(orderId: Int, personId: Long?) {
        launchSafely(messages) {
            val id = personId ?: delivery?.deliveryPeople?.first()?.let(::bestCourier)?.id
            val result = if (id == null) OperationResult.Failure("No hay repartidores disponibles") else
                repository.assign(orderId, id)
            if (result is OperationResult.Failure) messages.show(UiMessage.Failure(result.message))
        }
    }

    fun onQueryChanged(query: String) = change { copy(query = query) }

    fun onStatusToggled(status: OrderStatus) =
        change { copy(statuses = if (status in statuses) statuses - status else statuses + status) }

    fun onDateFilterSelected(dates: DateFilter) = change { copy(dates = dates) }

    fun onSortSelected(sort: OrderSort) = change { copy(sort = sort) }

    fun onDirectionToggled() = change { copy(ascending = !ascending) }

    fun onGroupedToggled() = change { copy(grouped = !grouped) }

    fun onDelete(orderId: Int) {
        launchSafely(messages) {
            val role = sessions?.current()?.role ?: return@launchSafely
            when (val result = repository.delete(orderId, role)) {
                is OperationResult.Success -> deleted.value = result.value
                is OperationResult.Failure -> messages.show(UiMessage.Failure(result.message))
            }
        }
    }

    fun onUndoDelete() {
        val removed = deleted.value ?: return
        deleted.value = null
        launchSafely(messages) {
            val result = repository.restore(removed)
            if (result is OperationResult.Failure) messages.show(UiMessage.Failure(result.message))
        }
    }

    fun onUndoExpired() { deleted.value = null }

    private fun change(transform: OrderFilter.() -> OrderFilter) {
        val next = filter.value.transform()
        filter.value = next
        saved["query"] = next.query
        saved["statuses"] = next.statuses.joinToString(",") { it.name }
        saved["dates"] = next.dates.name
        saved["sort"] = next.sort.name
        saved["ascending"] = next.ascending
        saved["grouped"] = next.grouped
    }

    private fun restoreFilter() = OrderFilter(
        query = saved["query"] ?: "",
        statuses = saved.get<String>("statuses").orEmpty().split(",").filter { it.isNotEmpty() }
            .map(OrderStatus::valueOf).toSet(),
        dates = saved.get<String>("dates")?.let(DateFilter::valueOf) ?: DateFilter.ALL,
        sort = saved.get<String>("sort")?.let(OrderSort::valueOf) ?: OrderSort.DATE,
        ascending = saved["ascending"] ?: false,
        grouped = saved["grouped"] ?: false
    )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                OrderListViewModel(
                    createSavedStateHandle(), container.repositories.orders, container.auth.sessions, container.userMessages,
                    container.repositories.delivery
                )
            }
        }
    }
}
