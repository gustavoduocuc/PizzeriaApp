package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.utils.result.OperationResult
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
    val order: OrderSnapshot?,
    val id: Long = 0,
    val isActive: Boolean = true,
    /** Pedidos asignados que aún no terminan. */
    val activeDeliveries: Int = 0
)

/** Seguimiento de los repartidores de la pizzería. */
interface DeliveryRepository {

    /** Todos los repartidores, en orden de registro; emite cada vez que cambia su disponibilidad o su pedido. */
    val deliveryPeople: Flow<List<DeliveryStatus>>

    /** Activa o desactiva a un repartidor; uno con un pedido en camino no se puede desactivar. */
    suspend fun setActive(id: Long, active: Boolean): OperationResult<Unit> = OperationResult.Failure("Operación no disponible")
}
