package cl.duoc.pizzeriaapp.data.error

import java.io.IOException
import java.security.GeneralSecurityException

/** Errores que la app sabe explicar. [message] es lo que ve el usuario. */
sealed class AppError(val message: String) {
    class Validation(message: String) : AppError(message)
    class NotFound(message: String = "No se encontró lo que buscabas") : AppError(message)
    class Conflict(message: String = "La operación choca con datos que ya existen") : AppError(message)
    class Unauthorized : AppError("No tienes permiso para hacer esto")
    class SessionExpired : AppError("La sesión expiró; vuelve a ingresar")
    class Storage : AppError("No se pudo acceder a los datos. Revisa el espacio disponible e inténtalo de nuevo")
    class Unexpected : AppError("Ocurrió un error inesperado. Inténtalo de nuevo")
}

/**
 * Traduce una excepción a un [AppError]. Los mensajes de las reglas (`require`, `check`) se conservan; los de
 * excepciones técnicas no se muestran. Las de SQLite se reconocen por nombre, porque `:data` no usa Android.
 */
fun appErrorOf(error: Throwable): AppError {
    val name = error.javaClass.simpleName
    return when {
        name == "SQLiteConstraintException" -> AppError.Conflict()
        name.startsWith("SQLite") -> AppError.Storage()
        error is IOException -> AppError.Storage()
        error is SecurityException -> AppError.Unauthorized()
        error is GeneralSecurityException -> AppError.Unexpected()
        error is NoSuchElementException -> AppError.NotFound()
        error is IllegalArgumentException -> error.message?.let(AppError::Validation) ?: AppError.Unexpected()
        error is IllegalStateException -> error.message?.let(AppError::Conflict) ?: AppError.Unexpected()
        else -> AppError.Unexpected()
    }
}
