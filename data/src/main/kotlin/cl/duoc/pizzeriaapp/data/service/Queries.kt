package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.utils.format.normalizeText
import java.time.LocalDate

/** Rango rápido de fechas de un listado. */
enum class DateFilter(val label: String) { TODAY("Hoy"), WEEK("7 días"), ALL("Todo") }

/** Criterios de orden de los pedidos. */
enum class OrderSort(val label: String) { DATE("Fecha"), TOTAL("Total"), CUSTOMER("Cliente") }

/** Criterios del listado de pedidos; los vacíos no filtran. */
data class OrderFilter(
    val query: String = "",
    val statuses: Set<OrderStatus> = emptySet(),
    val dates: DateFilter = DateFilter.ALL,
    val sort: OrderSort = OrderSort.DATE,
    val ascending: Boolean = false,
    val grouped: Boolean = false
)

/** Indica si [date] cae en el rango, respecto de [today] (7 días incluye hoy y los 6 anteriores). */
fun DateFilter.includes(date: LocalDate, today: LocalDate): Boolean = when (this) {
    DateFilter.TODAY -> date == today
    DateFilter.WEEK -> date in today.minusDays(6)..today
    DateFilter.ALL -> true
}

/**
 * Filtra por nombre del cliente o número de pedido, estados y fecha, y ordena. Con la fecha como criterio, los
 * pedidos del mismo día se ordenan por id.
 */
fun filterOrders(orders: List<OrderSnapshot>, filter: OrderFilter, today: LocalDate): List<OrderSnapshot> {
    val query = normalizeText(filter.query).removePrefix("#")
    val matching = orders.filter { order ->
        (query.isEmpty() || normalizeText(order.customerName).contains(query) || order.id.toString() == query) &&
            (filter.statuses.isEmpty() || order.status in filter.statuses) &&
            filter.dates.includes(order.date, today)
    }
    val comparator: Comparator<OrderSnapshot> = when (filter.sort) {
        OrderSort.DATE -> compareBy<OrderSnapshot> { it.date }.thenBy { it.id }
        OrderSort.TOTAL -> compareBy<OrderSnapshot> { it.total }.thenBy { it.id }
        OrderSort.CUSTOMER -> compareBy<OrderSnapshot> { normalizeText(it.customerName) }.thenBy { it.id }
    }
    return matching.sortedWith(if (filter.ascending) comparator else comparator.reversed())
}

/** Criterios de orden de los clientes. */
enum class CustomerSort(val label: String) { NAME("Nombre"), LAST_ORDER("Último pedido"), SPENT("Total gastado") }

/** Filtros del listado de clientes. */
data class CustomerFilter(
    val query: String = "",
    val onlyPromotions: Boolean = false,
    val onlyActiveOrders: Boolean = false,
    val sort: CustomerSort = CustomerSort.NAME
)

/** Indica si el pedido aún no termina. */
val OrderSnapshot.isActive: Boolean get() = status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED

/**
 * Filtra clientes por texto (nombre, teléfono o correo), promociones y pedidos activos, y los ordena: por nombre
 * ascendente, o por último pedido o total gastado de mayor a menor. Los cancelados no cuentan como gasto.
 */
fun filterCustomers(customers: List<Customer>, orders: List<OrderSnapshot>, filter: CustomerFilter): List<Customer> {
    val byCustomer = orders.groupBy { it.customerName }
    val query = normalizeText(filter.query)
    val matching = customers.filter { customer ->
        customer.isActive &&
            (query.isEmpty() || listOfNotNull(customer.name, customer.phone, customer.email).any { normalizeText(it).contains(query) }) &&
            (!filter.onlyPromotions || customer.preferences.acceptsPromotions) &&
            (!filter.onlyActiveOrders || byCustomer[customer.name].orEmpty().any { it.isActive })
    }
    return when (filter.sort) {
        CustomerSort.NAME -> matching.sortedBy { normalizeText(it.name) }
        CustomerSort.LAST_ORDER -> matching.sortedByDescending { c -> byCustomer[c.name].orEmpty().maxOfOrNull { it.date } }
        CustomerSort.SPENT -> matching.sortedByDescending { c ->
            byCustomer[c.name].orEmpty().filter { it.status != OrderStatus.CANCELLED }.sumOf { it.total }
        }
    }
}
