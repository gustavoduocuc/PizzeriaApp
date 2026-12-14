package cl.duoc.pizzeriaapp.ui.state

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot

/** Indica si el pedido todavía puede avanzar de estado: solo En preparación y Listo avanzan desde la lista. */
val OrderSnapshot.canAdvance: Boolean get() = status == OrderStatus.IN_PREPARATION || status == OrderStatus.READY

/** Indica si el pedido se puede cancelar: solo antes de salir a reparto (En preparación o Listo). */
val OrderSnapshot.canCancel: Boolean get() = status == OrderStatus.IN_PREPARATION || status == OrderStatus.READY
