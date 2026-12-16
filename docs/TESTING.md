# Pruebas

Este documento tiene dos partes: la matriz de pruebas de los componentes de Android, los intents y la adaptabilidad (secciones "Componentes y adaptabilidad"), y la validación manual de las animaciones, el menú desplegable y los indicadores de progreso (secciones 1 a 9). La segunda contiene la validación manual de las animaciones, el menú desplegable y los indicadores de progreso en varios dispositivos. Registra los resultados, los ajustes que salieron de esas pruebas, las evidencias y la tabla de cumplimiento. Las pruebas automatizadas se describen en la sección 6 del [README](../README.md#6-cómo-correr-las-pruebas).

## Prueba de humo del release

`scripts/smoke-release.sh`: ingreso del administrador, pedido, asignación, entrega e ingreso de la clienta con el pedido entregado en su portal.

| Dispositivo | Resultado |
|---|---|
| Small_Phone | Superada |
| Medium_Phone_API_37.0 | Superada |
| Medium_Tablet | Superada |

Las pruebas instrumentadas (app y persistencia) corren en `Medium_Phone_API_37.0`; los informes quedan en `build/reports` de cada módulo.

## Componentes y adaptabilidad

### Matriz de escenarios

Las pruebas instrumentadas están en `app/src/androidTest/java/cl/duoc/pizzeriaapp/` y las de JVM en el `src/test` de su módulo. Resultado de la última ejecución completa en `Medium_Phone_API_37.0`: ver "Resultados de la última ejecución".

| Componente / escenario | Tipo de prueba | Archivo → test | Resultado |
|---|---|---|---|
| Intents explícitos desde Inicio (Pedidos, Clientes, Productos y Repartidores) | Instrumentada, Espresso-Intents | `IntentsTest` → `elBotonPedidosDeInicioAbreOrdersActivity` y las tres equivalentes | Cumple |
| Tocar un pedido abre el detalle con su id | Instrumentada, Espresso-Intents | `IntentsTest` → `tocarUnPedidoAbreElDetalleConSuId` | Cumple |
| Compartir un pedido lanza el selector (`ACTION_CHOOSER` con `ACTION_SEND` `text/plain`) | Instrumentada, Espresso-Intents | `IntentsTest` → `compartirDesdeElListadoLanzaElSelectorConElTextoDelPedido`, `compartirDesdeElDetalleLanzaElSelector` | Cumple |
| Enviar por correo lanza `ACTION_SENDTO` con `mailto:`, asunto y cuerpo | Instrumentada, Espresso-Intents | `IntentsTest` → `enviarPorCorreoLanzaSendtoMailtoConAsuntoYCuerpo` | Cumple |
| Enlace `pizzeriaapp://pedido/{id}` abre el detalle, también con la app recién iniciada | Instrumentada | `OrderDetailActivityTest` → `unEnlaceValidoAbreElDetalleConLaAppRecienIniciada` | Cumple |
| Enlace con id inexistente o inválido muestra "Pedido no encontrado" | Instrumentada | `OrderDetailActivityTest` → `unEnlaceConIdInexistenteMuestraNoEncontradoYVolverAbreInicio`, `unEnlaceInvalidoMuestraNoEncontrado` | Cumple |
| Interpretación del enlace y del id | JVM | `OrderIdResolverTest`, `OrderSharingTest` | Cumple |
| Content Provider: lista, un pedido, id inexistente, proyección, tipos MIME | Instrumentada | `OrdersProviderTest` → `laListaTraeLosPedidosDeEjemploConTodasLasColumnas`, `unPedidoTraeUnaSolaFila`, `unPedidoInexistenteDaUnCursorVacio`, `laProyeccionLimitaLasColumnas`, `getTypeDistingueLaListaDelPedido` | Cumple |
| Content Provider es de solo lectura | Instrumentada | `OrdersProviderTest` → `escribirFallaPorqueEsDeSoloLectura` | Cumple |
| Content Provider protegido por permiso | Manual (`adb`) | Ver "Comandos de evidencia" | Cumple |
| Exportar pedidos a CSV | Instrumentada y JVM | `OrdersProviderTest` → `exportarGeneraUnCsvConEncabezadoYUnaFilaPorPedido`; `CsvTest`; `OrdersScreenTest` → `exportarPedidosSeHabilitaConPedidosYEmiteElEvento` | Cumple |
| Servicio: notifica "va en camino" y "llegó", entrega el pedido y se detiene | Instrumentada | `OrderTrackingServiceTest` → `unPedidoQuePasaAEnCaminoSeNotificaYSeEntrega`, `elServicioSeDetieneCuandoNoQuedanPedidosEnCamino` | Cumple |
| Seguimiento de estados (detección de cambios, textos) | JVM | `OrderTrackingTest`, `OrderNotificationsTest` | Cumple |
| Receiver estático inicia el servicio solo con "En camino" | Instrumentada | `OrderTrackingServiceTest` → `elReceiverSoloIniciaElServicioConEnCamino`, `elIntentDelEventoEsExplicitoYLlevaLosDatos` | Cumple |
| Receiver de Wi-Fi: avisa una vez por conexión y no con datos móviles | Instrumentada y JVM | `NotificationsAndWifiTest` → `alConectarseAWifiSeAvisaConLaCantidadDePedidos`, `conDatosMovilesNoSeAvisa`, `noRepiteElAvisoMientrasSigueEnWifi`; `WifiSyncTest` | Cumple |
| Canales de notificación y explicación del permiso | Instrumentada y JVM | `NotificationsAndWifiTest` → `laAppCreaLosDosCanales`, `laExplicacionDelPermisoOfreceAceptarORechazar`; `NotificationPermissionTest` | Cumple |
| Integración: pedido nuevo → En camino → provider, servicio y Repartidores | Instrumentada | `ComponentsIntegrationTest` → `unPedidoNuevoEnCaminoSeVeEnElProviderEnElServicioYEnRepartidores` | Cumple |
| Adaptabilidad compacta (360 × 640 dp y horizontal 640 × 360 dp): Inicio, Pedidos y Repartidores | Instrumentada, Compose | `AdaptiveLayoutTest` → `inicioCompacto`, `inicioCompactoHorizontal`, `pedidosCompacto`, `repartidoresCompacto`; JVM: `HomeButtonColumnsTest` | Cumple |
| Adaptabilidad expandida (1280 × 800 dp): Inicio, Pedidos y Repartidores | Instrumentada, Compose | `AdaptiveLayoutTest` → `inicioExpandido`, `pedidosExpandido`, `repartidoresExpandido` | Cumple |
| Inicio en modo oscuro | Instrumentada, Compose | `AdaptiveLayoutTest` → `inicioEnModoOscuro` | Cumple |

Las pruebas de adaptabilidad fuerzan el tamaño con `DeviceConfigurationOverride.ForcedSize` y el modo oscuro con `DeviceConfigurationOverride.DarkMode`. Comprueban que cada botón es alcanzable (`performScrollTo` y `assertIsDisplayed`) y que ningún texto visible termina en puntos suspensivos ni pierde líneas. Como solo simulan el tamaño dentro de la ventana de la prueba, se complementan con los pasos manuales siguientes.

### Resultados de la última ejecución

Ejecución del 2026-12-16 con `./gradlew test assembleDebug :app:connectedDebugAndroidTest :persistence:connectedDebugAndroidTest`, en `Medium_Phone_API_37.0` (API 37) y Gradle 9.6.0:

| Suite | Pruebas | Resultado |
|---|---|---|
| JVM (`:data` 157, `:ui` 78, `:utils` 29, `:app` 6) | 270 | Todas en verde |
| Instrumentadas (`app/src/androidTest`) | 101 (más 2 de `PersistenceAcrossRestartTest`, que se omiten sin argumentos) | Todas en verde |
| Instrumentadas de la base (`persistence/src/androidTest`: 20 de DAOs y 17 de repositorios) | 37 | Todas en verde |
| Persistencia al reiniciar (`scripts/verify-persistence.sh`, con `am force-stop`) | 2 fases | Pedido conservado |
| `assembleDebug` | — | En verde |

Las instrumentadas se ejecutaron completas solo en `Medium_Phone_API_37.0`. En los otros dos dispositivos se corrieron aparte y no están todas en verde; no se corrigieron en este ajuste:

- `Small_Phone`: `OrdersScreenTest` e `IntentsTest` (23 pruebas) tienen 10 fallos. Los mensajes son «no se encontró el nodo» o «no se muestra»: el elemento queda bajo el borde de una pantalla de 640 dp de alto, y las pruebas no desplazan. Los mismos 10 fallan sin el ajuste de Inicio.
- `Medium_Tablet`: en `EndToEndTest`, `IntentsTest`, `OrderDetailActivityTest`, `PizzeriaAppTest` y `ProgressTest` (19 pruebas) fallan 3: dos de `IntentsTest` y una de `OrderDetailActivityTest`. No se investigó su causa.

### Pasos manuales en tres dispositivos

Dispositivos de la sección 1 (`Small_Phone`, `Medium_Phone_API_37.0` y `Medium_Tablet`), cada uno en vertical y en horizontal (ver "Preparación" para rotar y activar el modo oscuro). Instala con `./gradlew installDebug`.

| # | Escenario | Pasos | Resultado esperado |
|---|---|---|---|
| A | Navegación entre pantallas | En Inicio toca Pedidos, Clientes, Productos y Repartidores; vuelve con la flecha atrás o el botón atrás del sistema. | Cada botón abre su pantalla y la flecha atrás regresa a Inicio. |
| B | Compartir y correo | En Pedidos toca "Compartir" en una tarjeta; abre el detalle y toca "Enviar por correo". | Aparece el selector de aplicaciones y la app de correo con el asunto "Pedido #id". Sin app de correo, un Snackbar avisa. |
| C | Enlace externo | `adb shell am start -a android.intent.action.VIEW -d "pizzeriaapp://pedido/1"` con la app cerrada. | Se muestra el detalle del pedido 1. Con `/999`, "Pedido no encontrado" y "Volver a Inicio". |
| D | Seguimiento en segundo plano | En Pedidos, "Actualizar" en un pedido listo; pulsa Inicio del sistema. | Llega "Tu pedido #id va en camino" y, 20 s después, "Tu pedido #id llegó". El servicio se detiene. |
| E | Exportar pedidos | En Pedidos toca "Exportar pedidos". | Aparece el selector con un CSV de una fila por pedido. |
| F | Adaptabilidad | En cada dispositivo y orientación, recorre Inicio, Pedidos y Repartidores. | Todos los botones son alcanzables y ningún texto queda cortado; en la tablet el contenido queda centrado (máximo 840 dp). |
| G | Modo oscuro | `adb shell cmd uimode night yes` y recorre Inicio. | Todo el contenido se ve con contraste suficiente. |

### Comandos de evidencia

| Qué comprueba | Comando | Resultado esperado |
|---|---|---|
| Enlace externo | `adb shell am start -a android.intent.action.VIEW -d "pizzeriaapp://pedido/1"` | Se abre el detalle del pedido 1 |
| Aviso de Wi-Fi (receiver dinámico) | `adb shell svc wifi disable && adb shell svc wifi enable` | Notificación "Wi-Fi conectado: pedidos sincronizados (N)" en `adb shell dumpsys notification --noredact` |
| Servicio activo | `adb shell dumpsys activity services cl.duoc.pizzeriaapp` | `OrderTrackingService` con `isForeground=true` mientras hay un pedido en camino |
| Permiso del provider | `adb shell dumpsys package cl.duoc.pizzeriaapp \| grep -A3 READ_ORDERS` | Permiso `cl.duoc.pizzeriaapp.permission.READ_ORDERS` con `prot=signature` |
| Provider protegido | `adb shell content query --uri content://cl.duoc.pizzeriaapp.provider/orders` | **Denegado**: `SecurityException: Permission Denial ... requires cl.duoc.pizzeriaapp.permission.READ_ORDERS` |

Salida obtenida en `Medium_Phone_API_37.0` (API 37):

```text
$ adb shell am start -a android.intent.action.VIEW -d "pizzeriaapp://pedido/1"
→ pantalla con "Pedido #1", "Cliente: Luis Rojas", "Fecha: 2026-11-05", "Productos: Pepperoni x2"
$ adb shell am start -a android.intent.action.VIEW -d "pizzeriaapp://pedido/999"
→ pantalla con "Pedido no encontrado" y "Volver a Inicio"
$ adb shell dumpsys package cl.duoc.pizzeriaapp | grep -A3 READ_ORDERS
  Permission [cl.duoc.pizzeriaapp.permission.READ_ORDERS] ...
    sourcePackage=cl.duoc.pizzeriaapp
    uid=10249 gids=[] type=0 prot=signature
$ adb shell content query --uri content://cl.duoc.pizzeriaapp.provider/orders
Error while accessing provider:cl.duoc.pizzeriaapp.provider
java.lang.SecurityException: Permission Denial: reading cl.duoc.pizzeriaapp.provider.OrdersProvider uri content://cl.duoc.pizzeriaapp.provider/orders from pid=4716, uid=2000 requires cl.duoc.pizzeriaapp.permission.READ_ORDERS, or grantUriPermission()
$ adb shell svc wifi disable && adb shell svc wifi enable   (tras abrir la app)
→ notificación "Wi-Fi conectado: pedidos sincronizados (3)"
$ adb shell dumpsys activity services cl.duoc.pizzeriaapp   (con un pedido en camino y la app en segundo plano)
  * ServiceRecord{... cl.duoc.pizzeriaapp/.service.OrderTrackingService ...}
    isForeground=true foregroundId=1 types=0x00000001 ...
notificaciones: "Siguiendo 2 pedidos en camino", "Tu pedido #2 va en camino"
```

Estos comandos se ejecutaron solo en el teléfono mediano.

#### Resultados de los pasos A a G en `Small_Phone` y `Medium_Tablet`

Ejecutados con `scripts/capture-devices.sh` (adb y `uiautomator`, sin coordenadas fijas), en vertical y en horizontal. Hay una captura por paso, dispositivo y orientación en [`docs/evidencias/componentes-android/dispositivos/`](evidencias/componentes-android/dispositivos/), por ejemplo `small-phone-horizontal-d-seguimiento.png`; cada una se revisó a ojo. Las 80 comprobaciones automáticas, una por línea, están en [`resultados.txt`](evidencias/componentes-android/dispositivos/resultados.txt).

| # | Escenario | `Small_Phone` vertical | `Small_Phone` horizontal | `Medium_Tablet` vertical | `Medium_Tablet` horizontal |
|---|---|---|---|---|---|
| A | Navegación | OK | OK (hay que desplazar Inicio para ver la segunda fila de botones) | OK | OK |
| B | Compartir y correo | OK ¹ | OK ¹ | OK ¹ | OK ¹ |
| C | Enlace externo | OK | OK | OK | OK |
| D | Seguimiento en segundo plano | OK ² | OK ² | OK ² | OK ² |
| E | Exportar pedidos | OK | OK | OK | OK |
| F | Adaptabilidad | OK | OK ³ | OK | OK |
| G | Modo oscuro | OK | OK | OK | OK |

1. El selector de compartir aparece con el texto del pedido. «Enviar por correo» abre Gmail, pero el emulador no tiene cuenta y Gmail muestra su bienvenida, así que no se ve el borrador. El asunto y el cuerpo se verifican en `IntentsTest`.
2. Llega «Tu pedido #2 va en camino» con el servicio en primer plano (`isForeground=true`) y, a los 20 s, «Tu pedido #2 llegó» (agrupada con la del #3, que ya estaba en camino). Después el servicio se detiene.
3. Ajuste: en el teléfono pequeño en horizontal (640 × 360 dp) los 4 botones de Inicio quedaban en una fila de unos 146 dp cada uno y «Repartidores» se cortaba («Repartid…»). Ahora Inicio usa 4 columnas solo si cada botón mide al menos 180 dp y, si no, 2 × 2 (`homeButtonColumns`), de modo que ninguna etiqueta se corta; la captura `small-phone-horizontal-f-inicio-botones.png` muestra los 4 botones completos. La segunda fila queda bajo el borde y se alcanza desplazando Inicio (la pantalla mide 360 dp de alto). Se cubre con `AdaptiveLayoutTest` → `inicioCompactoHorizontal`, que falló antes del ajuste («Textos cortados: [Repartidores]») y pasa después. Además, el armazón de las pantallas aplica explícitamente los insets seguros (`safeDrawing`); las cinco Activities lo usan porque todas pasan por `PizzeriaScreenScaffold`.

En la tablet en vertical el contenido ocupa todo el ancho (500 dp, bajo el máximo de 840 dp); en horizontal queda centrado con ese máximo.

---

## Validación manual de animaciones, menú y progreso

## Build validada

> **Navegación anterior:** esta validación y sus capturas se hicieron cuando la app navegaba con una barra inferior y un riel lateral, que ya no existen: hoy cada pantalla es una Activity, se abre desde los botones de Inicio o desde el menú ⋮ y se cierra con la flecha atrás. Los casos 2 y 10 de la sección 2 se reescribieron para la navegación actual y deben repetirse; las capturas 09, 10b y 11 muestran la navegación anterior.

La validación se hizo el 2026-11-29 sobre el commit `bfe403c`, con una build `debug` (latencia simulada de 1200 ms en lecturas y 600 ms en escrituras) y Gradle 9.6.0. Los dispositivos están en la sección 1.

Con ese commit se repitieron las pruebas instrumentadas, los casos 1 a 7, el modo oscuro en la tablet, el horizontal del teléfono pequeño y el rendimiento del teléfono mediano. El resto viene de la validación del 2026-11-27 (`bd3c103`) y está marcado.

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
| 2 | Fade Out / Fade In entre pantallas | Desde Inicio toca Clientes, Productos y Pedidos, volviendo con la flecha atrás entre una y otra. Luego abre el menú (⋮) y elige "Ver clientes". |
| 3 | Menú desplegable | Toca ⋮: se ven 8 opciones con íconos en 4 grupos. Toca fuera o usa Atrás para cerrarlo. Elige "Nuevo pedido" y luego "Ver pedidos". Revisa la marca ✓. |
| 4 | Progreso de carga y de resumen | Abre la app en frío y observa la tarjeta de resumen. Luego elige "Actualizar resumen" en el menú. |
| 5 | Progreso lineal y botones deshabilitados | Menú > "Registrar cliente". Completa nombre, dirección y teléfono (por ejemplo `569123456789`) y toca "Registrar". Luego menú > "Nuevo pedido": elige cliente y producto, toca "Agregar" y luego "Confirmar pedido". |
| 6 | Resumen actualizado con animación | Después del caso 5, toca Inicio. |
| 7 | Rendimiento | Con el perfil de GPU activo, recorre los 5 destinos, abre el menú dos veces y actualiza el resumen. |
| 8 | Error de la tarjeta de resumen | No hay forma de forzar un fallo desde la app. Se cubre con `MainViewModelTest` y `SummaryRetryTest`, y la tarjeta se ve en la vista previa `HomeScreenErrorPreview` de Android Studio. |
| 9 | Modo oscuro | Activa el modo oscuro (`adb shell cmd uimode night yes`) y recorre Inicio, el menú (⋮), un formulario y el progreso (menú > "Actualizar resumen"). |
| 10 | Horizontal | Rota el dispositivo (ver Preparación), abre Inicio y revisa la barra superior, los botones de acceso (4 columnas con 600 dp o más) y el menú. |

## 3. Resultados

La columna "Ajuste realizado" indica el ajuste de la sección 4 que resolvió un problema de ese caso. "OK (27-nov)" es un resultado de la validación anterior.

| Caso | Dispositivo | Resultado esperado | Resultado obtenido | Ajuste realizado |
|---|---|---|---|---|
| 1 | Teléfono pequeño | El saludo, el resumen y los últimos pedidos aparecen con Fade In escalonado (0, 150 y 300 ms). Al rotar, no se repite. | OK | — |
| 1 | Teléfono mediano | Ídem | OK | — |
| 1 | Tablet | Ídem | OK | — |
| 2 | Teléfono pequeño | La pantalla saliente hace Fade Out y la entrante Fade In en 300 ms, desde la barra y desde el menú. | OK | — |
| 2 | Teléfono mediano | Ídem | OK | — |
| 2 | Tablet | Ídem | OK | — |
| 3 | Teléfono pequeño | El menú abre y cierra con su animación. "Nuevo pedido" lleva al formulario y "Ver pedidos" a la lista. La opción actual está en negrita con ✓. | OK | — |
| 3 | Teléfono mediano | Ídem | OK | — |
| 3 | Tablet | Ídem | OK | — |
| 4 | Teléfono pequeño | La tarjeta muestra un indicador circular con "Cargando datos..." y luego "Generando resumen...", sin cambiar de tamaño ni superponer textos. | OK | 3 |
| 4 | Teléfono mediano | Ídem | OK | 3 |
| 4 | Tablet | Ídem | OK | 3 |
| 5 | Teléfono pequeño | Barra lineal con "Registrando cliente..." o "Procesando pedido...", el botón deshabilitado y luego el Snackbar. | OK | 2 |
| 5 | Teléfono mediano | Ídem | OK | 2 |
| 5 | Tablet | Ídem | OK | 2, 4 |
| 6 | Teléfono pequeño | Inicio muestra 4 clientes, 4 pedidos y "Ana Perez" como último cliente, con fundido. | OK | — |
| 6 | Teléfono mediano | Ídem | OK | — |
| 6 | Tablet | Ídem | OK | — |
| 7 | Teléfono pequeño | Animaciones sin tirones visibles. | Fluidas a simple vista. Medición en la sección 5 (27-nov). | — |
| 7 | Teléfono mediano | Ídem | Fluidas a simple vista. Medición en la sección 5. | — |
| 7 | Tablet | Ídem | Fluidas a simple vista. Medición en la sección 5 (27-nov). | — |
| Horizontal | Teléfono pequeño | El riel lateral muestra los destinos y la pantalla actual sigue seleccionada. | OK ([captura 11](evidencias/11-telefono-horizontal-riel.png)). El riel compacto muestra la etiqueta solo en el destino seleccionado, y la barra superior y el menú ⋮ quedan accesibles. Se ven 4 de 5 destinos; "Conceptos" se alcanza desplazando el riel. | 1 |
| Horizontal | Teléfono mediano | Ídem | OK (27-nov). Se veían 4 de 5. Tras el ajuste 1 se ven los 5. | 1 |
| Horizontal | Tablet | Ídem, con las etiquetas de todos los destinos | OK (27-nov). Contenido centrado de 840 dp tras el ajuste 4. | 4 |
| Modo oscuro | Teléfono pequeño y mediano | Menú, formularios, indicadores y resumen legibles, con los colores del tema oscuro. | OK (27-nov) | — |
| Modo oscuro | Tablet | Ídem, en la tablet | OK. Inicio ([10b](evidencias/10b-tablet-modo-oscuro-inicio.png)), el formulario de cliente ([10c](evidencias/10c-tablet-modo-oscuro-nuevo-cliente.png)) y Conceptos ([10d](evidencias/10d-tablet-modo-oscuro-conceptos.png)) se leen bien, con buen contraste en los textos de acento (por ejemplo, "Promocionable") y sin fondos claros sueltos. El riel y el contenido centrado (máximo 840 dp) se ven bien en horizontal. | — |
| Pruebas instrumentadas (14) | Teléfono pequeño | Las 14 pasan. | 14 pruebas, 0 fallos, 0 omitidas, 44,788 s. [Reporte](evidencias/reportes/pruebas-instrumentadas-small-phone.png) | — |
| Pruebas instrumentadas (14) | Teléfono mediano | Ídem | 14 pruebas, 0 fallos, 0 omitidas, 1 min 2,45 s. [Reporte](evidencias/reportes/pruebas-instrumentadas-medium-phone.png) | — |
| Pruebas instrumentadas (14) | Tablet | Ídem | 14 pruebas, 0 fallos, 0 omitidas, 1 min 6,57 s. [Reporte](evidencias/reportes/pruebas-instrumentadas-tablet.png) | — |
| Pruebas instrumentadas (13, 27-nov) | Los tres | Las 13 pasan. | Antes de los ajustes: 12/13 en el teléfono pequeño y 11/13 en el mediano y en la tablet. Después: 13/13 en los tres. | 5 |
| Crashes (27-nov) | Los tres | Ningún `FATAL EXCEPTION` de la app en `logcat`. | Ninguno. Solo dos de apps del sistema del emulador de la tablet (`hotwordenrollment`). | — |

## 4. Ajustes realizados

### Estado de navegación y transiciones fade

| Problema | Causa | Solución |
|---|---|---|
| La prueba de la entrada de Inicio no podía comprobar que un bloque aún no se veía. | `assertIsNotDisplayed` ignora el alpha: un bloque con alpha 0 cuenta como visible. | Cada bloque expone la propiedad semántica `HomeEntranceVisible` (transición terminada y visible) y una etiqueta `home_entrance_<i>`, y la prueba usa esa propiedad (`view/home/HomeScreen.kt`). |
| La prueba de la transición entre pantallas fallaba al avanzar el reloj `MEDIUM + 16 ms`. | La animación empieza en el frame siguiente al cambio de destino, no en el mismo. | `MotionTest` avanza un frame, luego `MEDIUM` y luego otro frame. |

### Menú desplegable

| Problema | Causa | Solución |
|---|---|---|
| Al elegir una opción, la marca ✓ saltaba a esa opción mientras el menú hacía Fade Out. | La marca se calculaba con el destino actual, que cambia antes de que termine la animación de cierre. | El menú guarda el destino con que se abrió (`openedOn`, `rememberSaveable`) y marca según ese destino (`PizzeriaTopBar.kt`). |
| En un teléfono en horizontal, el riel cortaba "Conceptos". | El alto útil (unos 330 dp) no alcanza para cinco destinos con etiqueta. | Los destinos del riel se pueden desplazar (`verticalScroll` en `DestinationNavigation.kt`). Después se completó con el ajuste 1 de la validación en dispositivos. |
| Las pruebas encontraban dos nodos con el texto "Pedidos". | Desde que existe el menú, el título de la barra superior repite el nombre del destino. | Cada destino de la barra o el riel tiene la etiqueta `destination_<nombre>` y las pruebas la usan (`destinationTag`). |

### Indicadores de progreso

| Problema | Causa | Solución |
|---|---|---|
| Al aparecer la barra lineal, todo el contenido bajaba unos 22 dp y subía al terminar. | La barra estaba dentro del `topBar` del Scaffold, que cambiaba de alto. | La barra se superpone al borde superior del contenido, en un `Box` alineado arriba con fondo opaco (`PizzeriaApp.kt`, `ProgressIndicators.kt`). |
| Durante la carga inicial, Inicio decía "Aún no hay pedidos". | La lista de pedidos está vacía hasta que termina la carga. | El aviso se muestra solo cuando ya hay un resumen, es decir, cuando la carga terminó (`view/home/HomeScreen.kt`). |

### Validación en dispositivos

| # | Problema | Causa | Solución |
|---|---|---|---|
| 1 | En horizontal, el riel mostraba 3 de 5 destinos en el teléfono pequeño y 4 de 5 en el mediano. | Cada destino con etiqueta ocupa unos 72 dp, y el riel volvía a restar los insets del sistema (unos 48 dp) que el Scaffold ya había descontado. | Con alto menor a 480 dp (`COMPACT_HEIGHT_MAX`), el riel muestra la etiqueta solo en el destino seleccionado y sin espacio extra entre destinos. Además, el riel usa `windowInsets = WindowInsets(0)` (`DestinationNavigation.kt`). Ahora el mediano muestra 5 de 5 y el pequeño 4 de 5, más el desplazamiento. |
| 2 | Al confirmar un pedido o quitar la última línea, "El carrito está vacío" y la línea que sale se veían a la vez. | El aviso aparecía de inmediato, mientras la línea hacía su Fade Out de 300 ms. | El aviso entra con `EmptyStateEnter`, con un retraso igual a la salida de la línea (`MotionTokens.kt`, `OrdersScreen.kt`). |
| 3 | En la tarjeta de resumen y en el título, el texto anterior y el nuevo se superponían durante 300 ms. | `TextCrossfade` hacía Fade In y Fade Out a la vez. | Fundido secuencial: el texto anterior sale en 150 ms y luego entra el nuevo en 300 ms (`TextCrossfade` en `MotionTokens.kt`). |
| 4 | En la tablet horizontal, los formularios y las tarjetas medían unos 1150 dp de ancho. | El contenido ocupaba todo el ancho disponible. | El contenido de cada pantalla mide como máximo 840 dp y queda centrado (`CONTENT_MAX_WIDTH` en `PizzeriaApp.kt`). En los teléfonos y en la tablet vertical no cambia nada. |
| 5 | `ProgressTest` fallaba en la tablet y en un emulador recién iniciado, y `MenuTest.nuevoPedido...` en el teléfono pequeño. | En un emulador lento, el mensaje de progreso (600 a 1200 ms) terminaba antes de que la prueba alcanzara a verlo. En el teléfono pequeño, "Confirmar pedido" queda bajo el borde de la pantalla. | `SlowLatencyRule` alarga la latencia de debug a 4000/3000 ms antes de abrir la actividad (`AppContainer.overrideDebugLatency`), y las esperas suben a 10 s. `MenuTest` verifica el campo de cantidad, que está arriba del formulario. |

## 5. Rendimiento

| Dispositivo | Commit | Frames | Janky | p50 | p90 | p95 | p99 |
|---|---|---|---|---|---|---|---|
| Teléfono pequeño | `bd3c103` | 239 | 97,9 % | 77 ms | 150 ms | 250 ms | 400 ms |
| Teléfono mediano | `bfe403c` | 1245 | 55,82 % | 42 ms | 69 ms | 81 ms | 150 ms |
| Tablet | `bd3c103` | 319 | 97,8 % | 57 ms | 101 ms | 133 ms | 150 ms |

- **Alcance de las mediciones:** son de emuladores con renderizado por software y compilación debug. No representan el rendimiento en un dispositivo real.
- **Teléfono mediano:** `dumpsys gfxinfo` tras unos 60 s de uso (destinos, menú, "Actualizar resumen" y un pedido). Con el criterio legacy, el 89,24 % de los frames es janky. Los percentiles de GPU (4950 ms) se descartan: son el tope del histograma, porque el emulador no tiene GPU por hardware. No hubo bloqueos visibles. Reemplaza la medición anterior (430 frames, p50 36 ms, p90 81 ms).
- **Renderizado por software:** las imágenes API 36 y 37 del emulador lo fuerzan. El log del emulador dice `API level 37 requires GLES 3.1, forcing software rendering for GLES`. Además, la compilación es debug, sin R8. Con esa combinación casi cualquier app supera los 16 ms por frame, así que las cifras sirven solo para comparar dispositivos entre sí.
- **Lo observado:**
  - las animaciones se ven fluidas a simple vista;
  - no hay frames congelados ni picos atribuibles a una pantalla concreta;
  - el teléfono pequeño es el más lento porque su AVD tiene 1 GB de RAM.
- **Optimizaciones ya aplicadas:**
  - las transiciones son valores inmutables creados una sola vez;
  - `fadeIn` y `fadeOut` animan solo el alpha, en la capa gráfica y sin volver a medir;
  - solo la pantalla actual y la saliente están compuestas.
- **Recomendación:** para una medición representativa, repetirla en un dispositivo físico con una compilación release y las barras de "Profile GPU Rendering". La línea verde marca los 16 ms.

## 6. Evidencias

Los archivos están en [`docs/evidencias/`](evidencias/). Se capturaron en el teléfono mediano en vertical, salvo la 09 y la 10b a 10d (tablet en horizontal) y la 11 (teléfono pequeño en horizontal). Las animaciones se grabaron en MP4 con `adb shell screenrecord`. Cada MP4 tiene su GIF (15 fps, 480 px de ancho, menos de 1 MB), que es el que muestra el README. Se generaron con: `ffmpeg -i 01-fade-in-inicio.mp4 -vf "fps=15,scale=480:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=96[p];[b][p]paletteuse=dither=bayer:bayer_scale=4" 01-fade-in-inicio.gif`.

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
| AnimatedVisibility en la carga inicial y en la navegación | Cumple | `view/home/HomeScreen.kt` → `EntranceBlock` (`AnimatedVisibility` + `MutableTransitionState`, `HomeEntranceEnter`). `navigation/FadeScreenHost.kt` → `FadeScreenHost` (`ScreenEnter`/`ScreenExit`). `motion/MotionTokens.kt` → tokens y transiciones. | `MotionTest` (entrada escalonada y transición Inicio → Pedidos con reloj controlado). `AppNavigationViewModelTest` (la entrada no se repite). | 01, 02, 08 |
| DropdownMenu con navegación e íconos | Cumple | `navigation/PizzeriaTopBar.kt` → `PizzeriaMenu`, `MenuOptionItem`. `navigation/MenuOption.kt` → `menuOptions()`, `currentMenuOption()`. `navigation/ScrollToSectionEffect.kt` → desplazamiento a la sección. | `MenuTest` (8 opciones, opción actual, navegación, Atrás). `MenuOptionsTest` (ids, destinos, secciones, grupos y opción actual). | 03, 04, 10 |
| Progress Indicator con mensajes y manejo de estado asíncrono | Cumple | `state/LoadingState.kt`, `state/ProgressTracker.kt` y `viewmodel/MainViewModel.kt` (`SummaryCardState.Error`). `components/ProgressIndicators.kt` → `ProgressBanner`, `rememberDelayedLoading`. `view/home/HomeScreen.kt` → `SummaryCard` (progreso, error con "Reintentar" y resumen). | `ProgressTrackerTest` (concurrencia, operación repetida). `MainViewModelTest` (carga, fallo → error → reintento). `ProgressTest` (los tres mensajes en la interfaz y el botón deshabilitado). `SummaryRetryTest` (botón "Reintentar"). | 05, 06, 07 |
| Integración coherente | Cumple | `navigation/PizzeriaApp.kt` → los ViewModels (`AppNavigationViewModel` para el destino) como fuente de verdad. La barra, el riel y el menú usan `navigateTo`, y los indicadores se derivan de `AppNavigationViewModel.loadingState`. Todas las duraciones salen de `MotionTokens`. | `PizzeriaAppTest` (registrar un cliente actualiza Inicio). `AppNavigationViewModelTest` (destino y sección sobreviven a la recreación). | 02, 04, 08 |
| Pruebas en varios dispositivos con ajustes documentados | Cumple | Ajustes 1 a 5 de la validación en dispositivos: `navigation/DestinationNavigation.kt`, `orders/OrdersScreen.kt`, `motion/MotionTokens.kt`, `navigation/PizzeriaApp.kt`, `app/src/androidTest/.../SlowLatencyRule.kt`. | 14/14 pruebas instrumentadas en el teléfono pequeño, el mediano y la tablet con `bfe403c` (reportes en `evidencias/reportes/`). | 09, 10b, 10c, 10d, 11 y los reportes, más esta matriz (secciones 3 y 4). Cubre horizontal y modo oscuro en los tres dispositivos. |
| Entrega completa con documentación y capturas | Cumple | `README.md` → "Experiencia de usuario". `docs/TESTING.md` (este documento). `docs/evidencias/`. | `./gradlew test` (191) y `./gradlew assembleDebug` en verde. | 01 a 11 y los reportes, con GIF de las animaciones |

## 8. Independencia de `:data` y `:utils`

Para confirmar que la capa Model no depende de Android ni de `:ui`, se revisa su classpath de ejecución:

```bash
./gradlew :data:dependencies --configuration runtimeClasspath
./gradlew :utils:dependencies --configuration runtimeClasspath
```

- `:data` depende solo de `:utils`, `kotlinx-coroutines-core`, `kotlin-stdlib` y `kotlin-reflect`.
- `:utils` depende solo de `kotlin-stdlib` y `kotlin-reflect`.

Las pruebas de ambos módulos corren en la JVM, sin emulador.

## 9. Arquitectura MVVM: verificación

Resultados de la verificación de la arquitectura MVVM: `./gradlew test` con **199 pruebas, 0 fallos** (`:utils` 25, `:data` 106, `:ui` 68) y `./gradlew :app:connectedDebugAndroidTest` con **37 pruebas, 0 fallos** en `Medium_Phone_API_37.0`. Esas cifras son las de esa verificación; las actuales y las pruebas instrumentadas en `Small_Phone` y `Medium_Tablet` están en "Resultados de la última ejecución". Las rutas son relativas al módulo de cada prueba (`data/src/test/kotlin/cl/duoc/pizzeriaapp/data/`, `ui/src/test/java/cl/duoc/pizzeriaapp/ui/` y `app/src/androidTest/java/cl/duoc/pizzeriaapp/`).

### 9.1 Matriz de escenarios

| Escenario | Capa | Prueba (archivo → test) | Resultado |
|---|---|---|---|
| Registro de cliente con éxito | Model | `repository/inmemory/CustomerRepositoryTest` → `registrar un cliente actualiza el flujo de clientes` | Pasa |
| Validación inválida | Model | `CustomerRepositoryTest` → `datos inválidos de cliente se rechazan con su mensaje`; `OrderRepositoryTest` → `un pedido vacío, con cantidad fuera de rango o de un cliente no registrado se rechaza` | Pasa |
| Duplicado | Model | `CustomerRepositoryTest` → `un cliente duplicado falla y no cambia el flujo`; `ProductRepositoryTest` → `un producto duplicado o con precio inválido se rechaza` | Pasa |
| Stock insuficiente sin efectos secundarios | Model | `OrderRepositoryTest` → `sin stock falla y no se descuenta el inventario ni se crea el pedido` | Pasa |
| Transición de estado inválida | Model | `OrderRepositoryTest` → `un pedido en camino no avanza`; `un pedido inexistente no se puede avanzar` | Pasa |
| Estado compartido entre repositorios | Model | `OrderRepositoryTest` → `los repositorios comparten estado` | Pasa |
| Acceso concurrente | Model | `CustomerRepositoryTest` → `los registros simultáneos no se pierden`; `dos registros en paralelo dejan exactamente dos clientes nuevos` | Pasa |
| Estado inicial | ViewModel | `viewmodel/MainViewModelTest` → `el estado inicial no tiene resumen ni pedidos recientes hasta cargar` | Pasa |
| `Loading` → `Content` | ViewModel | `MainViewModelTest` → `al iniciar pasa de Loading a Content con el resumen derivado` | Pasa |
| `Loading` → `Error` → reintento → `Content` | ViewModel | `MainViewModelTest` → `si la carga falla pasa a Error con el mensaje y el reintento vuelve a Content` | Pasa |
| Eventos emitidos una sola vez | ViewModel | `viewmodel/RegistrationViewModelTest` → `un registro exitoso emite el mensaje una sola vez y limpia el formulario`; `state/ProgressTrackerTest` → `los mensajes se muestran en orden y uno consumido no vuelve` | Pasa |
| Formulario inválido no llama al repositorio | ViewModel | `RegistrationViewModelTest` → `un formulario de cliente invalido no llama al repositorio`; `viewmodel/CatalogViewModelTest` → `un formulario invalido no llama al repositorio` | Pasa |
| Restauración desde `SavedStateHandle` | ViewModel | `viewmodel/AppNavigationViewModelTest` → `restaura el destino guardado`; `un viewModel recreado con el mismo handle conserva el destino` | Pasa |
| Registrar cliente → Inicio (+1 cliente y último cliente) | Integración | `integration/ModelViewModelIntegrationTest` → `registrar un cliente actualiza el resumen de Inicio con el nuevo ultimo cliente` | Pasa |
| Producto nuevo → selector y pedido | Integración | `ModelViewModelIntegrationTest` → `un producto agregado en el catalogo aparece en Pedidos y se puede usar en un pedido` | Pasa |
| Pedido → +1 pedido en Inicio y stock menor | Integración | `ModelViewModelIntegrationTest` → `crear un pedido suma un pedido en Inicio y consume stock del siguiente` | Pasa |
| Sin stock: nada cambia | Integración | `ModelViewModelIntegrationTest` → `sin stock suficiente nada cambia y el stock queda intacto para un pedido menor` | Pasa |
| Avanzar estado → lista e Inicio | Integración | `ModelViewModelIntegrationTest` → `avanzar el estado de un pedido se refleja en Pedidos y en los ultimos pedidos de Inicio` | Pasa |
| Cliente nuevo con pedido de dos productos | Integración | `ModelViewModelIntegrationTest` → `un cliente nuevo puede hacer un pedido con dos productos distintos` | Pasa |
| Variantes de UiState por pantalla | View | `screens/HomeScreenTest`, `CustomersScreenTest`, `ProductsScreenTest`, `OrdersScreenTest`, `ConceptsScreenTest` (22 pruebas: contenido, vacío, error, cargando y eventos) | Pasa (emulador) |
| Punta a punta | View | `EndToEndTest` → `registrarClienteCrearPedidoConDosProductosYVerElResumenActualizado` | Pasa (emulador) |
| ViewModels sin referencias a la UI ni a `InMemory*` | Arquitectura | `integration/ViewModelArchitectureTest` → `ningun archivo de viewmodel importa la UI, Context, R ni una implementacion InMemory` | Pasa |

Nota sobre el inventario: no se expone fuera de `:data`; las pruebas de integración lo verifican por comportamiento (un pedido que consume casi todo un ingrediente hace fallar al siguiente) y el descuento exacto lo mide `OrderRepositoryTest` → `crear un pedido actualiza el flujo y descuenta el inventario`.

### 9.2 Cobertura

Generada con el soporte incluido en Gradle y AGP, sin librerías nuevas:

| Módulo | Comando | Reporte | Líneas cubiertas |
|---|---|---|---|
| `:data` (Kotlin/JVM, JaCoCo) | `./gradlew :data:jacocoTestReport` | `data/build/reports/jacoco/test/html/index.html` | 94,8 % (ramas 85,7 %) |
| `:ui` (`enableUnitTestCoverage`) | `./gradlew :ui:createDebugUnitTestCoverageReport` | `ui/build/reports/coverage/test/debug/index.html` | Paquete `viewmodel`: 88,7 % (ramas 84,1 %); paquete `state`: 96,4 % |

El total de `:ui` es bajo (20 % de instrucciones) porque las pantallas de Compose se prueban en el emulador, y la cobertura medida es solo la de las pruebas JVM. Los Composables no entran en el porcentaje de los ViewModels.

### 9.3 Validación en AVD

1. Enciende un emulador (por ejemplo `Medium_Phone_API_37.0`).
2. Ejecuta las pruebas instrumentadas: `./gradlew connectedDebugAndroidTest`. El reporte queda en `app/build/reports/androidTests/connected/debug/index.html`.
3. Después de las pruebas instrumentadas, instala la app de nuevo antes de los recorridos manuales: `./gradlew installDebug` (así los recorridos parten de la app normal, no de la variante de prueba).
4. Recorridos manuales: **reemplazados** por los pasos A a G de "Pasos manuales en tres dispositivos", que usan la navegación actual (botones de Inicio y Activities), y su resultado real está en "Resultados de los pasos A a G". La lista anterior (Inicio con "Cargando datos...", registro de cliente, pedido con varios productos, Productos, Conceptos y Rotación) quedó obsoleta: la pantalla Conceptos ya no existe, la rotación se recorre en los pasos A a G en vertical y horizontal, y el resto lo cubren `MainViewModelTest`, `RegistrationViewModelTest`, `CatalogViewModelTest` y `EndToEndTest`.

### 9.4 Evidencias

Las capturas de la arquitectura MVVM van en [`docs/evidencias/mvvm/`](evidencias/mvvm/); su lista y los pasos para tomarlas están en el `README.md` de esa carpeta.

## 10. Ajustes finales

Ejecutado en `Medium_Phone_API_37.0`.

| Caso | Resultado | Pruebas |
|---|---|---|
| Guardar dos veces seguidas: cliente, pedido y producto | Sin duplicados: la operación en curso ignora la repetición | `RegistrationViewModelTest`, `ProgressTrackerTest` |
| Guardar dos veces seguidas: promoción | **Fallaba** (no había protección y podía crear dos). Corregido en `PromotionsViewModel` | `DoubleSaveViewModelTest` |
| Recrear la pantalla (como al rotar) durante el registro de un cliente | El guardado termina, con sus datos y una sola vez; no requirió cambios | `SaveDuringRotationTest` |
| Base de datos dañada al abrir | Pantalla de error sin borrar el archivo; restablecer carga los datos iniciales y deja el evento en la actividad. Comprobado además a mano sobrescribiendo la base de una instalación debug | `DatabaseHealthTest`, `DatabaseErrorScreenTest` |
| Capturas en release con `pizzeria_allow_screenshots` en 1 | El ingreso sale en negro | `SecureWindowTest` |

Editar clientes y productos reemplaza el registro por id, así que repetirlo no duplica. La rotación se probó recreando la Activity; no se repitió a mano en tabletas.

