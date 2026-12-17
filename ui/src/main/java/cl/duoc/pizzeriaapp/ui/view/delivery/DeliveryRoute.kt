package cl.duoc.pizzeriaapp.ui.view.delivery

import cl.duoc.pizzeriaapp.ui.viewmodel.DeliveryPanelUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.DeliveryPanelViewModel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaScreenScaffold
import cl.duoc.pizzeriaapp.ui.viewmodel.AppShellViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.DeliveryViewModel

/** Conecta [DeliveryScreen] con [DeliveryViewModel] dentro del armazón común, con flecha atrás ([onBack]). */
@Composable
fun DeliveryRoute(
    onMenuOption: (MenuOption) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DeliveryViewModel = viewModel(factory = DeliveryViewModel.Factory),
    shell: AppShellViewModel = viewModel(factory = AppShellViewModel.Factory),
    panelViewModel: DeliveryPanelViewModel = viewModel(factory = DeliveryPanelViewModel.Factory)
) {
    val panel by panelViewModel.state.observeAsState(DeliveryPanelUiState())
    val people by viewModel.deliveryPeople.observeAsState(emptyList())
    val busy by viewModel.busy.observeAsState(false)
    PizzeriaScreenScaffold(
        title = stringResource(R.string.screen_delivery),
        destination = AppDestination.DELIVERY,
        onMenuOption = onMenuOption,
        onBack = onBack,
        modifier = modifier,
        shell = shell
    ) {
        DeliveryScreen(people, onConfirmDelivery = viewModel::onConfirmDeliveryClicked, busy = busy, onActiveChanged = viewModel::onActiveChanged,
            panel = panel, onPanelStatus = panelViewModel::onStatusSelected, onDemoTimes = panelViewModel::onDemoTimesChanged)
    }
}
