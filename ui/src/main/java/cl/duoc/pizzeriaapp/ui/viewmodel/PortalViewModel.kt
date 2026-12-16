package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.auth.SessionManager
import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.repository.AppRepositories
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.service.DateFilter
import cl.duoc.pizzeriaapp.data.service.Eta
import cl.duoc.pizzeriaapp.data.service.OrderFilter
import cl.duoc.pizzeriaapp.data.service.OrderSort
import cl.duoc.pizzeriaapp.data.service.RuleSettings
import cl.duoc.pizzeriaapp.data.service.deliveryMillis
import cl.duoc.pizzeriaapp.data.service.etaOf
import cl.duoc.pizzeriaapp.data.service.filterOrders
import cl.duoc.pizzeriaapp.data.service.isActive
import cl.duoc.pizzeriaapp.data.service.ordersOfCustomer
import cl.duoc.pizzeriaapp.ui.container.AppSettings
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Pedido activo del cliente con su avance y sus hechos. [arriving] destaca el que está por llegar. */
data class PortalOrder(val order: OrderSnapshot, val eta: Eta?, val arriving: Boolean, val timeline: List<ActivityEvent>)

/** Promoción tal como la ve el cliente. */
data class PortalPromotion(val promotion: Promotion, val productName: String?, val isNew: Boolean)

/** Lo que muestra el portal del cliente. */
data class PortalUiState(
    val customer: Customer? = null,
    val active: List<PortalOrder> = emptyList(),
    val history: List<OrderSnapshot> = emptyList(),
    val filter: OrderFilter = OrderFilter(),
    val promotions: List<PortalPromotion> = emptyList()
)

/** Portal del cliente: todo se calcula solo con lo que pertenece al cliente de la sesión. */
class PortalViewModel(
    private val repositories: AppRepositories,
    private val sessions: SessionManager,
    private val settings: AppSettings,
    private val messages: UserMessages
) : ViewModel() {

    private val filter = MutableStateFlow(OrderFilter())

    private val account = flow {
        emit(sessions.current()?.let { repositories.users.findById(it.userId) })
    }

    private val ticks = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000)
        }
    }

    private val own = combine(account, repositories.customers.customers, repositories.orders.orders) { user, customers, orders ->
        customers.find { it.id == user?.customerId } to ordersOfCustomer(orders, user?.customerId)
    }

    private val news = combine(repositories.promotions.promotions, repositories.products.products, account) { all, menu, user ->
        Triple(all, menu.associate { it.id to it.product.name }, user?.id)
    }

    private val unreadPromotions = flow {
        val id = sessions.current()?.userId ?: return@flow
        repositories.notifications.notificationsFor(id).collect { list ->
            emit(list.filter { !it.isRead && it.targetType == "promotion" }.mapNotNull { it.targetId }.toSet())
        }
    }

    val state: LiveData<PortalUiState> = combine(
        combine(own, repositories.events.events, ticks, ::Triple), news, unreadPromotions, filter
    ) { (mine, events, now), (promotions, names, _), unread, criteria ->
        val (customer, orders) = mine
        val today = LocalDate.now()
        val demo = settings.demoTimes
        val arrivingLimit = RuleSettings(demo).arrivingSeconds
        PortalUiState(
            customer = customer,
            active = orders.filter { it.isActive }.reversed().map { order ->
                val eta = if (order.status != OrderStatus.ON_THE_WAY) null else
                    etaOf(order.dispatchedAtMillis ?: order.createdAtMillis, deliveryMillis(demo), now)
                PortalOrder(
                    order, eta, eta != null && eta.remainingSeconds <= arrivingLimit,
                    events.filter { it.entityType == "order" && it.entityId == order.id.toLong() }.reversed()
                )
            },
            history = filterOrders(orders.filterNot { it.isActive }, criteria, today),
            filter = criteria,
            promotions = promotions.filter { it.isActiveOn(today) }.map {
                PortalPromotion(it, it.productId?.let(names::get), it.id in unread)
            }
        )
    }.asLiveData()

    fun onStatusToggled(status: OrderStatus) {
        val statuses = filter.value.statuses
        filter.value = filter.value.copy(statuses = if (status in statuses) statuses - status else statuses + status)
    }

    fun onDateFilterSelected(dates: DateFilter) { filter.value = filter.value.copy(dates = dates) }

    fun onSortSelected(sort: OrderSort) { filter.value = filter.value.copy(sort = sort) }

    fun onSaveProfile(phone: String, address: String, favorite: String, acceptsPromotions: Boolean) {
        launchSafely(messages) {
            val id = sessions.current()?.let { repositories.users.findById(it.userId) }?.customerId ?: return@launchSafely
            val customer = state.value?.customer?.takeIf { it.id == id } ?: return@launchSafely
            val updated = Customer(
                customer.name, phone, customer.email, address, customer.id,
                customer.preferences.copy(favoritePizza = favorite.ifBlank { null }, acceptsPromotions = acceptsPromotions),
                customer.isActive
            )
            when (val result = repositories.customers.update(updated)) {
                is OperationResult.Success -> messages.show(UiMessage.Done("Perfil actualizado"))
                is OperationResult.Failure -> messages.show(UiMessage.Failure(result.message))
            }
        }
    }

    fun onNoAppAvailable() = messages.show(UiMessage.NoAppAvailable)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                PortalViewModel(container.repositories, container.auth.sessions, container.settings, container.userMessages)
            }
        }
    }
}
