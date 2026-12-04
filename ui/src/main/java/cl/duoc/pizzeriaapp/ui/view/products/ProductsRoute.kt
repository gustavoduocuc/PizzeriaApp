package cl.duoc.pizzeriaapp.ui.view.products

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.state.ProductFormUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.CatalogViewModel

/** Conecta [ProductsScreen] con [CatalogViewModel]. */
@Composable
fun ProductsRoute(
    viewModel: CatalogViewModel,
    section: ScreenSection,
    onSectionShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val products by viewModel.products.observeAsState(emptyList())
    val form by viewModel.productForm.observeAsState(ProductFormUiState())
    ProductsScreen(
        products = products,
        form = form,
        onNameChanged = viewModel::onNameChanged,
        onPriceChanged = viewModel::onPriceChanged,
        onCategorySelected = viewModel::onCategorySelected,
        onAddProduct = viewModel::onAddClicked,
        modifier = modifier,
        section = section,
        onSectionShown = onSectionShown
    )
}
