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
    val allowed = debuggable && Settings.Global.getInt(contentResolver, "pizzeria_allow_screenshots", 0) == 1
    if (!allowed) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
}
