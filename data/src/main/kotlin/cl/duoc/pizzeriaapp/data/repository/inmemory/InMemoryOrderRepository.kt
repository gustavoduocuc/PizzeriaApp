package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Product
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
import cl.duoc.pizzeriaapp.data.service.OrderIdGenerator
import cl.duoc.pizzeriaapp.data.service.PRODUCT_NOT_AVAILABLE_MESSAGE
import cl.duoc.pizzeriaapp.data.service.assignNearestDeliveryPerson
import cl.duoc.pizzeriaapp.data.service.calculateRequiredIngredients
import cl.duoc.pizzeriaapp.data.service.deductFromInventory
import cl.duoc.pizzeriaapp.data.service.findMissingIngredients
import cl.duoc.pizzeriaapp.data.service.ingredientLabel
import cl.duoc.pizzeriaapp.data.store.PizzeriaStore
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.result.runOperation
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.isValidQuantity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** [OrderRepository] sobre el [PizzeriaStore]; comparte con los demás repositorios el catálogo y el inventario. */
internal class InMemoryOrderRepository(private val store: PizzeriaStore) : OrderRepository {

    override val orders: Flow<List<OrderSnapshot>> = store.orders

    override suspend fun create(
        customer: Customer,
        products: List<Product>,
        date: LocalDate,
        notes: String?
    ): OperationResult<OrderSnapshot> = store.write {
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
            orderList += order
            order.toSnapshot()
        }
    }

    override suspend fun advanceStatus(orderId: Int): OperationResult<OrderSnapshot> = store.write {
        runOperation {
            val order = requireNotNull(orderList.find { it.id == orderId }) { "$ORDER_NOT_FOUND_MESSAGE: #$orderId" }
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
                OrderStatus.DELIVERED, OrderStatus.CANCELLED -> error("El pedido #$orderId $ORDER_NOT_ADVANCEABLE_MESSAGE")
            }
            order.toSnapshot()
        }
    }

    override suspend fun cancel(orderId: Int): OperationResult<OrderSnapshot> = store.write {
        runOperation {
            val order = findOrder(orderId)
            order.changeStatus(OrderStatus.CANCELLED)
            order.deliveryPerson?.isAvailable = true
            order.toSnapshot()
        }
    }

    override suspend fun markDelivered(orderId: Int): OperationResult<OrderSnapshot> = store.write {
        runOperation {
            val order = findOrder(orderId)
            order.changeStatus(OrderStatus.DELIVERED)
            order.deliveryPerson?.isAvailable = true
            order.toSnapshot()
        }
    }

    private fun PizzeriaStore.findOrder(orderId: Int): Order =
        requireNotNull(orderList.find { it.id == orderId }) { "$ORDER_NOT_FOUND_MESSAGE: #$orderId" }
}
