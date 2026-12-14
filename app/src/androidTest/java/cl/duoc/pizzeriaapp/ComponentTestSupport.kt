package cl.duoc.pizzeriaapp

import android.app.ActivityManager
import android.app.NotificationManager
import android.content.Context
import cl.duoc.pizzeriaapp.service.OrderTrackingService

/** Espera hasta [timeoutMillis] a que [condition] sea verdadera y retorna su último valor. */
fun waitUntil(timeoutMillis: Long = 15_000, condition: () -> Boolean): Boolean {
    val limit = System.currentTimeMillis() + timeoutMillis
    while (System.currentTimeMillis() < limit) {
        if (condition()) return true
        Thread.sleep(100)
    }
    return condition()
}

/** Textos de las notificaciones que la app tiene visibles ahora. */
fun activeNotificationTexts(context: Context = appContext()): List<String> =
    context.getSystemService(NotificationManager::class.java).activeNotifications
        .mapNotNull { it.notification.extras.getCharSequence("android.text")?.toString() }

/** Retira todas las notificaciones de la app. */
fun clearNotifications(context: Context = appContext()) =
    context.getSystemService(NotificationManager::class.java).cancelAll()

/** True si [OrderTrackingService] está en ejecución. */
@Suppress("DEPRECATION") // getRunningServices solo informa los servicios de la propia app, que es lo que se necesita.
fun isTrackingServiceRunning(context: Context = appContext()): Boolean =
    context.getSystemService(ActivityManager::class.java).getRunningServices(Int.MAX_VALUE)
        .any { it.service.className == OrderTrackingService::class.java.name }

/**
 * True si el servicio ya llamó a `startForeground` (muestra su notificación persistente). Detenerlo antes de
 * eso, justo después de `startForegroundService`, hace que el sistema cierre la app por no haberlo promovido.
 */
fun isTrackingForeground(context: Context = appContext()): Boolean =
    context.getSystemService(NotificationManager::class.java).activeNotifications
        .any { it.id == cl.duoc.pizzeriaapp.notification.NotificationHelper.TRACKING_NOTIFICATION_ID }
