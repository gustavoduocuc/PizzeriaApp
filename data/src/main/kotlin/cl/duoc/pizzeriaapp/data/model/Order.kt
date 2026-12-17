package cl.duoc.pizzeriaapp.data.model

import cl.duoc.pizzeriaapp.data.service.DIFFERENT_CUSTOMER_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.data.service.DIFFERENT_DATE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NOTES_SEPARATOR
import cl.duoc.pizzeriaapp.data.service.NOT_IN_PREPARATION_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.data.service.OrderIdGenerator
import cl.duoc.pizzeriaapp.data.service.OrderTransitions
import cl.duoc.pizzeriaapp.data.service.OrderTotals
import cl.duoc.pizzeriaapp.data.service.calculateOrderTotals
import java.time.LocalDate

/**
 * Pedido de un cliente. Equivale a la clase Pedido
 * La cantidad de pizzas se representa repitiendo el [Product] en [products].
 */
class Order(
    val id: Int,
    val customer: Customer,
    val products: List<Product>,
    val notes: String?,
    val date: LocalDate,
    /** Estado con el que nace el pedido; solo difiere de En preparación al reconstruirlo desde la base de datos. */
    initialStatus: OrderStatus = OrderStatus.IN_PREPARATION,
    /** Forma de entrega: define las transiciones permitidas (el retiro no pasa por En camino). */
    val deliveryType: DeliveryType = DeliveryType.DELIVERY,
    /**
     * Descuento de promociones del administrador aplicado al crear el pedido. Se guarda con el pedido: cambiar o
     * vencer una promoción después no lo recalcula.
     */
    val campaignDiscount: Double = 0.0
) {
    /** Estado actual; solo se modifica con [changeStatus]. */
    var status: OrderStatus = initialStatus
        private set

    /** Repartidor asignado, o null si aún no tiene. */
    var deliveryPerson: DeliveryPerson? = null

    private fun totals(): OrderTotals = calculateOrderTotals(products, date, campaignDiscount)

    /** Suma de los precios de todos los productos del pedido. */
    fun calculateSubtotal(): Double = products.sumOf { it.price }

    /** Descuento aplicado según la cantidad de pizzas. */
    fun calculateQuantityDiscount(): Double = totals().quantityDiscount

    /** Descuento por promoción sobre los productos promocionables, si la fecha está en el periodo. */
    fun calculatePromotionDiscount(): Double = totals().promotionDiscount

    /** Descuento de promociones del administrador guardado con el pedido. */
    fun calculateCampaignDiscount(): Double = totals().campaignDiscount

    /** Impuesto (IVA) sobre el subtotal menos los descuentos. */
    fun calculateTax(): Double = totals().tax

    /** Total final con descuentos e impuesto. */
    fun calculateTotal(): Double = totals().total

    /**
     * Cambia el estado validando la transición con [OrderTransitions]: IN_PREPARATION -> READY -> ON_THE_WAY ->
     * DELIVERED (en retiro, READY -> DELIVERED) y cancelar (CANCELLED) únicamente desde IN_PREPARATION o READY.
     * DELIVERED y CANCELLED son estados finales.
     * @throws IllegalStateException si la transición no está permitida.
     */
    fun changeStatus(newStatus: OrderStatus) {
        if (!OrderTransitions.isAllowed(status, newStatus, deliveryType)) {
            throw IllegalStateException("Transición no permitida: ${status.label} -> ${newStatus.label}")
        }
        status = newStatus
    }

    /**
     * Equivale a combinar pedidos con el operador +.
     * Crea un pedido nuevo con un id nuevo de [OrderIdGenerator], los productos de ambos, el cliente y la fecha
     * (comunes a los dos), las notas no nulas unidas con [NOTES_SEPARATOR], en preparación y sin repartidor.
     * Los originales no cambian y los totales se recalculan a partir de los productos combinados.
     * Valida en este orden y el id se genera solo si la combinación es válida:
     * @throws IllegalArgumentException si los pedidos son de clientes distintos (comparados con ==).
     * @throws IllegalArgumentException si los pedidos tienen fechas distintas, para que la promoción solo
     * se aplique a productos con derecho a ella.
     * @throws IllegalStateException si alguno de los dos no está en preparación.
     */
    operator fun plus(other: Order): Order {
        require(customer == other.customer) { DIFFERENT_CUSTOMER_ERROR_MESSAGE }
        require(date == other.date) { DIFFERENT_DATE_ERROR_MESSAGE }
        check(status == OrderStatus.IN_PREPARATION && other.status == OrderStatus.IN_PREPARATION) {
            NOT_IN_PREPARATION_ERROR_MESSAGE
        }
        return Order(
            OrderIdGenerator.nextId(), customer, products + other.products, combineNotes(notes, other.notes), date,
            campaignDiscount = campaignDiscount + other.campaignDiscount
        )
    }

    /** Une las notas no nulas con [NOTES_SEPARATOR], o retorna null si ninguna existe. */
    private fun combineNotes(first: String?, second: String?): String? =
        listOfNotNull(first, second).joinToString(NOTES_SEPARATOR).ifEmpty { null }

    /** Permite desestructurar Pedido: cliente. */
    operator fun component1(): Customer = customer

    /** Permite desestructurar Pedido: productos. */
    operator fun component2(): List<Product> = products

    /** Permite desestructurar Pedido: total calculado. */
    operator fun component3(): Double = calculateTotal()
}
