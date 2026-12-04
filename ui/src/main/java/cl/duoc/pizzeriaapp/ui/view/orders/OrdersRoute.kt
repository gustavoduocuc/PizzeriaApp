package cl.duoc.pizzeriaapp.ui.view.orders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.state.OrderFormUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.RegistrationViewModel

/** Conecta [OrdersScreen] con [RegistrationViewModel]. */
@Composable
fun OrdersRoute(
    viewModel: RegistrationViewModel,
    section: ScreenSection,
    onSectionShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customers by viewModel.customers.observeAsState(emptyList())
    val products by viewModel.products.observeAsState(emptyList())
    val orders by viewModel.orders.observeAsState(emptyList())
    val form by viewModel.orderForm.observeAsState(OrderFormUiState())
    OrdersScreen(
        customers = customers,
        products = products,
        orders = orders,
        form = form,
        onCustomerSelected = viewModel::onCustomerSelected,
        onDateChanged = viewModel::onDateChanged,
        onProductSelected = viewModel::onProductSelected,
        onQuantityChanged = viewModel::onQuantityChanged,
        onNotesChanged = viewModel::onNotesChanged,
        onAddToCart = viewModel::onAddToCartClicked,
        onRemoveFromCart = viewModel::onRemoveFromCartClicked,
        onConfirm = viewModel::onConfirmOrderClicked,
        onAdvanceStatus = viewModel::onAdvanceStatusClicked,
        modifier = modifier,
        section = section,
        onSectionShown = onSectionShown
    )
}
