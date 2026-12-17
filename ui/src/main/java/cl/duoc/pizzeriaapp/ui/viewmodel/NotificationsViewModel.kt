package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.auth.SessionManager
import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import cl.duoc.pizzeriaapp.data.repository.NotificationRepository
import cl.duoc.pizzeriaapp.ui.container.AppSettings
import cl.duoc.pizzeriaapp.ui.container.appContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

/** Bandeja de avisos y preferencias. */
data class NotificationsUiState(
    val notifications: List<AppNotification> = emptyList(),
    val unread: Int = 0,
    /** Canal por el que se filtra, o null para ver todos. */
    val channel: NotificationChannelType? = null,
    val enabled: Map<NotificationChannelType, Boolean> = emptyMap()
)

/** Bandeja del usuario con sesión y sus preferencias por canal. */
@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsViewModel(
    private val repository: NotificationRepository,
    private val sessions: SessionManager,
    private val settings: AppSettings
) : ViewModel() {

    private val channel = MutableStateFlow<NotificationChannelType?>(null)
    private val preferencesVersion = MutableStateFlow(0)
    private val userId = flow { emit(sessions.current()?.userId) }

    val state: LiveData<NotificationsUiState> = userId.flatMapLatest { id ->
        if (id == null) flowOf(NotificationsUiState()) else
            combine(repository.notificationsFor(id), channel, preferencesVersion) { all, filter, _ ->
                NotificationsUiState(
                    all.filter { filter == null || it.channel == filter }, all.count { !it.isRead }, filter,
                    NotificationChannelType.entries.associateWith { settings.isChannelEnabled(id, it) }
                )
            }
    }.asLiveData()

    fun onChannelSelected(selected: NotificationChannelType) { channel.value = selected.takeIf { it != channel.value } }

    fun onOpened(notification: AppNotification) {
        launchSafely { repository.markRead(notification.id) }
    }

    fun onMarkAllRead() {
        launchSafely { sessions.current()?.userId?.let { repository.markAllRead(it) } }
    }

    fun onPreferenceChanged(type: NotificationChannelType, enabled: Boolean) {
        launchSafely {
            val id = sessions.current()?.userId ?: return@launchSafely
            settings.setChannelEnabled(id, type, enabled)
            preferencesVersion.value++
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                NotificationsViewModel(container.repositories.notifications, container.auth.sessions, container.settings)
            }
        }
    }
}
