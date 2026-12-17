package cl.duoc.pizzeriaapp.ui.view.products

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaScreenScaffold
import cl.duoc.pizzeriaapp.ui.navigation.SectionRequest
import cl.duoc.pizzeriaapp.ui.viewmodel.AppShellViewModel
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.state.ProductFormUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.CatalogViewModel

/** Conecta [ProductsScreen] con [CatalogViewModel] dentro del armazón común, con flecha atrás ([onBack]); [sectionRequest] indica a qué sección desplazarse. */
@Composable
fun ProductsRoute(
    sectionRequest: SectionRequest,
    onMenuOption: (MenuOption) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CatalogViewModel = viewModel(factory = CatalogViewModel.Factory),
    shell: AppShellViewModel = viewModel(factory = AppShellViewModel.Factory)
) {
    val products by viewModel.products.observeAsState(emptyList())
    val form by viewModel.productForm.observeAsState(ProductFormUiState())
    PizzeriaScreenScaffold(
        title = stringResource(R.string.screen_products),
        destination = AppDestination.PRODUCTS,
        onMenuOption = onMenuOption,
        onBack = onBack,
        shell = shell
    ) {
        ProductsScreen(
            products = products,
            form = form,
            onNameChanged = viewModel::onNameChanged,
            onPriceChanged = viewModel::onPriceChanged,
            onCategorySelected = viewModel::onCategorySelected,
            onAddProduct = viewModel::onAddClicked,
            modifier = modifier,
            section = sectionRequest.section,
            sectionRequestId = sectionRequest.id,
            actions = ProductActions(viewModel::onAvailabilityChanged, viewModel::onEdit, viewModel::onDelete)
        )
    }
}
