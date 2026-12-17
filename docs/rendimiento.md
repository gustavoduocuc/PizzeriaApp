# Rendimiento

Mediciones en el emulador Medium_Phone (API 37) con aceleración por GPU.

## Qué se optimizó

- R8 y reducción de recursos en el build release, con reglas para la reflection de `@Promotional`.
- Baseline Profile (módulo `:baselineprofile` y `profileinstaller`), que ART compila al instalar la app. Se regenera con `./gradlew :app:generateReleaseBaselineProfile`.
- Listas con `key` y `derivedStateOf` para el botón flotante.
- Modelos y estados de pantalla declarados estables para Compose (`ui/compose-stability.conf`).
- Índices en la base para los filtros y las búsquedas más usadas.
- WorkManager y las preferencias se inicializan fuera del arranque y del hilo principal.

## Release frente a debug

| Medida | Debug | Release |
|---|---|---|
| Arranque en frío (mediana de 5) | 939 ms | 458 ms |
| Tamaño del APK | 23,5 MB | 2,64 MB |

## Fluidez al desplazar

Con el build release, al desplazar Pedidos y Actividad el tiempo por cuadro tiene mediana de 16 ms (percentil 90 de 16–17 ms) y solo entre 3,5 % y 4,3 % de los cuadros se marcan como lentos.

Las mediciones salen de `scripts/measure.sh`.
