package cl.duoc.pizzeriaapp.ui.view.orderdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.data.service.orderShareText
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaScreenScaffold
import cl.duoc.pizzeriaapp.ui.state.OrderDetailUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.AppShellViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.OrderDetailViewModel

/**
 * Conecta [OrderDetailScreen] del pedido [orderId] (null si el Intent o el enlace no traían un id válido) con
 * el armazón común, con flecha atrás ([onBack]). [onShare] y [onEmail] lanzan el Intent implícito y retornan
 * false si ninguna app puede atenderlo, y entonces se avisa con un mensaje; [onBackHome] abre Inicio.
 */
@Composable
fun OrderDetailRoute(
    orderId: Int?,
    onMenuOption: (MenuOption) -> Unit,
    onBack: () -> Unit,
    onBackHome: () -> Unit,
    onShare: (text: String) -> Boolean,
    onEmail: (subject: String, body: String) -> Boolean,
    modifier: Modifier = Modifier,
    viewModel: OrderDetailViewModel = viewModel(key = "order-detail-$orderId", factory = OrderDetailViewModel.factory(orderId)),
    shell: AppShellViewModel = viewModel(factory = AppShellViewModel.Factory)
) {
    val state by viewModel.state.observeAsState(OrderDetailUiState.Loading)
    val subject = orderId?.let { stringResource(R.string.email_subject, it) }.orEmpty()
    val timeline by viewModel.timeline.observeAsState(emptyList())
    PizzeriaScreenScaffold(
        title = stringResource(R.string.screen_order_detail),
        destination = null,
        onMenuOption = onMenuOption,
        onBack = onBack,
        modifier = modifier,
        loadsData = false,
        shell = shell
    ) {
        OrderDetailScreen(
            state = state,
            onShare = { (state as? OrderDetailUiState.Found)?.let { if (!onShare(orderShareText(it.order))) viewModel.onNoAppAvailable() } },
            onEmail = { (state as? OrderDetailUiState.Found)?.let { if (!onEmail(subject, orderShareText(it.order))) viewModel.onNoAppAvailable() } },
            onBackHome = onBackHome,
            timeline = timeline
        )
    }
}
