package cl.duoc.pizzeriaapp.data.cart

import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.result.runOperation
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.isValidQuantity

/** Línea del carrito: un producto y cuántas unidades se piden. */
data class CartLine(val product: Product, val quantity: Int)

/**
 * Carrito de un pedido antes de confirmarlo. Es inmutable: cada operación retorna un carrito nuevo.
 * Los productos iguales (==) se agrupan en una sola línea, y la cantidad de cada línea debe estar
 * en el rango permitido.
 */
data class Cart(val lines: List<CartLine> = emptyList()) {

    /** Indica si el carrito no tiene productos. */
    val isEmpty: Boolean get() = lines.isEmpty()

    /**
     * Agrega [quantity] unidades de [product]. Si el producto ya está, suma la cantidad a su línea.
     * Falla (sin cambiar el carrito) si la cantidad agregada o la de la línea resultante sale del rango.
     */
    fun add(product: Product, quantity: Int): OperationResult<Cart> = runOperation {
        require(isValidQuantity(quantity)) { QUANTITY_ERROR_MESSAGE }
        val index = lines.indexOfFirst { it.product == product }
        if (index < 0) {
            Cart(lines + CartLine(product, quantity))
        } else {
            val newQuantity = lines[index].quantity + quantity
            require(isValidQuantity(newQuantity)) { QUANTITY_ERROR_MESSAGE }
            Cart(lines.toMutableList().apply { set(index, CartLine(product, newQuantity)) })
        }
    }

    /** Quita la línea de [product], conservando el orden de las demás. */
    fun remove(product: Product): Cart = Cart(lines.filterNot { it.product == product })

    /** Productos del pedido: cada producto repetido según su cantidad, en el orden de las líneas. */
    fun products(): List<Product> = lines.flatMap { line -> List(line.quantity) { line.product } }
}
