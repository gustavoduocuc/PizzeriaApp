package cl.duoc.pizzeriaapp.ui.view.delivery

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaScreenScaffold
import cl.duoc.pizzeriaapp.ui.viewmodel.AppShellViewModel

/** Conecta [DeliveryScreen] con el armazón común, con flecha atrás ([onBack]). */
@Composable
fun DeliveryRoute(
    onMenuOption: (MenuOption) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    shell: AppShellViewModel = viewModel(factory = AppShellViewModel.Factory)
) {
    PizzeriaScreenScaffold(
        title = stringResource(R.string.screen_delivery),
        destination = AppDestination.DELIVERY,
        onMenuOption = onMenuOption,
        onBack = onBack,
        modifier = modifier,
        shell = shell
    ) {
        DeliveryScreen()
    }
}
