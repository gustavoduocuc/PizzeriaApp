package cl.duoc.pizzeriaapp.ui.state

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Registra las operaciones asíncronas activas. [loadingState] es la última operación activa (o
 * [LoadingState.Idle] cuando no queda ninguna) y alimenta la barra de progreso global; [activeOperations]
 * permite a cada pantalla deshabilitar sus botones. Se usa desde el hilo principal. Es una instancia única
 * del contenedor, no un singleton global.
 */
class ProgressTracker {

    /** Operaciones en curso, en orden de inicio. */
    private val active = mutableListOf<LoadingOperation>()

    private val _loadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    private val _activeOperations = MutableStateFlow<Set<LoadingOperation>>(emptySet())

    /** Operación más reciente en curso, o [LoadingState.Idle]. */
    val loadingState: StateFlow<LoadingState> = _loadingState.asStateFlow()

    /** Todas las operaciones en curso. */
    val activeOperations: StateFlow<Set<LoadingOperation>> = _activeOperations.asStateFlow()

    /**
     * Ejecuta [block] en [scope] publicando [operation] como en curso y, al terminar (también ante un error),
     * quitándola. Si la misma operación sigue en curso, se ignora y retorna null. Una excepción inesperada se
     * entrega a [onFailure].
     */
    fun launch(
        scope: CoroutineScope,
        operation: LoadingOperation,
        onFailure: (Exception) -> Unit = {},
        block: suspend () -> Unit
    ): Job? {
        if (operation in active) return null
        active += operation
        publish()
        return scope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onFailure(e)
            } finally {
                active -= operation
                publish()
            }
        }
    }

    private fun publish() {
        _loadingState.value = active.lastOrNull()?.let { LoadingState.Loading(it) } ?: LoadingState.Idle
        _activeOperations.value = active.toSet()
    }
}
