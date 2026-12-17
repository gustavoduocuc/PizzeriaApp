package cl.duoc.pizzeriaapp.ui.container

import cl.duoc.pizzeriaapp.data.model.NotificationChannelType

/** Ajustes de la app. `:app` los guarda en el dispositivo; en pruebas basta la versión en memoria. */
interface AppSettings {
    /** Tiempos cortos para mostrar entregas y avisos sin esperar. */
    var demoTimes: Boolean

    /** Si el usuario quiere recibir avisos de ese canal; por defecto sí. */
    fun isChannelEnabled(userId: Long, channel: NotificationChannelType): Boolean

    fun setChannelEnabled(userId: Long, channel: NotificationChannelType, enabled: Boolean)
}

/** Ajustes en memoria, para pruebas y valores iniciales. */
class InMemorySettings(override var demoTimes: Boolean = false) : AppSettings {
    private val disabled = mutableSetOf<Pair<Long, NotificationChannelType>>()

    override fun isChannelEnabled(userId: Long, channel: NotificationChannelType) = (userId to channel) !in disabled

    override fun setChannelEnabled(userId: Long, channel: NotificationChannelType, enabled: Boolean) {
        if (enabled) disabled -= userId to channel else disabled += userId to channel
    }
}
