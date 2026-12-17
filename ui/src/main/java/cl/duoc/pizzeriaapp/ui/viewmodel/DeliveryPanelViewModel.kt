package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.repository.SystemTimeClock
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.repository.EventRecorder
import cl.duoc.pizzeriaapp.data.repository.NoOpEventRecorder
import cl.duoc.pizzeriaapp.data.repository.RepositoryEventRecorder
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.service.Eta
import cl.duoc.pizzeriaapp.data.service.deliveryMillis
import cl.duoc.pizzeriaapp.data.service.etaOf
import cl.duoc.pizzeriaapp.ui.container.AppSettings
import cl.duoc.pizzeriaapp.ui.container.appContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow

/** Una entrega del panel; [eta] es null mientras el pedido espera repartidor. */
data class LiveDelivery(val order: OrderSnapshot, val eta: Eta?)

/** Estado del panel de entregas en vivo. */
data class DeliveryPanelUiState(
    val deliveries: List<LiveDelivery> = emptyList(),
    /** Estado por el que se filtra, o null para ver todos. */
    val status: OrderStatus? = null,
    val demoTimes: Boolean = false
)

/** Panel en vivo de las entregas pendientes: pedidos a domicilio Listos o En camino. */
class DeliveryPanelViewModel(
    orders: OrderRepository,
    private val settings: AppSettings,
    private val events: EventRecorder = NoOpEventRecorder
) : ViewModel() {

    private val status = MutableStateFlow<OrderStatus?>(null)
    private val demoTimes = MutableStateFlow(settings.demoTimes)

    private val ticks = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000)
        }
    }

    val state: LiveData<DeliveryPanelUiState> = combine(orders.orders, status, demoTimes, ticks) { all, filter, demo, now ->
        val pending = all.filter {
            it.deliveryType == DeliveryType.DELIVERY && (it.status == OrderStatus.READY || it.status == OrderStatus.ON_THE_WAY)
        }
        DeliveryPanelUiState(
            pending.filter { filter == null || it.status == filter }.map { order ->
                val eta = if (order.status != OrderStatus.ON_THE_WAY) null else
                    etaOf(order.dispatchedAtMillis ?: order.createdAtMillis, deliveryMillis(demo), now)
                LiveDelivery(order, eta)
            },
            filter, demo
        )
    }.asLiveData()

    fun onStatusSelected(selected: OrderStatus?) {
        status.value = if (status.value == selected) null else selected
    }

    fun onDemoTimesChanged(enabled: Boolean) {
        settings.demoTimes = enabled
        demoTimes.value = enabled
        launchSafely {
            events.record(EventType.USER_UPDATED, "Tiempos de demostración ${if (enabled) "activados" else "desactivados"}")
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                DeliveryPanelViewModel(
                    container.repositories.orders, container.settings,
                    RepositoryEventRecorder(container.repositories.events, SystemTimeClock) { container.auth.sessions.cached?.userId }
                )
            }
        }
    }
}
