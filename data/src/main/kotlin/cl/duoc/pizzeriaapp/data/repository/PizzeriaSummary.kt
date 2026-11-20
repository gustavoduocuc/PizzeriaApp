package cl.duoc.pizzeriaapp.data.repository

/**
 * Resumen de la pizzería para la pantalla de inicio. [lastCustomerName] es el último cliente
 * registrado con éxito, o null si no hay ninguno.
 */
data class PizzeriaSummary(val totalCustomers: Int, val totalOrders: Int, val lastCustomerName: String?)
