#!/usr/bin/env bash
# Genera las evidencias visuales de componentes de Android e intents en
# docs/evidencias/componentes-android/, manejando los emuladores con adb.
#
# Uso:
#   scripts/capture-evidence.sh            # todos los pasos, en orden
#   scripts/capture-evidence.sh 05 06      # solo esos pasos (para repetir una captura)
#
# Requisitos: los AVD Medium_Phone_API_37.0, Small_Phone y Medium_Tablet abiertos, adb y python3.
# Los toques buscan el texto en `uiautomator dump` y calculan el centro desde bounds: sin coordenadas fijas.
set -u

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/docs/evidencias/componentes-android"
PKG=cl.duoc.pizzeriaapp
mkdir -p "$OUT"

command -v adb >/dev/null || export PATH="$PATH:$HOME/Library/Android/sdk/platform-tools"

# Serial de cada AVD, según `adb emu avd name`.
serial_of() {
  local avd="$1" s
  for s in $(adb devices | awk '/emulator-.*device$/ {print $1}'); do
    [ "$(adb -s "$s" emu avd name 2>/dev/null | head -1 | tr -d '\r')" = "$avd" ] && { echo "$s"; return; }
  done
}
PHONE=$(serial_of Medium_Phone_API_37.0)
SMALL=$(serial_of Small_Phone)
TABLET=$(serial_of Medium_Tablet)
S="$PHONE" # dispositivo activo

a() { adb -s "$S" "$@"; }

shot() { a exec-out screencap -p > "$OUT/$1.png"; echo "  -> $1.png"; }

# Busca un nodo por texto (o content-desc) y escribe "x y" con el centro de sus bounds.
# Uso: find_node <texto> [--after <texto ancla>] [--contains]
find_node() {
  a shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  a exec-out cat /sdcard/ui.xml | python3 -I -c '
import re, sys
args = sys.argv[1:]
target = args[0]; after = None; contains = False
i = 1
while i < len(args):
    if args[i] == "--after": after = args[i + 1]; i += 2
    elif args[i] == "--contains": contains = True; i += 1
    else: i += 1
nodes = []
for m in re.finditer(r"<node [^>]*>", sys.stdin.read()):
    n = m.group(0)
    t = re.search(r" text=\"([^\"]*)\"", n).group(1)
    d = re.search(r"content-desc=\"([^\"]*)\"", n).group(1)
    b = list(map(int, re.findall(r"\d+", re.search(r"bounds=\"([^\"]*)\"", n).group(1))))
    nodes.append((t, d, b))
def hit(n, wanted): return (wanted in (n[0], n[1])) or (contains and (wanted in n[0] or wanted in n[1]))
start = 0
if after:
    idx = [k for k, n in enumerate(nodes) if hit(n, after)]
    if not idx: sys.exit(1)
    start = idx[0]
for n in nodes[start:]:
    if hit(n, target):
        b = n[2]; print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2); sys.exit(0)
sys.exit(1)
' "$@"
}

# Toca el elemento con ese texto. Reintenta unas veces mientras la pantalla carga.
tap_text() {
  local xy tries=0
  while [ $tries -lt 6 ]; do
    if xy=$(find_node "$@"); then a shell input tap $xy; sleep 1.5; return 0; fi
    tries=$((tries + 1)); sleep 1
  done
  echo "  !! no se encontró: $*" >&2; return 1
}

# Tamaño de la pantalla actual ("ancho alto"), tomado de los bounds del nodo raíz del dump.
screen_size() {
  a shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  a exec-out cat /sdcard/ui.xml | python3 -I -c '
import re, sys
m = re.search(r"bounds=\"\[0,0\]\[(\d+),(\d+)\]\"", sys.stdin.read())
print(m.group(1), m.group(2))'
}

# Desplaza hacia abajo (gesto proporcional al tamaño de la pantalla) hasta que el texto aparezca.
scroll_to() {
  local n=0 w h
  while ! find_node "$@" >/dev/null && [ $n -lt 14 ]; do
    read -r w h <<< "$(screen_size)"
    a shell input swipe $((w / 2)) $((h * 6 / 10)) $((w / 2)) $((h * 35 / 100)) 300; sleep 1; n=$((n + 1))
  done
}

# Abre la app con `am start` (monkey devuelve la rotación al modo libre y desharía el giro de pantalla).
launch() {
  local act; act=$(a shell cmd package resolve-activity --brief -c android.intent.category.LAUNCHER "$PKG" | tail -1 | tr -d '\r')
  a shell am start -n "$act" >/dev/null; sleep 4
}
fresh() { a shell am force-stop "$PKG"; launch; }
go_orders() { fresh; tap_text "Pedidos"; }
open_order() { scroll_to "Pedido #$1"; tap_text "Pedido #$1"; }
home_key() { a shell input keyevent KEYCODE_HOME; sleep 1; }
panel() { a shell cmd statusbar expand-notifications; sleep 2; }
panel_close() { a shell cmd statusbar collapse; sleep 1; }

# Guarda la salida de un comando como .txt, con el comando incluido.
save_txt() { # <nombre> <comando en el dispositivo...>
  local name="$1"; shift
  { echo "\$ adb shell $*"; a shell "$@" 2>&1; } > "$OUT/$name.txt"
  echo "  -> $name.txt"
}

prepare() {
  echo "== Preparación"
  (cd "$ROOT" && ./gradlew installDebug -q) || return 1
  for S in $PHONE $SMALL $TABLET; do
    a shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS
    a shell am force-stop "$PKG"
  done
  S="$PHONE"
}

step_01() { echo "01 inicio"; fresh; shot 01-inicio-logo-botones; }

step_02() {
  echo "02 formulario con error"; go_orders
  tap_text "Cantidad"
  a shell input keyevent KEYCODE_MOVE_END; a shell input keyevent KEYCODE_DEL KEYCODE_DEL KEYCODE_DEL
  a shell input text 0; sleep 1
  a shell input keyevent KEYCODE_BACK; sleep 1 # oculta el teclado
  shot 02-pedidos-formulario-validacion
}

step_03() {
  echo "03 lista de tarjetas"; go_orders
  a shell input swipe 540 1800 540 700 300; sleep 1
  shot 03-pedidos-lista-tarjetas
}

step_04() { echo "04 detalle"; go_orders; open_order 1; shot 04-detalle-pedido; }

step_05() {
  echo "05 selector de compartir"; go_orders; open_order 1
  tap_text "Compartir"; sleep 1.5; shot 05-compartir-selector
  a shell input keyevent KEYCODE_BACK; sleep 1
}

step_06() {
  echo "06 correo"; go_orders; open_order 1
  tap_text "Enviar por correo"; sleep 20
  # La primera vez Gmail muestra su tour de bienvenida y, al terminarlo, vuelve a la app: se repite el toque.
  if a shell dumpsys window | grep mCurrentFocus | grep -q WelcomeTour; then
    tap_text "SKIP"; tap_text "TAKE ME TO GMAIL"; sleep 4
    tap_text "Enviar por correo"; sleep 20
  fi
  # Si Gmail muestra el panel "Suggestions" (contactos de la cuenta), hay que repetir la captura: no debe versionarse.
  shot 06-correo-asunto-cuerpo
  # El campo "From" muestra la cuenta del emulador: se tapa antes de guardar la imagen en el repositorio.
  magick "$OUT/06-correo-asunto-cuerpo.png" -fill '#dcd8e4' -draw "rectangle 180,268 760,340" \
    -font /System/Library/Fonts/Menlo.ttc -fill '#444444' -pointsize 30 -annotate +196+316 "(correo del remitente oculto)" \
    "$OUT/06-correo-asunto-cuerpo.png"
  # El correo no se envía: el borrador se cierra o se descarta.
  # Se sale con atrás; si el borrador sigue abierto (el primer atrás cierra solo el teclado), menú ⋮ → Discard.
  a shell input keyevent KEYCODE_BACK; sleep 2
  if a shell dumpsys window | grep mCurrentFocus | grep -q Compose; then
    tap_text "More options" --contains && tap_text "Discard"
  fi
}

step_07() {
  echo "07 enlace externo"; a shell am force-stop "$PKG"
  a shell am start -a android.intent.action.VIEW -d "pizzeriaapp://pedido/1" >/dev/null; sleep 4
  shot 07-enlace-externo
}

step_08() { echo "08 repartidores"; fresh; tap_text "Repartidores"; shot 08-repartidores; }

# 09, 11 y 10 comparten el mismo pedido: el servicio simula la entrega 20 s después de avanzarlo.
step_09_11_10() {
  echo "09 servicio en camino / 11 dumpsys / 10 llegó"
  go_orders
  scroll_to "Pedido #2"; tap_text "Actualizar" --after "Pedido #2"
  local t0; t0=$(date +%s)
  home_key; panel; shot 09-servicio-en-camino; panel_close
  save_txt 11-servicio-dumpsys dumpsys activity services "$PKG"
  local wait=$((26 - ($(date +%s) - t0))); [ $wait -gt 0 ] && sleep $wait
  panel; shot 10-servicio-llego; panel_close
}

step_12() {
  echo "12 receiver de Wi-Fi"; fresh; home_key
  a shell svc wifi disable; sleep 3; a shell svc wifi enable; sleep 5
  panel; shot 12-receiver-wifi; panel_close
}

step_13() {
  echo "13 provider denegado"
  save_txt 13-provider-denegado content query --uri content://cl.duoc.pizzeriaapp.provider/orders
}

step_14() {
  echo "14 exportar CSV"; go_orders
  tap_text "Exportar pedidos"; sleep 1.5; shot 14-exportar-csv
  a shell input keyevent KEYCODE_BACK; sleep 1
}

step_15() {
  echo "15 tablet horizontal"; S="$TABLET"
  local acc rot
  acc=$(a shell settings get system accelerometer_rotation | tr -d '\r')
  rot=$(a shell settings get system user_rotation | tr -d '\r')
  local night; night=$(a shell cmd uimode night | tr -d '\r' | sed 's/.*: //')
  a shell cmd uimode night no
  a shell settings put system accelerometer_rotation 0
  a shell settings put system user_rotation 1; sleep 2
  fresh; sleep 2; shot 15-tablet-horizontal
  a shell cmd uimode night "${night:-no}"
  a shell settings put system user_rotation "${rot:-0}"
  a shell settings put system accelerometer_rotation "${acc:-1}"
  S="$PHONE"
}

step_16() { echo "16 teléfono pequeño"; S="$SMALL"; fresh; shot 16-telefono-pequeno; S="$PHONE"; }

step_17() {
  echo "17 modo oscuro"; fresh
  a shell cmd uimode night yes; sleep 3; shot 17-modo-oscuro
  a shell cmd uimode night no
}

step_18() {
  echo "18 reporte de pruebas instrumentadas"
  for s in $SMALL $TABLET; do adb -s "$s" emu kill >/dev/null 2>&1; done; sleep 8
  (cd "$ROOT" && ./gradlew :app:connectedDebugAndroidTest 2>&1 | tail -15) > "$OUT/18-reporte-instrumentadas.txt"
  local index="$ROOT/app/build/reports/androidTests/connected/debug/index.html"
  local chrome="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
  if [ -x "$chrome" ] && [ -f "$index" ]; then
    "$chrome" --headless=new --disable-gpu --hide-scrollbars --window-size=1100,700 \
      --screenshot="$OUT/18-reporte-instrumentadas.png" "file://$index" >/dev/null 2>&1
  fi
  (cd "$ROOT" && ./gradlew installDebug -q)
}

main() {
  STEPS=(01 02 03 04 05 06 07 08 09_11_10 12 13 14 15 16 17 18)
  if [ $# -gt 0 ]; then STEPS=("$@"); else prepare || exit 1; fi
  for s in "${STEPS[@]}"; do
    case "$s" in 09|10|11) s=09_11_10;; esac
    "step_$s"
  done
  echo "Listo: $OUT"
}
# Solo se ejecuta al invocarlo directamente; otros scripts pueden cargar sus funciones con `source`.
[ "${BASH_SOURCE[0]}" = "$0" ] && main "$@"
