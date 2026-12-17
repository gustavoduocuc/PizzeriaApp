package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.model.UserAccount
import cl.duoc.pizzeriaapp.data.repository.AppRepositories
import cl.duoc.pizzeriaapp.data.repository.Clock
import cl.duoc.pizzeriaapp.data.repository.EventRecorder
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Evalúa las reglas y entrega los avisos nuevos: los guarda en la bandeja de cada destinatario (salvo que haya
 * desactivado el canal), los muestra con [show] y registra las alertas. Es seguro llamarlo varias veces a la vez.
 */
class NotificationDispatcher(
    private val repositories: AppRepositories,
    private val clock: Clock,
    private val events: EventRecorder,
    private val isEnabled: (userId: Long, channel: NotificationChannelType) -> Boolean,
    private val show: suspend (AppNotification) -> Unit
) {
    private val mutex = Mutex()

    suspend fun dispatch(settings: RuleSettings) = mutex.withLock {
        val now = clock.nowMillis()
        val intents = NotificationRules.evaluate(
            now, repositories.orders.orders.first(), repositories.promotions.promotions.first(), settings
        )
        if (intents.isEmpty()) return@withLock
        val users = repositories.users.users.first().filter { it.isActive }
        val customers = repositories.customers.customers.first().associateBy { it.id }
        intents.forEach { intent ->
            if (!repositories.notifications.claim(intent.key)) return@forEach
            if (intent.raisesAlert) {
                events.record(
                    EventType.SYSTEM_ERROR, intent.body, EventSeverity.ALERT,
                    entityType = intent.targetType, entityId = intent.targetId
                )
            }
            recipients(intent.recipient, users) { customers[it]?.preferences?.acceptsPromotions == true }
                .filter { isEnabled(it.id, intent.channel) }
                .forEach { user ->
                    val saved = repositories.notifications.add(
                        AppNotification(
                            recipientUserId = user.id, channel = intent.channel, title = intent.title, body = intent.body,
                            createdAtMillis = now, targetType = intent.targetType, targetId = intent.targetId
                        )
                    )
                    if (saved is OperationResult.Success) show(saved.value)
                }
        }
    }

    private fun recipients(to: Recipient, users: List<UserAccount>, acceptsPromotions: (Long) -> Boolean): List<UserAccount> =
        when (to) {
            Recipient.Admin -> users.filter { it.role == Role.ADMIN }
            is Recipient.CustomerAccount -> users.filter { it.role == Role.CUSTOMER && it.customerId == to.customerId }
            Recipient.Subscribers -> users.filter { user ->
                user.role == Role.CUSTOMER && user.customerId?.let(acceptsPromotions) == true
            }
        }
}
