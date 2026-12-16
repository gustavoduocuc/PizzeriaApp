package cl.duoc.pizzeriaapp.data.model

/** Preferencias de un cliente: gustos de pizza, notas y si acepta recibir promociones. */
data class CustomerPreferences(
    val favoritePizza: String? = null,
    val preferredSize: PizzaSize? = null,
    val notes: String? = null,
    val acceptsPromotions: Boolean = false
)
