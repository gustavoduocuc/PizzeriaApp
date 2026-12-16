package cl.duoc.pizzeriaapp

import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import android.content.Context
import androidx.core.content.edit
import cl.duoc.pizzeriaapp.ui.container.AppSettings

/** [AppSettings] guardados en el dispositivo. */
class PreferenceSettings(context: Context) : AppSettings {

    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    override var demoTimes: Boolean
        get() = preferences.getBoolean("demo_times", false)
        set(value) = preferences.edit { putBoolean("demo_times", value) }

    override fun isChannelEnabled(userId: Long, channel: NotificationChannelType) =
        preferences.getBoolean("channel_${userId}_${channel.name}", true)

    override fun setChannelEnabled(userId: Long, channel: NotificationChannelType, enabled: Boolean) =
        preferences.edit { putBoolean("channel_${userId}_${channel.name}", enabled) }

    fun clear() = preferences.edit(commit = true) { clear() }
}
