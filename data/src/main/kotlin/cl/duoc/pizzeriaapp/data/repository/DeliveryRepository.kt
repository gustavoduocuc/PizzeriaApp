package cl.duoc.pizzeriaapp.data.repository

import kotlinx.coroutines.flow.Flow

/**
 * Copia inmutable de un repartidor para mostrarla en la interfaz: sus datos, su disponibilidad y el pedido
 * que lleva En camino ([order]), o null si no lleva ninguno. Como [OrderSnapshot], evita exponer el
 * [cl.duoc.pizzeriaapp.data.model.DeliveryPerson] mutable.
 */
data class DeliveryStatus(
    val name: String,
    val phone: String,
    val distanceKm: Double,
    val isAvailable: Boolean,
    val order: OrderSnapshot?
)

/** Seguimiento de los repartidores de la pizzería. */
interface DeliveryRepository {

    /** Todos los repartidores, en orden de registro; emite cada vez que cambia su disponibilidad o su pedido. */
    val deliveryPeople: Flow<List<DeliveryStatus>>
}
