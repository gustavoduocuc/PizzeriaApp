package cl.duoc.pizzeriaapp.persistence

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import cl.duoc.pizzeriaapp.data.auth.RecoveryCode
import cl.duoc.pizzeriaapp.data.auth.RecoveryCodeStore
import cl.duoc.pizzeriaapp.data.auth.Session
import cl.duoc.pizzeriaapp.data.auth.SessionStore
import cl.duoc.pizzeriaapp.data.model.Role
import kotlinx.coroutines.flow.first

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

/** Sesión, correo recordado y códigos de recuperación en DataStore Preferences. */
class AuthStores(context: Context) : SessionStore, RecoveryCodeStore {

    private val dataStore = context.applicationContext.authDataStore

    override suspend fun read(): Session? {
        val prefs = dataStore.data.first()
        val userId = prefs[USER_ID] ?: return null
        val role = Role.entries.find { it.name == prefs[ROLE] } ?: return null
        return Session(userId, role, prefs[LAST_ACTIVITY] ?: 0L)
    }

    override suspend fun save(session: Session) {
        dataStore.edit {
            it[USER_ID] = session.userId
            it[ROLE] = session.role.name
            it[LAST_ACTIVITY] = session.lastActivityMillis
        }
    }

    override suspend fun clear() {
        dataStore.edit {
            it.remove(USER_ID)
            it.remove(ROLE)
            it.remove(LAST_ACTIVITY)
        }
    }

    override suspend fun rememberedEmail(): String? = dataStore.data.first()[REMEMBERED_EMAIL]

    override suspend fun rememberEmail(email: String?) {
        dataStore.edit { if (email == null) it.remove(REMEMBERED_EMAIL) else it[REMEMBERED_EMAIL] = email }
    }

    override suspend fun read(email: String): RecoveryCode? {
        val parts = dataStore.data.first()[codeKey(email)]?.split("|") ?: return null
        if (parts.size != 3) return null
        return RecoveryCode(parts[0], parts[1].toLong(), parts[2].toInt())
    }

    override suspend fun save(email: String, code: RecoveryCode) {
        dataStore.edit { it[codeKey(email)] = "${code.codeHash}|${code.expiresAtMillis}|${code.attemptsLeft}" }
    }

    override suspend fun clear(email: String) {
        dataStore.edit { it.remove(codeKey(email)) }
    }

    /** Borra todo, como en una instalación nueva (al restablecer los datos y en pruebas). */
    suspend fun wipe() {
        dataStore.edit { it.clear() }
    }

    private fun codeKey(email: String) = stringPreferencesKey("code_${email.lowercase()}")

    private companion object {
        val USER_ID = longPreferencesKey("user_id")
        val ROLE = stringPreferencesKey("role")
        val LAST_ACTIVITY = longPreferencesKey("last_activity")
        val REMEMBERED_EMAIL = stringPreferencesKey("remembered_email")
    }
}
