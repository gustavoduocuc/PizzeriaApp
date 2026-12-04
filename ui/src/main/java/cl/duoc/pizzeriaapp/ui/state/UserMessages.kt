package cl.duoc.pizzeriaapp.ui.state

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Mensaje en la cola, con un [id] único para que dos mensajes iguales seguidos se muestren los dos. */
data class QueuedMessage(val id: Long, val message: UiMessage)

/**
 * Cola de mensajes para el Snackbar. [show] agrega un mensaje; [current] es el que debe mostrarse y [consume]
 * lo da por mostrado y pasa al siguiente, así que un mensaje consumido no vuelve a mostrarse. Se usa desde el
 * hilo principal (los ViewModels lanzan sus operaciones en `viewModelScope`). Es una instancia única del
 * contenedor, no un singleton global.
 */
class UserMessages {

    private val queue = ArrayDeque<QueuedMessage>()
    private var lastId = 0L
    private val _current = MutableStateFlow<QueuedMessage?>(null)

    /** Mensaje pendiente de mostrar, o null si no hay ninguno. */
    val current: StateFlow<QueuedMessage?> = _current.asStateFlow()

    /** Agrega [message] al final de la cola. */
    fun show(message: UiMessage) {
        queue.addLast(QueuedMessage(++lastId, message))
        if (_current.value == null) _current.value = queue.removeFirst()
    }

    /** Da por mostrado el mensaje actual y pasa al siguiente, si hay. */
    fun consume() {
        _current.value = queue.removeFirstOrNull()
    }
}
