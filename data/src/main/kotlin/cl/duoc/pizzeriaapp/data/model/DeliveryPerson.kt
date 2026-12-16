package cl.duoc.pizzeriaapp.data.model

/**
 * Repartidor de pedidos. Equivale a la clase Repartidor.
 */
class DeliveryPerson(
    name: String,
    phone: String,
    email: String?,
    val distanceKm: Double,
    var isAvailable: Boolean,
    /** Id en la base de datos; 0 mientras el repartidor no se haya guardado. */
    val id: Long = 0,
    val vehicle: String? = null,
    /** Un repartidor inactivo no recibe pedidos nuevos. */
    val isActive: Boolean = true
) : User(name, phone, email) {

    /** Agrega la distancia y la disponibilidad a la descripción del usuario. */
    override fun describe(): String {
        val availability = if (isAvailable) "disponible" else "no disponible"
        return "${super.describe()} | Distancia: $distanceKm km | $availability"
    }

    /**
     * Lleva el pedido al cliente: lo pasa a ON_THE_WAY, marca al repartidor
     * como no disponible y retorna el mensaje de la entrega.
     * Equivale a entregarPedido() del enunciado.
     * @throws IllegalStateException si el pedido no está listo para salir.
     */
    fun deliverOrder(order: Order): String {
        order.changeStatus(OrderStatus.ON_THE_WAY)
        isAvailable = false
        return "$name lleva el pedido #${order.id} a ${order.customer.address}."
    }
}
