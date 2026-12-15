#!/usr/bin/env bash
# Convierte una salida de terminal (.txt) en una imagen: fondo oscuro, fuente monoespaciada.
# Uso: scripts/text-to-png.sh <entrada.txt> <salida.png> [ancho en caracteres (110)] [patrón grep para extractar]
# Con patrón, la imagen muestra solo las líneas que lo cumplen (más el comando de la primera línea).
set -eu
in="$1"; out="$2"; width="${3:-110}"; pattern="${4:-}"
tmp="$(mktemp)"
{
  head -1 "$in"
  if [ -n "$pattern" ]; then tail -n +2 "$in" | grep -E "$pattern" || true; else tail -n +2 "$in"; fi
} | sed 's/\t/    /g' | fold -s -w "$width" > "$tmp"
magick -background '#1e1e1e' -fill '#d4d4d4' -font /System/Library/Fonts/Menlo.ttc -pointsize 20 \
  "label:@$tmp" -bordercolor '#1e1e1e' -border 24 "$out"
rm -f "$tmp"
