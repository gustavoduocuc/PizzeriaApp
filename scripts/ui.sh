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

# Ancho y alto de la pantalla, según su orientación actual. No se toman de la jerarquía: con un diálogo abierto
# solo describe su ventana y el arrastre saldría desde el borde superior.
ui_screen() {
    local size rotation
    size=$(adb shell wm size | tail -1 | sed 's/.*: //' | tr -d '\r')
    rotation=$(adb shell dumpsys display | grep -m1 -o 'mCurrentOrientation=[0-9]' | cut -d= -f2)
    case "$rotation" in
        1|3) echo "${size#*x} ${size%x*}" ;;
        *) echo "${size%x*} ${size#*x}" ;;
    esac
}

ui_swipe_up() {
    read -r width height <<<"$(ui_screen)"
    # Arrastre corto y lento: avanza poco, sin saltarse contenido.
    local half=$((height * ${1:-10} / 100))
    adb shell input swipe $((width / 2)) $((height / 2 + half)) $((width / 2)) $((height / 2 - half)) 600
    sleep 1
}

# Desplaza hasta que aparezca $1 y lo toca.
ui_scroll_tap() {
    for _ in $(seq 1 20); do ui_dump; if ui_find "$1" >/dev/null; then ui_tap "$1"; return; fi; ui_swipe_up; done
    echo "No apareció al desplazar: $1" >&2; return 1
}

# Escribe $2 en el campo de texto número $1 (desde 0). Solo caracteres sin espacios.
ui_type() {
    ui_wait "edit:$1" && adb shell input tap $(ui_find "edit:$1") && sleep 1 && adb shell input text "'$2'" && sleep 1
}

ui_hide_keyboard() {
    if adb shell dumpsys input_method | grep -q "mInputShown=true"; then adb shell input keyevent 4; sleep 1; fi
}

ui_start() { adb shell am start -W -n "$PKG/.LoginActivity" >/dev/null; }

# Inicia sesión desde la pantalla de acceso.
ui_login() {
    # Sin autocompletado, el sistema no ofrece guardar la contraseña encima de la app.
    adb shell settings put secure autofill_service null
    ui_type 0 "$1"; ui_type 1 "$2"; ui_hide_keyboard; ui_scroll_tap "Ingresar"
}

# Textos y descripciones visibles, en orden.
ui_texts() {
    ui_dump
    python3 - "$UI_DUMP" <<'PY'
import sys, xml.etree.ElementTree as ET
print(' | '.join(filter(None, (n.get('text') or n.get('content-desc') for n in ET.parse(sys.argv[1]).getroot().iter('node')))))
PY
}

# Toca el primer $2 que aparece después del texto $1; desplaza hasta que ambos estén a la vista.
ui_tap_after() {
    local point
    for _ in $(seq 1 30); do
        ui_dump
        point=$(python3 - "$UI_DUMP" "$1" "$2" "$(ui_screen | cut -d' ' -f2)" <<'PY'
import re, sys, xml.etree.ElementTree as ET
seen = False
nodes = list(ET.parse(sys.argv[1]).getroot().iter('node'))
# La franja inferior puede quedar tapada por el mensaje emergente: ahí no se toca.
limit = 0.82 * int(sys.argv[4])
for n in nodes:
    text = n.get('text', '') + n.get('content-desc', '')
    if seen and sys.argv[3] in text:
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
        if (y1 + y2) // 2 < limit:
            print((x1 + x2) // 2, (y1 + y2) // 2)
            sys.exit(0)
        break
    seen = seen or sys.argv[2] in text
sys.exit(1)
PY
) && { adb shell input tap $point; sleep 1; return 0; }
        ui_swipe_up 7
    done
    echo "No apareció $2 después de $1" >&2; return 1
}

# Desplaza hasta que aparezca $1, sin tocarlo.
ui_scroll_to() {
    for _ in $(seq 1 20); do ui_dump; ui_find "$1" >/dev/null && return 0; ui_swipe_up; done
    echo "No apareció al desplazar: $1" >&2; return 1
}
