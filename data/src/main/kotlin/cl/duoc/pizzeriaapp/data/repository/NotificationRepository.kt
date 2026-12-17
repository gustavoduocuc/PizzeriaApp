package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.Flow

/** Bandeja de notificaciones de cada usuario. */
interface NotificationRepository {

    /** Avisos de un usuario, del más reciente al más antiguo; emite cada vez que cambian. */
    fun notificationsFor(userId: Long): Flow<List<AppNotification>>

    /** Cantidad de avisos sin leer de un usuario. */
    fun unreadCount(userId: Long): Flow<Int>

    /** Guarda un aviso en la bandeja de su destinatario. */
    suspend fun add(notification: AppNotification): OperationResult<AppNotification>

    /** Marca un aviso como leído. Falla si no existe. */
    suspend fun markRead(notificationId: Long): OperationResult<Unit>

    /** Marca como leídos todos los avisos de un usuario. */
    suspend fun markAllRead(userId: Long): OperationResult<Unit>

    /** Reserva la clave de un aviso: true solo la primera vez, para no repetirlo. */
    suspend fun claim(key: String): Boolean = true
}
