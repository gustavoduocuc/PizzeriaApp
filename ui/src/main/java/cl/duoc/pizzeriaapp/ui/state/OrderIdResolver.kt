package cl.duoc.pizzeriaapp.ui.state

import cl.duoc.pizzeriaapp.data.service.parseOrderDeepLink

/**
 * Id del pedido que debe abrir el detalle: el [extraId] del Intent explícito si es válido (mayor que cero) y,
 * si no, el id del enlace [link] (`pizzeriaapp://pedido/{id}`). Retorna null si ninguno de los dos es válido.
 */
fun resolveOrderId(extraId: Int, link: String?): Int? =
    extraId.takeIf { it > 0 } ?: link?.let(::parseOrderDeepLink)
