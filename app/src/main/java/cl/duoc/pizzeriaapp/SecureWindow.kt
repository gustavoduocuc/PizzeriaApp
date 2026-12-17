package cl.duoc.pizzeriaapp

import android.app.Activity
import android.content.pm.ApplicationInfo
import android.provider.Settings
import android.view.WindowManager

/**
 * Impide capturas y grabaciones de las pantallas con contraseñas (`FLAG_SECURE`). Solo en compilaciones debug se
 * puede desactivar, para tomar las evidencias: `adb shell settings put global pizzeria_allow_screenshots 1`.
 */
fun Activity.secureWindow() {
    val debuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    val setting = Settings.Global.getInt(contentResolver, "pizzeria_allow_screenshots", 0)
    if (!screenshotsAllowed(debuggable, setting)) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
}

/** En release la respuesta es siempre false, valga lo que valga el ajuste del dispositivo. */
internal fun screenshotsAllowed(debuggable: Boolean, setting: Int): Boolean = debuggable && setting == 1
