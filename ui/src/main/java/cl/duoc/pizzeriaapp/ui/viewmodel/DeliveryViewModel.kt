package cl.duoc.pizzeriaapp.ui.viewmodel

import kotlinx.coroutines.launch
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeriaapp.data.repository.DeliveryRepository
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation.CONFIRMING_DELIVERY
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.ui.state.report
import cl.duoc.pizzeriaapp.ui.state.toUiMessage
import kotlinx.coroutines.flow.map

/**
 * ViewModel del seguimiento de repartidores: expone su estado y permite confirmar la entrega del pedido
 * que lleva cada uno. Solo conecta repositorios, progreso y mensajes.
 */
class DeliveryViewModel(
    private val deliveryRepository: DeliveryRepository,
    private val orderRepository: OrderRepository,
    private val progress: ProgressTracker,
    private val messages: UserMessages
) : ViewModel() {

    /** Repartidores con su disponibilidad y su pedido asignado. */
    val deliveryPeople: LiveData<List<DeliveryStatus>> = deliveryRepository.deliveryPeople.asLiveData()

    /** true mientras se confirma una entrega. */
    val busy: LiveData<Boolean> = progress.activeOperations.map { CONFIRMING_DELIVERY in it }.asLiveData()

    /** Confirma la entrega del pedido [orderId]: queda Entregado y su repartidor, disponible. */
    fun onConfirmDeliveryClicked(orderId: Int) {
        progress.launch(viewModelScope, CONFIRMING_DELIVERY, { messages.show(it.toUiMessage()) }) {
            orderRepository.markDelivered(orderId).report(messages, { UiMessage.OrderDelivered(it.id) })
        }
    }

    /** Activa o desactiva a un repartidor. */
    fun onActiveChanged(id: Long, active: Boolean) {
        launchSafely(messages) {
            deliveryRepository.setActive(id, active).report(messages, { UiMessage.Done("Repartidor actualizado") })
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                DeliveryViewModel(
                    container.repositories.delivery, container.repositories.orders,
                    container.progressTracker, container.userMessages
                )
            }
        }
    }
}
