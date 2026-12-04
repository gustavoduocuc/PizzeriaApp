package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.repository.CustomerRepository
import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.data.repository.buildSummary
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.HomeUiState
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation
import cl.duoc.pizzeriaapp.ui.state.LoadingState
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.SummaryCardState
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.ui.state.toUiMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

/**
 * ViewModel de Inicio. Deriva el resumen con [buildSummary] a partir de los flujos de clientes y pedidos, así
 * que se actualiza solo cuando cambian; solo coordina la carga inicial y la actualización del resumen.
 */
class MainViewModel(
    private val initializer: DataInitializer,
    customers: CustomerRepository,
    orders: OrderRepository,
    private val progress: ProgressTracker,
    private val messages: UserMessages
) : ViewModel() {

    private var started = false
    private val loaded = MutableStateFlow(false)
    private val failed = MutableStateFlow(false)

    /** Estado de la tarjeta de resumen y últimos pedidos de Inicio. */
    val uiState: LiveData<HomeUiState> = combine(
        customers.customers, orders.orders, progress.loadingState, loaded, failed
    ) { customerList, orderList, loading, isLoaded, hasFailed ->
        val operation = (loading as? LoadingState.Loading)?.operation?.takeIf { it.showsInSummaryCard }
        val card = when {
            operation != null -> SummaryCardState.Loading(operation)
            hasFailed -> SummaryCardState.Error
            isLoaded -> SummaryCardState.Content(buildSummary(customerList, orderList))
            else -> SummaryCardState.Empty
        }
        HomeUiState(card, orderList.takeLast(RECENT_ORDERS_LIMIT).reversed())
    }.asLiveData()

    /** Carga los datos iniciales, una sola vez por ViewModel (una rotación no la repite). */
    fun onStart() {
        if (started) return
        started = true
        load(LoadingOperation.LOADING_DATA) { initializer.loadInitialData() }
    }

    /** "Actualizar resumen": vuelve a leer los datos y regenera el resumen. */
    fun onRefreshClicked() = load(LoadingOperation.GENERATING_SUMMARY) { initializer.refresh() }

    /** "Reintentar" tras un fallo; también sirve si la carga inicial falló. */
    fun onRetryClicked() = onRefreshClicked()

    private fun load(operation: LoadingOperation, read: suspend () -> Unit) {
        progress.launch(viewModelScope, operation, onFailure = { error ->
            failed.value = true
            messages.show(error.toUiMessage())
        }) {
            read()
            loaded.value = true
            failed.value = false
        }
    }

    companion object {

        /** Cantidad máxima de pedidos recientes que muestra Inicio. */
        const val RECENT_ORDERS_LIMIT = 5

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                val repositories = container.repositories
                MainViewModel(
                    repositories.initializer, repositories.customers, repositories.orders,
                    container.progressTracker, container.userMessages
                )
            }
        }
    }
}
