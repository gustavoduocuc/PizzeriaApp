package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.DeliveryPerson
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.report.buildNotification
import cl.duoc.pizzeriaapp.data.report.buildPromotionalProducts
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.result.runOperation

/**
 * Combina dos pedidos con el operador +. Si no se pueden combinar, retorna [OperationResult.Failure]
 * con el mensaje de la regla incumplida (que se muestra como "Error: <mensaje>"), sin lanzar la excepción.
 */
fun combineOrders(first: Order, second: Order): OperationResult<Order> = runOperation { first + second }

/** Resultado de intentar aceptar un pedido. */
sealed interface OrderAcceptance {

    /** Pedido aceptado y los mensajes generados (confirmación, promocionables, entrega y notificación). */
    data class Accepted(val order: Order, val messages: List<String>) : OrderAcceptance

    /** Pedido rechazado por falta de stock: ingrediente -> unidades que faltan. */
    data class Rejected(val missing: Map<String, Int>) : OrderAcceptance
}

/**
 * Acepta un pedido en preparación si el inventario alcanza: lo deja listo, descuenta el inventario,
 * asigna el repartidor disponible más cercano y genera la notificación al cliente.
 * Si falta stock, retorna los ingredientes faltantes sin modificar el pedido ni el inventario.
 * @throws IllegalStateException si el pedido no está en preparación.
 */
fun acceptOrder(
    order: Order,
    inventory: MutableMap<String, Int>,
    deliveryPeople: List<DeliveryPerson>
): OrderAcceptance {
    val required = calculateRequiredIngredients(order.products)
    val missing = findMissingIngredients(required, inventory)
    if (missing.isNotEmpty()) {
        return OrderAcceptance.Rejected(missing)
    }
    order.changeStatus(OrderStatus.READY)
    deductFromInventory(required, inventory)
    val messages = mutableListOf("Pedido confirmado.")
    messages += buildPromotionalProducts(order.products)
    val deliveryPerson = assignNearestDeliveryPerson(deliveryPeople)
    if (deliveryPerson != null) {
        order.deliveryPerson = deliveryPerson
        messages += deliveryPerson.deliverOrder(order)
    } else {
        messages += "No hay repartidores disponibles: el pedido queda en estado ${order.status.label}."
    }
    buildNotification(order)?.let { messages += it }
    return OrderAcceptance.Accepted(order, messages)
}
