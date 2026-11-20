package cl.duoc.pizzeriaapp.utils.result

import cl.duoc.pizzeriaapp.utils.validation.DATE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.GENERIC_OPERATION_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.INVALID_NUMBER_MESSAGE
import java.time.format.DateTimeParseException

/**
 * Resultado de una operación que puede fallar por datos o reglas inválidas:
 * [Success] con su valor o [Failure] con un mensaje en español para mostrar al usuario.
 */
sealed class OperationResult<out T> {

    /** Operación exitosa con su [value]. */
    data class Success<T>(val value: T) : OperationResult<T>()

    /** Operación rechazada; [message] explica el motivo en español. */
    data class Failure(val message: String) : OperationResult<Nothing>()
}

/**
 * Ejecuta [block] y convierte en [OperationResult.Failure] los errores esperables:
 * - [NumberFormatException]: un texto que no es número (mensaje en español, el original está en inglés);
 * - [IllegalArgumentException] e [IllegalStateException]: una regla incumplida, con su propio mensaje;
 * - [DateTimeParseException]: una fecha que no tiene el formato AAAA-MM-DD.
 * Cualquier otra excepción se propaga, para no ocultar errores de programación.
 */
inline fun <T> runOperation(block: () -> T): OperationResult<T> = try {
    OperationResult.Success(block())
} catch (e: NumberFormatException) {
    // Va antes que IllegalArgumentException porque hereda de ella.
    OperationResult.Failure(INVALID_NUMBER_MESSAGE)
} catch (e: IllegalArgumentException) {
    OperationResult.Failure(e.message ?: GENERIC_OPERATION_ERROR_MESSAGE)
} catch (e: IllegalStateException) {
    OperationResult.Failure(e.message ?: GENERIC_OPERATION_ERROR_MESSAGE)
} catch (e: DateTimeParseException) {
    OperationResult.Failure(DATE_ERROR_MESSAGE)
}
