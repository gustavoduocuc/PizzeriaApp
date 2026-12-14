package cl.duoc.pizzeriaapp.ui.state

import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot

/** Estado de la pantalla de detalle de un pedido. */
sealed interface OrderDetailUiState {

    /** Los datos iniciales aún se cargan: todavía no se sabe si el pedido existe. */
    data object Loading : OrderDetailUiState

    /** El pedido existe; [order] se actualiza si cambia. */
    data class Found(val order: OrderSnapshot) : OrderDetailUiState

    /** El id no corresponde a ningún pedido, o el enlace no era válido. */
    data object NotFound : OrderDetailUiState
}
