package cl.duoc.pizzeriaapp

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import cl.duoc.pizzeriaapp.ui.container.AppSettings
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import kotlin.concurrent.thread

/** [AppSettings] guardados en el dispositivo. Se leen una vez, fuera del hilo principal. */
class PreferenceSettings(context: Context) : AppSettings {

    private val values = ConcurrentHashMap<String, Boolean>()
    private val loaded = CountDownLatch(1)
    private lateinit var preferences: SharedPreferences

    init {
        thread(name = "settings") {
            preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            preferences.all.forEach { (key, value) -> if (value is Boolean) values[key] = value }
            loaded.countDown()
        }
    }

    override var demoTimes: Boolean
        get() = read(DEMO_TIMES, false)
        set(value) = write(DEMO_TIMES, value)

    override fun isChannelEnabled(userId: Long, channel: NotificationChannelType) = read(channelKey(userId, channel), true)

    override fun setChannelEnabled(userId: Long, channel: NotificationChannelType, enabled: Boolean) =
        write(channelKey(userId, channel), enabled)

    fun clear() {
        loaded.await()
        values.clear()
        preferences.edit { clear() }
    }

    private fun read(key: String, default: Boolean): Boolean {
        loaded.await()
        return values[key] ?: default
    }

    private fun write(key: String, value: Boolean) {
        loaded.await()
        values[key] = value
        preferences.edit { putBoolean(key, value) }
    }

    private fun channelKey(userId: Long, channel: NotificationChannelType) = "channel_${userId}_${channel.name}"

    private companion object {
        const val DEMO_TIMES = "demo_times"
    }
}
