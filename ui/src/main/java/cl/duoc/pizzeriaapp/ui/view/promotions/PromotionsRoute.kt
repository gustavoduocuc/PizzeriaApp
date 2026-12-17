package cl.duoc.pizzeriaapp.ui.view.promotions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaScreenScaffold
import cl.duoc.pizzeriaapp.ui.viewmodel.PromotionsUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.PromotionsViewModel

/** Conecta las promociones con su ViewModel. */
@Composable
fun PromotionsRoute(
    onMenuOption: (MenuOption) -> Unit,
    onBack: () -> Unit,
    viewModel: PromotionsViewModel = viewModel(factory = PromotionsViewModel.Factory)
) {
    val state by viewModel.state.observeAsState(PromotionsUiState())
    PizzeriaScreenScaffold(
        title = stringResource(R.string.screen_promotions),
        destination = null,
        onMenuOption = onMenuOption,
        onBack = onBack
    ) {
        PromotionsScreen(state, viewModel::onFilterSelected, viewModel::onSave, viewModel::onPublish, viewModel::onDelete)
    }
}
