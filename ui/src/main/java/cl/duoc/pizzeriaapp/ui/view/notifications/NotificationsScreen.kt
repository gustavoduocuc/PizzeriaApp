package cl.duoc.pizzeriaapp.ui.view.notifications

import cl.duoc.pizzeriaapp.ui.components.EmptyState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.components.FilterChipsRow
import cl.duoc.pizzeriaapp.ui.viewmodel.NotificationsUiState

/** Interruptores por canal. */
@Composable
fun ChannelPreferences(enabled: Map<NotificationChannelType, Boolean>, onChanged: (NotificationChannelType, Boolean) -> Unit) {
    Column {
        enabled.forEach { (channel, on) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Switch(on, { onChanged(channel, it) })
                Text(channel.label)
            }
        }
    }
}

/** Bandeja de avisos. */
@Composable
fun NotificationsScreen(
    state: NotificationsUiState,
    onChannel: (NotificationChannelType) -> Unit,
    onOpen: (AppNotification) -> Unit,
    onMarkAll: () -> Unit,
    onPreference: (NotificationChannelType, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPreferences by rememberSaveable { mutableStateOf(false) }
    LazyColumn(modifier, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "tools") {
            Column {
                Text(stringResource(R.string.unread_count, state.unread))
                Row {
                    TextButton(onClick = onMarkAll, enabled = state.unread > 0) { Text(stringResource(R.string.mark_all_read)) }
                    TextButton(onClick = { showPreferences = !showPreferences }) { Text(stringResource(R.string.preferences_button)) }
                }
                if (showPreferences) ChannelPreferences(state.enabled, onPreference)
                FilterChipsRow(NotificationChannelType.entries, { it == state.channel }, { it.label }, onChannel)
            }
        }
        if (state.notifications.isEmpty()) item(key = "empty") { EmptyState(stringResource(R.string.no_notifications)) }
        items(state.notifications, key = { it.id }) { notification ->
            ElevatedCard(onClick = { onOpen(notification) }, modifier = Modifier.fillMaxWidth().animateItem()) {
                Column(Modifier.padding(12.dp)) {
                    val weight = if (notification.isRead) FontWeight.Normal else FontWeight.Bold
                    Text(notification.title, style = MaterialTheme.typography.titleMedium, fontWeight = weight)
                    Text(notification.body)
                    Text(
                        notification.channel.label + if (notification.isRead) "" else " · " + stringResource(R.string.unread_label),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
