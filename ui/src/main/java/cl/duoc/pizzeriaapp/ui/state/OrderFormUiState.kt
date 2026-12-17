package cl.duoc.pizzeriaapp.ui.state

import androidx.compose.runtime.Immutable
import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.service.OrderTotals
import cl.duoc.pizzeriaapp.data.service.displayedPromotionPercent
import cl.duoc.pizzeriaapp.data.service.TAX_RATE
import cl.duoc.pizzeriaapp.utils.validation.DATE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.isValidQuantity
import cl.duoc.pizzeriaapp.utils.validation.parseIsoDate
import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import java.time.LocalDate
import java.time.LocalTime

/** Campos con texto del formulario de pedido que se validan. */
enum class OrderField { DATE, QUANTITY }

/** Línea del carrito lista para mostrar: [subtotal] es el precio del producto por la cantidad. */
@Immutable
data class CartLineUi(
    val product: Product,
    val quantity: Int,
    val subtotal: Double,
    val size: PizzaSize = PizzaSize.MEDIUM,
    val extras: List<Product> = emptyList()
)

/**
 * Estado de la pantalla del formulario de pedido: cliente y producto elegidos (por índice en sus listas, que
 * solo crecen), fecha y cantidad escritas, notas, campos tocados, el [cart] y la vista previa de [totals]
 * (null si el carrito está vacío o la fecha no es válida). [busy] es true mientras se procesa o se actualiza
 * un pedido.
 */
@Immutable
data class OrderFormUiState(
    val customerIndex: Int? = null,
    val date: String = LocalDate.now().toString(),
    val notes: String = "",
    val productIndex: Int? = null,
    val quantity: String = "1",
    val touched: Set<OrderField> = emptySet(),
    val cart: Cart = Cart(),
    val totals: OrderTotals? = null,
    val busy: Boolean = false,
    val size: PizzaSize = PizzaSize.MEDIUM,
    /** Extras marcados para la próxima línea. */
    val extras: Set<Product> = emptySet(),
    val deliveryType: DeliveryType = DeliveryType.DELIVERY,
    val address: String = "",
    val instructions: String = "",
    val preferredTime: String = "",
    /** Pedido que se está editando, o null si el formulario crea uno nuevo. */
    val editingId: Int? = null,
    /** Porcentaje de las promociones del administrador vigentes en la fecha del pedido, por producto. */
    val promotionPercents: Map<Product, Int> = emptyMap()
) {

    /** Porcentaje de promoción que se muestra para [product] (null si no tiene o ya recibe uno mayor). */
    fun promotionPercentOf(product: Product): Int? =
        displayedPromotionPercent(product, promotionPercents, dateValue ?: LocalDate.now())


    /** Hora preferida, o null si no se escribió o no tiene el formato HH:MM. */
    val preferredTimeValue: LocalTime?
        get() = preferredTime.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalTime.parse(it) }.getOrNull() }

    val hasTimeError: Boolean get() = preferredTime.isNotBlank() && preferredTimeValue == null

    /** Líneas del carrito con su subtotal, en el orden en que se agregaron. */
    val cartLines: List<CartLineUi>
        get() = cart.lines.map { CartLineUi(it.product, it.quantity, it.unitPrice * it.quantity, it.size, it.extras) }

    /** Porcentaje del IVA que se muestra en la vista previa de totales. */
    val taxPercent: Int get() = (TAX_RATE * 100).toInt()

    /** Retorna el estado con [value] en [field], marcando el campo como tocado. */
    fun update(field: OrderField, value: String): OrderFormUiState = when (field) {
        OrderField.DATE -> copy(date = value)
        OrderField.QUANTITY -> copy(quantity = value)
    }.copy(touched = touched + field)

    /** Fecha del pedido, o null si no tiene el formato AAAA-MM-DD. */
    val dateValue: LocalDate? get() = parseIsoDate(date)

    /** Cantidad a agregar al carrito, o null si no es un entero dentro del rango permitido. */
    val quantityValue: Int? get() = quantity.trim().toIntOrNull()?.takeIf(::isValidQuantity)

    /** Errores de la fecha y la cantidad. */
    fun errors(): Map<OrderField, String> = buildMap {
        if (dateValue == null) put(OrderField.DATE, DATE_ERROR_MESSAGE)
        if (quantityValue == null) put(OrderField.QUANTITY, QUANTITY_ERROR_MESSAGE)
    }

    /** Error a mostrar bajo [field]: solo si el usuario ya lo tocó. */
    fun visibleError(field: OrderField): String? = if (field in touched) errors()[field] else null

    /** Indica si se puede agregar al carrito: hay un producto elegido y una cantidad válida. */
    val canAddToCart: Boolean get() = productIndex != null && quantityValue != null

    /** Indica si se puede confirmar: hay cliente, fecha válida, el carrito no está vacío y nada en curso. */
    val canConfirm: Boolean get() = customerIndex != null && dateValue != null && !cart.isEmpty && !hasTimeError && !busy
}
