# Arquitectura

PizzeriaApp sigue una arquitectura hexagonal por módulo, con MVVM en la presentación. El dominio no conoce Android: define **puertos** (interfaces) y los **adaptadores** los implementan.

## Módulos y capas

```mermaid
flowchart LR
  subgraph app[":app — adaptadores Android"]
    A1[Activities] --- A2[OrderTrackingService]
    A2 --- A3[Provider / Receivers / Notificaciones]
  end
  subgraph ui[":ui — presentación MVVM"]
    U1[Route + Screen] --> U2[ViewModel]
  end
  subgraph data[":data — dominio"]
    D1[Modelos y reglas] --> D2[Puertos: repositorios, PasswordHasher, Clock, EventRecorder]
  end
  subgraph persistence[":persistence — adaptadores de datos"]
    P1[Room: entidades y DAOs] --- P2[Room*Repository]
  end
  utils[":utils"]
  A1 --> U1
  U2 --> D2
  P2 -. implementa .-> D2
  app -- crea con RoomRepositories --> persistence
  data --> utils
```

| Módulo | Qué es | Depende de |
|---|---|---|
| `:utils` | Validación, formato, `OperationResult`. No conoce el negocio | nada |
| `:data` | **Dominio**: Kotlin puro (sin Android). Modelos, reglas, máquina de estados, cálculo de precios y puertos | `:utils` |
| `:persistence` | **Adaptadores de datos**: base Room y los repositorios que implementan los puertos de `:data` | `:data`, `:utils` |
| `:ui` | Presentación: ViewModels, estado y Composables sin estado. `AppContainer` recibe una fábrica de repositorios | `:data`, `:utils` |
| `:app` | Activities y componentes de plataforma (Service, Provider, Receivers, notificaciones). Une todo: crea la base y se la da a `AppContainer` | los demás |

`:ui` no ve Room: solo conoce los puertos de `:data`. Quien decide dónde viven los datos es `:app`, en `PizzeriaApplication`.

## Máquina de estados del pedido

`OrderTransitions` (en `:data`) es la única fuente de las transiciones válidas; `Order.changeStatus` y los repositorios la usan.

```mermaid
stateDiagram-v2
  [*] --> EnPreparacion
  EnPreparacion --> Listo
  Listo --> EnCamino: reparto
  Listo --> Entregado: retiro en local
  EnCamino --> Entregado
  EnPreparacion --> Cancelado
  Listo --> Cancelado
```

## Modelo de datos

```mermaid
erDiagram
  USER ||--o| CUSTOMER : "perfil de"
  USER ||--o| DELIVERY_PERSON : "perfil de"
  CUSTOMER ||--o{ ORDER : realiza
  ORDER ||--|{ ORDER_ITEM : contiene
  PRODUCT ||--o{ ORDER_ITEM : "se pide en"
  DELIVERY_PERSON ||--o{ ORDER : entrega
  USER ||--o{ ACTIVITY_EVENT : genera
  USER ||--o{ APP_NOTIFICATION : recibe
  PROMOTION }o--o| PRODUCT : aplica
```

| Tabla | Para qué | Restricciones e índices |
|---|---|---|
| `customers` | Clientes y sus preferencias | `phone` y `email` únicos (el correo sin distinguir mayúsculas) |
| `products` | Menú | único `(nameKey, category)` |
| `inventory` | Unidades por ingrediente | clave: ingrediente |
| `delivery_people` | Repartidores | `phone` único |
| `users` | Cuentas de acceso, con rol | `email` único; apunta a su cliente o repartidor |
| `orders` | Pedidos | índices en `status`, `customerId`, `createdAt`; un cliente con pedidos no se borra |
| `order_items` | Líneas: producto, tamaño, extras, cantidad y precio unitario | se borran con su pedido; un producto usado no se borra |
| `events` | Registro de actividad | índices en `timestamp` y `type` |
| `notifications` | Bandeja de cada usuario | índice `(recipientUserId, read)` |
| `promotions` | Promociones | si se borra su producto, queda sin producto |
| `meta` | Marcas internas (carga inicial hecha) | — |

El esquema de cada versión se exporta a `persistence/schemas`. La versión actual es la 2 (agrega el descuento de promoción a los pedidos, con `AutoMigration` y su prueba).

## Decisiones

- **Los repositorios en memoria quedan como dobles de prueba.** Los usan las pruebas de `:data` y `:ui`; la app usa Room.
- **Tamaño y extras ya se guardan.** `order_items` incluye `size`, `extraIds` y `unitPrice`. Hoy los pedidos se crean en tamaño mediano y sin extras, así que el total no cambia; los usa el formulario de pedidos.
- **Cuenta y persona son cosas distintas.** `UserAccount` es la cuenta de acceso; `User` (en `model`) es la persona del negocio de la que heredan `Customer` y `DeliveryPerson`.
- **El hasher ya existe, la política de contraseñas no.** `Pbkdf2PasswordHasher` protege las contraseñas de las cuentas de demostración desde el primer inicio.
- **Un solo `AppRepositories`.** Agrupa todos los puertos y es lo que `AppContainer` entrega a los ViewModels y a los componentes de plataforma.

## Patrones aplicados

| Patrón | Dónde |
|---|---|
| Puertos y adaptadores | Interfaces de `:data/repository`, implementadas en `:persistence` |
| MVVM con estado observable | ViewModels con `LiveData` y pantallas sin estado de negocio |
| Repositorio | `Room*Repository` |
| Máquina de estados | `OrderTransitions` |
| Inyección manual | `AppContainer` |
| Observador | `Flow` de Room hacia la interfaz y los avisos |
| Reglas puras y despachador | `NotificationRules` y `NotificationDispatcher` |
| Plantilla de pantalla | `PizzeriaScreenScaffold` y `AuthenticatedActivity` |

## Estructuras de Kotlin aplicadas

| Estructura | Ejemplo |
|---|---|
| `data class` | `OrderSnapshot`, estados de pantalla |
| `sealed class` / `interface` | `OperationResult`, `AppError`, `Recipient` |
| `enum class` | `OrderStatus`, `Role`, `NotificationChannelType` |
| `object` | `NotificationRules` |
| Herencia y clases abstractas | `Product` y sus subclases, `User` |
| Funciones de extensión | `ActivityEvent.localDateTime`, `toDomain` / `toEntity` |
| Funciones de orden superior | `runOperation`, `launchSafely` |
| Corrutinas y `Flow` | Repositorios, `RemindersWorker` |
| Anotaciones y reflexión | `@Promotional` |
