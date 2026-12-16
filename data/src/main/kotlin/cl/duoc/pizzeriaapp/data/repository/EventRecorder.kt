package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventType

/** Puerto con el que los casos de uso y los repositorios registran lo que ocurre en la operación. */
interface EventRecorder {

    /** Registra un evento. Nunca falla hacia quien llama: un error al guardarlo no debe interrumpir la operación. */
    suspend fun record(
        type: EventType,
        message: String,
        severity: EventSeverity = EventSeverity.INFO,
        actorUserId: Long? = null,
        entityType: String? = null,
        entityId: Long? = null
    )
}

/** [EventRecorder] que guarda los eventos en un [ActivityEventRepository] con la hora de [clock]. */
class RepositoryEventRecorder(
    private val events: ActivityEventRepository,
    private val clock: Clock = SystemTimeClock,
    private val currentActor: suspend () -> Long? = { null }
) : EventRecorder {

    override suspend fun record(
        type: EventType,
        message: String,
        severity: EventSeverity,
        actorUserId: Long?,
        entityType: String?,
        entityId: Long?
    ) {
        events.record(ActivityEvent(
            timestampMillis = clock.nowMillis(), type = type, severity = severity, actorUserId = actorUserId ?: currentActor(),
            entityType = entityType, entityId = entityId, message = message
        ))
    }
}

/** [EventRecorder] que descarta los eventos; para componentes que no registran actividad. */
object NoOpEventRecorder : EventRecorder {
    override suspend fun record(
        type: EventType, message: String, severity: EventSeverity, actorUserId: Long?, entityType: String?, entityId: Long?
    ) = Unit
}
