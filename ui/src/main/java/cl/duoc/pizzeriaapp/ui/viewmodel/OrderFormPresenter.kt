package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.ui.state.CartLineUi
import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.service.activePromotionPercents
import cl.duoc.pizzeriaapp.data.service.calculateOrderTotals
import cl.duoc.pizzeriaapp.data.service.campaignDiscountOf
import java.time.LocalDate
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

    private var promotions: List<Promotion> = emptyList()
    private var productsById: Map<Long, Product> = emptyMap()

    /** Actualiza las promociones y el catálogo conocidos y recalcula la vista previa. */
    fun onPromotionsChanged(promotions: List<Promotion>, productsById: Map<Long, Product>) {
        this.promotions = promotions
        this.productsById = productsById
        state.update { it.withTotals() }
    }

    fun onCustomerSelected(index: Int) = state.update { it.copy(customerIndex = index) }

    fun onProductSelected(index: Int) = state.update { it.copy(productIndex = index) }

    fun onDateChanged(value: String) = state.update { it.update(OrderField.DATE, value).withTotals() }

    fun onQuantityChanged(value: String) = state.update { it.update(OrderField.QUANTITY, value) }

    fun onNotesChanged(value: String) = state.update { it.copy(notes = value) }

    /** Agrega [quantity] unidades de [product] (null si la cantidad escrita no es válida). Retorna el motivo si no se pudo, o null. */
    fun addToCart(product: Product, quantity: Int?, extras: List<Product> = emptyList()): String? {
        quantity ?: return QUANTITY_ERROR_MESSAGE
        val isPizza = product.category == ProductCategory.PIZZA
        val size = if (isPizza) state.value.size else PizzaSize.MEDIUM
        return when (val result = state.value.cart.add(product, quantity, size, if (isPizza) extras else emptyList())) {
            is OperationResult.Success -> {
                state.update { it.copy(cart = result.value, size = PizzaSize.MEDIUM, extras = emptySet()).withTotals() }
                null
            }
            is OperationResult.Failure -> result.message
        }
    }

    fun removeFromCart(product: Product) = state.update { it.copy(cart = it.cart.remove(product)).withTotals() }

    fun removeLine(line: CartLineUi) = state.update {
        val kept = it.cart.lines.filterNot { c -> c.product == line.product && c.size == line.size && c.extras == line.extras }
        it.copy(cart = Cart(kept)).withTotals()
    }

    fun onSizeSelected(size: PizzaSize) = state.update { it.copy(size = size) }

    fun onExtraToggled(extra: Product) =
        state.update { it.copy(extras = if (extra in it.extras) it.extras - extra else it.extras + extra) }

    fun onDeliveryTypeSelected(type: DeliveryType) = state.update { it.copy(deliveryType = type) }
    fun onAddressChanged(value: String) = state.update { it.copy(address = value) }
    fun onInstructionsChanged(value: String) = state.update { it.copy(instructions = value) }
    fun onPreferredTimeChanged(value: String) = state.update { it.copy(preferredTime = value) }

    /** Carga en el formulario un pedido existente para editarlo. */
    fun startEditing(editing: OrderFormUiState) = state.update { editing.withTotals() }

    fun cancelEditing() = state.update { OrderFormUiState().withTotals() }

    /** Vacía el carrito, las notas y la entrega, después de crear o guardar un pedido. */
    fun onOrderCreated() = state.update {
        if (it.editingId != null) OrderFormUiState().withTotals()
        else it.copy(cart = Cart(), notes = "", instructions = "", preferredTime = "").withTotals()
    }

    /** Vista previa de totales: solo con carrito no vacío y fecha válida. */
    private fun OrderFormUiState.withTotals(): OrderFormUiState {
        val percents = activePromotionPercents(promotions, productsById, dateValue ?: LocalDate.now())
        val date = dateValue?.takeIf { !cart.isEmpty }
        return copy(
            promotionPercents = percents,
            totals = date?.let {
                val units = cart.products()
                calculateOrderTotals(units, it, campaignDiscountOf(units, percents, it))
            }
        )
    }
}
