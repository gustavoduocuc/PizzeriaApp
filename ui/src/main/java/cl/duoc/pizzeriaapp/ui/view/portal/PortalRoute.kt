package cl.duoc.pizzeriaapp.ui.view.portal

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.view.asText
import cl.duoc.pizzeriaapp.ui.viewmodel.AppShellViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.NotificationsUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.NotificationsViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.PortalUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.PortalViewModel

/** Conecta el portal del cliente con su ViewModel. */
@Composable
fun PortalRoute(
    actions: PortalActions,
    onShare: (String) -> Boolean,
    shareText: (cl.duoc.pizzeriaapp.data.repository.OrderSnapshot) -> String,
    viewModel: PortalViewModel = viewModel(factory = PortalViewModel.Factory),
    notifications: NotificationsViewModel = viewModel(factory = NotificationsViewModel.Factory)
) {
    val state by viewModel.state.observeAsState(PortalUiState())
    val inbox by notifications.state.observeAsState(NotificationsUiState())
    val snackbar = remember { SnackbarHostState() }
    PortalMessages(snackbar)
    PortalScreen(
        state, inbox.unread, inbox.enabled,
        actions.copy(
            onStatus = viewModel::onStatusToggled, onDates = viewModel::onDateFilterSelected, onSort = viewModel::onSortSelected,
            onSaveProfile = viewModel::onSaveProfile, onChannel = notifications::onPreferenceChanged,
            onShare = { if (!onShare(shareText(it))) viewModel.onNoAppAvailable() }
        ),
        snackbar
    )
}

/** Muestra en [snackbar] los mensajes de resultado pendientes. */
@Composable
private fun PortalMessages(snackbar: SnackbarHostState, shell: AppShellViewModel = viewModel(factory = AppShellViewModel.Factory)) {
    val message by shell.message.observeAsState()
    val scope = rememberCoroutineScope()
    val text = message?.message?.asText()
    LaunchedEffect(message?.id) {
        if (text != null) {
            scope.launch { snackbar.showSnackbar(text) }
            shell.onMessageShown()
        }
    }
}
