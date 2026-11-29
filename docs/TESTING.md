# Pruebas de experiencia de usuario

Este documento contiene la validación manual de las animaciones, el menú desplegable y los indicadores de progreso en varios dispositivos. Registra los resultados, los ajustes que salieron de esas pruebas, las evidencias y la tabla de cumplimiento. Las pruebas automatizadas se describen en la sección 6 del [README](../README.md#6-cómo-correr-las-pruebas).

## Build validada

| Dato | Valor |
|---|---|
| Commit validado | `bfe403c` (fix: apply final verification fixes). Agrega el estado de error con "Reintentar" en la tarjeta de resumen. |
| Fecha de la validación | 2026-11-29 |
| Tipo de build | `debug` (incluye la latencia simulada de 1200 ms en lecturas y 600 ms en escrituras) |
| Gradle | 9.6.0 |
| `Small_Phone` | API 37, `google_apis_playstore` arm64 |
| `Medium_Phone_API_37.0` | API 37, `google_apis_playstore` arm64 |
| `Medium_Tablet` | API 36, `google_apis_playstore_tablet` arm64 |

Con `bfe403c` se ejecutaron de nuevo: las pruebas instrumentadas en los tres AVD, los casos manuales 1 a 7 en los tres, el modo oscuro en la tablet, el horizontal del teléfono pequeño y la medición de rendimiento del teléfono mediano. El resto de las filas de las secciones 3 y 5 (horizontal del teléfono mediano y de la tablet, modo oscuro en los teléfonos, "Crashes" y el rendimiento del teléfono pequeño y de la tablet) se midió con el commit anterior, `bd3c103` (2026-11-27). Entre los dos commits solo cambia la tarjeta de resumen cuando hay un error, que no aparece en esos casos.

## 1. Dispositivos

| Configuración | AVD | Pantalla | Ancho en dp (vertical / horizontal) | Imagen del sistema |
|---|---|---|---|---|
| Teléfono pequeño | `Small_Phone` | 720 × 1280, 320 dpi | 360 / 640 | API 37, `google_apis_playstore` arm64 |
| Teléfono mediano | `Medium_Phone_API_37.0` | 1080 × 2400, 420 dpi | 411 / 914 | API 37, `google_apis_playstore` arm64 |
| Tablet | `Medium_Tablet` | 2560 × 1600, 320 dpi | 800 / 1280 | API 36, `google_apis_playstore_tablet` arm64 |

Además se probaron los tres dispositivos en horizontal y el modo oscuro en los tres.

### Preparación

1. En Android Studio, abre `Device Manager` y crea los AVD que falten. Usa `Small Phone` y `Medium Tablet` del catálogo, con cualquier imagen API 34 o superior.
2. Instala la app: `./gradlew installDebug`.
3. Rotación: activa la rotación automática en el emulador, o fuérzala por terminal:

   ```bash
   adb shell settings put system accelerometer_rotation 0
   adb shell settings put system user_rotation 1   # horizontal; 0 vuelve a vertical
   ```

4. Modo oscuro: actívalo en `Configuración > Pantalla`, o por terminal:

   ```bash
   adb shell cmd uimode night yes   # "no" lo desactiva
   ```

5. Rendimiento: activa `Opciones de desarrollador > Procesamiento HWUI de perfil > En pantalla como barras` ("Profile GPU Rendering"), o usa el resumen en texto:

   ```bash
   adb shell dumpsys gfxinfo cl.duoc.pizzeriaapp reset   # antes de recorrer la app
   adb shell dumpsys gfxinfo cl.duoc.pizzeriaapp         # después: frames, percentiles y "Janky frames"
   ```

## 2. Casos y pasos

| # | Caso | Pasos |
|---|---|---|
| 1 | Fade In escalonado al iniciar, sin repetirse al rotar | Cierra la app (`adb shell am force-stop cl.duoc.pizzeriaapp`) y ábrela. Observa Inicio. Rota el dispositivo y vuelve a vertical. |
| 2 | Fade Out / Fade In entre pantallas | Toca Clientes, Productos y Pedidos en la barra (o el riel). Luego abre el menú (⋮) y elige "Ver clientes". |
| 3 | Menú desplegable | Toca ⋮: se ven 8 opciones con íconos en 4 grupos. Toca fuera o usa Atrás para cerrarlo. Elige "Nuevo pedido" y luego "Ver pedidos". Revisa la marca ✓. |
| 4 | Progreso de carga y de resumen | Abre la app en frío y observa la tarjeta de resumen. Luego elige "Actualizar resumen" en el menú. |
| 5 | Progreso lineal y botones deshabilitados | Menú > "Registrar cliente". Completa nombre, dirección y teléfono (por ejemplo `569123456789`) y toca "Registrar". Luego menú > "Nuevo pedido": elige cliente y producto, toca "Agregar" y luego "Confirmar pedido". |
| 6 | Resumen actualizado con animación | Después del caso 5, toca Inicio. |
| 7 | Rendimiento | Con el perfil de GPU activo, recorre los 5 destinos, abre el menú dos veces y actualiza el resumen. |
| 8 | Error de la tarjeta de resumen | No se puede forzar un fallo en la app: la lógica la cubre `SummaryErrorTest` (JVM) y el botón `SummaryRetryTest` (instrumentada). Para ver la tarjeta, abre la vista previa `HomeSummaryScreenErrorPreview` en Android Studio. |
| Modo oscuro (tablet) | Pasos | `adb shell cmd uimode night yes` en el AVD `Medium_Tablet`; recorre Inicio, el menú (⋮), un formulario y el progreso (menú > "Actualizar resumen"); revisa que todo sea legible. Desactiva con `night no`. |
| Horizontal (captura) | Pasos | En `Small_Phone`: `adb shell settings put system accelerometer_rotation 0`, `adb shell settings put system user_rotation 1`, abre Inicio y captura con `adb exec-out screencap -p > docs/evidencias/11-telefono-horizontal-riel.png`. Vuelve a vertical con `user_rotation 0`. |

## 3. Resultados

Los resultados dicen "OK con `bfe403c`" cuando se obtuvieron con la build validada (ver "Build validada"). La columna "Ajuste realizado" indica el ajuste de la sección 4 que resolvió un problema de ese caso en la validación anterior.

| Caso | Dispositivo | Resultado esperado | Resultado obtenido | Ajuste realizado |
|---|---|---|---|---|
| 1 | Teléfono pequeño | El saludo, el resumen y los últimos pedidos aparecen con Fade In escalonado (0, 150 y 300 ms). Al rotar, no se repite. | OK con `bfe403c`. | — |
| 1 | Teléfono mediano | Ídem | OK con `bfe403c`. | — |
| 1 | Tablet | Ídem | OK con `bfe403c`. | — |
| 2 | Teléfono pequeño | La pantalla saliente hace Fade Out y la entrante Fade In en 300 ms, desde la barra y desde el menú. | OK con `bfe403c`. | — |
| 2 | Teléfono mediano | Ídem | OK con `bfe403c`. | — |
| 2 | Tablet | Ídem | OK con `bfe403c`. | — |
| 3 | Teléfono pequeño | El menú abre y cierra con su animación. "Nuevo pedido" lleva al formulario y "Ver pedidos" a la lista. La opción actual está en negrita con ✓. | OK con `bfe403c`. | — |
| 3 | Teléfono mediano | Ídem | OK con `bfe403c`. | — |
| 3 | Tablet | Ídem | OK con `bfe403c`. | — |
| 4 | Teléfono pequeño | La tarjeta muestra un indicador circular con "Cargando datos..." y luego "Generando resumen...", sin cambiar de tamaño ni superponer textos. | OK con `bfe403c`. | 3 |
| 4 | Teléfono mediano | Ídem | OK con `bfe403c`. | 3 |
| 4 | Tablet | Ídem | OK con `bfe403c`. | 3 |
| 5 | Teléfono pequeño | Barra lineal con "Registrando cliente..." o "Procesando pedido...", el botón deshabilitado y luego el Snackbar. | OK con `bfe403c`. | 2 |
| 5 | Teléfono mediano | Ídem | OK con `bfe403c`. | 2 |
| 5 | Tablet | Ídem | OK con `bfe403c`. | 2, 4 |
| 6 | Teléfono pequeño | Inicio muestra 4 clientes, 4 pedidos y "Ana Perez" como último cliente, con fundido. | OK con `bfe403c`. | — |
| 6 | Teléfono mediano | Ídem | OK con `bfe403c`. | — |
| 6 | Tablet | Ídem | OK con `bfe403c`. | — |
| 7 | Teléfono pequeño | Animaciones sin tirones visibles. | OK con `bfe403c`: fluidas a simple vista. La medición `gfxinfo` de la sección 5 es de `bd3c103`. | — |
| 7 | Teléfono mediano | Ídem | OK con `bfe403c`: fluidas a simple vista. Medición `gfxinfo` en la sección 5. | — |
| 7 | Tablet | Ídem | OK con `bfe403c`: fluidas a simple vista. La medición `gfxinfo` de la sección 5 es de `bd3c103`. | — |
| Horizontal | Teléfono pequeño | El riel lateral muestra los destinos y la pantalla actual sigue seleccionada. | OK con `bfe403c` ([captura 11](evidencias/11-telefono-horizontal-riel.png)): el riel compacto muestra la etiqueta solo en el destino seleccionado, y la barra superior y el menú ⋮ quedan accesibles. Se ven 4 de 5 destinos; "Conceptos" se alcanza desplazando el riel. | 1 |
| Horizontal | Teléfono mediano | Ídem | Con `bd3c103`: se veían 4 de 5. Tras el ajuste 1 se ven los 5. | 1 |
| Horizontal | Tablet | Ídem, con las etiquetas de todos los destinos | Con `bd3c103`: como se esperaba. Contenido centrado de 840 dp tras el ajuste 4. | 4 |
| Modo oscuro | Teléfono pequeño y mediano | Menú, formularios, indicadores y resumen legibles, con los colores del tema oscuro. | Con `bd3c103`: como se esperaba | — |
| Modo oscuro | Tablet | Ídem, en la tablet | OK con `bfe403c`. Inicio ([10b](evidencias/10b-tablet-modo-oscuro-inicio.png)), el formulario de cliente ([10c](evidencias/10c-tablet-modo-oscuro-nuevo-cliente.png)) y Conceptos ([10d](evidencias/10d-tablet-modo-oscuro-conceptos.png)) se leen bien, con buen contraste en los textos de acento (por ejemplo, "Promocionable") y sin fondos claros sueltos. El riel y el contenido centrado (máximo 840 dp) se ven bien en horizontal. | — |
| Pruebas instrumentadas (`./gradlew connectedDebugAndroidTest`, 14 con `SummaryRetryTest`) | Teléfono pequeño | Las 14 pasan. | OK con `bfe403c`: 14 pruebas, 0 fallos, 0 omitidas, 44,788 s (reporte de las 21:41:34). [Captura](evidencias/reportes/pruebas-instrumentadas-small-phone.png). | — |
| Pruebas instrumentadas (ídem) | Teléfono mediano | Ídem | OK con `bfe403c`: 14 pruebas, 0 fallos, 0 omitidas, 1 min 2,45 s (21:48:58). [Captura](evidencias/reportes/pruebas-instrumentadas-medium-phone.png). | — |
| Pruebas instrumentadas (ídem) | Tablet | Ídem | OK con `bfe403c`: 14 pruebas, 0 fallos, 0 omitidas, 1 min 6,57 s (22:18:25). [Captura](evidencias/reportes/pruebas-instrumentadas-tablet.png). | — |
| Pruebas instrumentadas (13, validación anterior con `bd3c103`) | Los tres | Las 13 pasan. | Antes de los ajustes: 12/13 en el teléfono pequeño y 11/13 en el mediano y en la tablet. Después: 13/13 en los tres. | 5 |
| Crashes (con `bd3c103`) | Los tres | Ningún `FATAL EXCEPTION` de la app en `logcat`. | Ninguno. Solo dos de apps del sistema del emulador de la tablet (`hotwordenrollment`). | — |

## 4. Ajustes realizados

### Fase 1: estado de navegación y transiciones fade

| Problema | Causa | Solución |
|---|---|---|
| La prueba de la entrada de Inicio no podía comprobar que un bloque aún no se veía. | `assertIsNotDisplayed` ignora el alpha: un bloque con alpha 0 cuenta como visible. | Cada bloque expone la propiedad semántica `HomeEntranceVisible` (transición terminada y visible) y una etiqueta `home_entrance_<i>`, y la prueba usa esa propiedad (`HomeSummaryScreen.kt`). |
| La prueba de la transición entre pantallas fallaba al avanzar el reloj `MEDIUM + 16 ms`. | La animación empieza en el frame siguiente al cambio de destino, no en el mismo. | `MotionTest` avanza un frame, luego `MEDIUM` y luego otro frame. |

### Fase 2: menú desplegable

| Problema | Causa | Solución |
|---|---|---|
| Al elegir una opción, la marca ✓ saltaba a esa opción mientras el menú hacía Fade Out. | La marca se calculaba con el destino actual, que cambia antes de que termine la animación de cierre. | El menú guarda el destino con que se abrió (`openedOn`, `rememberSaveable`) y marca según ese destino (`PizzeriaTopBar.kt`). |
| En un teléfono en horizontal, el riel cortaba "Conceptos". | El alto útil (unos 330 dp) no alcanza para cinco destinos con etiqueta. | Los destinos del riel se pueden desplazar (`verticalScroll` en `DestinationNavigation.kt`). En la fase 4 se completó con el ajuste 1. |
| Las pruebas encontraban dos nodos con el texto "Pedidos". | Desde la fase 2, el título de la barra superior repite el nombre del destino. | Cada destino de la barra o el riel tiene la etiqueta `destination_<nombre>` y las pruebas la usan (`destinationTag`). |

### Fase 3: indicadores de progreso

| Problema | Causa | Solución |
|---|---|---|
| Al aparecer la barra lineal, todo el contenido bajaba unos 22 dp y subía al terminar. | La barra estaba dentro del `topBar` del Scaffold, que cambiaba de alto. | La barra se superpone al borde superior del contenido, en un `Box` alineado arriba con fondo opaco (`PizzeriaApp.kt`, `ProgressIndicators.kt`). |
| Durante la carga inicial, Inicio decía "Aún no hay pedidos". | La lista de pedidos está vacía hasta que termina la carga. | El aviso se muestra solo cuando ya hay un resumen, es decir, cuando la carga terminó (`HomeSummaryScreen.kt`). |

### Fase 4: validación en dispositivos

| # | Problema | Causa | Solución |
|---|---|---|---|
| 1 | En horizontal, el riel mostraba 3 de 5 destinos en el teléfono pequeño y 4 de 5 en el mediano. | Cada destino con etiqueta ocupa unos 72 dp, y el riel volvía a restar los insets del sistema (unos 48 dp) que el Scaffold ya había descontado. | Con alto menor a 480 dp (`COMPACT_HEIGHT_MAX`), el riel muestra la etiqueta solo en el destino seleccionado y sin espacio extra entre destinos. Además, el riel usa `windowInsets = WindowInsets(0)` (`DestinationNavigation.kt`). Ahora el mediano muestra 5 de 5 y el pequeño 4 de 5, más el desplazamiento. |
| 2 | Al confirmar un pedido o quitar la última línea, "El carrito está vacío" y la línea que sale se veían a la vez. | El aviso aparecía de inmediato, mientras la línea hacía su Fade Out de 300 ms. | El aviso entra con `EmptyStateEnter`, con un retraso igual a la salida de la línea (`MotionTokens.kt`, `OrdersScreen.kt`). |
| 3 | En la tarjeta de resumen y en el título, el texto anterior y el nuevo se superponían durante 300 ms. | `TextCrossfade` hacía Fade In y Fade Out a la vez. | Fundido secuencial: el texto anterior sale en 150 ms y luego entra el nuevo en 300 ms (`TextCrossfade` en `MotionTokens.kt`). |
| 4 | En la tablet horizontal, los formularios y las tarjetas medían unos 1150 dp de ancho. | El contenido ocupaba todo el ancho disponible. | El contenido de cada pantalla mide como máximo 840 dp y queda centrado (`CONTENT_MAX_WIDTH` en `PizzeriaApp.kt`). En los teléfonos y en la tablet vertical no cambia nada. |
| 5 | `ProgressTest` fallaba en la tablet y en un emulador recién iniciado, y `MenuTest.nuevoPedido...` en el teléfono pequeño. | En un emulador lento, el mensaje de progreso (600 a 1200 ms) terminaba antes de que la prueba alcanzara a verlo. En el teléfono pequeño, "Confirmar pedido" queda bajo el borde de la pantalla. | `SlowLatencyRule` alarga la latencia de debug a 4000/3000 ms antes de abrir la actividad (`PizzeriaViewModel.overrideDebugLatency`), y las esperas suben a 10 s. `MenuTest` verifica el campo de cantidad, que está arriba del formulario. |

## 5. Rendimiento

| Dispositivo | Build | Frames | Janky | p50 | p90 | p95 | p99 |
|---|---|---|---|---|---|---|---|
| Teléfono pequeño | `bd3c103` | 239 | 97,9 % | 77 ms | 150 ms | 250 ms | 400 ms |
| Teléfono mediano | `bfe403c` | 1245 | 55,82 % | 42 ms | 69 ms | 81 ms | 150 ms |
| Tablet | `bd3c103` | 319 | 97,8 % | 57 ms | 101 ms | 133 ms | 150 ms |

- **Alcance de las mediciones:** son de emuladores con renderizado por software y compilación debug. No representan el rendimiento en un dispositivo real, y las cifras de un dispositivo no se pueden comparar con las de otro entorno.
- **Teléfono mediano (2026-11-29, `bfe403c`):** `dumpsys gfxinfo` tras unos 60 s de uso: destinos, menú, "Actualizar resumen" y un pedido. Además del 55,82 % de frames janky, `gfxinfo` informa 89,24 % con el criterio legacy. Los percentiles de GPU (4950 ms) se descartan: son el tope del histograma, porque el emulador no tiene GPU por hardware. No hubo bloqueos visibles. Esta fila reemplaza a la medición anterior (430 frames, p50 36 ms, p90 81 ms).
- **Renderizado por software:** las imágenes API 36 y 37 del emulador lo fuerzan. El log del emulador dice `API level 37 requires GLES 3.1, forcing software rendering for GLES`. Además, la compilación es debug, sin R8. Con esa combinación casi cualquier app supera los 16 ms por frame, así que las cifras sirven solo para comparar dispositivos entre sí.
- **Lo observado:**
  - las animaciones se ven fluidas a simple vista;
  - no hay frames congelados ni picos atribuibles a una pantalla concreta;
  - el teléfono pequeño es el más lento porque su AVD tiene 1 GB de RAM.
- **Optimizaciones ya aplicadas:**
  - las transiciones son valores inmutables creados una sola vez;
  - `fadeIn` y `fadeOut` animan solo el alpha, en la capa gráfica y sin volver a medir;
  - solo la pantalla actual y la saliente están compuestas.
- **Recomendación:** las cifras son referenciales; para una medición representativa, repetirla en un dispositivo físico con una compilación release y las barras de "Profile GPU Rendering". La línea verde marca los 16 ms.

## 6. Evidencias

Los archivos están en [`docs/evidencias/`](evidencias/). Se capturaron en el teléfono mediano en vertical, salvo la 09 y las 10b a 10d (tablet en horizontal) y la 11 (teléfono pequeño en horizontal). Las capturas 01 a 10 son de la validación anterior, después de aplicar los ajustes de la fase 4; las 10b, 10c, 10d y 11, y los reportes, son de la validación con `bfe403c` (2026-11-29). Las animaciones se grabaron en MP4 con `adb shell screenrecord`. Cada MP4 tiene su GIF (15 fps, 480 px de ancho, menos de 1 MB), que es el que muestra el README. Se generaron con: `ffmpeg -i 01-fade-in-inicio.mp4 -vf "fps=15,scale=480:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=96[p];[b][p]paletteuse=dither=bayer:bayer_scale=4" 01-fade-in-inicio.gif`.

| Archivo | Qué muestra | Pasos |
|---|---|---|
| `01-fade-in-inicio.mp4` | Entrada escalonada de Inicio | `adb shell screenrecord --time-limit 6 /sdcard/01.mp4 &`, luego `force-stop` y abrir la app |
| `02-fade-transicion-pantallas.mp4` | Fade Out/In desde la barra y desde el menú | Grabar mientras se toca Clientes, Productos y Pedidos, y luego menú > "Ver clientes" |
| `03-menu-desplegable-abierto.png` | Menú con 8 opciones, íconos, grupos y ✓ en "Actualizar resumen" | En Inicio, tocar ⋮ y capturar |
| `04-menu-navegacion-nuevo-pedido.mp4` / `.png` | Menú > "Nuevo pedido", transición al formulario y ✓ en "Ver pedidos" | Grabar mientras se elige "Nuevo pedido"; capturar el formulario |
| `05-progreso-cargando-datos.png` | Indicador circular con "Cargando datos..." | Abrir la app en frío y capturar a los ~1,5 s |
| `06-progreso-generando-resumen.png` | Indicador circular con "Generando resumen..." | Menú > "Actualizar resumen" y capturar de inmediato |
| `07-progreso-registrando-cliente.png` | Barra lineal con "Registrando cliente..." y "Registrar" deshabilitado | Registrar un cliente válido y capturar a los ~0,3 s |
| `08-resumen-actualizado.mp4` / `.png` | Inicio con 4 clientes y "Ana Perez" | Después del 07, grabar mientras se toca Inicio |
| `09-tablet-navigation-rail.png` | Riel lateral con etiquetas y contenido centrado de 840 dp | Tablet en horizontal, Inicio |
| `10-modo-oscuro.png` | Menú y resumen en modo oscuro | `adb shell cmd uimode night yes`, luego abrir el menú |
| `10b-tablet-modo-oscuro-inicio.png` | Tablet en modo oscuro: Inicio con el riel y el contenido centrado | `night yes` en `Medium_Tablet`, horizontal, Inicio |
| `10c-tablet-modo-oscuro-nuevo-cliente.png` | Tablet en modo oscuro: formulario "Nuevo cliente" y lista de clientes | Ídem, destino Clientes |
| `10d-tablet-modo-oscuro-conceptos.png` | Tablet en modo oscuro: pantalla Conceptos (menú, "Promocionable" y pedidos de ejemplo). No es el menú desplegable. | Ídem, destino Conceptos |
| `11-telefono-horizontal-riel.png` | `Small_Phone` en horizontal: riel compacto con la etiqueta solo en "Inicio", barra superior y menú ⋮ | Ver "Horizontal (captura)" en la sección 2 |
| `reportes/pruebas-instrumentadas-small-phone.png` | Reporte de `connectedDebugAndroidTest`: 14 pruebas, 0 fallos, 44,788 s | `./gradlew connectedDebugAndroidTest` con `Small_Phone`; abrir `app/build/reports/androidTests/connected/debug/index.html` |
| `reportes/pruebas-instrumentadas-medium-phone.png` | Ídem, `Medium_Phone_API_37.0`: 14 pruebas, 0 fallos, 1 min 2,45 s | Ídem |
| `reportes/pruebas-instrumentadas-tablet.png` | Ídem, `Medium_Tablet`: 14 pruebas, 0 fallos, 1 min 6,57 s | Ídem |

## 7. Tabla de cumplimiento

Las rutas de código son relativas a `ui/src/main/java/cl/duoc/pizzeriaapp/ui/`, y las pruebas instrumentadas están en `app/src/androidTest/`.

| Criterio | Estado | Evidencia en código (archivo → componente) | Prueba automatizada | Evidencia visual |
|---|---|---|---|---|
| AnimatedVisibility en la carga inicial y en la navegación | Cumple | `home/HomeSummaryScreen.kt` → `EntranceBlock` (`AnimatedVisibility` + `MutableTransitionState`, `HomeEntranceEnter`). `navigation/FadeScreenHost.kt` → `FadeScreenHost` (`ScreenEnter`/`ScreenExit`). `motion/MotionTokens.kt` → tokens y transiciones. | `MotionTest` (entrada escalonada y transición Inicio → Pedidos con reloj controlado). `NavigationStateTest` (la entrada no se repite). | 01, 02, 08 |
| DropdownMenu con navegación e íconos | Cumple | `navigation/PizzeriaTopBar.kt` → `PizzeriaMenu`, `MenuOptionItem`. `navigation/MenuOption.kt` → `menuOptions()`, `currentMenuOption()`. `navigation/ScrollToSectionEffect.kt` → desplazamiento a la sección. | `MenuTest` (8 opciones, opción actual, navegación, Atrás). `MenuOptionsTest` (ids, destinos, secciones, grupos y opción actual). | 03, 04, 10 |
| Progress Indicator con mensajes y manejo de estado asíncrono | Cumple | `state/LoadingState.kt`. `state/PizzeriaViewModel.kt` → `loadingState` (LiveData), `summaryFailed` y `launchWithProgress`. `components/ProgressIndicators.kt` → `ProgressBanner`, `rememberDelayedLoading`. `home/HomeSummaryScreen.kt` → `SummaryCard` (progreso, error con "Reintentar" y resumen). | `LoadingStateTest` (carga, fallo, concurrencia, operaciones distintas). `SummaryErrorTest` (fallo → error → reintento). `ProgressTest` (los tres mensajes en la interfaz y el botón deshabilitado). `SummaryRetryTest` (botón "Reintentar"). | 05, 06, 07 |
| Integración coherente | Cumple | `navigation/PizzeriaApp.kt` → un único `PizzeriaViewModel` como fuente de verdad. La barra, el riel y el menú usan `navigateTo`, y los indicadores se derivan de `loadingState`. Todas las duraciones salen de `MotionTokens`. | `PizzeriaAppTest` (registrar un cliente actualiza Inicio). `NavigationStateTest` (destino y sección sobreviven a la recreación). | 02, 04, 08 |
| Pruebas en varios dispositivos con ajustes documentados | Cumple | Ajustes 1 a 5 de la fase 4: `navigation/DestinationNavigation.kt`, `orders/OrdersScreen.kt`, `motion/MotionTokens.kt`, `navigation/PizzeriaApp.kt`, `app/src/androidTest/.../SlowLatencyRule.kt`. | 14/14 pruebas instrumentadas en el teléfono pequeño, el mediano y la tablet con `bfe403c` (reportes en `evidencias/reportes/`). | 09, 10b, 10c, 10d, 11 y los reportes, más esta matriz (secciones 3 y 4). Cubre horizontal y modo oscuro en los tres dispositivos. |
| Entrega completa con documentación y capturas | Cumple | `README.md` → "Experiencia de usuario". `docs/TESTING.md` (este documento). `docs/evidencias/`. | `./gradlew test` (168) y `./gradlew assembleDebug` en verde. | 01 a 11 y los reportes, con GIF de las animaciones |
