package cl.duoc.pizzeriaapp.ui.customers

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.navigation.ScrollToSectionEffect
import cl.duoc.pizzeriaapp.ui.components.SectionCard
import cl.duoc.pizzeriaapp.ui.components.ValidatedTextField
import cl.duoc.pizzeriaapp.ui.home.BlockHeader

/** Etiquetas de pruebas de los campos y el botón del formulario de cliente. */
const val CUSTOMER_NAME_FIELD_TAG = "customer_name_field"
const val CUSTOMER_ADDRESS_FIELD_TAG = "customer_address_field"
const val CUSTOMER_PHONE_FIELD_TAG = "customer_phone_field"
const val CUSTOMER_EMAIL_FIELD_TAG = "customer_email_field"
const val REGISTER_CUSTOMER_BUTTON_TAG = "register_customer_button"

/** Guarda el estado del formulario al rotar o recrear la pantalla. */
private val CustomerFormStateSaver: Saver<CustomerFormState, Any> = listSaver(
    save = { listOf(it.name, it.address, it.phone, it.email, it.touched.map(CustomerField::name)) },
    restore = { values ->
        @Suppress("UNCHECKED_CAST")
        CustomerFormState(
            name = values[0] as String,
            address = values[1] as String,
            phone = values[2] as String,
            email = values[3] as String,
            touched = (values[4] as List<String>).map(CustomerField::valueOf).toSet()
        )
    }
)

/**
 * Pestaña Clientes: formulario de registro y lista de clientes registrados. Guarda el estado del formulario
 * y llama a [onRegister], que recibe una función para limpiar el formulario si el registro tiene éxito.
 *
 * Si [section] es el formulario o el listado, la pantalla se desplaza hasta él y llama a [onSectionShown].
 * Mientras [busy] es true (su operación está en curso), los botones de envío están deshabilitados.
 */
@Composable
fun CustomersScreen(
    customers: List<Customer>,
    onRegister: (state: CustomerFormState, onSuccess: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false,
    section: ScreenSection = ScreenSection.TOP,
    onSectionShown: () -> Unit = {}
) {
    var formState by rememberSaveable(stateSaver = CustomerFormStateSaver) { mutableStateOf(CustomerFormState()) }
    val listState = rememberLazyListState()
    ScrollToSectionEffect(listState, section, onSectionShown)
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "form") {
            CustomerForm(
                state = formState,
                onStateChange = { formState = it },
                onSubmit = { onRegister(formState) { formState = CustomerFormState() } },
                busy = busy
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
 * y no hay un registro en curso ([busy]).
 */
@Composable
fun CustomerForm(
    state: CustomerFormState,
    onStateChange: (CustomerFormState) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false
) {
    SectionCard(title = stringResource(R.string.new_customer_title), modifier = modifier) {
        ValidatedTextField(
            value = state.name,
            onValueChange = { onStateChange(state.update(CustomerField.NAME, it)) },
            label = stringResource(R.string.customer_name_label),
            error = state.visibleError(CustomerField.NAME),
            modifier = Modifier.testTag(CUSTOMER_NAME_FIELD_TAG)
        )
        ValidatedTextField(
            value = state.address,
            onValueChange = { onStateChange(state.update(CustomerField.ADDRESS, it)) },
            label = stringResource(R.string.customer_address_label),
            error = state.visibleError(CustomerField.ADDRESS),
            modifier = Modifier.testTag(CUSTOMER_ADDRESS_FIELD_TAG)
        )
        ValidatedTextField(
            value = state.phone,
            onValueChange = { onStateChange(state.update(CustomerField.PHONE, it)) },
            label = stringResource(R.string.customer_phone_label),
            error = state.visibleError(CustomerField.PHONE),
            placeholder = stringResource(R.string.customer_phone_placeholder),
            keyboardType = KeyboardType.Phone,
            modifier = Modifier.testTag(CUSTOMER_PHONE_FIELD_TAG)
        )
        ValidatedTextField(
            value = state.email,
            onValueChange = { onStateChange(state.update(CustomerField.EMAIL, it)) },
            label = stringResource(R.string.customer_email_label),
            error = state.visibleError(CustomerField.EMAIL),
            placeholder = stringResource(R.string.customer_email_placeholder),
            keyboardType = KeyboardType.Email,
            modifier = Modifier.testTag(CUSTOMER_EMAIL_FIELD_TAG)
        )
        Button(
            onClick = onSubmit,
            enabled = state.isValid && !busy,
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
            onRegister = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CustomerFormWithErrorsPreview() {
    MaterialTheme {
        CustomerForm(
            state = CustomerFormState().update(CustomerField.PHONE, "12345").update(CustomerField.EMAIL, "juan@"),
            onStateChange = {},
            onSubmit = {}
        )
    }
}
