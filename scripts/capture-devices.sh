#!/usr/bin/env bash
# Ejecuta los pasos manuales A a G de docs/TESTING.md en Small_Phone y Medium_Tablet, en vertical y en
# horizontal, y guarda una captura por paso, dispositivo y orientación en
# docs/evidencias/componentes-android/dispositivos/. El resultado de cada verificación queda en resultados.txt.
#
# Uso: scripts/capture-devices.sh [small-phone|tablet ...]
# Para repetir solo algunos pasos u orientaciones (reemplaza solo sus capturas y líneas de resultados):
#   STEPS="A F" ORIENTATIONS=landscape scripts/capture-devices.sh small-phone
set -u
source "$(dirname "$0")/capture-evidence.sh"
OUT="$ROOT/docs/evidencias/componentes-android/dispositivos"
mkdir -p "$OUT"
RESULTS="$OUT/resultados.txt"
PREFIX=""

# Registra una verificación: ok <paso> <descripción> <comando de prueba...>
check() {
  local step="$1" desc="$2"; shift 2
  if "$@" >/dev/null 2>&1; then echo "$PREFIX $step OK $desc" | tee -a "$RESULTS"
  else echo "$PREFIX $step FALLA $desc" | tee -a "$RESULTS"; fi
}
has() { find_node "$@" >/dev/null; }
# Desplaza hasta el botón (en horizontal Inicio no cabe entero) y lo toca.
tap_scroll() { scroll_to "$1"; tap_text "$1"; }
dshot() { shot "$PREFIX-$1"; }

# Gira el dispositivo a "portrait" o "landscape" según el ancho y el alto reales de la pantalla.
set_orientation() {
  local want="$1" r w h
  for r in 0 1; do
    a shell wm user-rotation lock $r; sleep 3
    read -r w h <<< "$(screen_size)"
    if { [ "$want" = landscape ] && [ "$w" -gt "$h" ]; } || { [ "$want" = portrait ] && [ "$h" -gt "$w" ]; }; then return; fi
  done
}

# Un paso: toca el botón de Inicio con ese texto y comprueba que se abre su pantalla (título en la barra).
open_and_check() { # <botón> <título>
  tap_text "$1"; check A "«$1» abre su pantalla" has "$2"
}

step_A() {
  fresh
  tap_text "Pedidos"; check A "Pedidos abre su pantalla" has "Nuevo pedido"
  a shell input keyevent KEYCODE_BACK; sleep 1.5; check A "Atrás regresa a Inicio" has "Bienvenidos a la mejor pizzería de la ciudad"
  tap_scroll "Clientes"; check A "Clientes abre su pantalla" has "Clientes"
  a shell input keyevent KEYCODE_BACK; sleep 1.5
  tap_scroll "Productos"; check A "Productos abre su pantalla" has "Productos"
  a shell input keyevent KEYCODE_BACK; sleep 1.5
  tap_scroll "Repartidores"; check A "Repartidores abre su pantalla" has "Carlos"
  dshot a-navegacion
  tap_text "Volver"; check A "la flecha atrás regresa a Inicio" has "Bienvenidos a la mejor pizzería de la ciudad"
}

step_B() {
  fresh; tap_text "Pedidos"; scroll_to "Compartir" --after "Pedido #1"
  tap_text "Compartir" --after "Pedido #1"; sleep 1.5
  check B "«Compartir» abre el selector del sistema" has "Sharing text"
  dshot b-compartir
  a shell input keyevent KEYCODE_BACK; sleep 1
  tap_text "Pedido #1"; tap_text "Enviar por correo"; sleep 4
  check B "«Enviar por correo» abre una app de correo (el foco sale de la app)" bash -c "adb -s $S shell dumpsys window | grep mCurrentFocus | grep -qv $PKG"
  dshot b-correo
  a shell input keyevent KEYCODE_BACK; sleep 1
}

step_C() {
  a shell am force-stop "$PKG"
  a shell am start -a android.intent.action.VIEW -d "pizzeriaapp://pedido/1" >/dev/null; sleep 4
  check C "/1 muestra el detalle del pedido 1" has "Cliente: Luis Rojas"
  dshot c-enlace
  a shell am force-stop "$PKG"
  a shell am start -a android.intent.action.VIEW -d "pizzeriaapp://pedido/999" >/dev/null; sleep 4
  check C "/999 muestra «Pedido no encontrado»" has "Pedido no encontrado"
  check C "/999 ofrece «Volver a Inicio»" has "Volver a Inicio"
  dshot c-enlace-inexistente
}

step_D() {
  fresh; tap_text "Pedidos"; scroll_to "Actualizar" --after "Pedido #2"
  tap_text "Actualizar" --after "Pedido #2"
  local t0; t0=$(date +%s)
  home_key; panel
  check D "llega «Tu pedido #2 va en camino»" has "Tu pedido #2 va en camino"
  dshot d-seguimiento; panel_close
  check D "el servicio corre en primer plano" bash -c "adb -s $S shell dumpsys activity services $PKG | grep -q 'isForeground=true'"
  local wait=$((26 - ($(date +%s) - t0))); [ $wait -gt 0 ] && sleep $wait
  panel
  check D "20 s después llega «Tu pedido #2 llegó»" has "Tu pedido #2 llegó" --contains
  dshot d-llego; panel_close; sleep 3
  check D "el servicio se detiene" bash -c "! adb -s $S shell dumpsys activity services $PKG | grep -q 'OrderTrackingService'"
}

step_E() {
  fresh; tap_text "Pedidos"; scroll_to "Exportar pedidos"; tap_text "Exportar pedidos"; sleep 1.5
  check E "aparece el selector con el CSV" has "_id,customer_name,status,total,date" --contains
  dshot e-exportar
  a shell input keyevent KEYCODE_BACK; sleep 1
}

step_F() {
  fresh; dshot f-inicio
  local b ok=1
  for b in Pedidos Clientes Repartidores Productos; do
    scroll_to "$b"; has "$b" || ok=0
  done
  [ $ok = 1 ] && check F "los 4 botones de Inicio son alcanzables" true || check F "los 4 botones de Inicio son alcanzables" false
  # En el teléfono pequeño horizontal (360 dp de alto) la segunda fila de botones queda bajo el borde: se captura desplazada.
  [ "$PREFIX" = small-phone-horizontal ] && dshot f-inicio-botones
  tap_text "Pedidos"; scroll_to "Compartir"; check F "Pedidos: las tarjetas con sus botones son alcanzables" has "Compartir"; dshot f-pedidos
  a shell input keyevent KEYCODE_BACK; sleep 1.5
  tap_scroll "Repartidores"; dshot f-repartidores; scroll_to "Confirmar entrega"; check F "Repartidores: «Confirmar entrega» es alcanzable" has "Confirmar entrega"
}

step_G() {
  local night; night=$(a shell cmd uimode night | tr -d '\r' | sed 's/.*: //')
  fresh; a shell cmd uimode night yes; sleep 3
  scroll_to "Resumen"; check G "Inicio con el modo oscuro activo (se alcanza el resumen)" has "Resumen"
  dshot g-oscuro
  a shell cmd uimode night "${night:-no}"
}

run_device() { # <nombre> <serial> <prefijo>
  S="$2"
  local acc rot night
  acc=$(a shell settings get system accelerometer_rotation | tr -d '\r'); rot=$(a shell settings get system user_rotation | tr -d '\r')
  night=$(a shell cmd uimode night | tr -d '\r' | sed 's/.*: //')
  a shell cmd uimode night no
  local o
  local st
  for o in ${ORIENTATIONS:-portrait landscape}; do
    PREFIX="$3-$([ $o = portrait ] && echo vertical || echo horizontal)"
    echo "== $1, $o"; set_orientation $o
    for st in ${STEPS:-A B C D E F G}; do
      grep -v "^$PREFIX $st " "$RESULTS" > "$RESULTS.tmp"; mv "$RESULTS.tmp" "$RESULTS"
      "step_$st"
    done
  done
  a shell cmd uimode night "${night:-no}"
  a shell wm user-rotation free
  a shell settings put system user_rotation "${rot:-0}"; a shell settings put system accelerometer_rotation "${acc:-1}"
}

targets=("$@"); [ ${#targets[@]} -eq 0 ] && targets=(small-phone tablet)
touch "$RESULTS"
for t in "${targets[@]}"; do
  case "$t" in
    small-phone) run_device Small_Phone "$SMALL" small-phone;;
    tablet) run_device Medium_Tablet "$TABLET" tablet;;
  esac
done
echo "Listo: $OUT"
