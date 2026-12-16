package cl.duoc.pizzeriaapp.data.model

/** Rol de una cuenta: define qué puede hacer en la app. */
enum class Role(val label: String) {
    ADMIN("Administrador"),
    DELIVERY("Repartidor"),
    CUSTOMER("Cliente")
}
