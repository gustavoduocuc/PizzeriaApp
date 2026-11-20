package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.report.describePizzas
import java.time.LocalDate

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
    val deliveryPersonName: String?
)

/** Crea la copia inmutable del pedido en su estado actual. */
fun Order.toSnapshot(): OrderSnapshot = OrderSnapshot(
    id = id,
    date = date,
    customerName = customer.name,
    products = describePizzas(this),
    total = calculateTotal(),
    status = status,
    deliveryPersonName = deliveryPerson?.name
)
