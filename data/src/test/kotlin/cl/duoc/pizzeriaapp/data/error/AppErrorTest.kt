package cl.duoc.pizzeriaapp.data.error

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.security.GeneralSecurityException

class AppErrorTest {

    private class SQLiteConstraintException : RuntimeException("UNIQUE constraint failed")
    private class SQLiteFullException : RuntimeException("database or disk is full")

    @Test
    fun cadaExcepcionTieneSuError() {
        assertTrue(appErrorOf(SQLiteConstraintException()) is AppError.Conflict)
        assertTrue(appErrorOf(SQLiteFullException()) is AppError.Storage)
        assertTrue(appErrorOf(IOException()) is AppError.Storage)
        assertTrue(appErrorOf(SecurityException()) is AppError.Unauthorized)
        assertTrue(appErrorOf(GeneralSecurityException()) is AppError.Unexpected)
        assertTrue(appErrorOf(NoSuchElementException()) is AppError.NotFound)
        assertTrue(appErrorOf(RuntimeException("x")) is AppError.Unexpected)
    }

    @Test
    fun losMensajesDeLasReglasSeConservanYLosTecnicosNo() {
        assertEquals("Falta el nombre", appErrorOf(IllegalArgumentException("Falta el nombre")).message)
        assertEquals("Ya entregado", appErrorOf(IllegalStateException("Ya entregado")).message)
        assertTrue(!appErrorOf(SQLiteFullException()).message.contains("disk is full"))
    }
}
