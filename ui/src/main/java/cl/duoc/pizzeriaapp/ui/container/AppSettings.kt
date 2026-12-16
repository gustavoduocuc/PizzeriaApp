package cl.duoc.pizzeriaapp.ui.container

/** Ajustes de la app. `:app` los guarda en el dispositivo; en pruebas basta la versión en memoria. */
interface AppSettings {
    /** Tiempos cortos para mostrar entregas y avisos sin esperar. */
    var demoTimes: Boolean
}

class InMemorySettings(override var demoTimes: Boolean = false) : AppSettings
