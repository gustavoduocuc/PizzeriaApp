package cl.duoc.pizzeriaapp.persistence.repository

import androidx.room.withTransaction
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.repository.Clock
import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.data.sample.createDeliveryPeople
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.data.sample.createPreloadedOrders
import cl.duoc.pizzeriaapp.data.security.PasswordHasher
import cl.duoc.pizzeriaapp.data.service.CustomerRegistry
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import cl.duoc.pizzeriaapp.persistence.PizzeriaDatabase
import cl.duoc.pizzeriaapp.persistence.entity.InventoryEntity
import cl.duoc.pizzeriaapp.persistence.entity.MetaEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderItemEntity
import cl.duoc.pizzeriaapp.persistence.entity.UserEntity
import cl.duoc.pizzeriaapp.persistence.mapping.toEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Cuenta de demostración que se crea en el primer inicio. */
internal data class DemoAccount(val email: String, val displayName: String, val password: String, val role: Role)

internal val DEMO_ACCOUNTS = listOf(
    DemoAccount("admin@pizzeria.cl", "Administrador", "Admin#2026", Role.ADMIN),
    DemoAccount("carlos@pizzeria.cl", "Carlos", "Reparto#2026", Role.DELIVERY),
    DemoAccount("marta@mail.com", "Marta Silva", "Cliente#2026", Role.CUSTOMER)
)

private const val SEEDED_KEY = "seeded"

/**
 * [DataInitializer] sobre Room: la primera vez carga el menú, el inventario, los repartidores, los clientes y los
 * pedidos de ejemplo, y las cuentas de demostración con su contraseña ya hasheada. Si la base ya tiene datos
 * (cerró y abrió la app), no hace nada: no repite ni pisa lo que el usuario cambió.
 *
 * [latency] solo se aplica cuando hay algo que cargar, igual que el almacén en memoria.
 */
internal class RoomDataInitializer(
    private val db: PizzeriaDatabase,
    private val latency: SimulatedLatency,
    private val clock: Clock,
    private val hasher: PasswordHasher
) : DataInitializer {

    private val mutex = Mutex()

    override suspend fun loadInitialData() = mutex.withLock {
        if (db.metaDao().get(SEEDED_KEY) == null) {
            delay(latency.read)
            seed()
        }
    }

    override suspend fun refresh() {
        loadInitialData()
        delay(latency.read)
    }

    private suspend fun seed() {
        val registry = CustomerRegistry()
        val menu = createMenu()
        val people = createDeliveryPeople()
        val preloaded = createPreloadedOrders(menu, registry, people)
        // Los hashes tardan; se calculan antes de abrir la transacción.
        val hashes = DemoPasswordHashes.of(hasher)
        db.withTransaction {
            val productIds = menu.associateWith { db.productDao().insert(it.toEntity()) }
            val customerIds = registry.all.associateWith { db.customerDao().insert(it.toEntity()) }
            val vehicles = mapOf("Carlos" to "Moto", "Valentina" to "Bicicleta", "Matías" to "Moto")
            val personIds = people.associate { person ->
                person.name to db.deliveryPersonDao().insert(person.toEntity().copy(vehicle = vehicles[person.name]))
            }
            db.inventoryDao().upsert(createInitialInventory().map { (ingredient, units) -> InventoryEntity(ingredient, units) })
            preloaded.forEachIndexed { index, order -> insertPreloaded(index + 1L, order, productIds, customerIds, personIds) }
            val accountLinks = mapOf(
                Role.DELIVERY to (null to personIds.getValue("Carlos")),
                Role.CUSTOMER to (customerIds.entries.first { it.key.name == "Marta Silva" }.value to null)
            )
            DEMO_ACCOUNTS.forEach { account ->
                val (customerId, personId) = accountLinks[account.role] ?: (null to null)
                db.userDao().insert(
                    UserEntity(
                        email = account.email, displayName = account.displayName, passwordHash = hashes.getValue(account.email),
                        role = account.role, customerId = customerId, deliveryPersonId = personId
                    )
                )
            }
            db.metaDao().put(MetaEntity(SEEDED_KEY, "1"))
        }
    }

    private suspend fun insertPreloaded(
        id: Long, order: Order,
        productIds: Map<cl.duoc.pizzeriaapp.data.model.Product, Long>,
        customerIds: Map<Customer, Long>,
        personIds: Map<String, Long>
    ) {
        db.orderDao().insert(
            OrderEntity(
                id = id, customerId = customerIds.getValue(order.customer),
                deliveryPersonId = order.deliveryPerson?.let { personIds.getValue(it.name) }, notes = order.notes,
                date = order.date, status = order.status, deliveryAddress = order.customer.address,
                createdAt = clock.nowMillis() + id
            )
        )
        db.orderDao().insertItems(order.products.groupingBy { it }.eachCount().map { (product, quantity) ->
            OrderItemEntity(orderId = id, productId = productIds.getValue(product), quantity = quantity, unitPrice = product.price)
        })
    }
}

/**
 * Hashes de las cuentas de demostración, calculados una sola vez por proceso: PBKDF2 es lento a propósito y las
 * pruebas reinician los datos muchas veces.
 */
private object DemoPasswordHashes {
    private var cached: Map<String, String>? = null

    @Synchronized
    fun of(hasher: PasswordHasher): Map<String, String> =
        cached ?: DEMO_ACCOUNTS.associate { it.email to hasher.hash(it.password) }.also { cached = it }
}
