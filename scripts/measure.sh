#!/usr/bin/env bash
# Mide arranque en frío (mediana de 5), cuadros al desplazar Pedidos y Actividad, y tamaño de los APK.
# Uso: ANDROID_SERIAL=emulator-5554 scripts/measure.sh   (con los APK ya compilados)
set -eu
cd "$(dirname "$0")/.."
source scripts/ui.sh
adb uninstall "$PKG" >/dev/null 2>&1 || true
adb install -g app/build/outputs/apk/release/app-release.apk >/dev/null
times=()
for _ in 1 2 3 4 5; do
    adb shell am force-stop "$PKG"
    times+=("$(adb shell am start -W -n "$PKG/.LoginActivity" | awk -F': ' '/TotalTime/ {print $2}' | tr -d '\r')")
    sleep 1
done
echo "Arranque en frío (ms): ${times[*]} · mediana $(printf '%s\n' "${times[@]}" | sort -n | sed -n 3p)"
ui_login admin@pizzeria.cl 'Admin#2026'
ui_wait "Bienvenidos"
frames() {
    adb shell dumpsys gfxinfo "$PKG" reset >/dev/null
    for _ in 1 2 3 4 5 6; do ui_swipe_up; done
    echo "$1:"; adb shell dumpsys gfxinfo "$PKG" | grep -E "Total frames rendered|Janky frames:|50th percentile|90th percentile|95th percentile" | head -5
}
ui_scroll_tap "Pedidos"; ui_wait "Nuevo pedido"; frames "Pedidos"
adb shell input keyevent 4; sleep 1
ui_tap "Abrir menú"; ui_tap "Actividad"; ui_wait "Solo alertas"; frames "Actividad"
echo "APK debug (bytes): $(wc -c < app/build/outputs/apk/debug/app-debug.apk | tr -d ' ')"
echo "APK release (bytes): $(wc -c < app/build/outputs/apk/release/app-release.apk | tr -d ' ')"
