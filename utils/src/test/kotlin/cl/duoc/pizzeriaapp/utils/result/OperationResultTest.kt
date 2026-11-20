package cl.duoc.pizzeriaapp.utils.result

import cl.duoc.pizzeriaapp.utils.validation.DATE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.GENERIC_OPERATION_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.INVALID_NUMBER_MESSAGE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

/** Pruebas del manejo centralizado de errores. */
class OperationResultTest {

    @Test
    fun `una operación exitosa retorna su valor`() {
        assertEquals(OperationResult.Success(5), runOperation { 2 + 3 })
    }

    @Test
    fun `una regla incumplida conserva su mensaje`() {
        assertEquals(
            OperationResult.Failure("Solo se pueden combinar pedidos del mismo cliente"),
            runOperation { require(false) { "Solo se pueden combinar pedidos del mismo cliente" } }
        )
        assertEquals(
            OperationResult.Failure("Transición no permitida"),
            runOperation { check(false) { "Transición no permitida" } }
        )
    }

    @Test
    fun `un error sin mensaje usa el mensaje genérico`() {
        assertEquals(OperationResult.Failure(GENERIC_OPERATION_ERROR_MESSAGE), runOperation { throw IllegalArgumentException() })
        assertEquals(OperationResult.Failure(GENERIC_OPERATION_ERROR_MESSAGE), runOperation { throw IllegalStateException() })
        assertEquals("Operación no válida", GENERIC_OPERATION_ERROR_MESSAGE)
    }

    @Test
    fun `un número mal escrito da un mensaje en español`() {
        assertEquals(OperationResult.Failure(INVALID_NUMBER_MESSAGE), runOperation { "abc".toInt() })
        assertEquals("El valor ingresado no es un número válido", INVALID_NUMBER_MESSAGE)
    }

    @Test
    fun `una fecha mal escrita da el mensaje de formato`() {
        assertEquals(OperationResult.Failure(DATE_ERROR_MESSAGE), runOperation { LocalDate.parse("2026-13-40") })
        assertEquals("usa el formato AAAA-MM-DD", DATE_ERROR_MESSAGE)
    }

    @Test
    fun `otros errores se propagan`() {
        assertThrows(IndexOutOfBoundsException::class.java) { runOperation { emptyList<Int>()[0] } }
    }
}
