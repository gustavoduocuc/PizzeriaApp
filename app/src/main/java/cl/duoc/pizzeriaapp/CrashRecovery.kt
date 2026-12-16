package cl.duoc.pizzeriaapp

import android.content.Context
import android.os.Process
import android.util.Log
import androidx.core.content.edit
import kotlin.system.exitProcess

/**
 * Manejo de las excepciones que nadie capturó: anota el tipo de error (sin mensaje ni datos), reinicia en el
 * inicio de sesión y deja que la app lo registre al volver. Si vuelve a fallar enseguida, no insiste y deja
 * actuar al sistema, para no quedar en un ciclo de reinicios.
 */
object CrashRecovery {

    private const val FILE = "crash"
    private const val TYPE = "type"
    private const val AT = "at"
    private const val LOOP_WINDOW_MILLIS = 10_000L

    fun install(context: Context) {
        if (isUnderTest()) return
        val app = context.applicationContext
        val system = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            val preferences = app.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            if (now - preferences.getLong(AT, 0) < LOOP_WINDOW_MILLIS) {
                system?.uncaughtException(thread, error)
            } else {
                Log.e("CrashRecovery", "FATAL EXCEPTION recuperada: ${error.javaClass.name}", error)
                preferences.edit(commit = true) {
                    putLong(AT, now)
                    putString(TYPE, error.javaClass.simpleName)
                }
                app.startActivity(AppIntents.login(app))
                Process.killProcess(Process.myPid())
                exitProcess(10)
            }
        }
    }

    /** Tipo del error que cerró la app la última vez, una sola vez; null si no hubo. */
    fun consume(context: Context): String? {
        val preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        return preferences.getString(TYPE, null)?.also { preferences.edit { remove(TYPE) } }
    }

    /** Con las pruebas instrumentadas, un cierre debe llegar al ejecutor de pruebas. */
    private fun isUnderTest(): Boolean = runCatching { Class.forName("androidx.test.platform.app.InstrumentationRegistry") }.isSuccess
}
