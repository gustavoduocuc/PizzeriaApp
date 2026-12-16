package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.DeliveryPerson
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.Flow

/**
 * Gestión de los repartidores como registros (altas, cambios y desactivación). El seguimiento de lo que lleva
 * cada uno en la interfaz es de [DeliveryRepository].
 */
interface DeliveryPersonRepository {

    /** Repartidores en orden de registro, activos o no; emite cada vez que cambian. */
    val people: Flow<List<DeliveryPerson>>

    /** Registra un repartidor. Falla si el nombre está vacío o el teléfono ya está en uso. */
    suspend fun add(person: DeliveryPerson): OperationResult<DeliveryPerson>

    /** Reemplaza los datos de un repartidor existente (el id no cambia). */
    suspend fun update(person: DeliveryPerson): OperationResult<DeliveryPerson>
}
