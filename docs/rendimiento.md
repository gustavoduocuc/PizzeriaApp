# Rendimiento

Mediciones con `scripts/measure.sh` sobre el APK release en el emulador `Medium_Phone_API_37.0`. Un emulador varía mucho entre corridas: sirven para detectar cambios grandes, no diferencias de pocos milisegundos.

| Medida | Antes | Después |
|---|---|---|
| Arranque en frío, mediana (`am start -W`) | 445 ms (5 corridas) | 462 ms (15 corridas) |
| Cuadros al desplazar Pedidos, percentil 50 / 90 / 95 | 32 / 53 / 57 ms | 24 / 46 / 48 ms |
| Cuadros lentos en Pedidos | 62 % | 62 % |
| APK debug | 22,2 MB | 22,8 MB |
| APK release | 2,56 MB | 2,63 MB |

El arranque no cambió de forma apreciable. El desplazamiento de Pedidos mejoró. En Actividad no hubo cuadros que medir porque el registro recién creado cabe en la pantalla.

La configuración release anterior (R8 parcial, 3,20 MB) cerraba la app al abrirla; por eso "Antes" ya usa R8 completo.

## Optimizaciones aplicadas

- R8 completo y recorte de recursos, con reglas para la reflection de `@Promotional`.
- WorkManager se inicializa al primer uso y el trabajo periódico se programa fuera del hilo principal.
- Las preferencias se leen fuera del hilo principal.
- Modelos del dominio y estados de pantalla declarados estables para Compose (`ui/compose-stability.conf`).
- Claves en las listas y `derivedStateOf` para el botón flotante.
- Sin latencia simulada en release.

## Pendiente

Baseline Profile y Macrobenchmark; filtros y orden en SQL (hoy se resuelven en memoria).
