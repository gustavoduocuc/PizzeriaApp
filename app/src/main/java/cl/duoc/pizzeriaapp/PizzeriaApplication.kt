package cl.duoc.pizzeriaapp

import android.content.pm.ApplicationInfo
import android.os.StrictMode
import android.widget.Toast
import androidx.work.Configuration
import kotlinx.coroutines.withContext
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.repository.RepositoryEventRecorder
import cl.duoc.pizzeriaapp.data.repository.SystemTimeClock
import android.app.Activity
import android.os.Bundle
import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.data.service.RuleSettings
import cl.duoc.pizzeriaapp.work.RemindersWorker
import android.app.Application
import android.content.IntentFilter
import android.net.ConnectivityManager
import androidx.core.content.ContextCompat
import cl.duoc.pizzeriaapp.data.service.OrderStatusWatcher
import cl.duoc.pizzeriaapp.notification.NotificationHelper
import cl.duoc.pizzeriaapp.notification.NotificationRecoveryCodeSender
import cl.duoc.pizzeriaapp.persistence.AuthStores
import cl.duoc.pizzeriaapp.persistence.PizzeriaDatabase
import cl.duoc.pizzeriaapp.persistence.RoomRepositories
import cl.duoc.pizzeriaapp.provider.OrdersContract
import cl.duoc.pizzeriaapp.receiver.OrderEvents
import cl.duoc.pizzeriaapp.receiver.WifiSyncReceiver
import cl.duoc.pizzeriaapp.service.OrderTrackingService
import cl.duoc.pizzeriaapp.ui.container.AppContainer
import cl.duoc.pizzeriaapp.ui.container.AppContainerProvider
import cl.duoc.pizzeriaapp.ui.container.RepositoriesFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Aplicación de la pizzería: contiene el [AppContainer] del que los ViewModels obtienen sus dependencias y
 * conecta los componentes de plataforma con los pedidos.
 *
 * **Ciclo de vida:** existe mientras exista el proceso, así que todo lo que arranca en [onCreate] sigue activo con
 * la app en segundo plano:
 * - crea los canales de notificación;
 * - registra [WifiSyncReceiver] para los cambios de conectividad (ver su KDoc para el motivo del registro en código);
 * - observa los pedidos: ante cada cambio avisa a los observadores del `OrdersProvider` (`notifyChange`) y, si
 *   cambió el estado de algún pedido, envía el broadcast explícito [OrderEvents.ACTION_ORDER_STATUS_CHANGED].
 */
class PizzeriaApplication : Application(), AppContainerProvider, Configuration.Provider {

    /** WorkManager se configura cuando se usa por primera vez, no al arrancar. */
    override val workManagerConfiguration: Configuration get() = Configuration.Builder().build()

    /** Base Room en disco: los datos sobreviven a cerrar la app. Se abre al primer uso. */
    private val database: PizzeriaDatabase by lazy { PizzeriaDatabase.create(this) }

    /** Sesión y códigos de recuperación en DataStore. */
    private val authStores: AuthStores by lazy { AuthStores(this) }

    private val settings: PreferenceSettings by lazy { PreferenceSettings(this) }

    // Perezoso: necesita el contexto de la aplicación, que no existe al construir la clase.
    override val container: AppContainer by lazy {
        AppContainer(RepositoriesFactory { latency, reset ->
            if (reset) runBlocking(Dispatchers.IO) {
                database.wipe()
                authStores.wipe()
                settings.clear()
            }
            RoomRepositories.create(database, latency, auth = authStores)
        }).also {
            it.recoveryCodeSender = NotificationRecoveryCodeSender(this)
            it.settings = settings
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var ordersObservation: Job? = null

    override fun onCreate() {
        super.onCreate()
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) enableStrictMode()
        CrashRecovery.install(this)
        NotificationHelper.createChannels(this)
        // La sesión guardada se lee al arrancar para que la primera pantalla no espere.
        scope.launch { container.auth.sessions.current() }
        registerWifiReceiver()
        container.onStateReset = {
            stopService(android.content.Intent(this, OrderTrackingService::class.java))
            observeOrders()
        }
        observeOrders()
        container.onNotification = ::showIfMine
        startReminders()
        recordLastCrash()
    }

    /** Solo se muestra en el sistema lo dirigido a quien tiene la sesión abierta; lo demás queda en su bandeja. */
    private suspend fun showIfMine(notification: AppNotification) {
        if (container.auth.sessions.current()?.userId == notification.recipientUserId) {
            NotificationHelper.showInbox(this, notification)
        }
    }

    /** En debug, avisa en Logcat si algo toca disco o red en el hilo principal. */
    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().detectNetwork().penaltyLog().build())
        StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectLeakedSqlLiteObjects().detectLeakedClosableObjects().penaltyLog().build())
    }

    /** Deja registrado el cierre inesperado de la ejecución anterior. */
    private fun recordLastCrash() {
        scope.launch {
            val type = withContext(Dispatchers.IO) { CrashRecovery.consume(this@PizzeriaApplication) } ?: return@launch
            container.repositories.initializer.loadInitialData()
            RepositoryEventRecorder(container.repositories.events, SystemTimeClock).record(
                EventType.SYSTEM_ERROR, "La app se cerró inesperadamente ($type)", EventSeverity.ALERT
            )
            Toast.makeText(this@PizzeriaApplication, R.string.crash_recovered, Toast.LENGTH_LONG).show()
        }
    }

    private fun startReminders() {
        scope.launch(Dispatchers.IO) { RemindersWorker.schedulePeriodic(this@PizzeriaApplication) }
        var visible = 0
        RemindersWorker.isAppOpen = { visible > 0 }
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                visible++
                if (container.settings.demoTimes) RemindersWorker.scheduleDemo(this@PizzeriaApplication)
            }

            override fun onActivityStopped(activity: Activity) { visible-- }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
    }

    private fun registerWifiReceiver() {
        val receiver = WifiSyncReceiver(orderCount = { currentOrderCount() })
        @Suppress("DEPRECATION") // CONNECTIVITY_ACTION sigue entregándose a receivers registrados en código.
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    private fun currentOrderCount(): Int = runBlocking {
        container.repositories.orders.orders.first().size
    }

    /** Empieza (o reinicia, si el almacén se reemplazó) la observación de los pedidos de [container]. */
    private fun observeOrders() {
        ordersObservation?.cancel()
        ordersObservation = scope.launch {
            val watcher = OrderStatusWatcher()
            launch {
                container.repositories.promotions.promotions.collect { dispatch() }
            }
            container.repositories.orders.orders.collect { orders ->
                contentResolver.notifyChange(OrdersContract.CONTENT_URI, null)
                watcher.observe(orders).forEach { sendBroadcast(OrderEvents.intent(this@PizzeriaApplication, it)) }
                dispatch()
            }
        }
    }

    private suspend fun dispatch() = container.dispatcher.dispatch(RuleSettings(container.settings.demoTimes))
}
