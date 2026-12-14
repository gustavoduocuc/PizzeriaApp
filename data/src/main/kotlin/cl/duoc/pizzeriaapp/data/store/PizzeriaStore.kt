package cl.duoc.pizzeriaapp.data.store

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.toSnapshot
import cl.duoc.pizzeriaapp.data.sample.createDeliveryPeople
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.data.sample.createPreloadedOrders
import cl.duoc.pizzeriaapp.data.service.CustomerRegistry
import cl.duoc.pizzeriaapp.data.service.ProductCatalog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Lista local en memoria con el estado de la pizzería: clientes (en orden de registro), catálogo, inventario,
 * repartidores y pedidos. Es la **única** clase que sabe dónde viven los datos: los repositorios hacen todo
 * el acceso a través de ella, así que reemplazarla (por ejemplo, por una base de datos Room) no afecta a los
 * ViewModels, que solo conocen las interfaces de repositorio.
 *
 * Las escrituras ([write] y [loadInitialData]) se ejecutan en [dispatcher] y de a una a la vez ([Mutex]), así
 * que es seguro llamarlas desde varias corrutinas. Cada una publica el estado nuevo en los [StateFlow] de solo
 * lectura. [latency] simula el tiempo de respuesta de una fuente de datos real; observar los flujos no espera.
 *
 * Es `internal`: fuera de `:data` solo se ve a través de las interfaces de `repository`.
 */
internal class PizzeriaStore(
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val latency: SimulatedLatency = SimulatedLatency.NONE
) {

    private val mutex = Mutex()

    /** true cuando los datos de ejemplo ya se cargaron. */
    private var initialDataLoaded = false

    // Estado mutable: solo se toca dentro de write() o loadInitialData(), con el Mutex tomado.
    val customerRegistry = CustomerRegistry()
    val catalog = ProductCatalog()
    val inventory = createInitialInventory()
    val deliveryPeople = createDeliveryPeople()
    val orderList = mutableListOf<Order>()

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    private val _orders = MutableStateFlow<List<OrderSnapshot>>(emptyList())
    private val _deliveryPeople = MutableStateFlow(computeDeliveryStatuses())

    /** Clientes registrados, en orden de registro. */
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

    /** Productos del catálogo, en orden de registro. */
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    /** Pedidos en orden de creación, como copias inmutables. */
    val orders: StateFlow<List<OrderSnapshot>> = _orders.asStateFlow()

    /** Repartidores con su disponibilidad y el pedido que llevan, como copias inmutables. */
    val deliveryStatuses: StateFlow<List<DeliveryStatus>> = _deliveryPeople.asStateFlow()

    /**
     * Espera la latencia de escritura, ejecuta [block] con acceso exclusivo al estado y publica el estado
     * resultante en los flujos (aunque [block] retorne un fallo: sin cambios, los flujos no emiten).
     */
    suspend fun <T> write(block: PizzeriaStore.() -> T): T {
        delay(latency.write)
        return withContext(dispatcher) { mutex.withLock { block().also { publish() } } }
    }

    /**
     * Carga el menú, los 3 clientes y los 3 pedidos de ejemplo, solo la primera vez. Espera la latencia de
     * lectura con el estado bloqueado: una escritura que llega durante la carga espera a que termine.
     */
    suspend fun loadInitialData() = withContext(dispatcher) {
        mutex.withLock {
            if (!initialDataLoaded) {
                delay(latency.read)
                createMenu().forEach { catalog.add(it) }
                orderList += createPreloadedOrders(catalog.all.toList(), customerRegistry, deliveryPeople)
                initialDataLoaded = true
                publish()
            }
        }
    }

    /** Asegura la carga inicial y espera la latencia de lectura, como una lectura de una fuente real. */
    suspend fun refresh() {
        loadInitialData()
        delay(latency.read)
    }

    /** Unidades disponibles de cada ingrediente (copia). */
    suspend fun inventorySnapshot(): Map<String, Int> = withContext(dispatcher) { mutex.withLock { inventory.toMap() } }

    private fun publish() {
        _customers.value = customerRegistry.all.toList()
        _products.value = catalog.all.toList()
        _orders.value = orderList.map { it.toSnapshot() }
        _deliveryPeople.value = computeDeliveryStatuses()
    }

    /** Cada repartidor con el pedido En camino que lleva, si lo hay; los pedidos ya entregados no cuentan. */
    private fun computeDeliveryStatuses(): List<DeliveryStatus> = deliveryPeople.map { person ->
        val assigned = orderList.firstOrNull { it.status == OrderStatus.ON_THE_WAY && it.deliveryPerson === person }
        DeliveryStatus(person.name, person.phone, person.distanceKm, person.isAvailable, assigned?.toSnapshot())
    }
}
