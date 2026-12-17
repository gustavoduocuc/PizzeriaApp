package cl.duoc.pizzeriaapp.ui.view.customers

import cl.duoc.pizzeriaapp.ui.components.AddFab
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import cl.duoc.pizzeriaapp.ui.components.ConfirmDeleteDialog
import cl.duoc.pizzeriaapp.ui.components.SearchField
import cl.duoc.pizzeriaapp.ui.components.FilterChipsRow
import cl.duoc.pizzeriaapp.ui.components.SortMenu
import cl.duoc.pizzeriaapp.data.service.CustomerSort
import cl.duoc.pizzeriaapp.ui.viewmodel.CustomerListUiState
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
import androidx.compose.runtime.NonSkippableComposable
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
    sectionRequestId: Int = 0,
    list: CustomerListUiState = CustomerListUiState(customers = customers),
    actions: CustomerListActions = CustomerListActions()
) {
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    list.customers.find { it.id == editingId }?.let { customer ->
        EditCustomerDialog(customer, onSave = { editingId = null; actions.onSave(it) }, onDismiss = { editingId = null })
    }
    list.customers.find { it.id == deletingId }?.let { customer ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_customer_title, customer.name),
            text = stringResource(R.string.delete_customer_text),
            onConfirm = { deletingId = null; actions.onDelete(customer) },
            onDismiss = { deletingId = null }
        )
    }
    val listState = rememberLazyListState()
    ScrollToSectionEffect(listState, section, onSectionShown, sectionRequestId)
    val scope = rememberCoroutineScope()
    val formHidden by remember { derivedStateOf { listState.firstVisibleItemIndex > 1 } }
    Box(modifier) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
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
        item(key = "filters") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SearchField(list.filter.query, actions.onQuery, stringResource(R.string.search_customer))
                val promotions = stringResource(R.string.filter_accepts_promotions)
                val active = stringResource(R.string.filter_active_orders)
                FilterChipsRow(
                    listOf(true, false),
                    { if (it) list.filter.onlyPromotions else list.filter.onlyActiveOrders },
                    { if (it) promotions else active },
                    { if (it) actions.onPromotions() else actions.onActiveOrders() }
                )
                SortMenu(CustomerSort.entries, list.filter.sort, { it.label }, actions.onSort)
            }
        }
        itemsIndexed(list.customers, key = { index, customer -> "customer_${index}_${customer.name}" }) { _, customer ->
            CustomerCard(
                customer, Modifier.animateItem(),
                onEdit = { editingId = customer.id }, onDelete = { deletingId = customer.id }
            )
        }
    }
    if (formHidden) AddFab({ scope.launch { listState.animateScrollToItem(0) } }, Modifier.align(Alignment.BottomEnd))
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

/**
 * Tarjeta de un cliente registrado: nombre, teléfono, correo y dirección.
 *
 * No se puede omitir al recomponer: `data.**` se declara estable en `compose-stability.conf`, así que Compose
 * compara [customer] con `equals`, que solo mira nombre y correo; sin esta marca, editar el teléfono o la
 * dirección dejaba la tarjeta con los datos viejos.
 */
@NonSkippableComposable
@Composable
fun CustomerCard(customer: Customer, modifier: Modifier = Modifier, onEdit: () -> Unit = {}, onDelete: () -> Unit = {}) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = customer.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, stringResource(R.string.edit_named, customer.name)) }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, stringResource(R.string.delete_named, customer.name)) }
            }
            Text(text = customer.phone, style = MaterialTheme.typography.bodyMedium)
            Text(text = customer.email ?: stringResource(R.string.no_email), style = MaterialTheme.typography.bodyMedium)
            Text(text = customer.address, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Acciones de la lista de clientes. */
data class CustomerListActions(
    val onQuery: (String) -> Unit = {},
    val onPromotions: () -> Unit = {},
    val onActiveOrders: () -> Unit = {},
    val onSort: (CustomerSort) -> Unit = {},
    val onSave: (Customer) -> Unit = {},
    val onDelete: (Customer) -> Unit = {}
)

@Composable
private fun EditCustomerDialog(customer: Customer, onSave: (Customer) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(customer.name) }
    var phone by rememberSaveable { mutableStateOf(customer.phone) }
    var address by rememberSaveable { mutableStateOf(customer.address) }
    var email by rememberSaveable { mutableStateOf(customer.email.orEmpty()) }
    var favorite by rememberSaveable { mutableStateOf(customer.preferences.favoritePizza.orEmpty()) }
    var promotions by rememberSaveable { mutableStateOf(customer.preferences.acceptsPromotions) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_customer_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ValidatedTextField(name, { name = it }, stringResource(R.string.customer_name_label), error = null)
                ValidatedTextField(phone, { phone = it }, stringResource(R.string.customer_phone_label), error = null)
                ValidatedTextField(address, { address = it }, stringResource(R.string.customer_address_label), error = null)
                ValidatedTextField(email, { email = it }, stringResource(R.string.customer_email_label), error = null)
                ValidatedTextField(favorite, { favorite = it }, stringResource(R.string.favorite_pizza_label), error = null)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(promotions, { promotions = it })
                    Text(stringResource(R.string.filter_accepts_promotions))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    Customer(
                        name, phone, email.ifBlank { null }, address, customer.id,
                        customer.preferences.copy(favoritePizza = favorite.ifBlank { null }, acceptsPromotions = promotions),
                        customer.isActive
                    )
                )
            }) { Text(stringResource(R.string.save_button)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.keep_button)) } }
    )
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
