package cl.duoc.pizzeriaapp.ui.state

import androidx.compose.runtime.Immutable
import cl.duoc.pizzeriaapp.data.service.ADDRESS_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NAME_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.EMAIL_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.PHONE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.formatPhone
import cl.duoc.pizzeriaapp.utils.validation.isNotBlankText
import cl.duoc.pizzeriaapp.utils.validation.isValidEmail

/** Campos del formulario de cliente. */
enum class CustomerField { NAME, ADDRESS, PHONE, EMAIL }

/**
 * Estado de la pantalla del formulario de cliente: lo que escribió el usuario y qué campos ya tocó.
 * Los errores se calculan con las validaciones de :utils; solo se muestran los de campos tocados.
 */
@Immutable
data class CustomerFormUiState(
    val name: String = "",
    val address: String = "",
    val phone: String = "",
    val email: String = "",
    val touched: Set<CustomerField> = emptySet(),
    /** true mientras se registra un cliente: el botón de registro se deshabilita. */
    val busy: Boolean = false
) {

    /** Retorna el estado con [value] en [field], marcando el campo como tocado. */
    fun update(field: CustomerField, value: String): CustomerFormUiState = when (field) {
        CustomerField.NAME -> copy(name = value)
        CustomerField.ADDRESS -> copy(address = value)
        CustomerField.PHONE -> copy(phone = value)
        CustomerField.EMAIL -> copy(email = value)
    }.copy(touched = touched + field)

    /** Errores de todos los campos, tocados o no. El correo vacío es válido (es opcional). */
    fun errors(): Map<CustomerField, String> = buildMap {
        if (!isNotBlankText(name)) put(CustomerField.NAME, NAME_REQUIRED_MESSAGE)
        if (!isNotBlankText(address)) put(CustomerField.ADDRESS, ADDRESS_REQUIRED_MESSAGE)
        if (formatPhone(phone) == null) put(CustomerField.PHONE, PHONE_ERROR_MESSAGE)
        if (email.isNotBlank() && !isValidEmail(email.trim())) put(CustomerField.EMAIL, EMAIL_ERROR_MESSAGE)
    }

    /** Error a mostrar bajo [field]: solo si el usuario ya lo tocó. */
    fun visibleError(field: CustomerField): String? = if (field in touched) errors()[field] else null

    /** Indica si todos los datos son válidos y se puede registrar. */
    val isValid: Boolean get() = errors().isEmpty()

    /** Indica si el botón de registro está habilitado: datos válidos y ningún registro en curso. */
    val canSubmit: Boolean get() = isValid && !busy
}
