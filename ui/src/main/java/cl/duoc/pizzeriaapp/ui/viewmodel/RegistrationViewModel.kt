package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.data.cart.CartLine
import cl.duoc.pizzeriaapp.data.model.DeliveryPreference
import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import cl.duoc.pizzeriaapp.data.repository.DraftItem
import cl.duoc.pizzeriaapp.data.repository.OrderDraft
import cl.duoc.pizzeriaapp.ui.state.CartLineUi
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.repository.CustomerRepository
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.ProductRepository
import cl.duoc.pizzeriaapp.data.repository.PromotionRepository
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.CustomerField
import cl.duoc.pizzeriaapp.ui.state.CustomerFormUiState
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation.CANCELLING_ORDER
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation.PROCESSING_ORDER
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation.REGISTERING_CUSTOMER
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation.UPDATING_ORDER_STATUS
import cl.duoc.pizzeriaapp.ui.state.OrderFormUiState
import cl.duoc.pizzeriaapp.ui.state.ProgressTracker
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.ui.state.report
import cl.duoc.pizzeriaapp.ui.state.toUiMessage
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Equivale a RegistroViewModel: formularios de registro de Cliente y Pedido. Además expone la lista de
 * clientes, productos y pedidos, y permite avanzar el estado de un pedido. Los formularios los mantienen
 * [CustomerFormPresenter] y [OrderFormPresenter]; este ViewModel solo conecta repositorios, progreso y mensajes.
 */
class RegistrationViewModel(
    private val customerRepository: CustomerRepository,
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
    private val progress: ProgressTracker,
    private val messages: UserMessages,
    promotionRepository: PromotionRepository? = null
) : ViewModel() {

    private val customerPresenter = CustomerFormPresenter()
    private val orderPresenter = OrderFormPresenter()

    init {
        // Las promociones vigentes alimentan los precios con descuento y la vista previa del pedido.
        if (promotionRepository != null) {
            viewModelScope.launch {
                combine(promotionRepository.promotions, productRepository.products) { promotions, listings ->
                    promotions to listings.associate { it.id to it.product }
                }.collect { (promotions, byId) -> orderPresenter.onPromotionsChanged(promotions, byId) }
            }
        }
    }

    private val activeCustomers = customerRepository.customers.map { list -> list.filter { it.isActive } }
    private val availableProducts = productRepository.products.map { list -> list.filter { it.isAvailable } }

    val customers: LiveData<List<Customer>> = activeCustomers.asLiveData()
    val products: LiveData<List<Product>> = availableProducts.map { list -> list.map { it.product } }.asLiveData()
    /** Pedidos del más reciente al más antiguo. */
    val orders: LiveData<List<OrderSnapshot>> = orderRepository.orders.map { it.reversed() }.asLiveData()

    /** Formulario de cliente; `busy` mientras se registra uno. */
    val customerForm: LiveData<CustomerFormUiState> = combine(customerPresenter.state, progress.activeOperations) { form, active ->
        form.copy(busy = REGISTERING_CUSTOMER in active)
    }.asLiveData()

    /** Formulario de pedido con carrito y totales; `busy` mientras se procesa o se actualiza un pedido. */
    val orderForm: LiveData<OrderFormUiState> = combine(orderPresenter.state, progress.activeOperations) { form, active ->
        form.copy(busy = PROCESSING_ORDER in active || UPDATING_ORDER_STATUS in active || CANCELLING_ORDER in active)
    }.asLiveData()

    fun onNameChanged(value: String) = customerPresenter.onChanged(CustomerField.NAME, value)
    fun onAddressChanged(value: String) = customerPresenter.onChanged(CustomerField.ADDRESS, value)
    fun onPhoneChanged(value: String) = customerPresenter.onChanged(CustomerField.PHONE, value)
    fun onEmailChanged(value: String) = customerPresenter.onChanged(CustomerField.EMAIL, value)

    /** Registra el cliente del formulario si es válido, y lo limpia al terminar con éxito. */
    fun onRegisterClicked() {
        val form = customerPresenter.state.value.takeIf { it.isValid } ?: return
        launch(REGISTERING_CUSTOMER) {
            customerRepository.register(form.name, form.address, form.phone, form.email)
                .report(messages, { UiMessage.CustomerRegistered(it.name) }) { customerPresenter.clear() }
        }
    }

    fun onCustomerSelected(index: Int) {
        orderPresenter.onCustomerSelected(index)
        launchSafely(messages) {
            activeCustomers.first().getOrNull(index)?.let { orderPresenter.onAddressChanged(it.address) }
        }
    }

    fun onSizeSelected(size: PizzaSize) = orderPresenter.onSizeSelected(size)
    fun onExtraToggled(extra: Product) = orderPresenter.onExtraToggled(extra)
    fun onDeliveryTypeSelected(type: DeliveryType) = orderPresenter.onDeliveryTypeSelected(type)
    fun onDeliveryAddressChanged(value: String) = orderPresenter.onAddressChanged(value)
    fun onInstructionsChanged(value: String) = orderPresenter.onInstructionsChanged(value)
    fun onPreferredTimeChanged(value: String) = orderPresenter.onPreferredTimeChanged(value)
    fun onRemoveLineClicked(line: CartLineUi) = orderPresenter.removeLine(line)
    fun onCancelEditClicked() = orderPresenter.cancelEditing()

    /** Carga el pedido [orderId] en el formulario; solo se puede editar mientras está En preparación. */
    fun onEditClicked(orderId: Int) {
        launchSafely(messages) {
            val order = orderRepository.orders.first().find { it.id == orderId } ?: return@launchSafely
            val customers = activeCustomers.first()
            val index = customers.indexOfFirst { it.id == order.customerId }.takeIf { it >= 0 } ?: return@launchSafely
            val byId = productRepository.products.first().associateBy { it.id }
            val lines = order.lines.mapNotNull { line ->
                val product = byId[line.productId]?.product ?: return@mapNotNull null
                CartLine(product, line.quantity, line.size, line.extraIds.mapNotNull { byId[it]?.product })
            }
            orderPresenter.startEditing(
                OrderFormUiState(
                    customerIndex = index, date = order.date.toString(), notes = order.notes.orEmpty(), cart = Cart(lines),
                    deliveryType = order.deliveryType, address = order.address ?: customers[index].address,
                    instructions = order.instructions.orEmpty(), preferredTime = order.preferredTime?.toString().orEmpty(),
                    editingId = order.id
                )
            )
        }
    }
    fun onProductSelected(index: Int) = orderPresenter.onProductSelected(index)
    fun onDateChanged(value: String) = orderPresenter.onDateChanged(value)
    fun onQuantityChanged(value: String) = orderPresenter.onQuantityChanged(value)
    fun onNotesChanged(value: String) = orderPresenter.onNotesChanged(value)
    fun onRemoveFromCartClicked(product: Product) = orderPresenter.removeFromCart(product)

    /** Agrega al carrito el producto elegido con la cantidad escrita; un error se informa como mensaje. */
    fun onAddToCartClicked() {
        val form = orderPresenter.state.value
        val index = form.productIndex ?: return
        launchSafely(messages) {
            val listings = availableProducts.first()
            val product = listings.getOrNull(index)?.product ?: return@launchSafely
            val extras = listings.map { it.product }.filter { it in form.extras }
            orderPresenter.addToCart(product, form.quantityValue, extras)?.let { messages.show(UiMessage.Failure(it)) }
        }
    }

    /** Crea el pedido con el carrito; si se crea, vacía el carrito y las notas, y si falla los conserva. */
    fun onConfirmOrderClicked() {
        val form = orderPresenter.state.value
        val index = form.customerIndex ?: return
        val date = form.dateValue?.takeIf { form.canConfirm } ?: return
        launch(PROCESSING_ORDER) {
            val customer = activeCustomers.first().getOrNull(index) ?: return@launch
            val delivery = DeliveryPreference(
                form.deliveryType, form.address.takeIf { it.isNotBlank() && it != customer.address },
                form.instructions.ifBlank { null }, form.preferredTimeValue
            )
            val simple = form.editingId == null && delivery == DeliveryPreference() && form.cart.lines.all { it.isPlain }
            if (simple) {
                orderRepository.create(customer, form.cart.products(), date, form.notes)
                    .report(messages, { UiMessage.OrderCreated(it.id) }) { orderPresenter.onOrderCreated() }
            } else {
                val ids = productRepository.products.first().associate { it.product to it.id }
                val items = form.cart.lines.map { line ->
                    DraftItem(ids[line.product] ?: 0, line.size, line.extras.mapNotNull { ids[it] }, line.quantity)
                }
                val draft = OrderDraft(customer.id, items, delivery, form.notes, date)
                val editing = form.editingId
                if (editing == null) {
                    orderRepository.createDetailed(draft)
                        .report(messages, { UiMessage.OrderCreated(it.id) }) { orderPresenter.onOrderCreated() }
                } else {
                    orderRepository.update(editing, draft)
                        .report(messages, { UiMessage.OrderUpdated(it.id) }) { orderPresenter.onOrderCreated() }
                }
            }
        }
    }

    /** Avanza el pedido [orderId] al siguiente estado. */
    fun onAdvanceStatusClicked(orderId: Int) = launch(UPDATING_ORDER_STATUS) {
        orderRepository.advanceStatus(orderId).report(messages, { UiMessage.OrderAdvanced(it.id, it.status) })
    }

    /** Avisa con un mensaje que ninguna app puede atender la acción de compartir. */
    fun onNoAppAvailable() = messages.show(UiMessage.NoAppAvailable)

    /** Cancela el pedido [orderId] (En preparación o Listo). */
    fun onCancelClicked(orderId: Int) = launch(CANCELLING_ORDER) {
        orderRepository.cancel(orderId).report(messages, { UiMessage.OrderCancelled(it.id) })
    }

    private fun launch(operation: LoadingOperation, block: suspend () -> Unit) =
        progress.launch(viewModelScope, operation, { messages.show(it.toUiMessage()) }, block)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                val repositories = container.repositories
                RegistrationViewModel(
                    repositories.customers, repositories.products, repositories.orders,
                    container.progressTracker, container.userMessages, repositories.promotions
                )
            }
        }
    }
}
