# Utilidades para manejar la app con adb y uiautomator. Se cargan con `source`. ANDROID_SERIAL elige el emulador.
PKG=cl.duoc.pizzeriaapp
UI_DUMP="${TMPDIR:-/tmp}/pizzeria-ui-$$.xml"

ui_dump() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb exec-out cat /sdcard/ui.xml > "$UI_DUMP"; }

# Centro "x y" del primer nodo cuyo texto o descripción contiene $1 (o, con $1 = edit:N, del N-ésimo campo de texto).
ui_find() {
    python3 - "$UI_DUMP" "$1" <<'PY'
import re, sys, xml.etree.ElementTree as ET
try:
    nodes = list(ET.parse(sys.argv[1]).getroot().iter('node'))
except Exception:
    sys.exit(1)
target = sys.argv[2]
if target.startswith('edit:'):
    found = [n for n in nodes if n.get('class') == 'android.widget.EditText'][int(target[5:]):]
else:
    found = [n for n in nodes if target in n.get('text', '') or target in n.get('content-desc', '')]
if not found:
    sys.exit(1)
x1, y1, x2, y2 = map(int, re.findall(r'\d+', found[0].get('bounds')))
print((x1 + x2) // 2, (y1 + y2) // 2)
PY
}

# Espera hasta 30 s a que aparezca $1.
ui_wait() {
    for _ in $(seq 1 20); do ui_dump; ui_find "$1" >/dev/null && return 0; sleep 1; done
    echo "No apareció: $1" >&2; return 1
}

ui_tap() { ui_wait "$1" && adb shell input tap $(ui_find "$1"); sleep 1; }

ui_swipe_up() {
    read -r width height <<<"$(adb shell wm size | tail -1 | sed 's/.*: //; s/x/ /')"
    adb shell input swipe $((width / 2)) $((height * 7 / 10)) $((width / 2)) $((height * 3 / 10)) 300
    sleep 1
}

# Desplaza hasta que aparezca $1 y lo toca.
ui_scroll_tap() {
    for _ in $(seq 1 10); do ui_dump; if ui_find "$1" >/dev/null; then ui_tap "$1"; return; fi; ui_swipe_up; done
    echo "No apareció al desplazar: $1" >&2; return 1
}

# Escribe $2 en el campo de texto número $1 (desde 0). Solo caracteres sin espacios.
ui_type() {
    ui_wait "edit:$1" && adb shell input tap $(ui_find "edit:$1") && sleep 1 && adb shell input text "'$2'" && sleep 1
}

ui_start() { adb shell am start -W -n "$PKG/.LoginActivity" >/dev/null; }

# Inicia sesión desde la pantalla de acceso.
ui_login() {
    # Sin autocompletado, el sistema no ofrece guardar la contraseña encima de la app.
    adb shell settings put secure autofill_service null
    ui_type 0 "$1"; ui_type 1 "$2"; adb shell input keyevent 111; sleep 1; ui_tap "Ingresar"
}
