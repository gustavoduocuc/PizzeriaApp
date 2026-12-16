package cl.duoc.pizzeriaapp.ui.view.activity

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaScreenScaffold
import cl.duoc.pizzeriaapp.ui.viewmodel.ActivityUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.ActivityViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.AppShellViewModel

/** Pantalla "Actividad". [onOpen] abre la entidad de un evento y [onExport] comparte el CSV (false si no hay app). */
@Composable
fun ActivityRoute(
    onMenuOption: (MenuOption) -> Unit,
    onBack: () -> Unit,
    onOpen: (ActivityEvent) -> Unit,
    onExport: (csv: String) -> Boolean,
    viewModel: ActivityViewModel = viewModel(factory = ActivityViewModel.Factory),
    shell: AppShellViewModel = viewModel(factory = AppShellViewModel.Factory)
) {
    val state by viewModel.state.observeAsState(ActivityUiState())
    PizzeriaScreenScaffold(
        title = stringResource(R.string.screen_activity),
        destination = null,
        onMenuOption = onMenuOption,
        onBack = onBack,
        shell = shell
    ) {
        ActivityScreen(
            state,
            ActivityActions(
                viewModel::onQueryChanged, viewModel::onTypeToggled, viewModel::onSeverityToggled, viewModel::onActorToggled,
                viewModel::onEntityToggled, viewModel::onDateFilterSelected, viewModel::onOpenAlertsToggled,
                viewModel::onClearFilters, viewModel::onResolve, onOpen,
                { if (!onExport(viewModel.csv())) viewModel.onNoAppAvailable() }
            )
        )
    }
}
