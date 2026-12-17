# Rendimiento

Mediciones con `scripts/measure.sh` en el emulador `Medium_Phone_API_37.0` (con otros dos emuladores abiertos). Un emulador varía mucho entre corridas: sirven para detectar cambios grandes, no diferencias de pocos milisegundos.

**Todo se midió en emulador, no en un teléfono.** Las dos primeras comparaciones se hicieron con renderizado por software (SwiftShader); sirven para comparar entre sí, pero sus cuadros lentos no representan a la app.

## Cuadros lentos al desplazar: la causa era el emulador

El release mostraba cerca de 57 % de cuadros lentos. El emulador dibujaba con SwiftShader (por CPU, en un AVD de un núcleo) y la mayoría se marcaba como `Slow issue draw commands`. Con el mismo APK y el mismo AVD, reiniciado con `-gpu host` (Apple M5):

| Release (`gfxinfo`) | SwiftShader | GPU del equipo, 2 corridas |
|---|---|---|
| Pedidos: tiempo por cuadro, percentil 50 / 90 / 95 | 22 / 48 / 48 ms | 16 / 17 / 17 ms y 16 / 16 / 16 ms |
| Pedidos: cuadros lentos | 57,8 % | 3,5 % y 3,5 % |
| Actividad: tiempo por cuadro, percentil 50 / 90 / 95 | 22 / 46 / 48 ms | 16 / 17 / 17 ms y 16 / 16 / 17 ms |
| Actividad: cuadros lentos | 54,6 % | 4,3 % y 3,8 % |
| GPU, percentil 50 | 14–15 ms | 13–15 ms |

Los percentiles quedan en 16–17 ms, al nivel del presupuesto de un cuadro a 60 Hz (16,7 ms), y con GPU del equipo no hubo ningún `Slow UI thread`. No se cambió código de la app. Los percentiles 90 y 95 de GPU con SwiftShader (4950 ms) son el tope del histograma y no se consideran válidos.

Para comprobar qué GPU usa el emulador: `adb shell dumpsys SurfaceFlinger | grep GLES`.

## Release frente a debug

| Medida | Debug | Release |
|---|---|---|
| Arranque en frío, mediana de 5 (`am start -W`) | 939 ms | 458 ms |
| Las 5 corridas (ms) | 1484, 939, 760, 855, 966 | 1335, 533, 376, 458, 364 |
| Pedidos: cuadros lentos (`gfxinfo`) | 56,8 % de 148 | 57,1 % de 156 |
| Pedidos: percentil 50 / 90 / 95 | 22 / 48 / 53 ms | 22 / 46 / 48 ms |
| Actividad: cuadros lentos | 52,5 % de 141 | 55,8 % de 138 |
| Actividad: percentil 50 / 90 / 95 | 23 / 46 / 48 ms | 21 / 32 / 36 ms |
| Tamaño del APK | 23,5 MB | 2,64 MB |

El release arranca en la mitad del tiempo y pesa cerca de 9 veces menos. Al desplazar, la proporción de cuadros lentos es parecida; en release bajan los percentiles altos, sobre todo en Actividad. El debug incluye además latencia simulada y `StrictMode`.

## Baseline Profile

El módulo `:baselineprofile` recorre arranque, ingreso, Pedidos y Actividad; el perfil queda en `app/src/release/generated/baselineProfiles` y `profileinstaller` lo instala. Para regenerarlo, con un solo dispositivo API 33+ indicado en `ANDROID_SERIAL` (la app se desinstala):

```bash
./gradlew :app:generateReleaseBaselineProfile
```

Mismo APK release, sin compilar (`PROFILE=sin`, modo `verify`) y compilado con el perfil (`PROFILE=con`, modo `speed-profile`):

| Medida | Sin perfil | Con perfil |
|---|---|---|
| Arranque en frío, mediana de 5 | 480 ms | 444 ms |
| Las 5 corridas (ms) | 1045, 692, 441, 480, 399 | 329, 444, 406, 449, 525 |
| Pedidos: cuadros lentos | 52,3 % | 59,9 % |
| Pedidos: percentil 50 / 90 / 95 | 23 / 48 / 48 ms | 22 / 48 / 57 ms |
| Actividad: cuadros lentos | 58,0 % | 51,1 % |
| Actividad: percentil 50 / 90 / 95 | 24 / 48 / 48 ms | 21 / 44 / 48 ms |
| Tamaño del APK (incluye el perfil) | 2,77 MB | 2,77 MB |

Las diferencias están dentro del ruido del emulador: con una sola serie de 5 corridas no se puede afirmar una mejora. Lo más visible es que con perfil no aparecen las primeras corridas lentas. El perfil suma unos 130 KB al APK.

## Optimizaciones aplicadas

- R8 completo y recorte de recursos, con reglas para la reflection de `@Promotional`.
- WorkManager se inicializa al primer uso y el trabajo periódico se programa fuera del hilo principal.
- Las preferencias se leen fuera del hilo principal.
- Modelos del dominio y estados de pantalla declarados estables para Compose (`ui/compose-stability.conf`).
- Claves en las listas y `derivedStateOf` para el botón flotante.
- Sin latencia simulada en release.

## Pendiente

Macrobenchmark; medición en un dispositivo físico; filtros y orden en SQL (hoy se resuelven en memoria).
