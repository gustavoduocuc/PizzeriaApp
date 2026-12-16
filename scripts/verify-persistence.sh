#!/usr/bin/env bash
# Comprueba que un pedido creado sobrevive a terminar el proceso de la app (am force-stop).
# Fase 1: crea un pedido. Luego se fuerza el cierre. Fase 2: verifica que el pedido sigue en la base.
#
# Uso: ANDROID_SERIAL=emulator-5554 scripts/verify-persistence.sh
set -eu
cd "$(dirname "$0")/.."
PKG=cl.duoc.pizzeriaapp
RUNNER="$PKG.test/androidx.test.runner.AndroidJUnitRunner"
CLASS=cl.duoc.pizzeriaapp.PersistenceAcrossRestartTest
ADB="adb${ANDROID_SERIAL:+ -s $ANDROID_SERIAL}"

./gradlew -q installDebug installDebugAndroidTest

run_phase() { # <fase> <prueba>
  $ADB shell am instrument -w -e persistencePhase "$1" -e class "$CLASS#$2" "$RUNNER" | tee /tmp/persistence-$1.txt
  grep -q "^OK (1 test)" /tmp/persistence-$1.txt
}

echo "== Fase 1: crear el pedido"
run_phase create fase1CreaUnPedido
echo "== Cierre forzado del proceso"
$ADB shell am force-stop "$PKG"
sleep 2
echo "== Fase 2: verificar el pedido en un proceso nuevo"
run_phase verify fase2VerificaElPedidoDespuesDeReiniciar
echo "OK: el pedido sobrevivió al reinicio del proceso."
