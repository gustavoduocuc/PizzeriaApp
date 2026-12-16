package cl.duoc.pizzeriaapp.data.model

/** Canal de una notificación; coincide con los canales del sistema. */
enum class NotificationChannelType(val label: String) {
    ORDERS("Pedidos"),
    ALERTS("Alertas"),
    REMINDERS("Recordatorios"),
    SECURITY("Seguridad"),
    PROMOTIONS("Promociones")
}

/**
 * Aviso guardado en la bandeja de un usuario. [targetType] y [targetId] indican qué abre al tocarlo
 * (por ejemplo, un pedido o una promoción).
 */
data class AppNotification(
    val id: Long = 0,
    val recipientUserId: Long,
    val channel: NotificationChannelType,
    val title: String,
    val body: String,
    val createdAtMillis: Long,
    val isRead: Boolean = false,
    val targetType: String? = null,
    val targetId: Long? = null
)
