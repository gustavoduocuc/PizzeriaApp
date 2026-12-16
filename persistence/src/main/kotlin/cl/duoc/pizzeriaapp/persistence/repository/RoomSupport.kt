package cl.duoc.pizzeriaapp.persistence.repository

import android.database.sqlite.SQLiteException
import cl.duoc.pizzeriaapp.data.error.appErrorOf
import android.database.sqlite.SQLiteConstraintException
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.result.runOperation

/**
 * Ejecuta [block] como [runOperation] y, si la base rechaza el dato por una restricción (índice único o clave
 * foránea), lo convierte en un fallo con [conflictMessage] en lugar de dejar escapar la excepción.
 */
internal suspend inline fun <T> runDb(conflictMessage: String, crossinline block: suspend () -> T): OperationResult<T> =
    try {
        runOperation { block() }
    } catch (e: SQLiteConstraintException) {
        OperationResult.Failure(conflictMessage)
    } catch (e: SQLiteException) {
        OperationResult.Failure(appErrorOf(e).message)
    }
