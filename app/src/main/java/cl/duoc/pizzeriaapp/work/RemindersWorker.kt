package cl.duoc.pizzeriaapp.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import cl.duoc.pizzeriaapp.isDatabaseBroken
import cl.duoc.pizzeriaapp.data.service.RuleSettings
import cl.duoc.pizzeriaapp.ui.container.AppContainerProvider
import kotlin.coroutines.cancellation.CancellationException
import java.util.concurrent.TimeUnit

/**
 * Evalúa las reglas de avisos aunque nadie esté mirando. Corre cada 15 minutos; con tiempos de demostración se
 * encadena cada 15 segundos mientras la app está abierta ([scheduleDemo]).
 */
class RemindersWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        if (applicationContext.isDatabaseBroken) return Result.success()
        val container = (applicationContext as AppContainerProvider).container
        return try {
            container.dispatcher.dispatch(RuleSettings(container.settings.demoTimes))
            if (inputData.getBoolean(KEY_CHAIN, false) && container.settings.demoTimes && isAppOpen()) {
                scheduleDemo(applicationContext, ExistingWorkPolicy.APPEND_OR_REPLACE)
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Se reintenta con la espera creciente de WorkManager.
            Result.retry()
        }
    }

    companion object {
        private const val KEY_CHAIN = "chain"
        private const val PERIODIC = "reminders"
        private const val DEMO = "reminders_demo"
        const val DEMO_INTERVAL_SECONDS = 15L

        /** La `Application` lo mantiene al día según haya pantallas visibles. */
        @Volatile
        var isAppOpen: () -> Boolean = { false }

        fun schedulePeriodic(context: Context) {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC, ExistingPeriodicWorkPolicy.KEEP, PeriodicWorkRequestBuilder<RemindersWorker>(15, TimeUnit.MINUTES).build()
            )
        }

        fun scheduleDemo(context: Context, policy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP) {
            val request = OneTimeWorkRequestBuilder<RemindersWorker>()
                .setInitialDelay(DEMO_INTERVAL_SECONDS, TimeUnit.SECONDS)
                .setInputData(androidx.work.workDataOf(KEY_CHAIN to true))
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(DEMO, policy, request)
        }
    }
}
