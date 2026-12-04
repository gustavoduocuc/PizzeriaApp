# Evidencias de la arquitectura MVVM

Capturas que deben guardarse en esta carpeta con estos nombres. Las tomó o debe tomarlas el equipo en su emulador (`Medium_Phone_API_37.0`, vertical, salvo que se indique otra cosa). Antes de los recorridos manuales: `./gradlew installDebug`.

| Archivo | Muestra | Pasos exactos |
|---|---|---|
| `01-estructura-proyecto-capas.png` | Vista *Project* con los paquetes por capa | En Android Studio, vista **Project** (no Android). Despliega `ui/src/main/java/cl/duoc/pizzeriaapp/ui` (`view`, `viewmodel`, `state`, `container`) y `data/src/main/kotlin/cl/duoc/pizzeriaapp/data` (`repository`, `repository/inmemory`, `store`). Captura el panel. |
| `02-inicio-resumen.png` | Inicio con el resumen | Abre la app y espera a que termine "Cargando datos...". Captura Inicio. |
| `03-resumen-antes-registro.png` | Resumen antes de registrar | Con la app recién instalada o reiniciada (3 clientes, 3 pedidos), captura la tarjeta de resumen. |
| `04-registro-cliente-validacion.png` | Errores de validación en vivo | En Clientes escribe un teléfono `12345` y un correo `ana@`; captura con los errores visibles y "Registrar" deshabilitado. |
| `05-resumen-despues-registro.png` | Resumen actualizado | Completa un cliente válido (por ejemplo "Ana Pérez"), regístralo, toca Inicio y captura el resumen con 4 clientes. |
| `06-pedido-varios-productos.png` | Pedido con vista previa de totales | En Pedidos elige un cliente, agrega 2 o más productos distintos y captura el carrito con la vista previa de totales. |
| `07-catalogo-productos.png` | Catálogo con marcas | En Productos captura la lista con "Promocionable" en Cuatro Quesos y Combo Familiar. |
| `08-reporte-pruebas-unitarias.png` | Reporte de `./gradlew test` | Ejecuta `./gradlew test` y abre `ui/build/reports/tests/testDebugUnitTest/index.html` (y el de `data`: `data/build/reports/tests/test/index.html`); captura el resumen con 0 fallos. |
| `09-reporte-pruebas-instrumentadas.png` | Reporte de `connectedDebugAndroidTest` | Con el emulador encendido, ejecuta `./gradlew connectedDebugAndroidTest`, abre `app/build/reports/androidTests/connected/debug/index.html` y captura el resumen (37 pruebas, 0 fallos). |
| `10-reporte-cobertura.png` | Reporte de cobertura | Ejecuta `./gradlew :data:jacocoTestReport :ui:createDebugUnitTestCoverageReport`; abre `data/build/reports/jacoco/test/html/index.html` y `ui/build/reports/coverage/test/debug/index.html` (paquete `viewmodel`); captura ambos. |
