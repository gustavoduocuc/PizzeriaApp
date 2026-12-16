package cl.duoc.pizzeriaapp.data.model

/**
 * Tamaño de una pizza. [multiplier] multiplica el precio base del producto, que corresponde al tamaño
 * mediano; [label] es el nombre en español que se muestra al usuario.
 */
enum class PizzaSize(val label: String, val multiplier: Double) {
    PERSONAL("Personal", 0.7),
    MEDIUM("Mediana", 1.0),
    LARGE("Grande", 1.3),
    FAMILY("Familiar", 1.6)
}
