package cl.duoc.pizzeriaapp.persistence.repository

import androidx.room.withTransaction
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.repository.Clock
import cl.duoc.pizzeriaapp.data.repository.EventRecorder
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.toSnapshot
import cl.duoc.pizzeriaapp.data.service.CUSTOMER_NOT_REGISTERED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.EMPTY_ORDER_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NOT_ENOUGH_STOCK_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NO_DELIVERY_PERSON_MESSAGE
import cl.duoc.pizzeriaapp.data.service.ORDER_ALREADY_ON_THE_WAY_MESSAGE
import cl.duoc.pizzeriaapp.data.service.ORDER_NOT_ADVANCEABLE_MESSAGE
import cl.duoc.pizzeriaapp.data.service.ORDER_NOT_FOUND_MESSAGE
import cl.duoc.pizzeriaapp.data.service.OrderTransitions
import cl.duoc.pizzeriaapp.data.service.PRODUCT_NOT_AVAILABLE_MESSAGE
import cl.duoc.pizzeriaapp.data.service.assignNearestDeliveryPerson
import cl.duoc.pizzeriaapp.data.service.calculateRequiredIngredients
import cl.duoc.pizzeriaapp.data.service.findMissingIngredients
import cl.duoc.pizzeriaapp.data.service.ingredientLabel
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import cl.duoc.pizzeriaapp.persistence.PizzeriaDatabase
import cl.duoc.pizzeriaapp.persistence.dao.OrderWithDetails
import cl.duoc.pizzeriaapp.persistence.entity.InventoryEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderItemEntity
import cl.duoc.pizzeriaapp.persistence.mapping.toDomain
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.isValidQuantity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * [OrderRepository] sobre Room. Cada operación de escritura es una transacción: el pedido, sus líneas, el
 * inventario y el repartidor cambian juntos o no cambian. Registra en [events] lo que ocurre con cada pedido.
 */
internal class RoomOrderRepository(
    private val db: PizzeriaDatabase,
    private val latency: SimulatedLatency,
    private val clock: Clock,
    private val events: EventRecorder
) : OrderRepository {

    private val orderDao = db.orderDao()
    private val customerDao = db.customerDao()
    private val productDao = db.productDao()
    private val inventoryDao = db.inventoryDao()
    private val personDao = db.deliveryPersonDao()

    override val orders: Flow<List<OrderSnapshot>> = orderDao.observeWithDetails().map { rows ->
        rows.map { it.toDomain().toSnapshot() }
    }

    override suspend fun create(
        customer: Customer,
        products: List<Product>,
        date: LocalDate,
        notes: String?
    ): OperationResult<OrderSnapshot> {
        delay(latency.write)
        val result = runDb(CUSTOMER_NOT_REGISTERED_MESSAGE) {
            require(products.isNotEmpty()) { EMPTY_ORDER_MESSAGE }
            db.withTransaction {
                val customerRow = requireNotNull(customerDao.getAll().find { it.toDomain() == customer }) {
                    "$CUSTOMER_NOT_REGISTERED_MESSAGE: ${customer.name}"
                }
                val catalog = productDao.getAll()
                val rowsByProduct = products.distinct().associateWith { requested ->
                    requireNotNull(catalog.find { it.toDomain() == requested }) { "$PRODUCT_NOT_AVAILABLE_MESSAGE: $requested" }
                }
                val quantities = products.groupingBy { it }.eachCount()
                quantities.values.forEach { require(isValidQuantity(it)) { QUANTITY_ERROR_MESSAGE } }
                val domainProducts = products.map { rowsByProduct.getValue(it).toDomain() }
                val required = calculateRequiredIngredients(domainProducts)
                val inventory = inventoryDao.getAll().associate { it.ingredient to it.units }
                val missing = findMissingIngredients(required, inventory)
                require(missing.isEmpty()) {
                    "$NOT_ENOUGH_STOCK_MESSAGE: " +
                        missing.entries.joinToString(", ") { (ingredient, quantity) -> "${ingredientLabel(ingredient)} (faltan $quantity)" }
                }
                inventoryDao.upsert(required.map { (ingredient, used) -> InventoryEntity(ingredient, inventory.getValue(ingredient) - used) })
                val orderId = orderDao.insert(
                    OrderEntity(
                        customerId = customerRow.id, notes = notes?.trim()?.ifEmpty { null }, date = date,
                        deliveryAddress = customerRow.address, createdAt = clock.nowMillis()
                    )
                )
                orderDao.insertItems(quantities.map { (product, quantity) ->
                    val row = rowsByProduct.getValue(product)
                    OrderItemEntity(orderId = orderId, productId = row.id, quantity = quantity, unitPrice = row.price)
                })
                loadSnapshot(orderId)
            }
        }
        if (result is OperationResult.Success) {
            events.record(EventType.ORDER_CREATED, "Pedido #${result.value.id} creado para ${result.value.customerName}", entityType = ORDER_ENTITY, entityId = result.value.id.toLong())
        }
        return result
    }

    override suspend fun advanceStatus(orderId: Int): OperationResult<OrderSnapshot> {
        delay(latency.write)
        var previous: OrderStatus? = null
        val result = runDb(ORDER_NOT_FOUND_MESSAGE) {
            db.withTransaction {
                val details = findDetails(orderId)
                val order = details.toDomain()
                previous = order.status
                val next = when (order.status) {
                    OrderStatus.IN_PREPARATION -> OrderStatus.READY
                    OrderStatus.READY -> if (order.deliveryType == DeliveryType.DELIVERY) {
                        val people = personDao.getAll().filter { it.active }.map { it.toDomain() }
                        val assigned = checkNotNull(assignNearestDeliveryPerson(people)) { NO_DELIVERY_PERSON_MESSAGE }
                        personDao.setAvailable(assigned.id, false)
                        orderDao.update(details.order.copy(deliveryPersonId = assigned.id))
                        OrderStatus.ON_THE_WAY
                    } else {
                        OrderTransitions.nextStatus(order.status, order.deliveryType)!!
                    }
                    OrderStatus.ON_THE_WAY -> error("El pedido #$orderId $ORDER_ALREADY_ON_THE_WAY_MESSAGE")
                    OrderStatus.DELIVERED, OrderStatus.CANCELLED -> error("El pedido #$orderId $ORDER_NOT_ADVANCEABLE_MESSAGE")
                }
                order.changeStatus(next)
                setStatus(orderId.toLong(), next)
                loadSnapshot(orderId.toLong())
            }
        }
        if (result is OperationResult.Success) {
            events.record(
                EventType.ORDER_STATUS_CHANGED, "Pedido #$orderId: ${previous?.label} → ${result.value.status.label}",
                entityType = ORDER_ENTITY, entityId = orderId.toLong()
            )
        }
        return result
    }

    override suspend fun cancel(orderId: Int): OperationResult<OrderSnapshot> =
        finish(orderId, OrderStatus.CANCELLED, EventType.ORDER_CANCELLED, "Pedido #$orderId cancelado")

    override suspend fun markDelivered(orderId: Int): OperationResult<OrderSnapshot> =
        finish(orderId, OrderStatus.DELIVERED, EventType.ORDER_DELIVERED, "Pedido #$orderId entregado")

    /** Lleva el pedido a un estado final y libera a su repartidor, si tenía. */
    private suspend fun finish(orderId: Int, target: OrderStatus, type: EventType, message: String): OperationResult<OrderSnapshot> {
        delay(latency.write)
        val result = runDb(ORDER_NOT_FOUND_MESSAGE) {
            db.withTransaction {
                val details = findDetails(orderId)
                details.toDomain().changeStatus(target)
                details.deliveryPerson?.let { personDao.setAvailable(it.id, true) }
                setStatus(orderId.toLong(), target)
                loadSnapshot(orderId.toLong())
            }
        }
        if (result is OperationResult.Success) events.record(type, message, entityType = ORDER_ENTITY, entityId = orderId.toLong())
        return result
    }

    private suspend fun findDetails(orderId: Int): OrderWithDetails =
        requireNotNull(orderDao.findWithDetails(orderId.toLong())) { "$ORDER_NOT_FOUND_MESSAGE: #$orderId" }

    private suspend fun setStatus(orderId: Long, status: OrderStatus) {
        orderDao.update(requireNotNull(orderDao.findById(orderId)).copy(status = status))
    }

    private suspend fun loadSnapshot(orderId: Long): OrderSnapshot =
        requireNotNull(orderDao.findWithDetails(orderId)).toDomain().toSnapshot()

    private companion object {
        const val ORDER_ENTITY = "order"
    }
}
