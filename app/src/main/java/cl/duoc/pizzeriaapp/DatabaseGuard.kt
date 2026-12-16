package cl.duoc.pizzeriaapp

import android.app.Activity
import android.content.Context
import android.content.Intent

/** True si la base de datos no se pudo abrir: nada que use datos debe seguir. */
val Context.isDatabaseBroken: Boolean
    get() = (applicationContext as? PizzeriaApplication)?.databaseFailure != null

/** Con la base dañada, reemplaza la pantalla por la de error y devuelve true. */
fun Activity.redirectIfDatabaseBroken(): Boolean {
    if (!isDatabaseBroken) return false
    startActivity(Intent(this, DatabaseErrorActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    finish()
    return true
}
