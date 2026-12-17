package cl.duoc.pizzeriaapp.ui.view.customers

import cl.duoc.pizzeriaapp.ui.viewmodel.CustomerListUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.CustomersViewModel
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
import cl.duoc.pizzeriaapp.ui.state.CustomerFormUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.RegistrationViewModel

/** Conecta [CustomersScreen] con [RegistrationViewModel] dentro del armazón común, con flecha atrás ([onBack]); [sectionRequest] indica a qué sección desplazarse. */
@Composable
fun CustomersRoute(
    sectionRequest: SectionRequest,
    onMenuOption: (MenuOption) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegistrationViewModel = viewModel(factory = RegistrationViewModel.Factory),
    shell: AppShellViewModel = viewModel(factory = AppShellViewModel.Factory),
    listViewModel: CustomersViewModel = viewModel(factory = CustomersViewModel.Factory)
) {
    val list by listViewModel.state.observeAsState(CustomerListUiState())
    val customers by viewModel.customers.observeAsState(emptyList())
    val form by viewModel.customerForm.observeAsState(CustomerFormUiState())
    PizzeriaScreenScaffold(
        title = stringResource(R.string.screen_customers),
        destination = AppDestination.CUSTOMERS,
        onMenuOption = onMenuOption,
        onBack = onBack,
        shell = shell
    ) {
        CustomersScreen(
            customers = customers,
            form = form,
            onNameChanged = viewModel::onNameChanged,
            onAddressChanged = viewModel::onAddressChanged,
            onPhoneChanged = viewModel::onPhoneChanged,
            onEmailChanged = viewModel::onEmailChanged,
            onRegister = viewModel::onRegisterClicked,
            modifier = modifier,
            section = sectionRequest.section,
            sectionRequestId = sectionRequest.id,
            list = list,
            actions = CustomerListActions(
                listViewModel::onQueryChanged, listViewModel::onPromotionsToggled, listViewModel::onActiveOrdersToggled,
                listViewModel::onSortSelected, listViewModel::onSave, listViewModel::onDelete
            )
        )
    }
}
