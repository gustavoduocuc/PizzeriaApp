package cl.duoc.pizzeriaapp.ui.fakes

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.repository.CustomerRepository
import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.data.repository.DeliveryRepository
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.ProductListing
import cl.duoc.pizzeriaapp.data.repository.ProductRepository
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate

// Dobles de los repositorios del Model: implementan las interfaces, guardan el estado en un MutableStateFlow
// (se puede emitir un valor nuevo desde la prueba) y cuentan las llamadas.

fun customer(name: String, email: String? = null) = Customer(name, "+56 (912) 345-6789", email, "Calle 1")

fun snapshot(id: Int, status: OrderStatus = OrderStatus.IN_PREPARATION) =
    OrderSnapshot(id, LocalDate.of(2026, 11, 20), "Luis Rojas", "Pepperoni x1", 9990.0, status, null)

class FakeCustomerRepository(initial: List<Customer> = emptyList()) : CustomerRepository {
    val state = MutableStateFlow(initial)
    var registerCalls = 0
    var failure: Exception? = null
    var delayMillis = 0L
    override val customers = state

    override suspend fun register(name: String, address: String, phone: String, email: String?): OperationResult<Customer> {
        registerCalls++
        delay(delayMillis)
        failure?.let { throw it }
        val customer = Customer(name, phone, email?.ifBlank { null }, address)
        if (customer in state.value) return OperationResult.Failure("Cliente ya registrado: $name")
        state.value = state.value + customer
        return OperationResult.Success(customer)
    }
}

class FakeProductRepository(initial: List<ProductListing> = emptyList()) : ProductRepository {
    val state = MutableStateFlow(initial)
    var addCalls = 0
    var delayMillis = 0L
    override val products = state

    override suspend fun add(name: String, price: Double, category: ProductCategory): OperationResult<Product> {
        addCalls++
        delay(delayMillis)
        val product = Pizza(name, price, emptyMap())
        if (state.value.any { it.product == product }) return OperationResult.Failure("Producto ya registrado: $product")
        state.value = state.value + ProductListing(product, false, null)
        return OperationResult.Success(product)
    }
}

class FakeOrderRepository(initial: List<OrderSnapshot> = emptyList()) : OrderRepository {
    val state = MutableStateFlow(initial)
    var createCalls = 0
    var nextCreateResult: OperationResult<OrderSnapshot>? = null
    var lastProducts: List<Product> = emptyList()
    override val orders = state

    override suspend fun create(customer: Customer, products: List<Product>, date: LocalDate, notes: String?): OperationResult<OrderSnapshot> {
        createCalls++
        lastProducts = products
        nextCreateResult?.let { return it }
        val order = snapshot(state.value.size + 1)
        state.value = state.value + order
        return OperationResult.Success(order)
    }

    override suspend fun advanceStatus(orderId: Int): OperationResult<OrderSnapshot> {
        val order = state.value.firstOrNull { it.id == orderId }
            ?: return OperationResult.Failure("Pedido no encontrado: #$orderId")
        val advanced = order.copy(status = OrderStatus.READY)
        state.value = state.value.map { if (it.id == orderId) advanced else it }
        return OperationResult.Success(advanced)
    }

    override suspend fun cancel(orderId: Int): OperationResult<OrderSnapshot> = changeTo(orderId, OrderStatus.CANCELLED)

    override suspend fun markDelivered(orderId: Int): OperationResult<OrderSnapshot> = changeTo(orderId, OrderStatus.DELIVERED)

    private fun changeTo(orderId: Int, status: OrderStatus): OperationResult<OrderSnapshot> {
        val order = state.value.firstOrNull { it.id == orderId }
            ?: return OperationResult.Failure("Pedido no encontrado: #$orderId")
        val changed = order.copy(status = status)
        state.value = state.value.map { if (it.id == orderId) changed else it }
        return OperationResult.Success(changed)
    }
}

/** Repartidores en un [MutableStateFlow], para emitir cambios desde la prueba. */
class FakeDeliveryRepository(initial: List<DeliveryStatus> = emptyList()) : DeliveryRepository {
    val state = MutableStateFlow(initial)
    override val deliveryPeople = state
}

/** Inicializador que cuenta las llamadas, puede fallar y puede tardar [delayMillis] (tiempo virtual). */
class FakeDataInitializer(var delayMillis: Long = 0) : DataInitializer {
    var loadCalls = 0
    var refreshCalls = 0
    var failLoad = false
    var failRefresh = false

    override suspend fun loadInitialData() {
        loadCalls++
        delay(delayMillis)
        if (failLoad) throw java.io.IOException("Sin conexión")
    }

    override suspend fun refresh() {
        refreshCalls++
        delay(delayMillis)
        if (failRefresh) throw java.io.IOException("Sin conexión")
        if (failLoad) throw java.io.IOException("Sin conexión")
    }
}
