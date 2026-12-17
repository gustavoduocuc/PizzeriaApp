package cl.duoc.pizzeriaapp.persistence.repository

import cl.duoc.pizzeriaapp.persistence.entity.MetaEntity
import kotlinx.coroutines.flow.combine
import cl.duoc.pizzeriaapp.data.repository.DeletedOrder
import cl.duoc.pizzeriaapp.data.repository.OrderDraft
import cl.duoc.pizzeriaapp.data.repository.OrderLine
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.model.OrderItem
import cl.duoc.pizzeriaapp.persistence.entity.ProductEntity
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
import cl.duoc.pizzeriaapp.data.service.activePromotionPercents
import cl.duoc.pizzeriaapp.data.service.calculateRequiredIngredients
import cl.duoc.pizzeriaapp.data.service.campaignDiscountOf
import cl.duoc.pizzeriaapp.data.model.withPrice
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
    private val promotionDao = db.promotionDao()

    override val orders: Flow<List<OrderSnapshot>> =
        combine(
            orderDao.observeWithDetails(), productDao.observeAll(),
            db.metaDao().observeByPrefix(DISPATCH_KEY), db.metaDao().observeByPrefix(READY_KEY)
        ) { rows, catalog, dispatched, ready ->
            val byId = catalog.associateBy { it.id }
            val marks = (dispatched + ready).associate { it.key to it.value.toLong() }
            rows.map {
                it.toSnapshot(byId).copy(
                    dispatchedAtMillis = marks["$DISPATCH_KEY${it.order.id}"],
                    readyAtMillis = marks["$READY_KEY${it.order.id}"]
                )
            }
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
                val percents = activePromotionPercents(promotionDao.getAll().map { it.toDomain() }, catalog.associate { it.id to it.toDomain() }, date)
                val orderId = orderDao.insert(
                    OrderEntity(
                        customerId = customerRow.id, notes = notes?.trim()?.ifEmpty { null }, date = date,
                        deliveryAddress = customerRow.address, createdAt = clock.nowMillis(),
                        promotionDiscount = campaignDiscountOf(domainProducts, percents, date)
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
                        markDispatched(orderId.toLong())
                        OrderStatus.ON_THE_WAY
                    } else {
                        OrderTransitions.nextStatus(order.status, order.deliveryType)!!
                    }
                    OrderStatus.ON_THE_WAY -> error("El pedido #$orderId $ORDER_ALREADY_ON_THE_WAY_MESSAGE")
                    OrderStatus.DELIVERED, OrderStatus.CANCELLED -> error("El pedido #$orderId $ORDER_NOT_ADVANCEABLE_MESSAGE")
                }
                order.changeStatus(next)
                if (next == OrderStatus.READY) db.metaDao().put(MetaEntity("$READY_KEY$orderId", clock.nowMillis().toString()))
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

    override suspend fun assign(orderId: Int, deliveryPersonId: Long): OperationResult<OrderSnapshot> {
        delay(latency.write)
        var courier = ""
        val result = runDb(ORDER_NOT_FOUND_MESSAGE) {
            db.withTransaction {
                val order = findDetails(orderId).order
                check(order.status == OrderStatus.READY && order.deliveryType == DeliveryType.DELIVERY) {
                    "Solo se asigna un pedido Listo con entrega a domicilio"
                }
                val person = personDao.getAll().find { it.id == deliveryPersonId && it.active && it.available }
                checkNotNull(person) { NO_DELIVERY_PERSON_MESSAGE }
                courier = person.name
                personDao.setAvailable(person.id, false)
                orderDao.update(order.copy(deliveryPersonId = person.id))
                markDispatched(order.id)
                setStatus(order.id, OrderStatus.ON_THE_WAY)
                loadSnapshot(order.id)
            }
        }
        if (result is OperationResult.Success) {
            record(EventType.ORDER_STATUS_CHANGED, "Pedido #$orderId en camino con $courier", orderId)
        }
        return result
    }

    private suspend fun markDispatched(orderId: Long) =
        db.metaDao().put(MetaEntity("$DISPATCH_KEY$orderId", clock.nowMillis().toString()))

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
        requireNotNull(orderDao.findWithDetails(orderId)).toSnapshot(productDao.getAll().associateBy { it.id })

    /** Pedido de dominio más el detalle de sus líneas y su entrega. */
    private fun OrderWithDetails.toSnapshot(catalog: Map<Long, ProductEntity>): OrderSnapshot {
        val lines = items.sortedBy { it.item.id }.map { line ->
            OrderLine(
                productId = line.item.productId, productName = line.product.name, size = line.item.size,
                extraIds = line.item.extraIds, extraNames = line.item.extraIds.mapNotNull { catalog[it]?.name },
                quantity = line.item.quantity, unitPrice = line.item.unitPrice
            )
        }
        val base = toDomain().toSnapshot()
        val customized = lines.any { it.size != PizzaSize.MEDIUM || it.extraIds.isNotEmpty() }
        return base.copy(
            products = if (!customized) base.products else lines.joinToString(", ") { line ->
                val detail = listOfNotNull(line.size.label.takeIf { line.size != PizzaSize.MEDIUM }) + line.extraNames.map { "+ $it" }
                line.productName + (if (detail.isEmpty()) "" else detail.joinToString(", ", " (", ")")) + " x${line.quantity}"
            },
            customerId = order.customerId, lines = lines, deliveryType = order.deliveryType, address = order.deliveryAddress,
            instructions = order.deliveryInstructions, preferredTime = order.preferredTime,
            createdAtMillis = order.createdAt, notes = order.notes
        )
    }

    override suspend fun createDetailed(draft: OrderDraft): OperationResult<OrderSnapshot> {
        delay(latency.write)
        val result = runDb(CUSTOMER_NOT_REGISTERED_MESSAGE) {
            db.withTransaction {
                val customer = requireNotNull(customerDao.findById(draft.customerId)) { CUSTOMER_NOT_REGISTERED_MESSAGE }
                val items = buildItems(draft)
                takeStock(items)
                val orderId = orderDao.insert(
                    OrderEntity(
                        customerId = customer.id, date = draft.date, createdAt = clock.nowMillis(),
                        promotionDiscount = campaignDiscountFor(items, draft.date)
                    ).withDelivery(draft, customer.address)
                )
                orderDao.insertItems(items.map { it.copy(orderId = orderId) })
                loadSnapshot(orderId)
            }
        }
        if (result is OperationResult.Success) {
            record(EventType.ORDER_CREATED, "Pedido #${result.value.id} creado para ${result.value.customerName}", result.value.id)
        }
        return result
    }

    override suspend fun update(orderId: Int, draft: OrderDraft): OperationResult<OrderSnapshot> {
        delay(latency.write)
        val result = runDb(ORDER_NOT_FOUND_MESSAGE) {
            db.withTransaction {
                val order = findDetails(orderId).order
                check(order.status == OrderStatus.IN_PREPARATION) { "Solo se puede editar un pedido en preparación" }
                val customer = requireNotNull(customerDao.findById(draft.customerId)) { CUSTOMER_NOT_REGISTERED_MESSAGE }
                returnStock(orderDao.itemsOf(order.id))
                val items = buildItems(draft)
                takeStock(items)
                orderDao.deleteItems(order.id)
                orderDao.insertItems(items.map { it.copy(orderId = order.id) })
                orderDao.update(
                    order.copy(customerId = customer.id, date = draft.date, promotionDiscount = campaignDiscountFor(items, draft.date))
                        .withDelivery(draft, customer.address)
                )
                loadSnapshot(order.id)
            }
        }
        if (result is OperationResult.Success) record(EventType.ORDER_UPDATED, "Pedido #$orderId editado", orderId)
        return result
    }

    override suspend fun delete(orderId: Int, actorRole: Role): OperationResult<DeletedOrder> {
        delay(latency.write)
        val result = runDb(ORDER_NOT_FOUND_MESSAGE) {
            require(actorRole == Role.ADMIN) { "Solo un administrador puede eliminar pedidos" }
            db.withTransaction {
                val order = findDetails(orderId).order
                val items = orderDao.itemsOf(order.id)
                // Lo que aún no se cocina vuelve al inventario.
                if (order.status == OrderStatus.IN_PREPARATION) returnStock(items)
                if (order.status == OrderStatus.ON_THE_WAY) order.deliveryPersonId?.let { personDao.setAvailable(it, true) }
                orderDao.deleteById(order.id)
                DeletedOrder(orderId, RemovedRows(order, items))
            }
        }
        if (result is OperationResult.Success) record(EventType.ORDER_DELETED, "Pedido #$orderId eliminado", orderId)
        return result
    }

    override suspend fun restore(deleted: DeletedOrder): OperationResult<OrderSnapshot> {
        val result = runDb("El pedido #${deleted.orderId} ya existe") {
            val rows = requireNotNull(deleted.payload as? RemovedRows) { ORDER_NOT_FOUND_MESSAGE }
            db.withTransaction {
                if (rows.order.status == OrderStatus.IN_PREPARATION) takeStock(rows.items)
                if (rows.order.status == OrderStatus.ON_THE_WAY) rows.order.deliveryPersonId?.let { personDao.setAvailable(it, false) }
                orderDao.insert(rows.order)
                orderDao.insertItems(rows.items)
                loadSnapshot(rows.order.id)
            }
        }
        if (result is OperationResult.Success) record(EventType.ORDER_UPDATED, "Pedido #${deleted.orderId} restaurado", deleted.orderId)
        return result
    }

    private class RemovedRows(val order: OrderEntity, val items: List<OrderItemEntity>)

    private suspend fun record(type: EventType, message: String, orderId: Int) =
        events.record(type, message, entityType = ORDER_ENTITY, entityId = orderId.toLong())

    private fun OrderEntity.withDelivery(draft: OrderDraft, customerAddress: String): OrderEntity {
        val delivery = draft.delivery.type == DeliveryType.DELIVERY
        return copy(
            notes = draft.notes?.trim()?.ifEmpty { null },
            deliveryType = draft.delivery.type,
            deliveryAddress = if (delivery) draft.delivery.address?.trim()?.ifEmpty { null } ?: customerAddress else null,
            deliveryInstructions = draft.delivery.instructions?.trim()?.ifEmpty { null },
            preferredTime = draft.delivery.preferredTime
        )
    }

    /** Líneas a guardar, con el precio calculado con el menú vigente. */
    private suspend fun buildItems(draft: OrderDraft): List<OrderItemEntity> {
        require(draft.items.isNotEmpty()) { EMPTY_ORDER_MESSAGE }
        val catalog = productDao.getAll().associateBy { it.id }
        fun row(id: Long) = requireNotNull(catalog[id]?.takeIf { it.available }) { PRODUCT_NOT_AVAILABLE_MESSAGE }
        return draft.items.map { item ->
            require(isValidQuantity(item.quantity)) { QUANTITY_ERROR_MESSAGE }
            val product = row(item.productId).toDomain()
            val extras = item.extraIds.map { row(it).toDomain() }
            OrderItemEntity(
                orderId = 0, productId = item.productId, size = item.size, extraIds = item.extraIds,
                quantity = item.quantity, unitPrice = OrderItem.priceOf(product, item.size, extras)
            )
        }
    }

    /** Descuento de las promociones vigentes en [date] para [items], con el precio unitario ya guardado en cada línea. */
    private suspend fun campaignDiscountFor(items: List<OrderItemEntity>, date: LocalDate): Double {
        val catalog = productDao.getAll().associate { it.id to it.toDomain() }
        val percents = activePromotionPercents(promotionDao.getAll().map { it.toDomain() }, catalog, date)
        val units = items.flatMap { line ->
            val product = catalog.getValue(line.productId).withPrice(line.unitPrice)
            List(line.quantity) { product }
        }
        return campaignDiscountOf(units, percents, date)
    }

    private suspend fun ingredientsOf(items: List<OrderItemEntity>): Map<String, Int> {
        val catalog = productDao.getAll().associateBy { it.id }
        val used = items.flatMap { line ->
            (listOf(line.productId) + line.extraIds).mapNotNull { catalog[it]?.toDomain() }
                .flatMap { product -> List(line.quantity) { product } }
        }
        return calculateRequiredIngredients(used)
    }

    private suspend fun takeStock(items: List<OrderItemEntity>) {
        val required = ingredientsOf(items)
        val inventory = inventoryDao.getAll().associate { it.ingredient to it.units }
        val missing = findMissingIngredients(required, inventory)
        require(missing.isEmpty()) {
            "$NOT_ENOUGH_STOCK_MESSAGE: " +
                missing.entries.joinToString(", ") { (ingredient, quantity) -> "${ingredientLabel(ingredient)} (faltan $quantity)" }
        }
        inventoryDao.upsert(required.map { (ingredient, used) -> InventoryEntity(ingredient, inventory.getValue(ingredient) - used) })
    }

    private suspend fun returnStock(items: List<OrderItemEntity>) {
        val inventory = inventoryDao.getAll().associate { it.ingredient to it.units }
        inventoryDao.upsert(ingredientsOf(items).map { (ingredient, used) -> InventoryEntity(ingredient, (inventory[ingredient] ?: 0) + used) })
    }

    private companion object {
        const val ORDER_ENTITY = "order"
        const val DISPATCH_KEY = "dispatch_"
        const val READY_KEY = "ready_"
    }
}
