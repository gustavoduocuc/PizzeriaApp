package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.service.calculateOrderTotals
import cl.duoc.pizzeriaapp.ui.state.OrderField
import cl.duoc.pizzeriaapp.ui.state.OrderFormUiState
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Mantiene el estado del formulario de pedido (con el carrito y la vista previa de totales) para
 * [RegistrationViewModel]. Los totales los calcula la función de dominio [calculateOrderTotals].
 */
internal class OrderFormPresenter {

    val state = MutableStateFlow(OrderFormUiState())

    fun onCustomerSelected(index: Int) = state.update { it.copy(customerIndex = index) }

    fun onProductSelected(index: Int) = state.update { it.copy(productIndex = index) }

    fun onDateChanged(value: String) = state.update { it.update(OrderField.DATE, value).withTotals() }

    fun onQuantityChanged(value: String) = state.update { it.update(OrderField.QUANTITY, value) }

    fun onNotesChanged(value: String) = state.update { it.copy(notes = value) }

    /** Agrega [quantity] unidades de [product] (null si la cantidad escrita no es válida). Retorna el motivo si no se pudo, o null. */
    fun addToCart(product: Product, quantity: Int?): String? {
        quantity ?: return QUANTITY_ERROR_MESSAGE
        return when (val result = state.value.cart.add(product, quantity)) {
            is OperationResult.Success -> {
                state.update { it.copy(cart = result.value).withTotals() }
                null
            }
            is OperationResult.Failure -> result.message
        }
    }

    fun removeFromCart(product: Product) = state.update { it.copy(cart = it.cart.remove(product)).withTotals() }

    /** Vacía el carrito y las notas, después de crear un pedido. */
    fun onOrderCreated() = state.update { it.copy(cart = Cart(), notes = "").withTotals() }

    /** Vista previa de totales: solo con carrito no vacío y fecha válida. */
    private fun OrderFormUiState.withTotals(): OrderFormUiState {
        val date = dateValue?.takeIf { !cart.isEmpty }
        return copy(totals = date?.let { calculateOrderTotals(cart.products(), it) })
    }
}
