#!/usr/bin/env bash
# Ejecuta las pruebas instrumentadas y resume solo lo que importa: totales y fallos.
# Uso: scripts/itest.sh [módulo] [clase,clase...]   (ANDROID_SERIAL elige el emulador; módulo por defecto: app)
set -u
cd "$(dirname "$0")/.."
module="${1:-app}"
mkdir -p build/logs
rm -rf "$module/build/outputs/androidTest-results"
args=()
[ -n "${2:-}" ] && args=("-Pandroid.testInstrumentationRunnerArguments.class=$2")
./gradlew ":$module:connectedDebugAndroidTest" -q ${args[@]+"${args[@]}"} > "build/logs/itest-$module.log" 2>&1
status=$?
python3 - "$module" <<'PY'
import glob, re, sys
tests = failed = skipped = 0
for path in glob.glob(sys.argv[1] + '/build/outputs/androidTest-results/connected/**/*.xml', recursive=True):
    text = open(path).read()
    for m in re.finditer(r'<testsuite name="[^"]*" tests="(\d+)" failures="(\d+)" errors="(\d+)" skipped="(\d+)"', text):
        tests += int(m[1]); failed += int(m[2]) + int(m[3]); skipped += int(m[4])
    for m in re.finditer(r'<testcase name="([^"]+)" classname="([^"]+)"[^>]*>\s*<failure>(.{0,300})', text, re.S):
        print('FAIL', m[2].split('.')[-1], m[1], '|', ' '.join(m[3].split())[:260])
print(f'tests={tests} failed={failed} skipped={skipped}')
PY
grep -E "^e: " "build/logs/itest-$module.log" | head -5
exit $status
