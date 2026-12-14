package cl.duoc.pizzeriaapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import cl.duoc.pizzeriaapp.notification.NotificationHelper

/**
 * Decide si se avisa de la sincronización: solo cuando la red activa es Wi-Fi ([isWifi]) y antes no lo era
 * ([wasWifi]), para no repetir el aviso con cada cambio de la misma red.
 */
fun shouldNotifyWifiSync(isWifi: Boolean, wasWifi: Boolean): Boolean = isWifi && !wasWifi

/**
 * True si el dispositivo tiene una red Wi-Fi con acceso a Internet. Se revisan todas las redes y no solo la
 * activa, porque al reconectarse el sistema avisa del cambio cuando la red por defecto todavía es la móvil.
 */
@Suppress("DEPRECATION") // allNetworks sigue informando las redes conectadas; no requiere registrar callbacks.
fun isWifiActive(context: Context): Boolean {
    val manager = context.getSystemService(ConnectivityManager::class.java) ?: return false
    return manager.allNetworks.any { network ->
        manager.getNetworkCapabilities(network)?.let {
            it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) && it.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } == true
    }
}

/**
 * Receiver **dinámico** de los cambios de conectividad: al conectarse a una red Wi-Fi, muestra "Wi-Fi
 * conectado: pedidos sincronizados (N)" en el canal de sincronización. No hay sincronización real (los datos
 * son en memoria): el aviso confirma cuántos pedidos tiene la app en ese momento.
 *
 * **Registro y ciclo de vida:** `PizzeriaApplication.onCreate` lo registra con `IntentFilter(CONNECTIVITY_ACTION)`
 * y `RECEIVER_NOT_EXPORTED`, y no lo anula: vive mientras exista el proceso, también con la app en segundo
 * plano. Se registra en código y no en el manifest porque, desde Android 8 (API 26), los broadcasts implícitos
 * del sistema como este no se entregan a receivers del manifest. `CONNECTIVITY_ACTION` está en desuso, pero
 * Android lo sigue entregando a receivers registrados en código.
 *
 * [orderCount] entrega la cantidad actual de pedidos y [wifiActive] consulta la red (se inyectan para probarlo).
 * [onReceive] corre en el hilo principal y solo hace trabajo corto.
 */
class WifiSyncReceiver(
    private val orderCount: () -> Int,
    private val wifiActive: (Context) -> Boolean = ::isWifiActive
) : BroadcastReceiver() {

    private var wasWifi = false

    override fun onReceive(context: Context, intent: Intent) {
        val isWifi = wifiActive(context)
        if (shouldNotifyWifiSync(isWifi, wasWifi)) NotificationHelper.showWifiSynced(context, orderCount())
        wasWifi = isWifi
    }
}
