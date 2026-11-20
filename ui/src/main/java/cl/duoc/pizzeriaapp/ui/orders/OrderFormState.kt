package cl.duoc.pizzeriaapp.ui.orders

import cl.duoc.pizzeriaapp.utils.validation.DATE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.isValidQuantity
import cl.duoc.pizzeriaapp.utils.validation.parseIsoDate
import java.time.LocalDate

/** Campos con texto del formulario de pedido que se validan. */
enum class OrderField { DATE, QUANTITY }

/**
 * Estado del formulario de pedido: cliente y producto elegidos (por índice en sus listas), fecha y cantidad
 * escritas, notas y campos tocados. El carrito vive en el ViewModel.
 */
data class OrderFormState(
    val customerIndex: Int? = null,
    val date: String = LocalDate.now().toString(),
    val notes: String = "",
    val productIndex: Int? = null,
    val quantity: String = "1",
    val touched: Set<OrderField> = emptySet()
) {

    /** Retorna el estado con [value] en [field], marcando el campo como tocado. */
    fun update(field: OrderField, value: String): OrderFormState = when (field) {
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

    /** Indica si se puede confirmar: hay cliente, fecha válida y el carrito no está vacío. */
    fun canConfirm(cartIsEmpty: Boolean): Boolean = customerIndex != null && dateValue != null && !cartIsEmpty
}
