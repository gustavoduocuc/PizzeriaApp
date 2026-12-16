package cl.duoc.pizzeriaapp.data.cart

import cl.duoc.pizzeriaapp.data.model.OrderItem
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.withPrice
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.result.runOperation
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.isValidQuantity

/** Línea del carrito: un producto y cuántas unidades se piden. */
data class CartLine(
    val product: Product,
    val quantity: Int,
    val size: PizzaSize = PizzaSize.MEDIUM,
    val extras: List<Product> = emptyList()
) {
    /** Precio de una unidad con su tamaño y extras. */
    val unitPrice: Double get() = OrderItem.priceOf(product, size, extras)

    /** true si la línea es el producto tal cual, sin cambio de tamaño ni extras. */
    val isPlain: Boolean get() = size == PizzaSize.MEDIUM && extras.isEmpty()
}

/**
 * Carrito de un pedido antes de confirmarlo. Es inmutable: cada operación retorna un carrito nuevo.
 * Los productos iguales (==) se agrupan en una sola línea, y la cantidad de cada línea debe estar
 * en el rango permitido.
 */
data class Cart(val lines: List<CartLine> = emptyList()) {

    /** Indica si el carrito no tiene productos. */
    val isEmpty: Boolean get() = lines.isEmpty()

    /**
     * Agrega [quantity] unidades de [product] con ese tamaño y extras. Si ya hay una línea igual, suma la
     * cantidad. Falla (sin cambiar el carrito) si la cantidad agregada o la de la línea resultante sale del rango.
     */
    fun add(
        product: Product,
        quantity: Int,
        size: PizzaSize = PizzaSize.MEDIUM,
        extras: List<Product> = emptyList()
    ): OperationResult<Cart> = runOperation {
        require(isValidQuantity(quantity)) { QUANTITY_ERROR_MESSAGE }
        val index = lines.indexOfFirst { it.product == product && it.size == size && it.extras == extras }
        if (index < 0) {
            Cart(lines + CartLine(product, quantity, size, extras))
        } else {
            val newQuantity = lines[index].quantity + quantity
            require(isValidQuantity(newQuantity)) { QUANTITY_ERROR_MESSAGE }
            Cart(lines.toMutableList().apply { set(index, lines[index].copy(quantity = newQuantity)) })
        }
    }

    /** Quita las líneas de [product], conservando el orden de las demás. */
    fun remove(product: Product): Cart = Cart(lines.filterNot { it.product == product })

    /** Productos del pedido repetidos según su cantidad, con el precio ya ajustado por tamaño y extras. */
    fun products(): List<Product> = lines.flatMap { line ->
        val priced = if (line.isPlain) line.product else line.product.withPrice(line.unitPrice)
        List(line.quantity) { priced }
    }
}
