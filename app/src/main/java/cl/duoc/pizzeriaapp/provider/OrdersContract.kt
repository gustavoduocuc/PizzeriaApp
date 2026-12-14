package cl.duoc.pizzeriaapp.provider

import android.net.Uri

/** Contrato público de [OrdersProvider]: authority, URIs y columnas que otras apps pueden consultar. */
object OrdersContract {

    /** Authority del provider; coincide con la declarada en el manifest. */
    const val AUTHORITY = "cl.duoc.pizzeriaapp.provider"

    /** Permiso que exige la lectura (nivel `signature`: solo apps firmadas con la misma clave). */
    const val PERMISSION_READ = "cl.duoc.pizzeriaapp.permission.READ_ORDERS"

    /** URI de la lista de pedidos; `content://cl.duoc.pizzeriaapp.provider/orders/{id}` es un pedido. */
    val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/orders")

    const val COLUMN_ID = "_id"
    const val COLUMN_CUSTOMER_NAME = "customer_name"
    const val COLUMN_STATUS = "status"
    const val COLUMN_TOTAL = "total"
    const val COLUMN_DATE = "date"

    /** Todas las columnas, en el orden en que se entregan por defecto. */
    val COLUMNS = arrayOf(COLUMN_ID, COLUMN_CUSTOMER_NAME, COLUMN_STATUS, COLUMN_TOTAL, COLUMN_DATE)

    const val MIME_DIR = "vnd.android.cursor.dir/vnd.cl.duoc.pizzeriaapp.order"
    const val MIME_ITEM = "vnd.android.cursor.item/vnd.cl.duoc.pizzeriaapp.order"
}
