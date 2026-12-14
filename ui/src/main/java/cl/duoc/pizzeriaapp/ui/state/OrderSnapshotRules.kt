package cl.duoc.pizzeriaapp.ui.state

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot

/** Indica si el pedido todavía puede avanzar de estado: uno que ya va en camino no avanza más. */
val OrderSnapshot.canAdvance: Boolean get() = status == OrderStatus.IN_PREPARATION || status == OrderStatus.READY
