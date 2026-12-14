package cl.duoc.pizzeriaapp.provider

import android.content.ContentResolver
import cl.duoc.pizzeriaapp.utils.format.toCsv

/**
 * Lee los pedidos desde [OrdersProvider] y los entrega como texto CSV: una fila de encabezado con los nombres
 * de las columnas y una fila por pedido. Es una consulta bloqueante: llamarla fuera del hilo principal.
 */
fun exportOrdersCsv(resolver: ContentResolver): String {
    val rows = mutableListOf(OrdersContract.COLUMNS.toList())
    resolver.query(OrdersContract.CONTENT_URI, OrdersContract.COLUMNS, null, null, null)?.use { cursor ->
        while (cursor.moveToNext()) rows += OrdersContract.COLUMNS.indices.map { cursor.getString(it) ?: "" }
    }
    return toCsv(rows)
}
