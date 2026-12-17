package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventStatus
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.utils.format.normalizeText
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** Criterios del registro de actividad; los vacíos o null no filtran. */
data class EventFilter(
    val query: String = "",
    val types: Set<EventType> = emptySet(),
    val severity: EventSeverity? = null,
    /** Cuenta que originó el evento; [SYSTEM_ACTOR] deja solo los del sistema. */
    val actorId: Long? = null,
    val entityType: String? = null,
    val dates: DateFilter = DateFilter.ALL,
    val onlyOpenAlerts: Boolean = false
)

const val SYSTEM_ACTOR = 0L

val ActivityEvent.isOpenAlert: Boolean get() = severity == EventSeverity.ALERT && status == EventStatus.OPEN

/** Fecha y hora del evento en la zona indicada. */
fun ActivityEvent.localDateTime(zone: ZoneId = ZoneId.systemDefault()): LocalDateTime =
    LocalDateTime.ofInstant(Instant.ofEpochMilli(timestampMillis), zone)

/** Eventos que cumplen todos los criterios, conservando el orden. */
fun filterEvents(
    events: List<ActivityEvent>,
    filter: EventFilter,
    today: LocalDate,
    zone: ZoneId = ZoneId.systemDefault()
): List<ActivityEvent> {
    val query = normalizeText(filter.query)
    return events.filter { event ->
        (query.isEmpty() || normalizeText(event.message).contains(query)) &&
            (filter.types.isEmpty() || event.type in filter.types) &&
            (filter.severity == null || event.severity == filter.severity) &&
            (filter.actorId == null || (event.actorUserId ?: SYSTEM_ACTOR) == filter.actorId) &&
            (filter.entityType == null || event.entityType == filter.entityType) &&
            filter.dates.includes(event.localDateTime(zone).toLocalDate(), today) &&
            (!filter.onlyOpenAlerts || event.isOpenAlert)
    }
}

/** CSV de los eventos, con los textos entre comillas. */
fun eventsCsv(events: List<ActivityEvent>, zone: ZoneId = ZoneId.systemDefault()): String {
    fun quoted(text: String) = "\"" + text.replace("\"", "\"\"") + "\""
    return buildString {
        appendLine("fecha,tipo,severidad,estado,mensaje")
        events.forEach { event ->
            appendLine(
                listOf(
                    event.localDateTime(zone).withNano(0).toString(), event.type.name, event.severity.label,
                    event.status.name, quoted(event.message)
                ).joinToString(",")
            )
        }
    }
}
