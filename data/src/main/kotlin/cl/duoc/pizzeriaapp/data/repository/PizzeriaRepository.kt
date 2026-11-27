package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Beverage
import cl.duoc.pizzeriaapp.data.model.Combo
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.ExtraIngredient
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.sample.createDeliveryPeople
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.data.sample.createPreloadedOrders
import cl.duoc.pizzeriaapp.data.service.ADDRESS_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.CUSTOMER_ALREADY_REGISTERED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.CUSTOMER_NOT_REGISTERED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.CustomerRegistry
import cl.duoc.pizzeriaapp.data.service.EMPTY_ORDER_MESSAGE
import cl.duoc.pizzeriaapp.data.service.INVALID_PRICE_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NAME_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NOT_ENOUGH_STOCK_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NO_DELIVERY_PERSON_MESSAGE
import cl.duoc.pizzeriaapp.data.service.ORDER_ALREADY_ON_THE_WAY_MESSAGE
import cl.duoc.pizzeriaapp.data.service.ORDER_NOT_FOUND_MESSAGE
import cl.duoc.pizzeriaapp.data.service.OrderIdGenerator
import cl.duoc.pizzeriaapp.data.service.PRODUCT_ALREADY_REGISTERED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.PRODUCT_NOT_AVAILABLE_MESSAGE
import cl.duoc.pizzeriaapp.data.service.ProductCatalog
import cl.duoc.pizzeriaapp.data.service.assignNearestDeliveryPerson
import cl.duoc.pizzeriaapp.data.service.calculateRequiredIngredients
import cl.duoc.pizzeriaapp.data.service.deductFromInventory
import cl.duoc.pizzeriaapp.data.service.findMissingIngredients
import cl.duoc.pizzeriaapp.data.service.ingredientLabel
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.result.runOperation
import cl.duoc.pizzeriaapp.utils.validation.EMAIL_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.PHONE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.formatPhone
import cl.duoc.pizzeriaapp.utils.validation.isNotBlankText
import cl.duoc.pizzeriaapp.utils.validation.isValidEmail
import cl.duoc.pizzeriaapp.utils.validation.isValidQuantity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Única fuente de verdad del estado de la pizzería, en memoria: clientes, catálogo, inventario,
 * repartidores y pedidos. Empieza con el inventario y los repartidores; [loadInitialData] carga los
 * datos de ejemplo (menú, 3 clientes y 3 pedidos precargados).
 *
 * Todas las funciones se ejecutan en [dispatcher] y de a una a la vez sobre el estado ([Mutex]),
 * así que es seguro llamarlas desde varias corrutinas. Las operaciones que pueden fallar retornan
 * [OperationResult] con un mensaje en español; las consultas retornan copias.
 *
 * [simulatedLatency] simula el tiempo de respuesta de una fuente de datos real: la carga inicial y el
 * resumen generado esperan su latencia de lectura, y las operaciones que modifican datos, la de escritura.
 * Las consultas no esperan.
 */
class PizzeriaRepository(
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val simulatedLatency: SimulatedLatency = SimulatedLatency.NONE
) : PizzeriaDataSource {

    private val mutex = Mutex()
    private val customerRegistry = CustomerRegistry()
    private val catalog = ProductCatalog()
    private val inventory = createInitialInventory()
    private val deliveryPeople = createDeliveryPeople()
    private val orders = mutableListOf<Order>()

    /** Último cliente registrado con éxito; un registro rechazado no lo cambia. */
    private var lastCustomer: Customer? = null

    /** true cuando los datos de ejemplo ya se cargaron. */
    private var initialDataLoaded = false

    /** Ejecuta [block] en [dispatcher] con acceso exclusivo al estado. */
    private suspend fun <T> locked(block: () -> T): T = withContext(dispatcher) { mutex.withLock { block() } }

    /** Espera la latencia de escritura y luego ejecuta [block] con acceso exclusivo al estado. */
    private suspend fun <T> lockedWrite(block: () -> T): T {
        delay(simulatedLatency.write)
        return locked(block)
    }

    /**
     * Carga el menú, los 3 clientes y los 3 pedidos de ejemplo, solo la primera vez. Espera la latencia
     * de lectura con el estado bloqueado: una escritura que llega durante la carga espera a que termine.
     */
    override suspend fun loadInitialData() = withContext(dispatcher) {
        mutex.withLock {
            if (!initialDataLoaded) {
                delay(simulatedLatency.read)
                createMenu().forEach { catalog.add(it) }
                orders += createPreloadedOrders(catalog.all.toList(), customerRegistry)
                lastCustomer = customerRegistry.all.lastOrNull()
                initialDataLoaded = true
            }
        }
    }

    /** Genera el resumen tras la latencia de lectura (sin bloquear el estado mientras espera). */
    override suspend fun generateSummary(): PizzeriaSummary {
        delay(simulatedLatency.read)
        return summary()
    }

    /**
     * Registra un cliente: nombre y dirección obligatorios, teléfono con formato internacional de 12 dígitos
     * (se guarda formateado) y correo opcional (vacío significa sin correo). Si ya existe un cliente igual
     * (mismo nombre y correo), falla con "Cliente ya registrado: <nombre>" sin cambiar nada.
     */
    override suspend fun registerCustomer(name: String, address: String, phone: String, email: String?): OperationResult<Customer> =
        lockedWrite {
            runOperation {
                require(isNotBlankText(name)) { NAME_REQUIRED_MESSAGE }
                require(isNotBlankText(address)) { ADDRESS_REQUIRED_MESSAGE }
                val formattedPhone = requireNotNull(formatPhone(phone)) { PHONE_ERROR_MESSAGE }
                val validEmail = email?.trim()?.ifEmpty { null }
                require(validEmail == null || isValidEmail(validEmail)) { EMAIL_ERROR_MESSAGE }
                val customer = Customer(name.trim(), formattedPhone, validEmail, address.trim())
                val registered = customerRegistry.register(customer)
                require(registered === customer) { "$CUSTOMER_ALREADY_REGISTERED_MESSAGE: ${registered.name}" }
                lastCustomer = customer
                customer
            }
        }

    /**
     * Agrega al catálogo un producto de la [category] indicada, sin ingredientes. Falla si el nombre está vacío,
     * si el precio no es mayor que 0 o si ya existe un producto igual (mismo nombre y categoría).
     */
    override suspend fun addProduct(name: String, price: Double, category: ProductCategory): OperationResult<Product> =
        lockedWrite {
            runOperation {
                require(isNotBlankText(name)) { NAME_REQUIRED_MESSAGE }
                require(price > 0.0) { INVALID_PRICE_MESSAGE }
                val product = createProduct(name.trim(), price, category)
                require(catalog.add(product)) { "$PRODUCT_ALREADY_REGISTERED_MESSAGE: $product" }
                product
            }
        }

    /** Crea el producto de la clase que corresponde a la categoría. */
    private fun createProduct(name: String, price: Double, category: ProductCategory): Product = when (category) {
        ProductCategory.PIZZA -> Pizza(name, price, emptyMap())
        ProductCategory.BEVERAGE -> Beverage(name, price)
        ProductCategory.EXTRA_INGREDIENT -> ExtraIngredient(name, price, emptyMap())
        ProductCategory.COMBO -> Combo(name, price, emptyMap())
    }

    /**
     * Crea un pedido en preparación para un cliente registrado, con productos del catálogo
     * (la cantidad de cada uno se representa repitiéndolo y debe estar en el rango permitido).
     * Si el inventario alcanza, descuenta los ingredientes; si no, falla indicando qué falta
     * sin modificar el inventario.
     */
    override suspend fun createOrder(
        customer: Customer,
        products: List<Product>,
        date: LocalDate,
        notes: String?
    ): OperationResult<OrderSnapshot> = lockedWrite {
        runOperation {
            require(products.isNotEmpty()) { EMPTY_ORDER_MESSAGE }
            val registeredCustomer = requireNotNull(customerRegistry.all.find { it == customer }) {
                "$CUSTOMER_NOT_REGISTERED_MESSAGE: ${customer.name}"
            }
            products.forEach { require(it in catalog.all) { "$PRODUCT_NOT_AVAILABLE_MESSAGE: $it" } }
            products.groupingBy { it }.eachCount().values.forEach { require(isValidQuantity(it)) { QUANTITY_ERROR_MESSAGE } }
            val required = calculateRequiredIngredients(products)
            val missing = findMissingIngredients(required, inventory)
            require(missing.isEmpty()) {
                "$NOT_ENOUGH_STOCK_MESSAGE: " +
                    missing.entries.joinToString(", ") { (ingredient, quantity) -> "${ingredientLabel(ingredient)} (faltan $quantity)" }
            }
            deductFromInventory(required, inventory)
            val order = Order(OrderIdGenerator.nextId(), registeredCustomer, products, notes?.trim()?.ifEmpty { null }, date)
            orders += order
            order.toSnapshot()
        }
    }

    /**
     * Avanza el pedido al siguiente estado: En preparación → Listo → En camino. Al pasar a En camino
     * asigna el repartidor disponible más cercano; si no hay ninguno, falla y el pedido queda Listo.
     */
    override suspend fun advanceOrderStatus(orderId: Int): OperationResult<OrderSnapshot> = lockedWrite {
        runOperation {
            val order = requireNotNull(orders.find { it.id == orderId }) { "$ORDER_NOT_FOUND_MESSAGE: #$orderId" }
            when (order.status) {
                OrderStatus.IN_PREPARATION -> order.changeStatus(OrderStatus.READY)
                OrderStatus.READY -> {
                    val deliveryPerson = checkNotNull(assignNearestDeliveryPerson(deliveryPeople)) {
                        NO_DELIVERY_PERSON_MESSAGE
                    }
                    order.deliveryPerson = deliveryPerson
                    deliveryPerson.deliverOrder(order)
                }
                OrderStatus.ON_THE_WAY -> error("El pedido #$orderId $ORDER_ALREADY_ON_THE_WAY_MESSAGE")
            }
            order.toSnapshot()
        }
    }

    /** Clientes registrados, en orden de registro. */
    override suspend fun customers(): List<Customer> = locked { customerRegistry.all.toList() }

    /** Productos del catálogo, en orden de registro. */
    override suspend fun products(): List<Product> = locked { catalog.all.toList() }

    /** Pedidos en orden de creación, como copias inmutables. */
    override suspend fun orders(): List<OrderSnapshot> = locked { orders.map { it.toSnapshot() } }

    /** Unidades disponibles de cada ingrediente (copia). */
    override suspend fun inventory(): Map<String, Int> = locked { inventory.toMap() }

    /** Total de clientes, total de pedidos y último cliente registrado con éxito. */
    override suspend fun summary(): PizzeriaSummary =
        locked { PizzeriaSummary(customerRegistry.all.size, orders.size, lastCustomer?.name) }
}
