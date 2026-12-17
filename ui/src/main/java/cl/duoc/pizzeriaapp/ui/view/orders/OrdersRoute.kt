package cl.duoc.pizzeriaapp.ui.view.orders

import cl.duoc.pizzeriaapp.ui.viewmodel.OrderListUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.OrderListViewModel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import cl.duoc.pizzeriaapp.data.service.orderShareText
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaScreenScaffold
import cl.duoc.pizzeriaapp.ui.navigation.SectionRequest
import cl.duoc.pizzeriaapp.ui.viewmodel.AppShellViewModel
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.state.OrderFormUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.RegistrationViewModel

/**
 * Conecta [OrdersScreen] con [RegistrationViewModel] dentro del armazón común, con flecha atrás ([onBack]);
 * [sectionRequest] indica a qué sección desplazarse. [onOpenDetail] abre el detalle de un pedido y [onShare]
 * comparte un texto con otra app: retorna false si ninguna puede atenderlo, y entonces se avisa con un mensaje.
 * [onExport] exporta los pedidos (CSV) con otra app y se evalúa igual: false avisa que no hay app disponible.
 */
@Composable
fun OrdersRoute(
    sectionRequest: SectionRequest,
    onMenuOption: (MenuOption) -> Unit,
    onBack: () -> Unit,
    onOpenDetail: (orderId: Int) -> Unit,
    onShare: (text: String) -> Boolean,
    onExport: suspend () -> Boolean,
    modifier: Modifier = Modifier,
    viewModel: RegistrationViewModel = viewModel(factory = RegistrationViewModel.Factory),
    shell: AppShellViewModel = viewModel(factory = AppShellViewModel.Factory),
    listViewModel: OrderListViewModel = viewModel(factory = OrderListViewModel.Factory)
) {
    val list by listViewModel.state.observeAsState(OrderListUiState())
    val customers by viewModel.customers.observeAsState(emptyList())
    val products by viewModel.products.observeAsState(emptyList())
    val orders by viewModel.orders.observeAsState(emptyList())
    val scope = rememberCoroutineScope()
    val form by viewModel.orderForm.observeAsState(OrderFormUiState())
    PizzeriaScreenScaffold(
        title = stringResource(R.string.screen_orders),
        destination = AppDestination.ORDERS,
        onMenuOption = onMenuOption,
        onBack = onBack,
        shell = shell
    ) {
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
            onRemoveFromCart = viewModel::onRemoveLineClicked,
            onConfirm = viewModel::onConfirmOrderClicked,
            onAdvanceStatus = viewModel::onAdvanceStatusClicked,
            onCancel = viewModel::onCancelClicked,
            onShare = { order -> if (!onShare(orderShareText(order))) viewModel.onNoAppAvailable() },
            onOpenDetail = onOpenDetail,
            onExport = { scope.launch { if (!onExport()) viewModel.onNoAppAvailable() } },
            modifier = modifier,
            section = sectionRequest.section,
            sectionRequestId = sectionRequest.id,
            list = list,
            listActions = OrderListActions(
                listViewModel::onQueryChanged, listViewModel::onStatusToggled, listViewModel::onDateFilterSelected,
                listViewModel::onSortSelected, listViewModel::onDirectionToggled, listViewModel::onGroupedToggled,
                listViewModel::onDelete, listViewModel::onUndoDelete, listViewModel::onUndoExpired, listViewModel::onAssign
            ),
            formActions = OrderFormActions(
                viewModel::onSizeSelected, viewModel::onExtraToggled, viewModel::onDeliveryTypeSelected,
                viewModel::onDeliveryAddressChanged, viewModel::onInstructionsChanged, viewModel::onPreferredTimeChanged,
                viewModel::onEditClicked, viewModel::onCancelEditClicked
            )
        )
    }
}
