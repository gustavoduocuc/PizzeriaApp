package cl.duoc.pizzeriaapp.ui.state

import cl.duoc.pizzeriaapp.utils.result.OperationResult

/**
 * Publica en [messages] el resultado de una operación del Model: el mensaje de éxito que arma [success], o
 * [UiMessage.Failure] con el motivo. Llama a [onSuccess] solo si tuvo éxito.
 */
internal inline fun <T> OperationResult<T>.report(
    messages: UserMessages,
    success: (T) -> UiMessage,
    onSuccess: (T) -> Unit = {}
) {
    when (this) {
        is OperationResult.Success -> {
            messages.show(success(value))
            onSuccess(value)
        }
        is OperationResult.Failure -> messages.show(UiMessage.Failure(message))
    }
}

/** Mensaje de un error inesperado: su texto, o vacío si no tiene. */
internal fun Exception.toUiMessage(): UiMessage = UiMessage.Failure(message.orEmpty())
