package cl.duoc.pizzeriaapp.ui.state

/** Estado de las operaciones asíncronas de la app. */
sealed interface LoadingState {

    /** No hay operaciones en curso. */
    data object Idle : LoadingState

    /** Hay una operación en curso: [operation] (por ejemplo, registrar un cliente). */
    data class Loading(val operation: LoadingOperation) : LoadingState
}
