package cl.duoc.pizzeriaapp.ui.state

import androidx.compose.runtime.Immutable
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.service.INVALID_PRICE_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NAME_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.INVALID_NUMBER_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.isNotBlankText
import cl.duoc.pizzeriaapp.utils.validation.parsePositiveNumber

/** Categorías que se pueden elegir al agregar un producto desde la app. */
val PRODUCT_FORM_CATEGORIES: List<ProductCategory> =
    listOf(ProductCategory.PIZZA, ProductCategory.BEVERAGE, ProductCategory.EXTRA_INGREDIENT)

/** Campos con texto del formulario de producto. */
enum class ProductField { NAME, PRICE }

/** Estado de la pantalla del formulario de producto: nombre, precio escrito, categoría elegida y campos tocados. */
@Immutable
data class ProductFormUiState(
    val name: String = "",
    val price: String = "",
    val category: ProductCategory = ProductCategory.PIZZA,
    val touched: Set<ProductField> = emptySet(),
    /** true mientras se agrega un producto: el botón se deshabilita. */
    val busy: Boolean = false
) {

    /** Retorna el estado con [value] en [field], marcando el campo como tocado. */
    fun update(field: ProductField, value: String): ProductFormUiState = when (field) {
        ProductField.NAME -> copy(name = value)
        ProductField.PRICE -> copy(price = value)
    }.copy(touched = touched + field)

    /** Precio como número mayor que 0, o null si no es válido. */
    val priceValue: Double? get() = parsePositiveNumber(price)

    /** Errores de todos los campos: nombre obligatorio y precio numérico mayor que 0. */
    fun errors(): Map<ProductField, String> = buildMap {
        if (!isNotBlankText(name)) put(ProductField.NAME, NAME_REQUIRED_MESSAGE)
        if (priceValue == null) {
            val isNumber = price.trim().replace(',', '.').toDoubleOrNull() != null
            put(ProductField.PRICE, if (isNumber) INVALID_PRICE_MESSAGE else INVALID_NUMBER_MESSAGE)
        }
    }

    /** Error a mostrar bajo [field]: solo si el usuario ya lo tocó. */
    fun visibleError(field: ProductField): String? = if (field in touched) errors()[field] else null

    /** Indica si todos los datos son válidos y se puede agregar el producto. */
    val isValid: Boolean get() = errors().isEmpty()

    /** Indica si el botón de agregar está habilitado: datos válidos y ninguna alta en curso. */
    val canSubmit: Boolean get() = isValid && !busy
}
