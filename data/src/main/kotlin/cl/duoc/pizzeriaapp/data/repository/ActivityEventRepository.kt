package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.Flow

/** Acceso al registro de actividad. */
interface ActivityEventRepository {

    /** Eventos del más reciente al más antiguo; emite cada vez que llega uno. */
    val events: Flow<List<ActivityEvent>>

    /** Guarda un evento y lo retorna con su id. */
    suspend fun record(event: ActivityEvent): OperationResult<ActivityEvent>

    /** Marca como resuelto un evento. Falla si no existe. */
    suspend fun resolve(eventId: Long): OperationResult<ActivityEvent>
}
