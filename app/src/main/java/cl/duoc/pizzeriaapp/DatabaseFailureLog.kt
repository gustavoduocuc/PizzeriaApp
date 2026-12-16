package cl.duoc.pizzeriaapp

import android.content.Context
import androidx.core.content.edit

/** Recuerda fuera de la base que no se pudo abrir, para registrarlo en la actividad cuando vuelva a funcionar. */
internal object DatabaseFailureLog {

    private const val FILE = "database_failure"
    private const val TYPE = "type"

    fun save(context: Context, type: String) = preferences(context).edit { putString(TYPE, type) }

    /** Tipo del último error de apertura, una sola vez; null si no hubo. */
    fun consume(context: Context): String? {
        val preferences = preferences(context)
        return preferences.getString(TYPE, null)?.also { preferences.edit { remove(TYPE) } }
    }

    private fun preferences(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
