package cl.duoc.pizzeriaapp.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import cl.duoc.pizzeriaapp.ui.viewmodel.CustomerListUiState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.ui.state.CustomerField
import cl.duoc.pizzeriaapp.ui.state.CustomerFormUiState
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.customers.CUSTOMER_NAME_FIELD_TAG
import cl.duoc.pizzeriaapp.ui.view.customers.CustomersScreen
import cl.duoc.pizzeriaapp.ui.view.customers.REGISTER_CUSTOMER_BUTTON_TAG
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de [CustomersScreen] sin ViewModel: una por variante de su [CustomerFormUiState]. */
@RunWith(AndroidJUnit4::class)
class CustomersScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val valid = CustomerFormUiState(name = "Ana Pérez", address = "Av. Siempre Viva 742", phone = "569123456789")
    private val customer = Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100")

    private fun show(
        form: CustomerFormUiState,
        customers: List<Customer> = emptyList(),
        onName: (String) -> Unit = {},
        onRegister: () -> Unit = {}
    ) = composeRule.setContent {
        PizzeriaAppTheme {
            CustomersScreen(
                customers = customers, form = form,
                onNameChanged = onName, onAddressChanged = {}, onPhoneChanged = {}, onEmailChanged = {},
                onRegister = onRegister
            )
        }
    }

    @Test
    fun conClientesLosMuestraEnLaLista() {
        show(CustomerFormUiState(), listOf(customer))
        composeRule.onNodeWithText("Luis Rojas").assertIsDisplayed()
        composeRule.onNodeWithTag(REGISTER_CUSTOMER_BUTTON_TAG).assertIsNotEnabled()
    }

    @Test
    fun muestraElErrorDeValidacionRecibidoEnElEstado() {
        val form = CustomerFormUiState().update(CustomerField.PHONE, "12345")
        show(form)
        composeRule.onNodeWithText(form.visibleError(CustomerField.PHONE)!!).assertIsDisplayed()
        composeRule.onNodeWithTag(REGISTER_CUSTOMER_BUTTON_TAG).assertIsNotEnabled()
    }

    @Test
    fun conDatosValidosElBotonEstaHabilitadoYEmiteElEvento() {
        var registered = 0
        show(valid, onRegister = { registered++ })
        composeRule.onNodeWithTag(REGISTER_CUSTOMER_BUTTON_TAG).assertIsEnabled().performClick()
        assertEquals(1, registered)
    }

    @Test
    fun ocupadoDeshabilitaElBoton() {
        show(valid.copy(busy = true))
        composeRule.onNodeWithTag(REGISTER_CUSTOMER_BUTTON_TAG).assertIsNotEnabled()
    }

    @Test
    fun escribirEmiteElCambioDelCampo() {
        val typed = mutableListOf<String>()
        show(CustomerFormUiState(), onName = { typed += it })
        composeRule.onNodeWithTag(CUSTOMER_NAME_FIELD_TAG).performTextInput("Ana")
        assertEquals("Ana", typed.last())
    }

    @Test
    fun alCambiarSoloElTelefonoLaListaMuestraElNumeroNuevo() {
        // Como observeAsState, mutableStateOf descarta un valor igual al anterior (igualdad estructural).
        val state = mutableStateOf(CustomerListUiState(customers = listOf(customer)))
        composeRule.setContent {
            PizzeriaAppTheme {
                val list by state
                CustomersScreen(
                    customers = list.customers, form = CustomerFormUiState(),
                    onNameChanged = {}, onAddressChanged = {}, onPhoneChanged = {}, onEmailChanged = {},
                    onRegister = {}, list = list
                )
            }
        }
        composeRule.onNodeWithText("+56 (944) 444-4444").assertIsDisplayed()
        val edited = Customer(customer.name, "+56 (977) 777-7777", customer.email, "Calle Nueva 9", customer.id)
        composeRule.runOnUiThread { state.value = CustomerListUiState(customers = listOf(edited)) }
        composeRule.onNodeWithText("+56 (977) 777-7777").assertIsDisplayed()
        composeRule.onNodeWithText("Calle Nueva 9").assertIsDisplayed()
    }
}
