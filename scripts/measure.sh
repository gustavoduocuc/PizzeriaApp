#!/usr/bin/env bash
# Mide arranque en frío (mediana de 5), cuadros al desplazar Pedidos y Actividad, y tamaño de los APK.
# Con PROFILE=sin se borra la compilación; con PROFILE=con se instala el Baseline Profile y se compila con él.
# Uso: ANDROID_SERIAL=emulator-5554 scripts/measure.sh [release|debug]   (con los APK ya compilados)
set -eu
cd "$(dirname "$0")/.."
source scripts/ui.sh
variant="${1:-release}"
apk="app/build/outputs/apk/$variant/app-$variant.apk"
adb uninstall "$PKG" >/dev/null 2>&1 || true
adb install -g "$apk" >/dev/null
case "${PROFILE:-}" in
    sin) adb shell cmd package compile -f -m verify "$PKG" >/dev/null ;;
    con)
        adb shell am broadcast -a androidx.profileinstaller.action.INSTALL_PROFILE -n "$PKG/androidx.profileinstaller.ProfileInstallReceiver" >/dev/null
        adb shell cmd package compile -f -m speed-profile "$PKG" >/dev/null ;;
esac
[ -z "${PROFILE:-}" ] || adb shell dumpsys package "$PKG" | grep -m2 'status='
times=()
for _ in 1 2 3 4 5; do
    adb shell am force-stop "$PKG"
    times+=("$(adb shell am start -W -n "$PKG/.LoginActivity" | awk -F': ' '/TotalTime/ {print $2}' | tr -d '\r')")
    sleep 1
done
echo "Arranque en frío (ms): ${times[*]} · mediana $(printf '%s\n' "${times[@]}" | sort -n | sed -n 3p)"
ui_login admin@pizzeria.cl 'Admin#2026'
ui_wait "Bienvenidos"
# Cada ingreso y salida deja un evento: así la lista de Actividad alcanza para desplazarse.
for _ in 1 2 3 4 5 6 7 8; do
    ui_tap "Abrir menú"; ui_tap "Cerrar sesión"; ui_login admin@pizzeria.cl 'Admin#2026'; ui_wait "Bienvenidos"
done
frames() {
    adb shell dumpsys gfxinfo "$PKG" reset >/dev/null
    for _ in 1 2 3 4 5 6; do ui_swipe_up; done
    echo "$1:"; adb shell dumpsys SurfaceFlinger | grep -m1 "GLES:" | cut -c1-150; adb shell dumpsys gfxinfo "$PKG" | grep -E "Total frames rendered|Janky frames|(50th|90th|95th) (gpu )?percentile|Number (Missed Vsync|Slow UI thread|Slow issue draw)" | head -12
}
ui_scroll_tap "Pedidos"; ui_wait "Nuevo pedido"; frames "Pedidos"
adb shell input keyevent 4; sleep 1
ui_tap "Abrir menú"; ui_tap "Actividad"; ui_wait "Solo alertas"; frames "Actividad"
echo "APK debug (bytes): $(wc -c < app/build/outputs/apk/debug/app-debug.apk | tr -d ' ')"
echo "APK release (bytes): $(wc -c < app/build/outputs/apk/release/app-release.apk | tr -d ' ')"
