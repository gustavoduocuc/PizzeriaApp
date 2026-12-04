package cl.duoc.pizzeriaapp.ui.view.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import cl.duoc.pizzeriaapp.ui.state.HomeUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.AppNavigationViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.MainViewModel

/** Conecta [HomeScreen] con [MainViewModel] y con la marca de animación de entrada de [AppNavigationViewModel]. */
@Composable
fun HomeRoute(mainViewModel: MainViewModel, navigationViewModel: AppNavigationViewModel, modifier: Modifier = Modifier) {
    val state by mainViewModel.uiState.observeAsState(HomeUiState())
    HomeScreen(
        state = state,
        onRetry = mainViewModel::onRetryClicked,
        modifier = modifier,
        animateEntrance = !navigationViewModel.introPlayed,
        onEntranceStarted = navigationViewModel::onIntroPlayed
    )
}
