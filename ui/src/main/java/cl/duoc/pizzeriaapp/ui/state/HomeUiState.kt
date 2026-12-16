package cl.duoc.pizzeriaapp.ui.state

import androidx.compose.runtime.Immutable
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary

/** Lo que muestra la tarjeta de resumen de Inicio. */
sealed interface SummaryCardState {

    /** Operación en curso ([LoadingOperation.LOADING_DATA] o [LoadingOperation.GENERATING_SUMMARY]). */
    data class Loading(val operation: LoadingOperation) : SummaryCardState

    /** La carga o la generación del resumen falló. */
    data object Error : SummaryCardState

    /** Resumen de la pizzería. */
    data class Content(val summary: PizzeriaSummary) : SummaryCardState {

        /** Nombre del último cliente registrado, o null si todavía no hay clientes. */
        val lastCustomerName: String? get() = summary.lastCustomerName.takeIf { summary.totalCustomers > 0 }
    }

    /** Aún no hay resumen. */
    data object Empty : SummaryCardState
}

/** Estado de la pantalla de Inicio: la tarjeta de resumen y los últimos pedidos (del más reciente al más antiguo). */
@Immutable
data class HomeUiState(
    val card: SummaryCardState = SummaryCardState.Empty,
    val recentOrders: List<OrderSnapshot> = emptyList()
)
