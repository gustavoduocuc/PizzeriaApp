package cl.duoc.pizzeriaapp.notification

import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import android.content.Intent
import cl.duoc.pizzeriaapp.NotificationsActivity
import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.TaskStackBuilder
import androidx.core.content.ContextCompat
import cl.duoc.pizzeriaapp.AppIntents
import cl.duoc.pizzeriaapp.R

/**
 * Crea los canales de notificación y construye las notificaciones de la app. Es un objeto sin estado: cada
 * función recibe el [Context] que necesita.
 *
 * Hay dos canales (obligatorios desde Android 8): [CHANNEL_ORDERS] ("Estado de pedidos") para los avisos de
 * pedidos y el seguimiento, y [CHANNEL_SYNC] ("Sincronización") para el aviso de Wi-Fi. Separarlos permite al
 * usuario silenciar uno sin perder el otro. Los canales se crean al iniciar la app y crearlos otra vez no hace nada.
 *
 * Desde Android 13 mostrar una notificación exige el permiso `POST_NOTIFICATIONS`; si falta, [notify] no la
 * muestra (la app sigue funcionando). La notificación persistente de un foreground service se muestra igual,
 * aunque el usuario puede ocultarla desde el sistema.
 */
object NotificationHelper {

    const val CHANNEL_ORDERS = "orders"
    const val CHANNEL_SYNC = "sync"
    const val CHANNEL_SECURITY = "security"
    private const val RECOVERY_NOTIFICATION_ID = 42

    /** Id de la notificación persistente del seguimiento. */
    const val TRACKING_NOTIFICATION_ID = 1

    /** Id de la notificación de sincronización. */
    const val WIFI_NOTIFICATION_ID = 2

    private const val ORDER_NOTIFICATION_BASE_ID = 1000

    /** Crea los dos canales de notificación. */
    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        NotificationChannelType.entries.forEach {
            manager.createNotificationChannel(NotificationChannel(inboxChannel(it), it.label, NotificationManager.IMPORTANCE_DEFAULT))
        }
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ORDERS, context.getString(R.string.channel_orders_name), NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = context.getString(R.string.channel_orders_description) }
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_SECURITY, context.getString(R.string.channel_security_name), NotificationManager.IMPORTANCE_HIGH)
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_SYNC, context.getString(R.string.channel_sync_name), NotificationManager.IMPORTANCE_LOW)
                .apply { description = context.getString(R.string.channel_sync_description) }
        )
    }

    private fun inboxChannel(channel: NotificationChannelType) = "inbox_${channel.name.lowercase()}"

    /** Aviso de la bandeja; tocarlo abre el pedido o la lista de notificaciones. */
    fun showInbox(context: Context, notification: AppNotification) {
        val target = notification.targetId?.takeIf { notification.targetType == "order" }
            ?.let { AppIntents.orderDetail(context, it.toInt()) }
            ?: Intent(context, NotificationsActivity::class.java)
        val tap = PendingIntent.getActivity(
            context, notification.id.toInt(), target, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val built = NotificationCompat.Builder(context, inboxChannel(notification.channel))
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(notification.title)
            .setContentText(notification.body)
            .setContentIntent(tap)
            .setAutoCancel(true)
            .build()
        if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(context).notify("inbox", notification.id.toInt(), built)
        }
    }

    /** Id con el que se muestra el aviso del pedido [orderId]; un aviso nuevo del mismo pedido reemplaza al anterior. */
    /** Aviso con el código de recuperación de contraseña, en el canal "Seguridad". */
    fun showRecoveryCode(context: Context, code: String) {
        val text = context.getString(R.string.recovery_code_notification, code)
        val notification = NotificationCompat.Builder(context, CHANNEL_SECURITY)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.channel_security_name))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .build()
        notify(context, RECOVERY_NOTIFICATION_ID, notification)
    }

    fun orderNotificationId(orderId: Int): Int = ORDER_NOTIFICATION_BASE_ID + orderId

    /**
     * `PendingIntent` explícito e inmutable que abre el detalle de [orderId]. Usa una pila de tareas sintética
     * (`TaskStackBuilder`) con Inicio como padre, para que "atrás" desde el detalle lleve a Inicio y no salga de la app.
     */
    fun orderDetailPendingIntent(context: Context, orderId: Int): PendingIntent =
        requireNotNull(
            TaskStackBuilder.create(context)
                .addNextIntentWithParentStack(AppIntents.orderDetail(context, orderId))
                .getPendingIntent(orderId, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        )

    /** Notificación persistente del seguimiento (la que exige el foreground service), con [text] como contenido. */
    fun trackingNotification(context: Context, text: String): Notification =
        NotificationCompat.Builder(context, CHANNEL_ORDERS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    /** Muestra el aviso de que el pedido [orderId] va en camino. */
    fun showOrderOnTheWay(context: Context, orderId: Int) =
        showOrder(context, orderId, context.getString(R.string.notification_order_on_the_way, orderId))

    /** Muestra el aviso de que el pedido [orderId] llegó. */
    fun showOrderDelivered(context: Context, orderId: Int) =
        showOrder(context, orderId, context.getString(R.string.notification_order_delivered, orderId))

    /** Muestra el aviso de sincronización por Wi-Fi con la cantidad [orderCount] de pedidos. */
    fun showWifiSynced(context: Context, orderCount: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_SYNC)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(context.getString(R.string.notification_wifi_synced, orderCount))
            .setAutoCancel(true)
            .build()
        notify(context, WIFI_NOTIFICATION_ID, notification)
    }

    private fun showOrder(context: Context, orderId: Int, text: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ORDERS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(text)
            .setContentIntent(orderDetailPendingIntent(context, orderId))
            .setAutoCancel(true)
            .build()
        notify(context, orderNotificationId(orderId), notification)
    }

    /** Muestra [notification] solo si la app tiene permiso para notificar. */
    @SuppressLint("MissingPermission") // canNotify comprueba el permiso justo antes
    private fun notify(context: Context, id: Int, notification: Notification) {
        if (!canNotify(context)) return
        NotificationManagerCompat.from(context).notify(id, notification)
    }

    /** True si la app puede mostrar notificaciones (permiso concedido en Android 13+, o versión anterior). */
    fun canNotify(context: Context): Boolean =
        android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
}
