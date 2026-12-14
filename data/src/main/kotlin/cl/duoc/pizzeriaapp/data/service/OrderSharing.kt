package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.utils.format.formatAmount

/** Esquema, host y patrón del enlace externo que abre un pedido: `pizzeriaapp://pedido/{id}`. */
private val DEEP_LINK_REGEX = Regex("^pizzeriaapp://pedido/(\\d+)/?$")

/**
 * Resumen en español de un pedido para compartirlo por otra app o por correo: número, cliente, fecha,
 * productos, total y estado, más el repartidor solo si el pedido tiene uno.
 */
fun orderShareText(order: OrderSnapshot): String = buildList {
    add("Pedido #${order.id} - PizzeriaApp")
    add("Cliente: ${order.customerName}")
    add("Fecha: ${order.date}")
    add("Productos: ${order.products}")
    add("Total: ${formatAmount(order.total)}")
    add("Estado: ${order.status.label}")
    order.deliveryPersonName?.let { add("Repartidor: $it") }
}.joinToString("\n")

/**
 * Interpreta el enlace `pizzeriaapp://pedido/{id}` y entrega el id, o null si el texto no es un enlace de
 * pedido válido: otro esquema o destino, sin id, id no numérico, cero, negativo o fuera del rango de Int,
 * o con segmentos, consulta o fragmento de más. Admite una `/` final. Es una función pura (sin `Uri`).
 */
fun parseOrderDeepLink(uri: String): Int? =
    DEEP_LINK_REGEX.matchEntire(uri)?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it > 0 }
