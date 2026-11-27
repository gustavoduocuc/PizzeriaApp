package cl.duoc.pizzeriaapp.ui.state

import androidx.annotation.StringRes

/** Estado de las operaciones asíncronas de la app. */
sealed interface LoadingState {

    /** No hay operaciones en curso. */
    data object Idle : LoadingState

    /** Hay una operación en curso, descrita por el texto [messageRes] (por ejemplo, "Registrando cliente..."). */
    data class Loading(@StringRes val messageRes: Int) : LoadingState
}
