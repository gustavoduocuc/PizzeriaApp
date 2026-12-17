package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.report.describePizzas
import java.time.LocalDate
import java.time.LocalTime

/**
 * Copia inmutable de un pedido para mostrarla en la interfaz. [Order] es mutable (estado y repartidor);
 * entregar copias permite que la interfaz detecte los cambios y que nadie modifique el estado
 * fuera del repositorio. [products] agrupa los productos por nombre, por ejemplo "Pepperoni x2".
 */
data class OrderSnapshot(
    val id: Int,
    val date: LocalDate,
    val customerName: String,
    val products: String,
    val total: Double,
    val status: OrderStatus,
    val deliveryPersonName: String?,
    val customerId: Long = 0,
    val lines: List<OrderLine> = emptyList(),
    val deliveryType: DeliveryType = DeliveryType.DELIVERY,
    val address: String? = null,
    val instructions: String? = null,
    val preferredTime: LocalTime? = null,
    val createdAtMillis: Long = 0,
    val notes: String? = null,
    /** Momento en que salió a reparto, o null si aún no sale. */
    val dispatchedAtMillis: Long? = null,
    /** Momento en que quedó Listo, o null. */
    val readyAtMillis: Long? = null,
    /** Descuento de promociones del administrador incluido en [total]. */
    val promotionDiscount: Double = 0.0
)

/** Línea de un pedido tal como se muestra; los ids permiten volver a editarla. */
data class OrderLine(
    val productId: Long,
    val productName: String,
    val size: PizzaSize,
    val extraIds: List<Long>,
    val extraNames: List<String>,
    val quantity: Int,
    val unitPrice: Double
)

/** Crea la copia inmutable del pedido en su estado actual. */
fun Order.toSnapshot(): OrderSnapshot = OrderSnapshot(
    id = id,
    date = date,
    customerName = customer.name,
    products = describePizzas(this),
    total = calculateTotal(),
    promotionDiscount = campaignDiscount,
    status = status,
    deliveryPersonName = deliveryPerson?.name
)
