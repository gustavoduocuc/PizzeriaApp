package cl.duoc.pizzeriaapp.data.model

/** Gravedad de un evento de actividad. */
enum class EventSeverity(val label: String) { INFO("Informativo"), WARNING("Advertencia"), ALERT("Alerta") }

/** Estado de un evento; solo las alertas pasan de abiertas a resueltas. */
enum class EventStatus { OPEN, RESOLVED }

/** Tipos de evento que registra la app. */
enum class EventType {
    LOGIN_SUCCESS, LOGIN_FAILED, ACCOUNT_LOCKED,
    PASSWORD_RESET_REQUESTED, PASSWORD_RESET_COMPLETED, PASSWORD_CHANGED,
    ORDER_CREATED, ORDER_UPDATED, ORDER_STATUS_CHANGED, ORDER_CANCELLED, ORDER_DELIVERED, ORDER_DELETED,
    CUSTOMER_CREATED, CUSTOMER_UPDATED, CUSTOMER_DELETED,
    PRODUCT_CREATED, PRODUCT_UPDATED, PRODUCT_DELETED,
    DELIVERY_PERSON_CREATED, DELIVERY_PERSON_UPDATED,
    USER_CREATED, USER_UPDATED,
    SYSTEM_ERROR
}

/**
 * Hecho registrado en la actividad de la operación. [timestampMillis] viene del `Clock`; [actorUserId] es la cuenta
 * que lo originó (null si lo generó el sistema) y [entityType] con [entityId] indican sobre qué ocurrió.
 */
data class ActivityEvent(
    val id: Long = 0,
    val timestampMillis: Long,
    val type: EventType,
    val severity: EventSeverity = EventSeverity.INFO,
    val actorUserId: Long? = null,
    val entityType: String? = null,
    val entityId: Long? = null,
    val message: String,
    val status: EventStatus = EventStatus.OPEN
)
