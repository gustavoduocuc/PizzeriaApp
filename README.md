# PizzeriaApp

PizzeriaApp es una app Android para gestionar los pedidos de una pizzería. Permite registrar clientes, agregar productos al menú y armar pedidos con varios productos. La app calcula descuentos e IVA, controla el inventario de ingredientes y asigna el repartidor disponible más cercano. La pantalla de inicio muestra un resumen que se actualiza solo a medida que cambian los datos.

Las reglas de negocio vienen de un proyecto anterior, `pizza-order-management`, una versión de consola de la misma pizzería que sirvió de referencia.

El código está en inglés; los comentarios, la documentación y los textos de la app, en español.

## Cuentas de demostración

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@pizzeria.cl` | `Admin#2026` |
| Cliente | `marta@mail.com` | `Cliente#2026` |

Acceso, sesiones y recuperación de contraseña: [`docs/seguridad.md`](docs/seguridad.md).

## Gestión de datos

| Entidad | Crear | Consultar | Modificar | Eliminar | Reglas |
|---|---|---|---|---|---|
| Pedidos | Cliente, tamaños, extras, cantidades y entrega | Búsqueda, filtros por estado y fecha, orden y agrupación | Solo En preparación; avance de estado | Con confirmación y "Deshacer" | Solo el administrador elimina; el precio cobrado no cambia si cambia el menú |
| Clientes | Formulario de registro | Búsqueda, filtros y orden | Datos, pizza favorita y promociones | Con confirmación | No se elimina con pedidos activos; con historial queda inactivo |
| Menú | Formulario | Pestañas por categoría | Nombre, precio y disponibilidad | Con confirmación | Un producto usado en pedidos queda no disponible |
| Repartidores | Datos iniciales | Lista con su pedido | Activar o desactivar | No | No se desactiva mientras lleva un pedido |

Cada alta, cambio y eliminación queda registrada como evento.

## Entregas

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

## Registro de actividad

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

## Avisos y promociones

La campana de la barra superior abre la bandeja, con filtro por canal y preferencias. El administrador gestiona promociones desde el menú ⋮. Reglas: [`docs/notificaciones.md`](docs/notificaciones.md).

## Portal del cliente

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

## 1. Requisitos

| Requisito | Versión usada |
|---|---|
| Android Studio | build `AI-262.10968.63`, con su JDK incluido (JBR 25) |
| Android SDK | Platform `android-37.0`, Build Tools 36.0.0 |
| AVD | `Medium_Phone_API_37.0`: Medium Phone, API 37, imagen `google_apis_playstore` arm64-v8a. Para la validación de UX también se usaron `Small_Phone` (API 37) y `Medium_Tablet` (API 36); ver [`docs/TESTING.md`](docs/TESTING.md). |
| Gradle / AGP | 9.6.0 (wrapper) / 9.5.1 |
| Kotlin | 2.2.10 (Kotlin integrado de AGP en los módulos Android y plugin `org.jetbrains.kotlin.jvm` en los módulos JVM) |
| `minSdk` / `targetSdk` / `compileSdk` | 26 / 37 / 37 |
| Java | 11 (`:app` y `:ui` con `JavaVersion.VERSION_11`; `:data` y `:utils` con `jvmToolchain(11)`) |

Si compilas por terminal y `java` no está en el `PATH`, usa el JDK de Android Studio:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```

La primera vez, Gradle descarga un JDK 11 para `:data` y `:utils` mediante el resolver de foojay declarado en `settings.gradle.kts`.

## 2. Arquitectura modular

![Módulos :app, :ui, :data y :utils y sus dependencias](docs/diagramas/modulos.svg)

Las dependencias van en un solo sentido. `:utils` no depende de ningún módulo, y ni `:data` ni `:utils` dependen de Android, así que se compilan y prueban como librerías JVM. `:persistence` (Android, con Room) implementa los puertos de `:data` y `:app` lo conecta a `AppContainer`; el detalle de capas, el diagrama y el modelo de datos están en [`docs/arquitectura.md`](docs/arquitectura.md).

- **`:data` → `:utils` es `api`** porque la API pública de `:data` expone tipos de `:utils`: el repositorio retorna `OperationResult`. Quien usa `:data` puede ver esos tipos sin declarar `:utils` aparte.
- **`:ui` declara `:utils` de forma explícita**, aunque ya le llega por `:data`, porque lo usa directamente (validaciones de formularios y formato de montos).

### Qué contiene cada módulo

**`:utils`**: lo que no conoce el negocio de la pizzería y podría usarse en otra app. Paquete `cl.duoc.pizzeriaapp.utils`, en `utils/src/main/kotlin`.

| Archivo | Contenido |
|---|---|
| `validation/Validations.kt` | `isValidEmail`, `formatPhone`, `isValidQuantity`, `isNotBlankText`, `parsePositiveNumber`, `parseIsoDate`, `isWithinRange` |
| `validation/ValidationConstants.kt` | Expresiones regulares, `QUANTITY_RANGE`, valores por defecto y mensajes de validación |
| `format/Formatting.kt` | `formatAmount` y `normalizeText` |
| `format/Csv.kt` | `toCsv`: convierte filas a texto CSV, con escape de comas, comillas y saltos de línea |
| `result/OperationResult.kt` | `OperationResult` (`Success` / `Failure`) y `runOperation` |
| `reflection/ClassInspector.kt` | `describeClassStructure` para cualquier clase |

**`:data`**: las reglas del negocio. Las validaciones de dominio (reglas de `Order.plus`, stock, transiciones de estado) viven aquí y usan `:utils`. Paquete `cl.duoc.pizzeriaapp.data`, en `data/src/main/kotlin`.

| Paquete | Contenido |
|---|---|
| `annotations` | `@Promotional` |
| `model` | `User`, `Customer`, `DeliveryPerson`, `Product` y sus subclases, `ProductCategory`, `Order`, `OrderStatus` (En preparación → Listo → En camino → Entregado; en retiro Listo → Entregado; Cancelado desde En preparación o Listo), `PizzaSize`, `OrderItem`, `DeliveryPreference`, `CustomerPreferences`, `Role`, `UserAccount`, `ActivityEvent`, `AppNotification` y `Promotion` |
| `service` | La máquina de estados del pedido (`OrderTransitions`), constantes de negocio, cálculos (`calculateOrderTotals`), periodo de promoción, inventario, promociones por anotación, registros sin duplicados, `OrderIdGenerator`, operaciones de pedido, texto para compartir y enlace de un pedido, qué notificación corresponde a un cambio de estado (`notificationFor`), detección de cambios de estado y seguimiento (`OrderStatusWatcher`) e inspección de las clases del dominio |
| `cart` | `Cart` y `CartLine`: carrito inmutable de un pedido |
| `repository` | Puertos: `CustomerRepository`, `ProductRepository` (con `ProductListing`), `OrderRepository`, `DeliveryRepository` (con `DeliveryStatus`), `DataInitializer`, `UserRepository`, `DeliveryPersonRepository`, `ActivityEventRepository`, `NotificationRepository`, `PromotionRepository`, `Clock` y `EventRecorder`; `AppRepositories` los agrupa. También `PizzeriaSummary` (con `buildSummary`) y `OrderSnapshot` |
| `repository/inmemory` | Implementaciones `InMemory*` de los puertos originales y `createInMemoryRepositories`; ahora solo son dobles de prueba |
| `store` | `PizzeriaStore`, la lista en memoria que usan esos dobles, y `SimulatedLatency` |
| `security` | `PasswordHasher` y `Pbkdf2PasswordHasher` (PBKDF2-HMAC-SHA256 con sal) |
| `report` | Reportes como datos (`ReportSection`) y el resumen integrado |
| `sample` | Datos de ejemplo: menú, inventario, repartidores, clientes y pedidos precargados |

**`:persistence`**: los adaptadores de datos. Una librería Android con Room (KSP). Paquete `cl.duoc.pizzeriaapp.persistence`: `PizzeriaDatabase` (versión 1, esquema exportado a `persistence/schemas`), `entity` (tablas y conversores), `dao` (consultas con `Flow`), `mapping` (entidad ↔ modelo de `:data`) y `repository` (los `Room*Repository` y el cargador de datos iniciales). `RoomRepositories.create` arma todos los repositorios sobre una base.

**`:ui`**: la presentación con Jetpack Compose. Paquete `cl.duoc.pizzeriaapp.ui`, en `ui/src/main/java`, con sus textos en `ui/src/main/res/values/strings.xml` y los íconos de la barra en `res/drawable`.

| Paquete | Contenido |
|---|---|
| `navigation` | `PizzeriaScreenScaffold` (armazón común de cada pantalla: barra superior con flecha atrás, `SnackbarHost`, banner de progreso y ancho máximo de 840 dp), `AppDestination` (las 5 pantallas), `PizzeriaTopBar` y `PizzeriaMenu` (barra superior con el menú desplegable), `MenuOption` (las 7 opciones), `SectionRequest` y `ScrollToSectionEffect` (desplazamiento a la sección pedida) |
| `motion` | `MotionTokens.kt`: duraciones (`SHORT`, `MEDIUM`), curva y transiciones reutilizables |
| `viewmodel` | Un ViewModel por pantalla, cada uno con su `Factory`: `MainViewModel`, `RegistrationViewModel`, `CatalogViewModel` y `AppShellViewModel` (más los presentadores internos de los formularios) |
| `container` | `AppContainer` (inyección manual: repositorios, `ProgressTracker` y `UserMessages`), `RepositoriesFactory` y `AppContainerProvider`, que implementa `PizzeriaApplication` en `:app` |
| `state` | Estados de UI inmutables (`HomeUiState`, `CustomerFormUiState`, `ProductFormUiState`, `OrderFormUiState`), `LoadingState` / `LoadingOperation`, `UiMessage` semántico, `ProgressTracker` y `UserMessages` |
| `view` | `UiTexts.kt`: traduce `LoadingOperation` y `UiMessage` a textos de `strings.xml` |
| `view/<pantalla>` | `home`, `customers`, `products`, `orders`, `delivery` y `orderdetail`: cada una con un `XxxRoute` (obtiene el ViewModel, observa sus LiveData y conecta los eventos) y un `XxxScreen` sin estado de negocio (solo UiState y lambdas, con su `@Preview`) |
| `components` | `ValidatedTextField`, `SectionCard` y `OptionSelector` |

**`:app`**: las Activities y el punto de entrada. Cada pantalla es una Activity que solo aplica el tema `PizzeriaAppTheme` (`ui/theme`) y aloja su Route de `:ui`: `MainActivity` (Inicio, la de lanzamiento), `OrdersActivity`, `CustomersActivity`, `ProductsActivity`, `DeliveryActivity` y `OrderDetailActivity`. `AppIntents` construye los Intents explícitos entre ellas y define los extras; el manifiesto declara a Inicio como Activity padre de las demás (`parentActivityName`), y el tema define el Fade entre Activities. También contiene los íconos y `app_name`.

Además aloja los componentes de plataforma, que usan los repositorios de `:data` (por eso `:app` depende de `:data`, `:utils` y `:persistence`):

| Paquete | Contenido |
|---|---|
| `notification` | `NotificationHelper`: canales "Estado de pedidos" y "Sincronización", notificaciones y `PendingIntent` que abre el detalle |
| `service` | `OrderTrackingService`: seguimiento de pedidos en camino en primer plano |
| `provider` | `OrdersProvider` (solo lectura), `OrdersContract` y `exportOrdersCsv` |
| `receiver` | `WifiSyncReceiver` (dinámico), `OrderEventsReceiver` (estático) y `OrderEvents` (contrato del broadcast propio) |

### Datos persistentes

Los datos se guardan en una base Room (`pizzeria.db`, en el almacenamiento privado de la app) y sobreviven a cerrar la app y a reiniciarla.

- **Primer inicio:** `DataInitializer.loadInitialData()` carga el menú, el inventario, los 3 repartidores, los clientes, los 3 pedidos de ejemplo y las cuentas de demostración, con sus contraseñas ya hasheadas (PBKDF2, nunca en texto plano). Las veces siguientes no hace nada y no pisa lo que el usuario cambió.
- **Escrituras:** crear un pedido guarda el pedido, sus líneas y el descuento del inventario en una sola transacción; avanzar, cancelar o entregar también cambian el pedido y la disponibilidad del repartidor juntos.
- **Restricciones:** teléfono y correo de un cliente son únicos (sin distinguir mayúsculas en el correo); no se borra un cliente con pedidos ni un producto usado en un pedido.
- **Actividad:** crear, avanzar, cancelar y entregar un pedido quedan registrados como eventos.
- **Componentes de plataforma:** `OrdersProvider`, `OrderTrackingService` y los receivers leen los mismos repositorios, así que ahora ven los pedidos aunque el proceso haya reiniciado.
- **Esquema:** versión 1, exportado a `persistence/schemas`. Si una etapa lo cambia, se sube la versión con una `AutoMigration` y su prueba.

El modelo de datos completo (ERD) está en [`docs/arquitectura.md`](docs/arquitectura.md).

## 3. `settings.gradle.kts` y dependencias principales

```kotlin
rootProject.name = "PizzeriaApp"
include(":app")
include(":ui")
include(":data")
include(":utils")
include(":persistence")
```

Todas las versiones están en `gradle/libs.versions.toml`.

| Dependencia | Versión | Módulo | Para qué |
|---|---|---|---|
| Compose BOM | 2026.09.00 (Compose 1.12.1) | `:ui`, `:app` | Fija la versión de todas las librerías de Compose |
| `androidx.compose.ui:ui`, `ui-graphics`, `ui-tooling-preview` | BOM | `:ui`, `:app` | Base de Compose y `@Preview` |
| `androidx.compose.material3:material3` | BOM (1.4.0) | `:ui`, `:app` | Componentes Material 3: `Scaffold`, `NavigationBar`, tarjetas, campos |
| `androidx.compose.runtime:runtime-livedata` | BOM | `:ui` | `observeAsState` para observar LiveData desde Compose |
| `lifecycle-viewmodel-ktx` | 2.11.1 | `:ui` | `ViewModel` y `viewModelScope` |
| `lifecycle-livedata-ktx` | 2.11.1 | `:ui` | `LiveData` y `MutableLiveData` |
| `lifecycle-viewmodel-compose` | 2.11.1 | `:ui` | `viewModel()` dentro de un composable |
| `lifecycle-runtime-ktx` | 2.11.1 | `:app` | Ciclo de vida de la Activity |
| `activity-compose` | 1.8.0 | `:app` | `setContent` en `MainActivity` |
| `kotlinx-coroutines-core` | 1.10.2 | `:data` (`api`) | `suspend`, `withContext`, `Mutex` y `CoroutineDispatcher` en el repositorio |
| `kotlinx-coroutines-android` | 1.10.2 | `:ui` | `Dispatchers.Main` para `viewModelScope` |
| `kotlin-reflect` | 2.2.10 (misma versión que Kotlin) | `:utils`, `:data` | Leer `@Promotional` e inspeccionar clases |
| `androidx.room:room-runtime`, `room-ktx`, `room-compiler` | 2.8.5 | `:persistence` | Base de datos local con `Flow`, transacciones e índices; el compilador va con KSP |
| KSP (`com.google.devtools.ksp`) | 2.3.15 | `:persistence` | Genera el código de Room (se usa en lugar de kapt) |
| `junit` | 4.13.2 | pruebas JVM | Pruebas unitarias |
| `kotlinx-coroutines-test` | 1.10.2 | pruebas de `:data` y `:ui` | `runTest`, `StandardTestDispatcher` y `Dispatchers.setMain` |
| `androidx.arch.core:core-testing` | 2.2.0 | pruebas de `:ui` | `InstantTaskExecutorRule` para LiveData en pruebas JVM |
| `ui-test-junit4`, `espresso-core` 3.7.0, `androidx.test.ext:junit` 1.3.0 | BOM y fijas | pruebas instrumentadas | Pruebas de UI en el emulador |

### Por qué cambiaron algunas versiones

- **lifecycle: de 2.6.1 a 2.11.1.** Es la última versión estable y requiere Kotlin 2.1.20 o superior. Antes ya se resolvía la 2.9.4 de forma transitiva; con una sola versión declarada se evita mezclar artefactos de lifecycle.
- **Compose BOM: de 2026.02.01 a 2026.09.00.** Lifecycle 2.11.1 exige `compose.runtime` 1.11, pero el BOM anterior fijaba `ui` y `foundation` en 1.10.4, lo que dejaba versiones de Compose mezcladas. El 2026.09.00 alinea todo en 1.12.1 y es el BOM más reciente compatible con Kotlin 2.2.10; el siguiente (Compose 1.13) requiere `kotlin-stdlib` 2.2.20.
- **Coroutines 1.10.2 y no 1.11.0.** La 1.11.0 requiere `kotlin-stdlib` 2.2.20, más nuevo que el compilador del proyecto.
- **Espresso 3.7.0 y `androidx.test.ext:junit` 1.3.0.** Las versiones de la plantilla (3.5.1 y 1.1.5) fallan en API 35 o superior.

## 4. Arquitectura MVVM

La app sigue Model–View–ViewModel con dependencias en una sola dirección: la vista conoce al ViewModel, el ViewModel conoce las interfaces del Model, y el Model no conoce a nadie de arriba.

### Capas

![Capas MVVM: View, ViewModel y Model, con el AppContainer](docs/diagramas/capas-mvvm.svg)

### Flujo de un caso: registrar un cliente y ver el resumen actualizado

![Flujo de registrar un cliente: vista, ViewModel, repositorio y resumen de Inicio](docs/diagramas/flujo-registrar-cliente.svg)

Cada acción corre en `viewModelScope` y el repositorio ejecuta la operación en su dispatcher dentro de un `Mutex`, de modo que operaciones simultáneas no pierden datos. Los repositorios retornan `OperationResult` en lugar de lanzar excepciones. No hay recargas manuales: todo lo que cambia en el almacén llega a la pantalla por los `Flow`.

### Componentes

| Componente | Capa MVVM | Responsabilidad |
|---|---|---|
| `XxxScreen` (`ui/view/<pantalla>`) | View | Mostrar un UiState y emitir eventos con lambdas; solo estado visual (menú, scroll, animaciones) |
| `XxxRoute` | View | Observar los LiveData del ViewModel y conectar los eventos a la Screen |
| `PizzeriaScreenScaffold` | View | Armazón de cada pantalla: barra superior con flecha atrás, Snackbar, banner de progreso y ancho máximo |
| `UiTexts.kt` | View | Traducir `UiMessage` y `LoadingOperation` a textos de `strings.xml` |
| `MainViewModel` | ViewModel | Resumen de Inicio y últimos pedidos, derivados de los flujos |
| `RegistrationViewModel` | ViewModel | Formularios de registro de Cliente y Pedido, carrito, avance de estado y cancelación |
| `OrderDetailViewModel` | ViewModel | Detalle de un pedido: cargando, encontrado o "no encontrado" (espera la carga inicial) |
| `DeliveryViewModel` | ViewModel | Repartidores y confirmación de la entrega de su pedido |
| `CatalogViewModel` | ViewModel | Consulta y alta de Productos |
| `AppShellViewModel` | ViewModel | Animación de entrada (restaurable), progreso, mensajes y carga de datos de las pantallas que no son Inicio |
| `*UiState`, `UiMessage`, `LoadingOperation` | ViewModel | Estado inmutable y eventos semánticos, sin textos ni recursos |
| `ProgressTracker`, `UserMessages` | ViewModel | Operaciones en curso y cola de mensajes de una sola vez |
| `AppContainer` | Composición | Crea los repositorios (con la fábrica que le da `:app`) y los servicios; los ViewModels reciben sus interfaces |
| `CustomerRepository`, `ProductRepository`, `OrderRepository`, `DeliveryRepository`, `DataInitializer` | Model | Contratos de acceso a los datos, con `Flow` |
| `Room*Repository` | Model | Implementación sobre Room, con transacciones y la latencia simulada solo en debug |
| `InMemory*` y `PizzeriaStore` | Model | Dobles de prueba sobre una lista en memoria, con `Mutex` y latencia simulada |
| `model`, `service`, `cart`, `:utils` | Model | Reglas del negocio puras: precios, promociones, inventario, validación |

### Paquetes por capa

| Paquete | Capa | Qué hay |
|---|---|---|
| `ui/view/<pantalla>` | View | `XxxRoute` y `XxxScreen` de `home`, `customers`, `products`, `orders`, `delivery` y `orderdetail` |
| `ui/navigation`, `ui/components`, `ui/motion`, `ui/theme` | View | Armazón de pantalla y barra superior, componentes reutilizables, tokens de movimiento y tema |
| `ui/viewmodel` | ViewModel | Los cinco ViewModels y los presentadores de formularios |
| `ui/state` | ViewModel | UiStates, `UiMessage`, `LoadingOperation`, `ProgressTracker` y `UserMessages` |
| `ui/container` | Composición | `AppContainer` y `AppContainerProvider` |
| `data/repository` | Model | Interfaces de repositorio y modelos de lectura (`OrderSnapshot`, `PizzeriaSummary`) |
| `data/repository/inmemory` | Model | Dobles de prueba en memoria y `createInMemoryRepositories` |
| `persistence/*` | Model | Base Room, DAOs, entidades y los repositorios que implementan los puertos de `:data` |
| `data/store` | Model | `PizzeriaStore` y `SimulatedLatency` |
| `data/model`, `data/service`, `data/cart` | Model | Entidades y reglas del negocio |
| `utils` | Model | Validación, formato, `OperationResult` y reflexión |
| `app` | Entrada | Las 6 Activities, `AppIntents` y `PizzeriaApplication` (contiene el `AppContainer`) |

### Equivalencia de nombres de los ViewModels

| ViewModel | Equivale a | Responsabilidad |
|---|---|---|
| `MainViewModel` | pantalla principal | Resumen de Inicio y últimos pedidos |
| `RegistrationViewModel` | `RegistroViewModel` | Formularios de registro de Cliente y Pedido |
| `CatalogViewModel` | `ConsultaViewModel` | Consulta y gestión de Productos |
| `AppShellViewModel` | armazón de pantalla | Progreso global, mensajes, animación de entrada y carga inicial |

### Principios aplicados

| Principio | Dónde se aplica (archivo → clase) |
|---|---|
| **S**: una responsabilidad | Un ViewModel por pantalla (`ui/viewmodel/MainViewModel.kt`, `RegistrationViewModel.kt`, `CatalogViewModel.kt`) y un repositorio por entidad (`data/repository/inmemory/InMemoryCustomerRepository.kt`, `InMemoryProductRepository.kt`, `InMemoryOrderRepository.kt`) |
| **O**: abierto a extensión | `InMemoryProductRepository.createProduct` crea el producto según su `ProductCategory`; una categoría nueva se agrega como subclase de `Product` sin tocar el resto de los repositorios ni los ViewModels |
| **L**: sustitución | `Pizza`, `Beverage`, `Combo` y `ExtraIngredient` (`data/model/`) funcionan donde se espera un `Product`: el carrito, `calculateOrderTotals` y los pedidos los tratan igual |
| **I**: interfaces pequeñas | Tres interfaces de repositorio (`CustomerRepository`, `ProductRepository`, `OrderRepository`) y `DataInitializer`, en lugar de una sola con todas las operaciones |
| **D**: depender de abstracciones | Los ViewModels reciben interfaces por constructor; `ui/container/AppContainer.kt` es el único lugar que conoce las implementaciones. `ViewModelArchitectureTest` lo verifica |
| **KISS** | Los datos viven en una base Room local y la inyección es manual (`AppContainer`), sin frameworks de inyección |
| **DRY** | Las reglas de precio están solo en `data/service/Calculations.kt` (`calculateOrderTotals`); las vistas y los ViewModels no las repiten. Las validaciones viven en `:utils/validation` |

### Lo que se evitó a propósito

- **Hilt o Koin:** con cuatro dependencias, `AppContainer` basta y se entiende de un vistazo.
- **Casos de uso (interactors):** cada acción es una sola llamada a un repositorio; una capa más solo reenviaría la llamada.
- **Librería de navegación:** no se usa; cada pantalla es una Activity y se navega con Intents explícitos (`AppIntents`). El Fade entre Activities lo define el tema (`windowAnimationStyle`).

## 5. Cómo ejecutar en el emulador

1. Abre la carpeta `PizzeriaApp` en Android Studio (`File > Open...`) y espera a que termine la sincronización de Gradle.
2. En `Device Manager`, inicia un AVD con API 26 o superior. Se probó con `Medium_Phone_API_37.0`.
3. Elige la configuración `app` y pulsa `Run`.

Por terminal, con el emulador encendido:

```bash
./gradlew installDebug
adb shell am start -n cl.duoc.pizzeriaapp/.MainActivity
```

## 6. Cómo correr las pruebas

| Comando | Qué ejecuta |
|---|---|
| `./gradlew test` | Todas las pruebas unitarias JVM: 270 |
| `./gradlew :utils:test` | 29 pruebas de `:utils` |
| `./gradlew :data:test` | 157 pruebas de `:data` |
| `./gradlew :ui:testDebugUnitTest` | 78 pruebas de `:ui` |
| `./gradlew :app:testDebugUnitTest` | 6 pruebas de `:app` (decisiones puras del aviso de Wi-Fi y del permiso de notificaciones) |
| `./gradlew connectedDebugAndroidTest` | 101 pruebas de UI (36 de flujo y de Activities, 19 de componentes —provider, servicio, receivers y notificaciones—, 8 de intents y de integración y 38 de pantallas y adaptabilidad) en `app/src/androidTest`; requiere un emulador o dispositivo encendido |
| `./gradlew :persistence:connectedDebugAndroidTest` | 37 pruebas de la base Room (DAOs, restricciones, índices, repositorios y persistencia al reabrir); requiere un emulador |
| `scripts/verify-persistence.sh` | Crea un pedido, fuerza el cierre del proceso (`am force-stop`) y comprueba que el pedido sigue en la base |
| `./gradlew assembleDebug` | Compila el APK de debug |
| `./gradlew :data:jacocoTestReport` | Cobertura de `:data` (`data/build/reports/jacoco/test/html/index.html`) |
| `./gradlew :ui:createDebugUnitTestCoverageReport` | Cobertura de `:ui` (`ui/build/reports/coverage/test/debug/index.html`) |

| Módulo | Clase de prueba | Cubre |
|---|---|---|
| `:utils` | `InputValidationTest` | Correo, teléfono, cantidad, texto obligatorio, número positivo, fecha y rangos |
| `:utils` | `OperationResultTest` | Conversión de cada tipo de error en un mensaje en español |
| `:utils` | `ClassInspectorTest`, `FormattingTest` | Inspector con una clase propia; formato de montos y textos |
| `:data` | `CustomerRepositoryTest`, `ProductRepositoryTest`, `OrderRepositoryTest` | Registro de clientes, productos y pedidos con el almacén real, stock, avance de estado, estado compartido, marca de promocionable y registros en paralelo |
| `:data` | `DataInitializerTest`, `PizzeriaSummaryTest` | Carga inicial (una sola vez), latencia simulada y resumen derivado (`buildSummary`) |
| `:data` | `CartTest` | Agregar, agrupar, quitar, expandir y rango de cantidad |
| `:data` | `OrderTest`, `OrderPricingTest` | Estados, operador `+`, desestructuración, aceptación, totales y descuentos |
| `:data` | `EntityEqualityTest`, `PromotionsTest`, `PromotionPeriodTest`, `InventoryTest`, `OrderIdGeneratorTest`, `DomainClassesTest`, `ReportsTest` | Igualdad, promociones, periodo, inventario, ids, reflection y reportes |
| `:ui` | `OrderDetailViewModelTest`, `DeliveryViewModelTest`, `OrderIdResolverTest` | Detalle (cargando, encontrado, no encontrado, actualización), confirmación de entregas y resolución del id desde el extra o el enlace |
| `:ui` | `MainViewModelTest`, `RegistrationViewModelTest`, `CatalogViewModelTest`, `AppShellViewModelTest` | Con repositorios falsos: carga y resumen derivado, registro de clientes, carrito y pedidos (con y sin stock), cancelación, productos, progreso global, mensajes y animación de entrada restaurable |
| `:ui` | `ModelViewModelIntegrationTest` | Integración con repositorios y ViewModels reales: registrar cliente → Inicio, producto → pedido, pedido con y sin stock, avanzar estado |
| `:ui` | `ViewModelArchitectureTest` | Ningún archivo de `ui/viewmodel/` importa Compose, `Context`, `R` ni `InMemory*` |
| `:ui` | `ProgressTrackerTest` | Operaciones concurrentes, operación repetida ignorada, vuelta a `Idle` y cola de mensajes |
| `:ui` | `CustomerFormUiStateTest`, `ProductFormUiStateTest`, `OrderFormUiStateTest` | Errores, campos tocados y validez de cada formulario |
| `:ui` | `MenuOptionsTest` | Las 7 opciones del menú: ids, destinos, secciones, grupos y opción actual |
| `:app` (instrumentada) | `AppIntentsTest` | Componente y extras de cada Intent explícito, selector de compartir, correo `mailto:`, id desde el extra o el enlace y acción sin app que la atienda |
| `:app` (instrumentada) | `OrderDetailActivityTest` | Detalle desde un enlace válido, inexistente e inválido, "Volver a Inicio", detalle desde la lista y confirmar la entrega del pedido precargado |
| `:app` (instrumentada) | `PizzeriaAppTest` | Saludo y resumen en Inicio; logotipo y botones de Inicio; registrar un cliente en su Activity y ver el resumen actualizado en Inicio |
| `:app` (instrumentada) | `MotionTest` | Fade In de la entrada de Inicio y transición Inicio → Pedidos, con el reloj de Compose controlado |
| `:app` (instrumentada) | `MenuTest` | Menú: 7 opciones, opción actual, Activity a la que lleva cada opción, sección inicial y cierre con Atrás |
| `:app` (instrumentada) | `ProgressTest` | "Cargando datos..." y luego el resumen; "Generando resumen..." y luego el resumen; "Registrando cliente..." con el botón deshabilitado y el Snackbar "Cliente registrado"; usa `SlowLatencyRule` |
| `:app` (instrumentada) | `HomeScreenTest`, `CustomersScreenTest`, `ProductsScreenTest`, `OrdersScreenTest`, `OrderDetailScreenTest`, `DeliveryScreenTest` (`screens/`) | Cada `XxxScreen` sin ViewModel, con las variantes de su UiState (contenido, vacío, error, cargando) y sus eventos |
| `:app` (instrumentada) | `EndToEndTest` | Registrar un cliente, crear un pedido con 2 productos y ver el resumen de Inicio actualizado |
| `:app` (instrumentada) | `SummaryRetryTest` | Tarjeta de resumen con error: muestra "No se pudieron cargar los datos" y "Reintentar" llama al callback |

## 7. Experiencia de usuario

La app tiene animaciones de entrada y de transición, un menú desplegable en la barra superior y los indicadores de progreso de las operaciones. La validación en varios dispositivos, con sus resultados, ajustes y evidencias, está en [`docs/TESTING.md`](docs/TESTING.md).

### Animaciones

Todas las duraciones y curvas salen de `MotionTokens` (`ui/.../motion/MotionTokens.kt`): `SHORT` 150 ms, `MEDIUM` 300 ms y la curva `FastOutSlowInEasing`. Los 600 ms de la entrada completa de Inicio resultan de combinarlas (retraso de 2 × `SHORT` del último bloque más su fade de `MEDIUM`), por eso no hay un token propio. Las transiciones son valores inmutables definidos una sola vez, y cada animación tiene una etiqueta (`label`) para el inspector de animaciones de Android Studio.

| Dónde | Componente | Transición | Etiqueta |
|---|---|---|---|
| Entrada de Inicio: saludo, resumen y últimos pedidos, en cascada | `AnimatedVisibility` con `MutableTransitionState` (`HomeScreen`) | `HomeEntranceEnter`: Fade In `MEDIUM`, con 0, 150 y 300 ms de retraso. Solo la primera vez: no se repite al rotar. | `home_entrance_<i>` |
| Cambio de pantalla (Activity), desde un botón de Inicio o el menú | `windowAnimationStyle` del tema (`res/anim/fade_in` y `fade_out`) | Fade In y Fade Out de 300 ms (`MEDIUM`) | — (animación de ventana) |
| Título de la barra superior | `AnimatedContent` (`PizzeriaTopBar`) | `TextCrossfade`: sale el texto anterior en `SHORT` y entra el nuevo en `MEDIUM` | `top_bar_title` |
| Tarjeta de resumen: progreso ↔ error ↔ resumen | `AnimatedContent` (`SummaryCard`) | `TextCrossfade`, con un alto mínimo para que la tarjeta no cambie de tamaño | `summary_content` |
| Errores de validación bajo los campos | `AnimatedVisibility` (`FieldError`) | `FieldErrorEnter` / `FieldErrorExit`: fade y expansión `SHORT` | `field_error` |
| Líneas del carrito | `FadingColumnItems` | `ItemEnter` / `ItemExit`: fade y expansión `MEDIUM` | `cart_line` |
| "El carrito está vacío" | `AnimatedVisibility` (`CartLines`) | `EmptyStateEnter`: entra después de la salida de la última línea | `cart_empty` |
| Vista previa de totales | `AnimatedVisibility` (`OrderForm`) | `ItemEnter` / `ItemExit` | `totals_preview` |
| Barra de progreso | `AnimatedVisibility` (`ProgressBanner`) | `IndicatorEnter` / `IndicatorExit`: fade `SHORT` | `progress_banner` |

### Navegación y menú desplegable

- **Navegación:** cada pantalla es una Activity y se abre con un Intent explícito de `AppIntents`; la sección a la que desplazarse viaja como extra y solo se aplica cuando la Activity se crea de cero, así que la rotación no repite el desplazamiento. Los botones de Inicio y el menú usan los mismos Intents.
- **Intents implícitos:** "Compartir" lanza `ACTION_SEND` (`text/plain`) dentro del selector de aplicaciones y "Enviar por correo" lanza `ACTION_SENDTO` con `mailto:`, asunto "Pedido #id" y el resumen como cuerpo (`AppIntents.share` y `AppIntents.email`). Si ninguna app los atiende (`ActivityNotFoundException`), la pantalla avisa en un Snackbar y no se cierra.
- **Enlace externo:** `OrderDetailActivity` es la única Activity exportada además de Inicio, con un filtro `VIEW` (`DEFAULT` y `BROWSABLE`) para `pizzeriaapp://pedido/{id}`. Se prueba con `adb shell am start -a android.intent.action.VIEW -d "pizzeriaapp://pedido/1"`, también con la app cerrada. El detalle espera la carga de datos antes de decidir que el pedido no existe, y solo lee: no ejecuta acciones desde el enlace.
- **Inicio responsivo:** los botones de acceso se ordenan en 2 columnas con menos de 600 dp de ancho y en 4 con 600 dp o más; el contenido de cada pantalla mide como máximo 840 dp y queda centrado.
- **Ancho del contenido:** en pantallas anchas mide como máximo 840 dp y queda centrado.
- **Menú:** se abre con el botón ⋮ de la barra superior (`PizzeriaTopBar` → `DropdownMenu`). Tiene 7 opciones en 4 grupos separados por divisores. La opción que corresponde a la pantalla actual aparece en negrita con ✓. Atrás o un toque fuera cierran el menú.

| Opción | Ícono | Destino |
|---|---|---|
| Registrar cliente | `PersonAdd` | Clientes, formulario |
| Ver clientes | `People` | Clientes, lista |
| Agregar producto | `AddCircle` | Productos, formulario |
| Ver menú | `RestaurantMenu` | Productos, lista |
| Nuevo pedido | `AddShoppingCart` | Pedidos, formulario |
| Ver pedidos | `ReceiptLong` | Pedidos, lista |
| Actualizar resumen | `Refresh` | Inicio; genera el resumen de nuevo |

Al elegir una opción con sección (formulario o lista), la pantalla se desplaza a esa sección después de la transición (`ScrollToSectionEffect`). Los íconos vienen de `material-icons-extended`.

### Indicadores de progreso

- **Estado observable:** `AppShellViewModel.loadingState` expone el `ProgressTracker` del contenedor como `LiveData<LoadingState>` con dos valores:
  - `Idle`;
  - `Loading(operation)`, con la `LoadingOperation` en curso (la vista elige su texto).
- **Un único camino:** toda operación asíncrona pasa por `ProgressTracker.launch`, que hace lo siguiente:
  1. publica `Loading` antes de lanzar la corrutina en `viewModelScope`;
  2. al terminar, también ante un error (cuyo mensaje se muestra en el Snackbar), la saca de `activeOperations`: `loadingState` publica la última operación que sigue activa y vuelve a `Idle` solo cuando no queda ninguna;
  3. ignora una segunda ejecución de la misma operación mientras la primera sigue en curso.
- **Error de la carga del resumen:** `MainViewModel` lo refleja en `HomeUiState.card` (`SummaryCardState.Error`) si falla la carga inicial o "Generando resumen...". La tarjeta muestra "No se pudieron cargar los datos" y el botón "Reintentar", que llama a `onRetryClicked()`; este reasegura la carga inicial (`DataInitializer.refresh()`), así que sirve también si esta falló. Durante el reintento, el progreso tiene prioridad sobre el error.
- **En la interfaz:** `PizzeriaApp` observa el estado con `observeAsState`. `rememberDelayedLoading` muestra el indicador solo si la operación dura más de 150 ms, para que no parpadee.

| Operación | Mensaje | Indicador |
|---|---|---|
| Carga inicial | "Cargando datos..." | Circular, en la tarjeta de resumen de Inicio |
| Actualizar resumen | "Generando resumen..." | Circular, en la tarjeta de resumen |
| Registrar cliente | "Registrando cliente..." | Lineal, bajo la barra superior; "Registrar" deshabilitado |
| Agregar producto | "Agregando producto..." | Lineal; "Agregar producto" deshabilitado |
| Crear pedido | "Procesando pedido..." | Lineal; "Confirmar pedido", "Actualizar" y "Cancelar" deshabilitados |
| Actualizar estado | "Actualizando estado del pedido..." | Lineal; ídem |
| Cancelar pedido | "Cancelando pedido..." | Lineal; ídem |
| Confirmar entrega | "Confirmando entrega..." | Lineal; "Confirmar entrega" deshabilitado |

En debug, el almacén simula la latencia de una fuente de datos real (`SimulatedLatency.DEBUG`): 1200 ms en lecturas y 600 ms en escrituras, para que el progreso se perciba en el emulador. En release y en las pruebas unitarias no hay latencia.

### Pruebas realizadas

- **Pruebas automatizadas:**
  - `MotionTest`: animaciones con el reloj de Compose controlado;
  - `MenuTest`: menú;
  - `ProgressTest`: indicadores en la interfaz;
  - `SummaryRetryTest`: error de la tarjeta de resumen y botón "Reintentar";
  - `MenuOptionsTest`: opciones del menú, en JVM.
- **Pruebas instrumentadas en los 3 dispositivos:** 14/14 en `Small_Phone`, `Medium_Phone_API_37.0` y `Medium_Tablet`, con 0 fallos y 0 omitidas (commit `bfe403c`, 2026-11-29). Los reportes están en [`docs/evidencias/reportes/`](docs/evidencias/reportes/).
- **Validación manual** en un teléfono pequeño, un teléfono mediano y una tablet, en vertical, horizontal y modo oscuro: los 7 casos, los resultados, los 12 ajustes realizados, el rendimiento y las evidencias están en [`docs/TESTING.md`](docs/TESTING.md).

### Evidencias: componentes de Android e intents

Capturas hechas con `scripts/capture-evidence.sh` y `scripts/capture-devices.sh` (adb; los toques buscan el texto en `uiautomator dump`). Están en [`docs/evidencias/componentes-android/`](docs/evidencias/componentes-android/). Los pasos manuales por dispositivo y orientación (`Small_Phone` y `Medium_Tablet`) están en [`dispositivos/`](docs/evidencias/componentes-android/dispositivos/) y sus resultados en [`docs/TESTING.md`](docs/TESTING.md).

| Archivo | Qué demuestra | Resultado |
|---|---|---|
| [`01-inicio-logo-botones.png`](docs/evidencias/componentes-android/01-inicio-logo-botones.png) | Inicio con logotipo, saludo y los 4 botones de navegación | OK |
| [`02-pedidos-formulario-validacion.png`](docs/evidencias/componentes-android/02-pedidos-formulario-validacion.png) | Cantidad = 0: el error «La cantidad debe estar entre 1 y 100» bajo el campo y «Agregar» deshabilitado | OK |
| [`03-pedidos-lista-tarjetas.png`](docs/evidencias/componentes-android/03-pedidos-lista-tarjetas.png) | Lista de pedidos con tarjetas y botones Actualizar, Cancelar y Compartir (deshabilitados en el pedido en camino) | OK |
| [`04-detalle-pedido.png`](docs/evidencias/componentes-android/04-detalle-pedido.png) | Detalle del pedido #1 abierto desde su tarjeta (Intent explícito) | OK |
| [`05-compartir-selector.png`](docs/evidencias/componentes-android/05-compartir-selector.png) | `ACTION_SEND` con selector del sistema y el texto del pedido | OK |
| [`06-correo-asunto-cuerpo.png`](docs/evidencias/componentes-android/06-correo-asunto-cuerpo.png) | `ACTION_SENDTO mailto:` abre el borrador de Gmail en `Medium_Phone_API_37.0` con el asunto «Pedido #1» y el cuerpo con los datos del pedido (el remitente se tapó en la imagen). El borrador se descartó sin enviarlo. Complemento: asunto y cuerpo también verificados en IntentsTest → enviarPorCorreoLanzaSendtoMailtoConAsuntoYCuerpo | OK |
| [`07-enlace-externo.png`](docs/evidencias/componentes-android/07-enlace-externo.png) | Enlace `pizzeriaapp://pedido/1` abre el detalle con la app cerrada | OK |
| [`08-repartidores.png`](docs/evidencias/componentes-android/08-repartidores.png) | Repartidores con su estado y «Confirmar entrega» en la ocupada | OK |
| [`09-servicio-en-camino.png`](docs/evidencias/componentes-android/09-servicio-en-camino.png) | Al pasar el pedido #2 a «En camino» y salir de la app: «Tu pedido #2 va en camino» | OK |
| [`11-servicio-dumpsys.png`](docs/evidencias/componentes-android/11-servicio-dumpsys.png) · [`.txt`](docs/evidencias/componentes-android/11-servicio-dumpsys.txt) | `dumpsys` del servicio: `isForeground=true` (la imagen es un extracto; el `.txt` tiene la salida completa) | OK |
| [`10-servicio-llego.png`](docs/evidencias/componentes-android/10-servicio-llego.png) | 20 s después: «Tu pedido #2 llegó» (agrupada con la del #3, que ya estaba en camino) | OK |
| [`12-receiver-wifi.png`](docs/evidencias/componentes-android/12-receiver-wifi.png) | Wi-Fi apagado y encendido con la app en segundo plano: «Wi-Fi conectado: pedidos sincronizados (3)» | OK |
| [`13-provider-denegado.png`](docs/evidencias/componentes-android/13-provider-denegado.png) · [`.txt`](docs/evidencias/componentes-android/13-provider-denegado.txt) | `content query` desde `adb shell`: `SecurityException` por falta del permiso `READ_ORDERS` | OK |
| [`14-exportar-csv.png`](docs/evidencias/componentes-android/14-exportar-csv.png) | «Exportar pedidos» abre el selector con el CSV (`_id,customer_name,status,total,date`) | OK |
| [`15-tablet-horizontal.png`](docs/evidencias/componentes-android/15-tablet-horizontal.png) | `Medium_Tablet` en horizontal: contenido centrado y 4 botones en una fila | OK |
| [`16-telefono-pequeno.png`](docs/evidencias/componentes-android/16-telefono-pequeno.png) | `Small_Phone` en vertical: Inicio completo, botones en 2 × 2 | OK |
| [`17-modo-oscuro.png`](docs/evidencias/componentes-android/17-modo-oscuro.png) | Inicio en modo oscuro | OK |
| [`18-reporte-instrumentadas.png`](docs/evidencias/componentes-android/18-reporte-instrumentadas.png) | `connectedDebugAndroidTest` en `Medium_Phone_API_37.0`: 101 pruebas, 0 fallos ([salida](docs/evidencias/componentes-android/18-reporte-instrumentadas.txt)) | OK |

| Pedidos: validación | Lista de pedidos | Detalle |
|---|---|---|
| <img src="docs/evidencias/componentes-android/02-pedidos-formulario-validacion.png" alt="Error de cantidad" width="240"> | <img src="docs/evidencias/componentes-android/03-pedidos-lista-tarjetas.png" alt="Tarjetas de pedidos" width="240"> | <img src="docs/evidencias/componentes-android/04-detalle-pedido.png" alt="Detalle del pedido" width="240"> |

| Compartir | Servicio en primer plano | Pedido llegó |
|---|---|---|
| <img src="docs/evidencias/componentes-android/05-compartir-selector.png" alt="Selector de compartir" width="240"> | <img src="docs/evidencias/componentes-android/09-servicio-en-camino.png" alt="Notificación va en camino" width="240"> | <img src="docs/evidencias/componentes-android/10-servicio-llego.png" alt="Notificación llegó" width="240"> |

| Receiver de Wi-Fi | Exportar CSV | Modo oscuro |
|---|---|---|
| <img src="docs/evidencias/componentes-android/12-receiver-wifi.png" alt="Notificación de Wi-Fi" width="240"> | <img src="docs/evidencias/componentes-android/14-exportar-csv.png" alt="Exportar pedidos" width="240"> | <img src="docs/evidencias/componentes-android/17-modo-oscuro.png" alt="Inicio en modo oscuro" width="240"> |

Tablet en horizontal y teléfono pequeño:

| `Medium_Tablet` horizontal | `Small_Phone` vertical |
|---|---|
| <img src="docs/evidencias/componentes-android/15-tablet-horizontal.png" alt="Tablet horizontal" width="420"> | <img src="docs/evidencias/componentes-android/16-telefono-pequeno.png" alt="Teléfono pequeño" width="200"> |

### Navegación anterior (barra inferior y riel lateral)

Evidencias hechas antes de que la navegación pasara a Activities y botones de Inicio.


Las capturas y grabaciones están en [`docs/evidencias/`](docs/evidencias/). Cada animación tiene su GIF (que se ve aquí) y su MP4 original.

| Menú desplegable | Progreso: "Cargando datos..." |
|---|---|
| <img src="docs/evidencias/03-menu-desplegable-abierto.png" alt="Menú desplegable abierto" width="260"> | <img src="docs/evidencias/05-progreso-cargando-datos.png" alt="Indicador circular con Cargando datos..." width="260"> |

| Progreso: "Generando resumen..." | Progreso: "Registrando cliente..." |
|---|---|
| <img src="docs/evidencias/06-progreso-generando-resumen.png" alt="Indicador circular con Generando resumen..." width="260"> | <img src="docs/evidencias/07-progreso-registrando-cliente.png" alt="Barra lineal con Registrando cliente..." width="260"> |

Capturas de la validación en dispositivos, hechas con la navegación anterior (barra inferior y riel lateral, hoy reemplazados por Activities y los botones de Inicio). Tablet en horizontal y en modo oscuro:

| Tablet horizontal (navegación anterior) | Modo oscuro |
|---|---|
| <img src="docs/evidencias/09-tablet-navigation-rail.png" alt="Tablet en horizontal con riel de navegación" width="420"> | <img src="docs/evidencias/10b-tablet-modo-oscuro-inicio.png" alt="Tablet en modo oscuro, Inicio" width="420"> |

Teléfono pequeño en horizontal (navegación anterior, con riel compacto):

<img src="docs/evidencias/11-telefono-horizontal-riel.png" alt="Teléfono pequeño en horizontal con el riel compacto" width="520">

Animaciones:

| Fade In de Inicio | Fade Out / Fade In entre pantallas |
|---|---|
| ![Fade In escalonado de Inicio](docs/evidencias/01-fade-in-inicio.gif) | ![Transición entre pantallas](docs/evidencias/02-fade-transicion-pantallas.gif) |

| Menú > "Nuevo pedido" | Resumen actualizado |
|---|---|
| ![Navegación desde el menú](docs/evidencias/04-menu-navegacion-nuevo-pedido.gif) | ![Resumen actualizado](docs/evidencias/08-resumen-actualizado.gif) |

| Evidencia | Qué demuestra |
|---|---|
| [`01-fade-in-inicio`](docs/evidencias/01-fade-in-inicio.gif) ([MP4](docs/evidencias/01-fade-in-inicio.mp4)) | Fade In escalonado del saludo, el resumen y los últimos pedidos al abrir la app |
| [`02-fade-transicion-pantallas`](docs/evidencias/02-fade-transicion-pantallas.gif) ([MP4](docs/evidencias/02-fade-transicion-pantallas.mp4)) | Fade Out / Fade In al navegar desde la barra y desde el menú |
| [`03-menu-desplegable-abierto`](docs/evidencias/03-menu-desplegable-abierto.png) | Menú con 8 opciones, íconos, grupos y la opción actual marcada |
| [`04-menu-navegacion-nuevo-pedido`](docs/evidencias/04-menu-navegacion-nuevo-pedido.gif) ([MP4](docs/evidencias/04-menu-navegacion-nuevo-pedido.mp4), [PNG](docs/evidencias/04-menu-navegacion-nuevo-pedido.png)) | El menú lleva al formulario de pedidos con la misma transición que la barra |
| [`05-progreso-cargando-datos`](docs/evidencias/05-progreso-cargando-datos.png) | Indicador circular con "Cargando datos..." en la tarjeta de resumen |
| [`06-progreso-generando-resumen`](docs/evidencias/06-progreso-generando-resumen.png) | Indicador circular con "Generando resumen..." al actualizar el resumen |
| [`07-progreso-registrando-cliente`](docs/evidencias/07-progreso-registrando-cliente.png) | Barra lineal con "Registrando cliente..." y el botón deshabilitado |
| [`08-resumen-actualizado`](docs/evidencias/08-resumen-actualizado.gif) ([MP4](docs/evidencias/08-resumen-actualizado.mp4), [PNG](docs/evidencias/08-resumen-actualizado.png)) | Inicio con el resumen actualizado tras registrar un cliente |
| [`09-tablet-navigation-rail`](docs/evidencias/09-tablet-navigation-rail.png) | Riel lateral con etiquetas y contenido centrado en la tablet en horizontal |
| [`10-modo-oscuro`](docs/evidencias/10-modo-oscuro.png) | Menú y resumen en modo oscuro |
| [`10b-tablet-modo-oscuro-inicio`](docs/evidencias/10b-tablet-modo-oscuro-inicio.png) | Tablet en modo oscuro: Inicio, con el riel y el contenido centrado |
| [`10c-tablet-modo-oscuro-nuevo-cliente`](docs/evidencias/10c-tablet-modo-oscuro-nuevo-cliente.png) | Tablet en modo oscuro: formulario de cliente y lista |
| [`10d-tablet-modo-oscuro-conceptos`](docs/evidencias/10d-tablet-modo-oscuro-conceptos.png) | Tablet en modo oscuro: pantalla Conceptos (no es el menú desplegable) |
| [`11-telefono-horizontal-riel`](docs/evidencias/11-telefono-horizontal-riel.png) | `Small_Phone` en horizontal: riel compacto, barra superior y menú ⋮ accesibles |
| [`reportes/`](docs/evidencias/reportes/) | Reportes de `connectedDebugAndroidTest` en los 3 dispositivos: 14 pruebas, 0 fallos ([pequeño](docs/evidencias/reportes/pruebas-instrumentadas-small-phone.png), [mediano](docs/evidencias/reportes/pruebas-instrumentadas-medium-phone.png), [tablet](docs/evidencias/reportes/pruebas-instrumentadas-tablet.png)) |

## 8. Funcionalidades por destino

| Destino | Qué hace |
|---|---|
| **Inicio** | El saludo "Bienvenidos a la mejor pizzería de la ciudad", la tarjeta de resumen ("Clientes registrados: X / Pedidos realizados: Y / Último cliente registrado: <nombre>", o "Aún no hay clientes registrados") y los últimos 5 pedidos con id, cliente, total y estado. Se actualiza sola. |
| **Clientes** | Formulario con nombre, dirección, teléfono y correo opcional. Cada campo muestra su error en cuanto se escribe en él, y "Registrar" se habilita solo con datos válidos. Debajo, la lista de clientes registrados. |
| **Productos** | Formulario con nombre, precio y categoría (Pizza, Bebida o Ingrediente adicional) y el menú con categoría, precio y la marca "Promocionable: <descripción>" detectada por anotación. |
| **Pedidos** | Formulario con cliente, fecha (hoy por defecto), carrito (producto, cantidad, "Agregar" y "Quitar"), notas y vista previa de totales; "Confirmar pedido" crea el pedido. Debajo, la lista de pedidos: cada tarjeta tiene el cliente como título y el estado, el total y la fecha como descripción, además de productos y repartidor, con los botones "Actualizar" (avanza el estado), "Cancelar" (pide confirmación; solo en preparación o listo) y "Compartir". Tocar la tarjeta abre el detalle. "Exportar pedidos" lee los pedidos desde el Content Provider y comparte un CSV. |
| **Detalle del pedido** | Todos los datos del pedido, "Compartir" (selector de aplicaciones) y "Enviar por correo" (app de correo con asunto y cuerpo). Se abre desde la lista o desde el enlace `pizzeriaapp://pedido/{id}`; con un id inexistente o inválido muestra "Pedido no encontrado" y "Volver a Inicio". Si no hay app que atienda la acción, lo avisa en un Snackbar. |
| **Repartidores** | Cada repartidor con su disponibilidad ("Disponible" u "Ocupado"), su distancia y el pedido que lleva, con "Confirmar entrega". Al confirmar, el pedido queda Entregado y el repartidor, disponible. |

Al abrir la app hay 3 clientes (Luis Rojas, Marta Silva y Pedro Soto), 3 pedidos (en preparación, listo y en camino) y 6 productos en el menú. El resultado de cada acción aparece en un Snackbar.

## 9. Reglas de negocio vigentes

Los valores están en `data/.../service/Constants.kt` y `utils/.../validation/ValidationConstants.kt`.

| Regla | Valor |
|---|---|
| IVA | 19 % sobre el subtotal menos los descuentos (`TAX_RATE`) |
| Descuento por cantidad | 10 % del subtotal si hay más de 3 productos de categoría Pizza (`DISCOUNT_RATE`, `DISCOUNT_THRESHOLD`) |
| Promoción | 15 % de la suma de los productos con `@Promotional` (Cuatro Quesos y Combo Familiar), si la fecha está entre el 2026-11-01 y el 2026-11-30 (`PROMOTION_DISCOUNT_RATE`, `PROMOTION_PERIOD`) |
| Cantidad por producto | 1 a 100 (`QUANTITY_RANGE`); en el carrito, por línea |
| Teléfono | 12 dígitos (2 de país y 10 de número) tras quitar espacios, guiones, paréntesis y "+"; se guarda como `+CC (AAA) BBB-CCCC` con los mismos dígitos |
| Correo | Opcional; si se ingresa, `nombre@dominio.ext` |
| Clientes duplicados | Mismo nombre (sin distinguir mayúsculas ni espacios en los bordes) y mismo correo |
| Productos duplicados | Mismo nombre normalizado y misma categoría |
| Precio de un producto nuevo | Mayor que 0 |

```text
descuento por cantidad = subtotal * 10 %          si hay más de 3 pizzas; si no, 0
descuento de promoción = promocionables * 15 %    si la fecha está en el periodo; si no, 0
IVA                    = (subtotal - descuento por cantidad - descuento de promoción) * 19 %
total                  = subtotal - descuento por cantidad - descuento de promoción + IVA
```

### Pedidos

- **Crear un pedido** exige un cliente registrado, productos del menú y stock suficiente.
  - Si falta stock, se informa qué falta (por ejemplo, "No hay ingredientes suficientes: queso (faltan 2), pepperoni (faltan 12)") y el inventario no cambia.
  - Si alcanza, se descuentan los ingredientes y el pedido queda en preparación.
- **Estados:** En preparación → Listo → En camino → Entregado. Al pasar a En camino se asigna el repartidor disponible más cercano, que queda no disponible; si no hay ninguno, el pedido se queda en Listo. Un pedido En preparación o Listo se puede cancelar (Cancelado). Al entregar un pedido, su repartidor vuelve a estar disponible.
- **Ids:** todos los pedidos obtienen su id de `OrderIdGenerator`, una secuencia única.
- **Combinar pedidos con `+`** (regla del dominio, probada en `:data`) exige el mismo cliente, la misma fecha y que ambos estén en preparación. El resultado es un pedido nuevo con id nuevo.
- **Productos nuevos:** los agregados desde la app no consumen ingredientes.

## 10. Conceptos de Kotlin aplicados

`:utils/…`, `:data/…` y `:ui/…` son rutas relativas al paquete raíz de cada módulo (`cl.duoc.pizzeriaapp.utils`, `.data` y `.ui`).

| Concepto | Dónde se usa |
|---|---|
| Variables, tipos y `const` | `:data/service/Constants.kt` (`const val TAX_RATE`); `:utils/validation/ValidationConstants.kt` (`val QUANTITY_RANGE: IntRange`) |
| `if`, `when` y `try` como expresión | `:data/report/Reports.kt`, `promotionPeriodLabel`; `:data/repository/PizzeriaRepository.kt`, `advanceOrderStatus` (`when`); `:utils/result/OperationResult.kt`, `runOperation` (`try`) |
| Funciones de extensión y referencias | `:data/repository/OrderSnapshot.kt`, `Order.toSnapshot()`; `:ui/navigation/PizzeriaApp.kt` (`catalogViewModel::onAddClicked`) |
| Funciones genéricas e `inline` | `:utils/validation/Validations.kt`, `isWithinRange<T : Comparable<T>>`; `:utils/result/OperationResult.kt`, `inline fun <T> runOperation` |
| Colecciones | `:data/service/Inventory.kt` (`flatMap`, `groupBy`, `mapNotNull`); `:data/repository/PizzeriaRepository.kt` (`groupingBy().eachCount()`); `:data/cart/Cart.kt` (`flatMap`, `filterNot`) |
| POO, herencia y modificadores | `:data/model/User.kt` (`open`) → `Customer`, `DeliveryPerson`; `:data/model/Product.kt` (`abstract`) → `Pizza` → `FeaturedPizza`; `:data/model/Order.kt` (`private set`); `internal` en `:data/repository/inmemory/InMemoryDataInitializer.kt` |
| `enum class` | `:data/model/OrderStatus.kt`, `ProductCategory.kt`; `:ui/navigation/AppDestination.kt` (con `@StringRes` e `ImageVector`) |
| `object` y `companion object` | `:data/service/OrderIdGenerator.kt`; `:ui/viewmodel/MainViewModel.kt`, `Factory` |
| `data class` | `:data/repository/PizzeriaSummary.kt`, `OrderSnapshot.kt`; `:data/cart/Cart.kt`; estados de formularios en `:ui` |
| `sealed class` / `sealed interface` | `:utils/result/OperationResult.kt`; `:data/service/OrderOperations.kt`, `OrderAcceptance` |
| Inmutabilidad | `:data/cart/Cart.kt` (cada operación retorna un carrito nuevo); `OrderSnapshot` |
| Excepciones, `require` y `check` | `:data/repository/PizzeriaRepository.kt` (`require`, `requireNotNull`, `checkNotNull`); `:data/model/Order.kt`, `plus` |
| Null safety | `:data/model/Order.kt`, `deliveryPerson: DeliveryPerson?`; `:ui/view/home/HomeScreen.kt`, `summaryMessage` |
| Regex y ranges | `:utils/validation/ValidationConstants.kt`, `EMAIL_REGEX`, `PHONE_REGEX`, `QUANTITY_RANGE`; `:data/service/Constants.kt`, `PROMOTION_PERIOD` |
| Anotaciones y reflection | `:data/annotations/Promotional.kt`; `:data/service/Promotions.kt` (`findAnnotation`); `:utils/reflection/ClassInspector.kt` (`memberProperties`, `memberFunctions`) |
| Sobrecarga de operadores y desestructuración | `:data/model/Order.kt` (`operator fun plus`, `component1..3`); `:data/model/Customer.kt` |
| Igualdad `==` y `===` | `:data/model/Product.kt` y `Customer.kt` (`equals`, `hashCode`); `:data/repository/PizzeriaRepository.kt`, `registerCustomer` (`===`) |
| Coroutines | `:data/repository/PizzeriaRepository.kt` (`suspend`, `withContext`, `Mutex.withLock`); `:ui/viewmodel/RegistrationViewModel.kt` (`viewModelScope.launch`) |
| ViewModel y LiveData | `:ui/viewmodel/` (`MutableLiveData` privados, `LiveData` públicos con `asLiveData()`); `:ui/navigation/PizzeriaApp.kt` (`observeAsState`) |
| Compose y state hoisting | `:ui/view/customers/CustomersScreen.kt` (`CustomerForm` sin estado, estado en el ViewModel); `:ui/components/` |

## 11. Equivalencias de nombres

| Español | Código | Archivo |
|---|---|---|
| Usuario | `User` | `:data/model/User.kt` |
| Cliente | `Customer` | `:data/model/Customer.kt` |
| Repartidor | `DeliveryPerson` | `:data/model/DeliveryPerson.kt` |
| Pedido | `Order` | `:data/model/Order.kt` |
| Estado del pedido (`estadoPedido`) | `OrderStatus` | `:data/model/OrderStatus.kt` |
| Producto | `Product` | `:data/model/Product.kt` |
| Categoría de producto | `ProductCategory` | `:data/model/ProductCategory.kt` |
| Pizza | `Pizza` | `:data/model/Pizza.kt` |
| Pizza destacada | `FeaturedPizza` | `:data/model/FeaturedPizza.kt` |
| Bebida | `Beverage` | `:data/model/Beverage.kt` |
| Ingrediente adicional | `ExtraIngredient` | `:data/model/ExtraIngredient.kt` |
| Combo | `Combo` | `:data/model/Combo.kt` |
| `@Promocionable` | `@Promotional` | `:data/annotations/Promotional.kt` |
| `detallarProducto()` | `describeProduct()` | `:data/model/Product.kt` |
| `entregarPedido()` | `deliverOrder()` | `:data/model/DeliveryPerson.kt` |
| Combinar pedidos con `+` | `Order.plus` | `:data/model/Order.kt` |
| Generador de ids de pedido | `OrderIdGenerator` | `:data/service/OrderIdGenerator.kt` |
| Carrito y línea del carrito | `Cart`, `CartLine` | `:data/cart/Cart.kt` |
| Repositorio de la pizzería | `PizzeriaRepository` | `:data/repository/PizzeriaRepository.kt` |
| Resumen (clientes, pedidos, último cliente) | `PizzeriaSummary` | `:data/repository/PizzeriaSummary.kt` |
| Copia de un pedido para la interfaz | `OrderSnapshot` | `:data/repository/OrderSnapshot.kt` |
| Resultado de una operación | `OperationResult` (`Success`, `Failure`) | `:utils/result/OperationResult.kt` |
| Estado de la app (ViewModel) | `MainViewModel`, `RegistrationViewModel`, `CatalogViewModel`, `AppShellViewModel` | `:ui/viewmodel/` |
| Destino de navegación / pantalla de inicio | `AppDestination.HOME`, `HomeScreen` | `:ui/navigation/AppDestination.kt`, `:ui/view/home/HomeScreen.kt` |
| Pantallas de clientes, productos y pedidos | `CustomersScreen`, `ProductsScreen`, `OrdersScreen` | `:ui/view/customers/`, `:ui/view/products/`, `:ui/view/orders/` |

Ingredientes del inventario (clave → etiqueta): `dough` → masa, `sauce` → salsa, `cheese` → queso, `pepperoni` → pepperoni, `vegetables` → verduras.

## 12. Decisiones de diseño

### Módulos y criterio de separación

Si un archivo necesita algo de `cl.duoc.pizzeriaapp.data.model`, va en `:data`; si no conoce el negocio, va en `:utils`. Por eso `isWithinPromotionPeriod` está en `:data` y usa `isWithinRange` de `:utils`, y el inspector de clases genérico está en `:utils` mientras que la descripción de `Order`, `Product` y `Customer` está en `:data`.

### `OperationResult` en lugar de excepciones hacia la interfaz

Las reglas se expresan con `require` y `check`, y `runOperation` convierte esos errores en `Failure` con su mensaje en español. Hace lo mismo con un número o una fecha mal escritos. Cualquier otra excepción se propaga, para no ocultar errores de programación.

### Repositorio con `Mutex` y copias inmutables

El repositorio guarda todo en memoria y protege el estado con un `Mutex`; una prueba registra 50 clientes en paralelo y no pierde ninguno. Entrega `OrderSnapshot` en lugar de `Order`: un pedido cambia de estado, y si la interfaz recibiera la misma instancia, Compose no notaría el cambio.

### Mensajes de una sola vez

`message` es un `LiveData<String?>`. La interfaz lo muestra en un Snackbar y llama a `onMessageShown()` para no repetirlo. El Snackbar se lanza en su propio scope, para que consumir el mensaje no lo cancele.

### Formularios

Cada formulario tiene un estado inmutable que se guarda con `rememberSaveable`, y los errores se calculan con funciones puras probadas en JVM. Solo se muestran los errores de los campos que el usuario ya tocó. Las acciones reciben `onSuccess`, así que un formulario se limpia solo si la operación salió bien.

### Ids de pedido

`OrderIdGenerator` es global, para que dos pedidos nunca compartan id. Los pedidos precargados son #1, #2 y #3 la primera vez que se cargan en un proceso, y los que se crean después siguen esa secuencia. Las pruebas instrumentadas consultan los ids en vez de suponerlos, porque reiniciar el estado entre pruebas no reinicia la secuencia.

### Otros

- **Desugaring:** no hace falta, porque el `minSdk` es 26 y `java.time` está disponible desde esa versión.
- **Íconos:** vienen de `material-icons-extended`, cuya versión fija el BOM de Compose (1.7.8). Los usan los botones de Inicio y el menú.

### Activities e intents

![Activities de la app y los intents que las conectan](docs/diagramas/activities-intents.svg)

| Intent | Tipo | Origen → destino | Datos | Cómo se prueba |
|---|---|---|---|---|
| `AppIntents.orders / customers / products / delivery` | Explícito | Botones de Inicio y menú ⋮ → `OrdersActivity`, `CustomersActivity`, `ProductsActivity`, `DeliveryActivity` | Extra `EXTRA_SECTION` (sección a la que desplazarse) | `IntentsTest`, `AppIntentsTest` |
| `AppIntents.orderDetail` | Explícito | Tarjeta de un pedido → `OrderDetailActivity` | Extra `EXTRA_ORDER_ID` | `IntentsTest`, `AppIntentsTest` |
| `AppIntents.home` | Explícito | Menú ⋮, "Volver a Inicio" → `MainActivity` (`CLEAR_TOP`, `SINGLE_TOP`) | Extra `EXTRA_REFRESH` | `AppIntentsTest`, `MenuTest` |
| `AppIntents.share` | Implícito | "Compartir" (listado y detalle) → selector del sistema | `ACTION_SEND`, `text/plain`, texto del pedido (también el CSV de "Exportar pedidos") | `IntentsTest`, `AppIntentsTest` |
| `AppIntents.email` | Implícito | "Enviar por correo" → app de correo | `ACTION_SENDTO`, `mailto:`, asunto y cuerpo | `IntentsTest`, `AppIntentsTest` |
| Filtro de enlace | Filtro (`VIEW`, `DEFAULT`, `BROWSABLE`) | Otra app o `adb` → `OrderDetailActivity` | `pizzeriaapp://pedido/{id}` | `OrderDetailActivityTest`, `OrderIdResolverTest` |
| `NotificationHelper.orderDetailPendingIntent` | Explícito (`PendingIntent` inmutable) | Notificación de un pedido → `OrderDetailActivity` con Inicio como padre | Extra `EXTRA_ORDER_ID` | `OrderTrackingServiceTest` |
| `OrderEvents.intent` | Broadcast explícito | `PizzeriaApplication` → `OrderEventsReceiver` | Acción `ORDER_STATUS_CHANGED`, id y estados | `OrderTrackingServiceTest` |

### Componentes de Android

| Componente | Clase | Configuración en el manifiesto | Propósito |
|---|---|---|---|
| Service | `OrderTrackingService` | `exported="false"`, `foregroundServiceType="dataSync"` | Sigue los pedidos en camino con la app en segundo plano: notificación persistente "Siguiendo N pedidos en camino", avisos "va en camino" y "llegó", y entrega simulada 20 s después de quedar en camino. Se detiene solo cuando no quedan pedidos en camino |
| Content Provider | `OrdersProvider` | `exported="true"`, authority `cl.duoc.pizzeriaapp.provider`, `readPermission` `READ_ORDERS` | Expone los pedidos en solo lectura (`/orders` y `/orders/#`; columnas `_id`, `customer_name`, `status`, `total`, `date`). `insert`, `update` y `delete` lanzan `UnsupportedOperationException` |
| Broadcast Receiver dinámico | `WifiSyncReceiver` | Sin entrada: se registra en `PizzeriaApplication.onCreate` con `CONNECTIVITY_ACTION` y `RECEIVER_NOT_EXPORTED` | Al conectarse a Wi-Fi muestra "Wi-Fi conectado: pedidos sincronizados (N)" |
| Broadcast Receiver estático | `OrderEventsReceiver` | `exported="false"`, filtro para `cl.duoc.pizzeriaapp.action.ORDER_STATUS_CHANGED` | Recibe el broadcast que la app emite al cambiar el estado de un pedido; si pasó a En camino, inicia el servicio |

- **Permisos:** `POST_NOTIFICATIONS` (Android 13+; `MainActivity` explica para qué se necesita antes de pedirlo, una sola vez, y la app funciona igual si se rechaza), `FOREGROUND_SERVICE` y `FOREGROUND_SERVICE_DATA_SYNC` (el servicio), `ACCESS_NETWORK_STATE` (el receiver de Wi-Fi) y el permiso propio `cl.duoc.pizzeriaapp.permission.READ_ORDERS`, de nivel `signature`: solo apps firmadas con la misma clave pueden leer los pedidos por el provider. Desde `adb shell` la consulta es rechazada: `adb shell content query --uri content://cl.duoc.pizzeriaapp.provider/orders` falla con `SecurityException`.
- **Por qué dos formas de registrar receivers:** desde Android 8 los broadcasts implícitos del sistema (como los de conectividad) no llegan a receivers declarados en el manifiesto, así que `WifiSyncReceiver` se registra en código y funciona mientras exista el proceso, también en segundo plano. `OrderEventsReceiver` puede ser estático porque su acción es propia y el broadcast es explícito.
- **Flujo del seguimiento:** `PizzeriaApplication` observa los pedidos; ante un cambio de estado envía el broadcast explícito `ORDER_STATUS_CHANGED`, `OrderEventsReceiver` lo recibe e inicia el servicio si el estado es En camino, y el servicio notifica y entrega. También avisa con `notifyChange` a quienes observan el provider.
- **Notificaciones:** dos canales, "Estado de pedidos" y "Sincronización". Tocar el aviso de un pedido abre su detalle con un `PendingIntent` explícito e inmutable.
- **Comprobación con `adb`:** `adb shell svc wifi disable && adb shell svc wifi enable` dispara el aviso de Wi-Fi; `adb shell dumpsys activity services cl.duoc.pizzeriaapp` muestra el servicio activo; `adb shell dumpsys package cl.duoc.pizzeriaapp | grep -A3 READ_ORDERS` muestra el permiso.

### Limitaciones conocidas

- Los datos de ejemplo se cargan solo la primera vez; para volver a ellos hay que borrar los datos de la app (`adb shell pm clear cl.duoc.pizzeriaapp`).
- El aviso de Wi-Fi cuenta los pedidos cargados en ese momento: si el proceso arrancó solo para ese evento y aún no se abrió la app, la cuenta puede ser 0.
- `CONNECTIVITY_ACTION` está en desuso; Android lo sigue entregando a receivers registrados en código.
- El pedido precargado en camino lo lleva Valentina (ya figura no disponible); Carlos y Matías quedan para los pedidos nuevos.
- Los productos nuevos no consumen ingredientes y no se puede reabastecer el inventario desde la app.
- No se pueden editar ni eliminar clientes, productos o pedidos.
- El build release usa R8. Antes de publicarlo habría que agregar reglas para conservar `@Promotional` y los metadatos que usa la reflection.
