package cl.duoc.pizzeriaapp.persistence

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteDatabaseCorruptException

/**
 * Comprueba que la base se pueda usar antes de que la app la necesite. Sin esta revisión, un archivo dañado
 * haría que Android lo borrara sin avisar, y uno ilegible o de un esquema desconocido cerraría la app.
 */
object DatabaseHealth {

    /**
     * Abre la base [fileName] y devuelve la instancia lista para usar, o el motivo por el que no se pudo. No borra
     * ni modifica un archivo dañado. Lee el disco: tarda unos milisegundos.
     */
    fun open(context: Context, fileName: String = PizzeriaDatabase.FILE_NAME): Result<PizzeriaDatabase> = runCatching {
        checkFile(context, fileName)
        val database = PizzeriaDatabase.create(context, fileName)
        try {
            database.openHelper.writableDatabase // Room valida aquí la versión y el esquema.
        } catch (e: Exception) {
            database.close()
            throw e
        }
        database
    }

    /** Borra la base [fileName] y sus archivos auxiliares. Devuelve false si el archivo sigue ahí. */
    fun delete(context: Context, fileName: String = PizzeriaDatabase.FILE_NAME): Boolean {
        context.deleteDatabase(fileName)
        return !context.getDatabasePath(fileName).exists()
    }

    private fun checkFile(context: Context, fileName: String) {
        val file = context.getDatabasePath(fileName)
        if (!file.exists()) return
        // El manejador vacío reemplaza al del sistema, que borra el archivo al encontrarlo dañado.
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE) { }.use { database ->
            database.rawQuery("PRAGMA quick_check(1)", null).use { result ->
                if (!result.moveToFirst() || result.getString(0) != "ok") {
                    throw SQLiteDatabaseCorruptException("quick_check falló")
                }
            }
        }
    }
}
