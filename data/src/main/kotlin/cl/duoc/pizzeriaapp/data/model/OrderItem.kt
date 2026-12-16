package cl.duoc.pizzeriaapp.data.model

/**
 * Línea de un pedido: un [product] en un [size], con ingredientes [extras] y una [quantity].
 * [unitPrice] ya incluye el tamaño y los extras de una unidad; se calcula con [priceOf] y se guarda para que un
 * cambio posterior del precio del producto no altere pedidos ya creados.
 */
data class OrderItem(
    val product: Product,
    val size: PizzaSize,
    val extras: List<Product>,
    val quantity: Int,
    val unitPrice: Double
) {

    /** Precio de la línea completa: [unitPrice] por [quantity]. */
    val subtotal: Double get() = unitPrice * quantity

    companion object {

        /**
         * Precio de una unidad: el precio del [product] por el multiplicador del [size], más el precio de cada
         * extra. Solo las pizzas cambian con el tamaño; las bebidas, los combos y los ingredientes adicionales
         * conservan su precio.
         */
        fun priceOf(product: Product, size: PizzaSize, extras: List<Product>): Double {
            val base = if (product.category == ProductCategory.PIZZA) product.price * size.multiplier else product.price
            return base + extras.sumOf { it.price }
        }

        /** Crea la línea con su precio unitario calculado por [priceOf]. */
        fun of(product: Product, size: PizzaSize = PizzaSize.MEDIUM, extras: List<Product> = emptyList(), quantity: Int = 1): OrderItem =
            OrderItem(product, size, extras, quantity, priceOf(product, size, extras))
    }
}
