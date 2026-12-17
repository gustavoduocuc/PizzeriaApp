#!/usr/bin/env bash
# Deja la app lista para una demostración: reinstala el release, borra los datos, otorga el permiso de
# notificaciones y activa los tiempos de demostración. Con --debug instala el build debug y permite grabar las
# pantallas con contraseñas (en release salen siempre en negro).
# Uso: ANDROID_SERIAL=emulator-5554 scripts/demo-reset.sh [--debug]
#      (antes: ./gradlew assembleRelease, o assembleDebug con --debug)
set -eu
cd "$(dirname "$0")/.."
source scripts/ui.sh
case "${1:-}" in
    "") variant=release ;;
    --debug) variant=debug ;;
    *) echo "Opción desconocida: $1 (solo --debug)" >&2; exit 1 ;;
esac
apk="app/build/outputs/apk/$variant/app-$variant.apk"
[ -f "$apk" ] || { echo "Falta $apk" >&2; exit 1; }

adb uninstall "$PKG" >/dev/null 2>&1 || true
adb install -g "$apk" >/dev/null
# El ajuste se lee al abrir cada pantalla: tiene que quedar antes de iniciar la app.
if [ "$variant" = debug ]; then
    adb shell settings put global pizzeria_allow_screenshots 1
else
    adb shell settings delete global pizzeria_allow_screenshots >/dev/null
fi
ui_start
ui_login admin@pizzeria.cl 'Admin#2026'
ui_wait "Bienvenidos"
ui_scroll_tap "Repartidores"
ui_scroll_tap "Tiempos de demostración"
ui_tap "Abrir menú"; ui_tap "Cerrar sesión"
ui_wait "Ingresar"
echo "Listo ($variant): tiempos de demostración activos y sesión cerrada."
