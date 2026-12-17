package cl.duoc.pizzeriaapp.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import cl.duoc.pizzeriaapp.ui.container.AppContainerProvider
import cl.duoc.pizzeriaapp.isDatabaseBroken
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Content Provider de **solo lectura** que expone los pedidos a otras apps (gestión externa).
 *
 * - `content://cl.duoc.pizzeriaapp.provider/orders`: todos los pedidos.
 * - `content://cl.duoc.pizzeriaapp.provider/orders/{id}`: un pedido (cursor vacío si no existe).
 *
 * Las columnas son las de [OrdersContract]; `status` es el texto en español del estado y `date` va en ISO.
 *
 * **Ciclo de vida y manifest:** el sistema crea el provider al iniciar el proceso, antes que la `Application`
 * (por eso [onCreate] no toca los datos; los lee en cada [query] desde el `AppContainer`). Está `exported="true"`
 * para que otras apps lo consulten, pero protegido con `readPermission` = [OrdersContract.PERMISSION_READ], un
 * permiso propio de nivel `signature`: solo apps firmadas con la misma clave pueden leer, así que un cliente sin
 * ella (por ejemplo `adb shell content query`) es rechazado. Como no declara `writePermission` y [insert],
 * [update] y [delete] lanzan [UnsupportedOperationException], nadie puede modificar los pedidos por aquí.
 *
 * [query] corre en un hilo de binder, no en el principal, y es síncrono: usa `runBlocking` sobre el repositorio
 * en memoria, que responde de inmediato. `PizzeriaApplication` avisa con `notifyChange` cuando cambian los pedidos.
 */
class OrdersProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val match = matcher.match(uri)
        require(match != UriMatcher.NO_MATCH) { "URI desconocida: $uri" }
        if (requireNotNull(context).isDatabaseBroken) return null
        val repositories = (requireNotNull(context).applicationContext as AppContainerProvider).container.repositories
        val orders = runBlocking {
            repositories.initializer.loadInitialData()
            repositories.orders.orders.first()
        }.let { all -> if (match == ORDER) all.filter { it.id == uri.lastPathSegment?.toIntOrNull() } else all }

        val columns = projection?.takeIf { it.isNotEmpty() }?.map { requireValidColumn(it) }?.toTypedArray() ?: OrdersContract.COLUMNS
        val cursor = MatrixCursor(columns, orders.size)
        orders.forEach { order ->
            val values = mapOf(
                OrdersContract.COLUMN_ID to order.id,
                OrdersContract.COLUMN_CUSTOMER_NAME to order.customerName,
                OrdersContract.COLUMN_STATUS to order.status.label,
                OrdersContract.COLUMN_TOTAL to order.total,
                OrdersContract.COLUMN_DATE to order.date.toString()
            )
            cursor.addRow(columns.map { values.getValue(it) })
        }
        cursor.setNotificationUri(requireNotNull(context).contentResolver, uri)
        return cursor
    }

    override fun getType(uri: Uri): String = when (matcher.match(uri)) {
        ORDERS -> OrdersContract.MIME_DIR
        ORDER -> OrdersContract.MIME_ITEM
        else -> throw IllegalArgumentException("URI desconocida: $uri")
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri = throw UnsupportedOperationException(READ_ONLY)

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException(READ_ONLY)

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException(READ_ONLY)

    private fun requireValidColumn(name: String): String {
        require(name in OrdersContract.COLUMNS) { "Columna desconocida: $name" }
        return name
    }

    private companion object {
        const val ORDERS = 1
        const val ORDER = 2
        const val READ_ONLY = "El provider de pedidos es de solo lectura"

        val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(OrdersContract.AUTHORITY, "orders", ORDERS)
            addURI(OrdersContract.AUTHORITY, "orders/#", ORDER)
        }
    }
}
