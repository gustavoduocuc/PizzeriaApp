package cl.duoc.pizzeriaapp

import android.content.ContentUris
import android.content.ContentValues
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.provider.OrdersContract
import cl.duoc.pizzeriaapp.provider.exportOrdersCsv
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de [cl.duoc.pizzeriaapp.provider.OrdersProvider] consultado por `ContentResolver`, y de la exportación a CSV. */
@RunWith(AndroidJUnit4::class)
class OrdersProviderTest {

    @get:Rule
    val freshState = FreshStateRule()

    private val resolver = appContext().contentResolver

    private fun customerNames(): List<String> =
        resolver.query(OrdersContract.CONTENT_URI, null, null, null, null)!!.use { cursor ->
            generateSequence { if (cursor.moveToNext()) cursor.getString(cursor.getColumnIndexOrThrow(OrdersContract.COLUMN_CUSTOMER_NAME)) else null }.toList()
        }

    @Test
    fun laListaTraeLosPedidosDeEjemploConTodasLasColumnas() {
        resolver.query(OrdersContract.CONTENT_URI, null, null, null, null)!!.use { cursor ->
            assertEquals(OrdersContract.COLUMNS.toList(), cursor.columnNames.toList())
            assertEquals(3, cursor.count)
        }
        assertEquals(setOf("Luis Rojas", "Marta Silva", "Pedro Soto"), customerNames().toSet())
    }

    @Test
    fun unPedidoTraeUnaSolaFila() {
        val id = preloadedOrderId("Marta Silva")
        val uri = ContentUris.withAppendedId(OrdersContract.CONTENT_URI, id.toLong())
        resolver.query(uri, null, null, null, null)!!.use { cursor ->
            assertEquals(1, cursor.count)
            cursor.moveToFirst()
            assertEquals(id, cursor.getInt(cursor.getColumnIndexOrThrow(OrdersContract.COLUMN_ID)))
            assertEquals("Marta Silva", cursor.getString(cursor.getColumnIndexOrThrow(OrdersContract.COLUMN_CUSTOMER_NAME)))
            assertEquals("Listo", cursor.getString(cursor.getColumnIndexOrThrow(OrdersContract.COLUMN_STATUS)))
            assertTrue(cursor.getDouble(cursor.getColumnIndexOrThrow(OrdersContract.COLUMN_TOTAL)) > 0)
        }
    }

    @Test
    fun unPedidoInexistenteDaUnCursorVacio() {
        val uri = ContentUris.withAppendedId(OrdersContract.CONTENT_URI, 99_999)
        resolver.query(uri, null, null, null, null)!!.use { assertEquals(0, it.count) }
    }

    @Test
    fun laProyeccionLimitaLasColumnas() {
        resolver.query(OrdersContract.CONTENT_URI, arrayOf(OrdersContract.COLUMN_STATUS), null, null, null)!!.use {
            assertEquals(listOf(OrdersContract.COLUMN_STATUS), it.columnNames.toList())
        }
    }

    @Test
    fun getTypeDistingueLaListaDelPedido() {
        assertEquals(OrdersContract.MIME_DIR, resolver.getType(OrdersContract.CONTENT_URI))
        assertEquals(OrdersContract.MIME_ITEM, resolver.getType(ContentUris.withAppendedId(OrdersContract.CONTENT_URI, 1)))
    }

    @Test
    fun escribirFallaPorqueEsDeSoloLectura() {
        assertUnsupported { resolver.insert(OrdersContract.CONTENT_URI, ContentValues()) }
        assertUnsupported { resolver.update(OrdersContract.CONTENT_URI, ContentValues(), null, null) }
        assertUnsupported { resolver.delete(OrdersContract.CONTENT_URI, null, null) }
    }

    @Test
    fun elProviderRefleja_loQueCambiaEnLosPedidos() {
        val id = preloadedOrderId("Marta Silva")
        kotlinx.coroutines.runBlocking { testContainer().repositories.orders.cancel(id) }
        val uri = ContentUris.withAppendedId(OrdersContract.CONTENT_URI, id.toLong())
        resolver.query(uri, null, null, null, null)!!.use {
            it.moveToFirst()
            assertEquals("Cancelado", it.getString(it.getColumnIndexOrThrow(OrdersContract.COLUMN_STATUS)))
        }
    }

    @Test
    fun exportarGeneraUnCsvConEncabezadoYUnaFilaPorPedido() {
        val lines = exportOrdersCsv(resolver).lines()
        assertEquals("_id,customer_name,status,total,date", lines.first())
        assertEquals(3, lines.size - 1)
        assertTrue(lines.any { it.contains("Luis Rojas") })
    }

    private fun assertUnsupported(block: () -> Unit) {
        try {
            block()
            fail("Debía lanzar UnsupportedOperationException")
        } catch (expected: UnsupportedOperationException) {
            // esperado: el provider es de solo lectura
        }
    }
}
