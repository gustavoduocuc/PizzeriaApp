package cl.duoc.pizzeriaapp.ui.view.home

import cl.duoc.pizzeriaapp.ui.viewmodel.DaySummaryViewModel
import cl.duoc.pizzeriaapp.ui.navigation.LocalAccountActions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaScreenScaffold
import cl.duoc.pizzeriaapp.ui.state.HomeUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.AppShellViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.MainViewModel

/**
 * Conecta [HomeScreen] con [MainViewModel] y con la marca de animación de entrada de [AppShellViewModel].
 * [onNavigate] abre la pantalla de un botón de acceso y [onMenuOption] las demás opciones del menú; "Actualizar
 * resumen" se resuelve aquí, porque Inicio ya es la pantalla actual. [refreshRequest] es un contador que la
 * Activity incrementa cuando otra pantalla pide recargar Inicio; con un valor mayor que 0 recarga el resumen.
 */
@Composable
fun HomeRoute(
    onNavigate: (AppDestination) -> Unit,
    onMenuOption: (MenuOption) -> Unit,
    modifier: Modifier = Modifier,
    refreshRequest: Int = 0,
    mainViewModel: MainViewModel = viewModel(factory = MainViewModel.Factory),
    shell: AppShellViewModel = viewModel(factory = AppShellViewModel.Factory),
    dayViewModel: DaySummaryViewModel = viewModel(factory = DaySummaryViewModel.Factory)
) {
    val day by dayViewModel.summary.observeAsState()
    val account = LocalAccountActions.current
    LaunchedEffect(Unit) { mainViewModel.onStart() }
    LaunchedEffect(refreshRequest) { if (refreshRequest > 0) mainViewModel.onRefreshClicked() }
    val state by mainViewModel.uiState.observeAsState(HomeUiState())
    PizzeriaScreenScaffold(
        title = stringResource(R.string.screen_home),
        destination = AppDestination.HOME,
        onMenuOption = { option -> if (option.refreshesData) mainViewModel.onRefreshClicked() else onMenuOption(option) },
        modifier = modifier,
        hideProgressInSummaryCard = true,
        loadsData = false,
        shell = shell
    ) {
        HomeScreen(
            state = state,
            onRetry = mainViewModel::onRetryClicked,
            onNavigate = onNavigate,
            animateEntrance = !shell.introPlayed,
            onEntranceStarted = shell::onIntroPlayed,
            daySummary = day,
            onActivity = account?.onActivity
        )
    }
}
