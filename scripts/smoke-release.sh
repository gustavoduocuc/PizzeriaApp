#!/usr/bin/env bash
# Prueba de humo del APK release: instala en limpio y recorre ingreso → pedido → entrega → portal del cliente.
# Uso: ANDROID_SERIAL=emulator-5554 scripts/smoke-release.sh   (antes: ./gradlew assembleRelease)
# Borra los datos de la app en el dispositivo elegido.
set -eu
cd "$(dirname "$0")/.."
source scripts/ui.sh
apk=app/build/outputs/apk/release/app-release.apk
[ -f "$apk" ] || { echo "Falta $apk" >&2; exit 1; }
step() { echo "OK · $1"; }

adb uninstall "$PKG" >/dev/null 2>&1 || true
adb install -g "$apk" >/dev/null
ui_start
ui_login admin@pizzeria.cl 'Admin#2026'
ui_wait "Bienvenidos"; step "ingreso del administrador"

ui_scroll_tap "Pedidos"
ui_scroll_tap "Cliente"; ui_tap "Marta Silva"
ui_scroll_tap "Producto"; ui_tap "Pepperoni"
ui_scroll_tap "Agregar"
ui_scroll_tap "Confirmar pedido"
ui_wait "Pedido #4"; step "pedido #4 creado"

ui_tap_after "Pedido #4" "Actualizar"
ui_tap_after "Pedido #4" "Asignar repartidor"
ui_tap "Asignar automáticamente"
ui_wait "En camino"; step "repartidor asignado, en camino"

adb shell input keyevent 4; sleep 1
ui_scroll_tap "Repartidores"
# La asignación automática elige al disponible más cercano, Matías: su tarjeta confirma la entrega.
ui_tap_after "Pedido #4 · Marta Silva" "Confirmar entrega"
step "entrega confirmada"

ui_tap "Abrir menú"; ui_tap "Cerrar sesión"
ui_login marta@mail.com 'Cliente#2026'
ui_wait "Mis pedidos"; step "ingreso de la clienta"
ui_tap "Historial"
ui_scroll_to "Pedido #4"
ui_wait "Entregado"; step "el pedido aparece entregado en el portal"
echo "Prueba de humo superada"
