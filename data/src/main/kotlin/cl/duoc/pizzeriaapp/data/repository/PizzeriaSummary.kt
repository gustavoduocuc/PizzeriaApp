package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Customer

/** Resumen de la pizzería: total de clientes, total de pedidos y nombre del último cliente registrado. */
data class PizzeriaSummary(val totalCustomers: Int, val totalOrders: Int, val lastCustomerName: String?)

/**
 * Deriva el resumen de [customers] (en orden de registro) y [orders]. El último cliente es el último de la
 * lista, o null si no hay clientes. Es una función pura: no depende de repositorios ni de la latencia.
 */
fun buildSummary(customers: List<Customer>, orders: List<OrderSnapshot>): PizzeriaSummary =
    PizzeriaSummary(customers.size, orders.size, customers.lastOrNull()?.name)
