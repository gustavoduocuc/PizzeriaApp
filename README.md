# PizzeriaApp

App Android para gestionar una pizzería: clientes, menú, pedidos con descuentos e IVA, reparto, avisos y un portal para cada cliente. Los datos se guardan en el dispositivo.

El código está en inglés; los comentarios, la documentación y los textos de la app, en español.

## Funciones por rol

| Rol | Qué puede hacer |
|---|---|
| Administrador | Pedidos, clientes, productos y repartidores; asignar entregas; promociones; actividad; avisos |
| Cliente | Ver sus pedidos en curso, historial, promociones vigentes, perfil y avisos |

## Cuentas de demostración

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@pizzeria.cl` | `Admin#2026` |
| Cliente | `marta@mail.com` | `Cliente#2026` |

Acceso, sesiones y recuperación de contraseña: [`docs/seguridad.md`](docs/seguridad.md).

## Instalación del APK

```bash
./gradlew assembleRelease                      # app/build/outputs/apk/release/app-release.apk
adb install -r app/build/outputs/apk/release/app-release.apk
scripts/demo-reset.sh                          # reinstala, borra datos y activa los tiempos de demostración
```

### Grabar la demostración en video

Las pantallas con contraseñas (ingreso, recuperación y cambio) usan `FLAG_SECURE`: en una grabación salen en negro. En el build release esto no se puede desactivar. Si el video debe mostrarlas, grábalo con el build debug:

```bash
./gradlew assembleDebug
scripts/demo-reset.sh --debug                  # instala el debug, borra datos y permite capturar las pantallas
adb shell settings delete global pizzeria_allow_screenshots   # al terminar
```

El build debug agrega una latencia simulada, por lo que se ven los indicadores de progreso. Para que el video se vea fluido, abre el emulador con GPU por hardware (`emulator -avd <nombre> -gpu host`).

La firma se lee de `keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`), que no se versiona. Sin ese archivo el release sale sin firmar.

## Arquitectura

![Módulos y sus dependencias](docs/diagramas/modulos.svg)

Arquitectura hexagonal con MVVM.

| Módulo | Contenido |
|---|---|
| `:app` | Activities y componentes de plataforma (servicio, provider, receivers, WorkManager) |
| `:ui` | Pantallas Compose y ViewModels |
| `:data` | Dominio en Kotlin puro: modelos, reglas y puertos |
| `:persistence` | Adaptadores Room y DataStore |
| `:utils` | Validaciones, formato y `OperationResult` |
| `:baselineprofile` | Genera el Baseline Profile de `:app`; no va en el APK |

## Cómo compilar y probar

Requiere Android Studio con JDK 17 o superior y el SDK 37.

```bash
./gradlew test assembleDebug                   # pruebas JVM y APK debug
scripts/itest.sh app                           # pruebas instrumentadas (con un emulador abierto)
scripts/itest.sh persistence
scripts/smoke-release.sh                       # recorrido de humo sobre el release
```

## Funciones

### Gestión de datos

| Entidad | Crear | Consultar | Modificar | Eliminar | Reglas |
|---|---|---|---|---|---|
| Pedidos | Cliente, tamaños, extras, cantidades y entrega | Búsqueda, filtros por estado y fecha, orden y agrupación | Solo En preparación; avance de estado | Con confirmación y "Deshacer" | Solo el administrador elimina; el precio cobrado no cambia si cambia el menú |
| Clientes | Formulario de registro | Búsqueda, filtros y orden | Datos, pizza favorita y promociones | Con confirmación | No se elimina con pedidos activos; con historial queda inactivo |
| Menú | Formulario | Pestañas por categoría | Nombre, precio y disponibilidad | Con confirmación | Un producto usado en pedidos queda no disponible |
| Repartidores | Datos iniciales | Lista con su pedido | Activar o desactivar | No | No se desactiva mientras lleva un pedido |

Cada alta, cambio y eliminación queda registrada como evento.

### Entregas

Un pedido Listo con entrega a domicilio se asigna a mano ("Asignar repartidor") o solo (menor carga y, a igual carga, el más cercano). La pantalla de repartidores muestra las entregas en vivo con tiempo estimado (10 min; 1 min con tiempos de demostración, que además entregan solos).

```mermaid
sequenceDiagram
  participant A as Administrador
  participant R as Repositorio (Room)
  participant S as OrderTrackingService
  A->>R: asignar repartidor
  R-->>A: pedido En camino + evento
  R-->>S: cambio de estado
  S-->>A: aviso "va en camino"
  Note over A: el panel calcula el avance desde la salida
  A->>R: confirmar entrega
  R-->>S: pedido Entregado
```

### Registro de actividad

Menú ⋮ › Actividad (o "Ver actividad" en Inicio): eventos agrupados por día, con filtros por severidad, fecha, actor, entidad, tipo y texto, resolución de alertas y exportación a CSV.

```mermaid
flowchart LR
  Acceso --> E[(Eventos)]
  Pedidos --> E
  Clientes --> E
  Menú --> E
  Repartidores --> E
  E --> Actividad
  E --> L[Línea de tiempo del pedido]
  E --> H[Resumen del día]
```

### Avisos y promociones

La campana de la barra superior abre la bandeja, con filtro por canal y preferencias. El administrador gestiona promociones desde el menú ⋮. Reglas: [`docs/notificaciones.md`](docs/notificaciones.md).

### Portal del cliente

Cada cliente ve solo lo suyo: pedidos en curso con su avance, historial, promociones vigentes y perfil.

```mermaid
flowchart LR
  L[Inicio de sesión] -->|Administrador| I[Inicio]
  I --> P[Pedidos] & C[Clientes] & M[Productos] & R[Repartidores]
  I -->|menú| A[Actividad] & Pr[Promociones]
  L -->|Cliente| Po[Portal]
  Po --> MP[Mis pedidos] & H[Historial] & Pm[Promociones] & Pf[Perfil]
  MP & H --> D[Detalle del pedido]
```

## Experiencia de usuario

| Layout | Dónde |
|---|---|
| `Column`, `Row`, `Box` | Formularios, tarjetas y superposición del progreso |
| `LazyColumn` | Pedidos, clientes, actividad, avisos |
| `LazyVerticalGrid` | Productos |
| `FlowRow` | Chips de filtros |
| `Scaffold` | Armazón de cada pantalla |
| `ConstraintLayout` | Encabezado del detalle del pedido |

| Animación | Dónde y por qué |
|---|---|
| Fade de contenido y entre pantallas | Cambios sin saltos |
| `Crossfade` | Pasos de recuperación |
| `AnimatedContent` | Cambio de estado del pedido |
| `animateItem` | Filtrar, ordenar y eliminar en listas |
| `animateContentSize` y `animateFloatAsState` | Tarjetas y avance del ETA |
| Sacudida | Error al ingresar |

Todas duran menos de 400 ms y respetan la escala de animación del sistema (en 0 son instantáneas). La app usa la paleta de la marca, sin color dinámico. Errores: [`docs/manejo-de-errores.md`](docs/manejo-de-errores.md). Rendimiento: [`docs/rendimiento.md`](docs/rendimiento.md).

## Evidencias

<table>
<tr><td align="center"><img src="docs/evidencias/v2/01-login.png" width="180"><br>Inicio de sesión</td><td align="center"><img src="docs/evidencias/v2/02-login-error-y-bloqueo.png" width="180"><br>Error y bloqueo</td><td align="center"><img src="docs/evidencias/v2/03-recuperacion-codigo.png" width="180"><br>Código de recuperación</td><td align="center"><img src="docs/evidencias/v2/04-recuperacion-nueva-contrasena.png" width="180"><br>Nueva contraseña</td></tr>
<tr><td align="center"><img src="docs/evidencias/v2/05-cambio-de-contrasena.png" width="180"><br>Cambio de contraseña</td><td align="center"><img src="docs/evidencias/v2/06-inicio-admin.png" width="180"><br>Inicio del administrador</td><td align="center"><img src="docs/evidencias/v2/07-nuevo-pedido-detalle.png" width="180"><br>Nuevo pedido</td><td align="center"><img src="docs/evidencias/v2/08-pedidos-filtros-orden.png" width="180"><br>Filtros y orden</td></tr>
<tr><td align="center"><img src="docs/evidencias/v2/09-eliminar-deshacer.png" width="180"><br>Eliminar y deshacer</td><td align="center"><img src="docs/evidencias/v2/10-clientes-crud.png" width="180"><br>Clientes</td><td align="center"><img src="docs/evidencias/v2/11-menu-categorias.png" width="180"><br>Menú</td><td align="center"><img src="docs/evidencias/v2/13-asignar-repartidor.png" width="180"><br>Asignar repartidor</td></tr>
<tr><td align="center"><img src="docs/evidencias/v2/14-panel-entregas-en-vivo.png" width="180"><br>Entregas en vivo</td><td align="center"><img src="docs/evidencias/v2/16-actividad-filtros.png" width="180"><br>Actividad</td><td align="center"><img src="docs/evidencias/v2/17-linea-de-tiempo.png" width="180"><br>Línea de tiempo</td><td align="center"><img src="docs/evidencias/v2/18-notificacion-por-llegar.png" width="180"><br>Pedido por llegar</td></tr>
<tr><td align="center"><img src="docs/evidencias/v2/19-alerta-demora.png" width="180"><br>Alerta de demora</td><td align="center"><img src="docs/evidencias/v2/20-bandeja-notificaciones.png" width="180"><br>Bandeja</td><td align="center"><img src="docs/evidencias/v2/21-promocion-publicada.png" width="180"><br>Promoción publicada</td><td align="center"><img src="docs/evidencias/v2/22-portal-mis-pedidos.png" width="180"><br>Portal: mis pedidos</td></tr>
<tr><td align="center"><img src="docs/evidencias/v2/23-portal-historial.png" width="180"><br>Portal: historial</td><td align="center"><img src="docs/evidencias/v2/24-error-eliminar-cliente.png" width="180"><br>Error: cliente con pedidos activos</td><td align="center"><img src="docs/evidencias/v2/25-modo-oscuro.png" width="180"><br>Modo oscuro</td><td align="center"><img src="docs/evidencias/v2/26-tablet.png" width="180"><br>Tablet</td></tr>
</table>

Prueba de estrés: [`monkey.txt`](docs/evidencias/v2/monkey.txt).

## Documentación detallada

| Documento | Contenido |
|---|---|
| [Arquitectura](docs/arquitectura.md) | Capas, estados del pedido, modelo de datos y patrones |
| [Seguridad](docs/seguridad.md) | Acceso, sesiones, recuperación y permisos |
| [Notificaciones](docs/notificaciones.md) | Reglas y flujo de avisos |
| [Manejo de errores](docs/manejo-de-errores.md) | Errores, mensajes y recuperación |
| [Rendimiento](docs/rendimiento.md) | Mediciones y optimizaciones |
| [Pruebas](docs/TESTING.md) | Casos, dispositivos y resultados |
| [Historial](docs/historial.md) | Documentación de etapas anteriores |

## Limitaciones

- No hay servidor: los datos viven en el dispositivo y las cuentas de cliente vienen de los datos de ejemplo.
- Sin rol de repartidor ni gestión de usuarios: el administrador coordina las entregas.
- El descuento de una promoción es informativo y no modifica el total del pedido.
- Si la base de datos no se puede abrir al arrancar, solo se puede reintentar o restablecer los datos (no hay copia de seguridad).
- Sin Macrobenchmark; el rendimiento solo se midió en emulador y los filtros se resuelven en memoria.
