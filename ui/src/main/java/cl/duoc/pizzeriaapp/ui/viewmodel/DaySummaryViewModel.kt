package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.ActivityEventRepository
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.data.service.isOpenAlert
import cl.duoc.pizzeriaapp.ui.container.appContainer
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

/** Cifras del día para la tarjeta "Hoy". */
data class DaySummary(val orders: Int = 0, val deliveries: Int = 0, val openAlerts: Int = 0)

/** Resumen del día para Inicio: pedidos de hoy, entregas de hoy y alertas sin resolver. */
class DaySummaryViewModel(orders: OrderRepository, events: ActivityEventRepository) : ViewModel() {

    val summary: LiveData<DaySummary> = combine(orders.orders, events.events) { all, log ->
        val today = all.filter { it.date == LocalDate.now() }
        DaySummary(today.size, today.count { it.status == OrderStatus.DELIVERED }, log.count { it.isOpenAlert })
    }.asLiveData()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                DaySummaryViewModel(container.repositories.orders, container.repositories.events)
            }
        }
    }
}
