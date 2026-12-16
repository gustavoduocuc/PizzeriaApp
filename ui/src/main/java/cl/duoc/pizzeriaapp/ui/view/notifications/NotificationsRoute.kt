package cl.duoc.pizzeriaapp.ui.view.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaScreenScaffold
import cl.duoc.pizzeriaapp.ui.viewmodel.NotificationsUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.NotificationsViewModel

/** Bandeja de notificaciones. [onOpen] abre lo que originó el aviso, que queda leído. */
@Composable
fun NotificationsRoute(
    onMenuOption: (MenuOption) -> Unit,
    onBack: () -> Unit,
    onOpen: (AppNotification) -> Unit,
    viewModel: NotificationsViewModel = viewModel(factory = NotificationsViewModel.Factory)
) {
    val state by viewModel.state.observeAsState(NotificationsUiState())
    PizzeriaScreenScaffold(
        title = stringResource(R.string.screen_notifications),
        destination = null,
        onMenuOption = onMenuOption,
        onBack = onBack
    ) {
        NotificationsScreen(
            state, viewModel::onChannelSelected,
            onOpen = { viewModel.onOpened(it); onOpen(it) },
            onMarkAll = viewModel::onMarkAllRead,
            onPreference = viewModel::onPreferenceChanged
        )
    }
}
