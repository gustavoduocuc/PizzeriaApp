package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.ui.state.CustomerField
import cl.duoc.pizzeriaapp.ui.state.CustomerFormUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Mantiene el estado del formulario de cliente para [RegistrationViewModel]. */
internal class CustomerFormPresenter {

    val state = MutableStateFlow(CustomerFormUiState())

    fun onChanged(field: CustomerField, value: String) = state.update { it.update(field, value) }

    /** Deja el formulario vacío, después de registrar un cliente. */
    fun clear() {
        state.value = CustomerFormUiState()
    }
}
