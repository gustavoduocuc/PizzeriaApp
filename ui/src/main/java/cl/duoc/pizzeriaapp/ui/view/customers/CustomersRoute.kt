package cl.duoc.pizzeriaapp.ui.view.customers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.state.CustomerFormUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.RegistrationViewModel

/** Conecta [CustomersScreen] con [RegistrationViewModel]. */
@Composable
fun CustomersRoute(
    viewModel: RegistrationViewModel,
    section: ScreenSection,
    onSectionShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customers by viewModel.customers.observeAsState(emptyList())
    val form by viewModel.customerForm.observeAsState(CustomerFormUiState())
    CustomersScreen(
        customers = customers,
        form = form,
        onNameChanged = viewModel::onNameChanged,
        onAddressChanged = viewModel::onAddressChanged,
        onPhoneChanged = viewModel::onPhoneChanged,
        onEmailChanged = viewModel::onEmailChanged,
        onRegister = viewModel::onRegisterClicked,
        modifier = modifier,
        section = section,
        onSectionShown = onSectionShown
    )
}
