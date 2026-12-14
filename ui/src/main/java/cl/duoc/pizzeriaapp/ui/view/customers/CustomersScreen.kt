package cl.duoc.pizzeriaapp.ui.view.customers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.state.CustomerField
import cl.duoc.pizzeriaapp.ui.state.CustomerFormUiState
import cl.duoc.pizzeriaapp.ui.navigation.ScrollToSectionEffect
import cl.duoc.pizzeriaapp.ui.components.SectionCard
import cl.duoc.pizzeriaapp.ui.components.ValidatedTextField
import cl.duoc.pizzeriaapp.ui.components.BlockHeader

/** Etiquetas de pruebas de los campos y el botón del formulario de cliente. */
const val CUSTOMER_NAME_FIELD_TAG = "customer_name_field"
const val CUSTOMER_ADDRESS_FIELD_TAG = "customer_address_field"
const val CUSTOMER_PHONE_FIELD_TAG = "customer_phone_field"
const val CUSTOMER_EMAIL_FIELD_TAG = "customer_email_field"
const val REGISTER_CUSTOMER_BUTTON_TAG = "register_customer_button"

/**
 * Pestaña Clientes: formulario de registro y lista de clientes registrados. El estado del formulario y sus
 * acciones vienen del ViewModel ([form] y los `on...Changed`); [onRegister] registra el cliente.
 *
 * Si [section] es el formulario o el listado, la pantalla se desplaza hasta él y llama a [onSectionShown].
 * Mientras el registro está en curso ([CustomerFormUiState.busy]), el botón de envío está deshabilitado.
 */
@Composable
fun CustomersScreen(
    customers: List<Customer>,
    form: CustomerFormUiState,
    onNameChanged: (String) -> Unit,
    onAddressChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onRegister: () -> Unit,
    modifier: Modifier = Modifier,
    section: ScreenSection = ScreenSection.TOP,
    onSectionShown: () -> Unit = {},
    sectionRequestId: Int = 0
) {
    val listState = rememberLazyListState()
    ScrollToSectionEffect(listState, section, onSectionShown, sectionRequestId)
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "form") {
            CustomerForm(
                state = form,
                onNameChanged = onNameChanged,
                onAddressChanged = onAddressChanged,
                onPhoneChanged = onPhoneChanged,
                onEmailChanged = onEmailChanged,
                onSubmit = onRegister
            )
        }
        item(key = "list_title") { BlockHeader(stringResource(R.string.customers_list_title)) }
        itemsIndexed(customers, key = { index, customer -> "customer_${index}_${customer.name}" }) { _, customer ->
            CustomerCard(customer)
        }
    }
}

/**
 * Formulario de cliente sin estado: muestra [state], informa cada cambio y habilita el registro si es válido
 * y no hay un registro en curso.
 */
@Composable
fun CustomerForm(
    state: CustomerFormUiState,
    onNameChanged: (String) -> Unit,
    onAddressChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionCard(title = stringResource(R.string.new_customer_title), modifier = modifier) {
        ValidatedTextField(
            value = state.name,
            onValueChange = onNameChanged,
            label = stringResource(R.string.customer_name_label),
            error = state.visibleError(CustomerField.NAME),
            modifier = Modifier.testTag(CUSTOMER_NAME_FIELD_TAG)
        )
        ValidatedTextField(
            value = state.address,
            onValueChange = onAddressChanged,
            label = stringResource(R.string.customer_address_label),
            error = state.visibleError(CustomerField.ADDRESS),
            modifier = Modifier.testTag(CUSTOMER_ADDRESS_FIELD_TAG)
        )
        ValidatedTextField(
            value = state.phone,
            onValueChange = onPhoneChanged,
            label = stringResource(R.string.customer_phone_label),
            error = state.visibleError(CustomerField.PHONE),
            placeholder = stringResource(R.string.customer_phone_placeholder),
            keyboardType = KeyboardType.Phone,
            modifier = Modifier.testTag(CUSTOMER_PHONE_FIELD_TAG)
        )
        ValidatedTextField(
            value = state.email,
            onValueChange = onEmailChanged,
            label = stringResource(R.string.customer_email_label),
            error = state.visibleError(CustomerField.EMAIL),
            placeholder = stringResource(R.string.customer_email_placeholder),
            keyboardType = KeyboardType.Email,
            modifier = Modifier.testTag(CUSTOMER_EMAIL_FIELD_TAG)
        )
        Button(
            onClick = onSubmit,
            enabled = state.canSubmit,
            modifier = Modifier.fillMaxWidth().testTag(REGISTER_CUSTOMER_BUTTON_TAG)
        ) {
            Text(stringResource(R.string.register_button))
        }
    }
}

/** Tarjeta de un cliente registrado: nombre, teléfono, correo y dirección. */
@Composable
fun CustomerCard(customer: Customer, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = customer.name, style = MaterialTheme.typography.titleMedium)
            Text(text = customer.phone, style = MaterialTheme.typography.bodyMedium)
            Text(text = customer.email ?: stringResource(R.string.no_email), style = MaterialTheme.typography.bodyMedium)
            Text(text = customer.address, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CustomersScreenPreview() {
    MaterialTheme {
        CustomersScreen(
            customers = listOf(
                Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100"),
                Customer("Marta Silva", "+56 (955) 555-5555", null, "Calle Norte 25")
            ),
            form = CustomerFormUiState(),
            onNameChanged = {}, onAddressChanged = {}, onPhoneChanged = {}, onEmailChanged = {},
            onRegister = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CustomerFormWithErrorsPreview() {
    MaterialTheme {
        CustomerForm(
            state = CustomerFormUiState().update(CustomerField.PHONE, "12345").update(CustomerField.EMAIL, "juan@"),
            onNameChanged = {}, onAddressChanged = {}, onPhoneChanged = {}, onEmailChanged = {},
            onSubmit = {}
        )
    }
}
