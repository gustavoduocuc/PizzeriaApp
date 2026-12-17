#!/usr/bin/env bash
# Deja la app lista para una demostración: reinstala el release, borra los datos, otorga el permiso de
# notificaciones y activa los tiempos de demostración.
# Uso: ANDROID_SERIAL=emulator-5554 scripts/demo-reset.sh   (antes: ./gradlew assembleRelease)
set -eu
cd "$(dirname "$0")/.."
source scripts/ui.sh
apk=app/build/outputs/apk/release/app-release.apk
[ -f "$apk" ] || { echo "Falta $apk" >&2; exit 1; }

adb uninstall "$PKG" >/dev/null 2>&1 || true
adb install -g "$apk" >/dev/null
ui_start
ui_login admin@pizzeria.cl 'Admin#2026'
ui_wait "Bienvenidos"
ui_scroll_tap "Repartidores"
ui_scroll_tap "Tiempos de demostración"
ui_tap "Abrir menú"; ui_tap "Cerrar sesión"
ui_wait "Ingresar"
echo "Listo: tiempos de demostración activos y sesión cerrada."
