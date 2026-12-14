package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.OrderDetailUiState
import kotlin.coroutines.cancellation.CancellationException
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.ui.state.toUiMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * ViewModel del detalle de un pedido. [orderId] es null si el Intent o el enlace no traían un id válido.
 *
 * Como la pantalla puede ser la primera de la app (enlace externo), espera a que terminen de cargarse los
 * datos iniciales antes de decidir que el pedido no existe: mientras tanto el estado es
 * [OrderDetailUiState.Loading]. No conoce Intents; avisar que no hay app para compartir es
 * [onNoAppAvailable].
 */
class OrderDetailViewModel(
    private val orderId: Int?,
    orderRepository: OrderRepository,
    private val initializer: DataInitializer,
    private val messages: UserMessages
) : ViewModel() {

    private val loaded = MutableStateFlow(false)

    /** Estado del detalle: cargando, el pedido o "no encontrado". */
    val state: LiveData<OrderDetailUiState> = combine(orderRepository.orders, loaded) { orders, isLoaded ->
        val order = orders.firstOrNull { it.id == orderId }
        when {
            order != null -> OrderDetailUiState.Found(order)
            orderId == null || isLoaded -> OrderDetailUiState.NotFound
            else -> OrderDetailUiState.Loading
        }
    }.asLiveData()

    init {
        // La carga es idempotente: si otra pantalla ya la pidió, esta espera a que termine. El progreso global
        // lo muestra el armazón de la pantalla.
        viewModelScope.launch {
            try {
                initializer.loadInitialData()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                messages.show(e.toUiMessage())
            }
            loaded.value = true
        }
    }

    /** Avisa con un mensaje que ninguna app puede atender la acción de compartir o enviar por correo. */
    fun onNoAppAvailable() = messages.show(UiMessage.NoAppAvailable)

    companion object {
        /** Factory del detalle del pedido [orderId] (null si no hay id válido). */
        fun factory(orderId: Int?): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                OrderDetailViewModel(
                    orderId, container.repositories.orders, container.repositories.initializer,
                    container.userMessages
                )
            }
        }
    }
}
