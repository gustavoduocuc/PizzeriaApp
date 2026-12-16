package cl.duoc.pizzeriaapp.persistence.repository

import androidx.room.withTransaction
import cl.duoc.pizzeriaapp.persistence.entity.MetaEntity
import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.data.model.EventStatus
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.model.UserAccount
import cl.duoc.pizzeriaapp.data.repository.ActivityEventRepository
import cl.duoc.pizzeriaapp.data.repository.NotificationRepository
import cl.duoc.pizzeriaapp.data.repository.PromotionRepository
import cl.duoc.pizzeriaapp.data.repository.UserRepository
import cl.duoc.pizzeriaapp.persistence.PizzeriaDatabase
import cl.duoc.pizzeriaapp.persistence.mapping.toDomain
import cl.duoc.pizzeriaapp.persistence.mapping.toEntity
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.isNotBlankText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val EMAIL_IN_USE_MESSAGE = "El correo ya está en uso"

/** [UserRepository] sobre Room. */
internal class RoomUserRepository(db: PizzeriaDatabase) : UserRepository {

    private val dao = db.userDao()

    override val users: Flow<List<UserAccount>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun findByEmail(email: String): UserAccount? = dao.findByEmail(email.trim())?.toDomain()

    override suspend fun findById(id: Long): UserAccount? = dao.findById(id)?.toDomain()

    override suspend fun create(account: UserAccount): OperationResult<UserAccount> = runDb(EMAIL_IN_USE_MESSAGE) {
        require(isNotBlankText(account.email)) { "el correo es obligatorio" }
        val id = dao.insert(account.copy(id = 0, email = account.email.trim()).toEntity())
        requireNotNull(dao.findById(id)).toDomain()
    }

    override suspend fun update(account: UserAccount): OperationResult<UserAccount> = runDb(EMAIL_IN_USE_MESSAGE) {
        requireNotNull(dao.findById(account.id)) { "Cuenta no encontrada" }
        dao.update(account.copy(email = account.email.trim()).toEntity())
        requireNotNull(dao.findById(account.id)).toDomain()
    }
}

/** [ActivityEventRepository] sobre Room. */
internal class RoomActivityEventRepository(db: PizzeriaDatabase) : ActivityEventRepository {

    private val dao = db.eventDao()

    override val events: Flow<List<ActivityEvent>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun record(event: ActivityEvent): OperationResult<ActivityEvent> = runDb("No se pudo registrar el evento") {
        require(isNotBlankText(event.message)) { "el mensaje es obligatorio" }
        val id = dao.insert(event.copy(id = 0).toEntity())
        requireNotNull(dao.findById(id)).toDomain()
    }

    override suspend fun resolve(eventId: Long): OperationResult<ActivityEvent> = runDb("No se pudo resolver el evento") {
        requireNotNull(dao.findById(eventId)) { "Evento no encontrado" }
        dao.setStatus(eventId, EventStatus.RESOLVED)
        requireNotNull(dao.findById(eventId)).toDomain()
    }
}

/** [NotificationRepository] sobre Room. */
internal class RoomNotificationRepository(private val db: PizzeriaDatabase) : NotificationRepository {

    private val dao = db.notificationDao()

    override fun notificationsFor(userId: Long): Flow<List<AppNotification>> =
        dao.observeFor(userId).map { rows -> rows.map { it.toDomain() } }

    override fun unreadCount(userId: Long): Flow<Int> = dao.observeUnreadCount(userId)

    override suspend fun add(notification: AppNotification): OperationResult<AppNotification> =
        runDb("El destinatario no existe") {
            val id = dao.insert(notification.copy(id = 0).toEntity())
            requireNotNull(dao.findById(id)).toDomain()
        }

    override suspend fun markRead(notificationId: Long): OperationResult<Unit> = runDb("No se pudo actualizar el aviso") {
        requireNotNull(dao.findById(notificationId)) { "Aviso no encontrado" }
        dao.markRead(notificationId)
    }

    override suspend fun claim(key: String): Boolean = db.withTransaction {
        val meta = db.metaDao()
        val fresh = meta.get("sent_$key") == null
        if (fresh) meta.put(MetaEntity("sent_$key", "1"))
        fresh
    }

    override suspend fun markAllRead(userId: Long): OperationResult<Unit> = runDb("No se pudo actualizar los avisos") {
        dao.markAllRead(userId)
    }
}

/** [PromotionRepository] sobre Room. */
internal class RoomPromotionRepository(db: PizzeriaDatabase) : PromotionRepository {

    private val dao = db.promotionDao()

    override val promotions: Flow<List<Promotion>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun save(promotion: Promotion): OperationResult<Promotion> = runDb("El producto de la promoción no existe") {
        require(isNotBlankText(promotion.title)) { "el título es obligatorio" }
        require(promotion.discountPercent in 1..100) { "el descuento debe estar entre 1 y 100" }
        require(!promotion.validUntil.isBefore(promotion.validFrom)) { "la vigencia no puede terminar antes de empezar" }
        val id = dao.upsert(promotion.toEntity())
        requireNotNull(dao.findById(id.takeIf { promotion.id == 0L } ?: promotion.id)).toDomain()
    }

    override suspend fun delete(promotionId: Long): OperationResult<Unit> = runDb("No se pudo eliminar la promoción") {
        check(dao.deleteById(promotionId) > 0) { "Promoción no encontrada" }
    }
}
