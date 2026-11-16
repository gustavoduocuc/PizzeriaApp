# PizzeriaApp

App Android (Kotlin y Jetpack Compose) para gestionar los pedidos de una pizzería. Es la migración de la app de consola `pizza-order-management`. La lógica de negocio se portó a un dominio puro, sin consola ni Android, cubierto por pruebas. La pantalla de inicio muestra en el emulador lo que antes se imprimía en la consola.

Convención de idioma: identificadores en inglés (clases, funciones, variables, paquetes y archivos); comentarios, KDoc, documentación y textos visibles en español.

## 1. Requisitos

| Requisito | Versión usada |
|---|---|
| Android Studio | build `AI-262.10968.63`, con su JDK incluido (JBR 25) |
| Android SDK | Platform `android-37.0`, Build Tools 36.0.0 |
| AVD | `Medium_Phone_API_37.0`: Medium Phone, API 37, imagen `google_apis_playstore` arm64-v8a |
| Gradle / AGP | 9.6.0 (wrapper) / 9.5.1 |
| Kotlin | 2.2.10 (Kotlin integrado de AGP) |
| `minSdk` / `targetSdk` / `compileSdk` | 26 / 37 / 37 |

Dependencias: las de la plantilla Empty Activity (Compose BOM 2026.02.01, Material 3, `activity-compose` 1.8.0, JUnit 4.13.2, `androidx.test.ext:junit`, Espresso y `ui-test-junit4`) más `kotlin-reflect` 2.2.10. Todas se declaran en `gradle/libs.versions.toml`.

Si compilas por terminal y `java` no está en el `PATH`, usa el JDK de Android Studio:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```

## 2. Cómo ejecutar en el emulador

1. Abre la carpeta `PizzeriaApp` en Android Studio (`File > Open...`) y espera a que termine la sincronización de Gradle.
2. En `Device Manager`, crea o inicia un AVD con API 26 o superior. Se probó con `Medium_Phone_API_37.0`.
3. Elige la configuración `app` y pulsa `Run`.

Por terminal, con el emulador encendido:

```bash
./gradlew installDebug
adb shell am start -n cl.duoc.pizzeriaapp/.MainActivity
```

### Qué se ve

- Arriba, el saludo **"Bienvenidos a la mejor pizzería de la ciudad"**.
- Debajo, una lista desplazable con tres bloques:
  1. **Menú**: los 6 productos con su categoría y precio. Cuatro Quesos y Combo Familiar llevan la marca "Promocionable: <descripción>".
  2. **Pedidos de ejemplo**: el resumen de los pedidos #1 (en preparación), #2 (listo), #3 (en camino) y #4 (Ana Pérez, 4 Cuatro Quesos, aceptado y en camino con Matías). Cada resumen muestra cliente, productos, subtotal, descuentos, IVA, total, estado, repartidor y notas.
  3. **Resumen integrado**: pedidos combinados con `+`, cliente y pedido desestructurados, productos promocionables, estructura de clases por reflection, validación de igualdad y validaciones de entrada.

El pedido #4 reemplaza los datos que en la consola tecleaba el usuario.

## 3. Cómo correr las pruebas

| Comando | Qué ejecuta |
|---|---|
| `./gradlew test` | 86 pruebas unitarias JVM (`app/src/test`) del dominio y del armado de la pantalla |
| `./gradlew connectedDebugAndroidTest` | Prueba de UI con Compose (`app/src/androidTest`); requiere un emulador o dispositivo encendido |
| `./gradlew assembleDebug` | Compila el APK de debug |

| Clase de prueba | Cubre |
|---|---|
| `domain/model/OrderTest` | Estados, desestructuración, entrega, operador `+` (id nuevo, cliente, fecha, estado), `combineOrders` y `acceptOrder` |
| `domain/service/OrderPricingTest` | Subtotal, descuentos, IVA y total ($38513.16, $20209.77, $23776.20), subtotal negativo |
| `domain/service/InputValidationTest` | Correo, cantidad (0, 1, 100, 101), periodo de promoción, `formatPhone` |
| `domain/service/EntityEqualityTest` | `==` y `===`, `hashCode`, `Set`, `CustomerRegistry` y `ProductCatalog` |
| `domain/service/PromotionsTest` | Promocionables del menú por anotación |
| `domain/service/ClassInspectorTest` | Estructura de `Order` por reflection |
| `domain/service/InventoryTest` | Ingredientes requeridos y faltantes, reabastecimiento, repartidor más cercano |
| `domain/service/OrderIdGeneratorTest` | Secuencia de ids y `reset()` |
| `domain/service/ReportsTest` | Texto de cada reporte y ausencia de salida por consola |
| `ui/home/HomeContentTest` | Contenido de la pantalla (menú, pedidos #1 a #4, seis secciones) |
| `HomeScreenTest` (instrumentada) | El saludo se muestra y la lista contiene los tres bloques y las seis secciones |

## 4. Estructura de paquetes

El código está en `app/src/main/java/cl/duoc/pizzeriaapp/`.

```text
cl.duoc.pizzeriaapp
├── MainActivity.kt              Greeting y Scaffold con la pantalla de inicio
├── domain
│   ├── annotations
│   │   └── Promotional.kt       @Promotional(description)
│   ├── model
│   │   ├── User.kt, Customer.kt, DeliveryPerson.kt
│   │   ├── Product.kt, ProductCategory.kt, Pizza.kt, FeaturedPizza.kt,
│   │   │   Beverage.kt, ExtraIngredient.kt, Combo.kt
│   │   └── Order.kt, OrderStatus.kt
│   └── service
│       ├── Constants.kt         Tasas, umbrales, regex, rangos, valores por defecto y textos
│       ├── Calculations.kt      calculateTotals, formatAmount, countPizzas
│       ├── Validations.kt       isValidEmail, formatPhone, isValidQuantity, isWithinPromotionPeriod
│       ├── Inventory.kt         Ingredientes, inventario y repartidor más cercano
│       ├── Promotions.kt        Productos promocionables por reflection
│       ├── ClassInspector.kt    Estructura de clases por reflection
│       ├── Registries.kt        CustomerRegistry y ProductCatalog (sin duplicados)
│       ├── OrderIdGenerator.kt  Única fuente de ids de pedido
│       ├── OrderOperations.kt   combineOrders (Result) y acceptOrder (OrderAcceptance)
│       ├── Reports.kt           ReportSection y reportes como datos
│       ├── AdvancedReport.kt    buildIntegratedSummary (6 secciones)
│       ├── SampleData.kt        Datos de ejemplo y de las demostraciones
│       └── TextUtils.kt         normalizeText
└── ui
    ├── home
    │   ├── HomeContent.kt       HomeContent, MenuItem y buildHomeContent()
    │   ├── HomeViewModel.kt     Calcula el contenido una sola vez
    │   └── HomeScreen.kt        HomeScreen, BlockHeader, MenuItemCard, ReportSectionCard y @Preview
    └── theme                    Tema Material 3 de la plantilla
```

Los textos fijos de la pantalla (saludo, títulos de los bloques y "Promocionable: %1$s") están en `app/src/main/res/values/strings.xml`.

## 5. Reglas de negocio

Los valores vienen de `domain/service/Constants.kt`.

| Regla | Valor | Constante |
|---|---|---|
| IVA | 19 %, sobre el subtotal menos los descuentos | `TAX_RATE` = 0.19 |
| Descuento por cantidad | 10 % del subtotal | `DISCOUNT_RATE` = 0.10 |
| Umbral del descuento por cantidad | más de 3 productos de categoría Pizza (incluye las destacadas) | `DISCOUNT_THRESHOLD` = 3 |
| Periodo de promoción | del 2026-11-01 al 2026-11-30, ambos incluidos | `PROMOTION_PERIOD` |
| Descuento de promoción | 15 % de la suma de los productos con `@Promotional` | `PROMOTION_DISCOUNT_RATE` = 0.15 |
| Rango de cantidades | 1 a 100 | `QUANTITY_RANGE` = 1..100 |
| Correo | `nombre@dominio.ext` | `EMAIL_REGEX` |
| Teléfono | 12 dígitos tras quitar espacios, guiones, paréntesis y "+" | `PHONE_REGEX` = `^\d{12}$`, `PHONE_SEPARATORS_REGEX` |
| Teléfono por defecto | `+00 (000) 000-0000` | `DEFAULT_PHONE` |
| Correo por defecto (no se notifica) | `correo@invalido.com` | `DEFAULT_EMAIL` |
| Separador de notas al combinar | ` \| ` | `NOTES_SEPARATOR` |

### Cálculo del total

```text
descuento por cantidad = subtotal * 10 %          si hay más de 3 pizzas; si no, 0
descuento de promoción = promocionables * 15 %    si la fecha está en el periodo; si no, 0
IVA                    = (subtotal - descuento por cantidad - descuento de promoción) * 19 %
total                  = subtotal - descuento por cantidad - descuento de promoción + IVA
```

Ambos descuentos parten de su base original. Un subtotal negativo lanza `IllegalArgumentException`.

### Pedidos

- **Estados:** un pedido solo avanza de `En preparación` a `Listo` y de `Listo` a `En camino`. Cualquier otra transición lanza `IllegalStateException`.
- **Combinación con `+`.** Las validaciones van en este orden:
  1. mismo cliente (`IllegalArgumentException`);
  2. misma fecha (`IllegalArgumentException`);
  3. ambos en preparación (`IllegalStateException`).

  El resultado es un pedido nuevo con id nuevo, y los originales no cambian.
- **Aceptación** (`acceptOrder`): verifica el stock y, si alcanza, deja el pedido listo, descuenta el inventario, asigna el repartidor disponible más cercano (queda en camino) y notifica si el cliente tiene un correo real. Si falta stock, retorna los faltantes sin modificar nada.

## 6. Conceptos de Kotlin aplicados

Rutas relativas a `app/src/main/java/cl/duoc/pizzeriaapp/`.

| Concepto | Dónde se usa |
|---|---|
| Variables, tipos y `const` | `domain/service/Constants.kt` (`const val TAX_RATE`, `val QUANTITY_RANGE: IntRange`) |
| Operadores y `in` | `domain/service/Calculations.kt`, `calculateTotals`; `domain/service/Validations.kt`, `isValidQuantity` e `isWithinPromotionPeriod` |
| `if`, `when` y `try` como expresión | `domain/service/Reports.kt`, `promotionPeriodLabel` (`if`); `domain/model/Order.kt`, `changeStatus` (`when`); `domain/service/OrderOperations.kt`, `combineOrders` (`try`) |
| Strings y plantillas | `domain/service/Reports.kt`, `buildOrderSummary`; `domain/service/Validations.kt`, `formatPhone` (`replace`, `substring`) |
| Funciones (con nombre, por defecto, de extensión, referencias) | `domain/service/Promotions.kt`, `findPromotionalProducts` (`::isPromotional`); `ui/home/HomeContent.kt`, `Product.toMenuItem()` |
| Colecciones | `domain/service/Inventory.kt`, `calculateRequiredIngredients` (`flatMap`, `groupBy`, `mapValues`) y `findMissingIngredients` (`mapNotNull`); `domain/service/Registries.kt` (`mutableSetOf`) |
| Arreglos | `domain/service/Reports.kt`, `buildDailyReport(orders: Array<Order>)` |
| POO, herencia y modificadores | `domain/model/User.kt` (`open`) → `Customer`, `DeliveryPerson`; `domain/model/Product.kt` (`abstract`) → `Pizza` (`open`) → `FeaturedPizza`; `domain/model/Order.kt` (`private set`) |
| `enum class` | `domain/model/OrderStatus.kt` y `domain/model/ProductCategory.kt` (propiedad `label`) |
| `object` | `domain/service/OrderIdGenerator.kt` (`AtomicInteger`, `internal fun reset()`) |
| `data class` y `sealed interface` | `domain/service/Reports.kt`, `ReportSection`; `domain/service/OrderOperations.kt`, `OrderAcceptance` (`Accepted`, `Rejected`) |
| Excepciones, `require` y `check` | `domain/model/Order.kt`, `plus`; `domain/service/Inventory.kt`, `restock`; `domain/service/Reports.kt`, `buildInventoryErrorDemo` (`try`/`catch`) |
| `Result` | `domain/service/OrderOperations.kt`, `combineOrders` |
| Null safety | `domain/model/Order.kt`, `deliveryPerson: DeliveryPerson?`; `domain/service/Reports.kt`, `buildNotification` (`?.takeIf`, `?.let`) y `buildOrderSummary` (`?:`) |
| Regex | `domain/service/Constants.kt`, `EMAIL_REGEX`, `PHONE_REGEX`, `PHONE_SEPARATORS_REGEX`; `domain/service/Validations.kt` |
| Ranges | `domain/service/Constants.kt`, `QUANTITY_RANGE` (`1..100`) y `PROMOTION_PERIOD` (`ClosedRange<LocalDate>`) |
| Anotaciones | `domain/annotations/Promotional.kt` (`@Target`, `@Retention(RUNTIME)`); uso en `domain/model/FeaturedPizza.kt` y `domain/model/Combo.kt` |
| Reflection (`kotlin-reflect`) | `domain/service/Promotions.kt` (`findAnnotation`); `domain/service/ClassInspector.kt` (`memberProperties`, `memberFunctions`, `declaredMemberFunctions`) |
| Sobrecarga de operadores | `domain/model/Order.kt`, `operator fun plus` |
| Desestructuración | `domain/model/Customer.kt` y `domain/model/Order.kt` (`component1..3`); `domain/service/AdvancedReport.kt`, `buildDestructuringSection`; `domain/service/Reports.kt`, `buildDailyReport` (`val (customer, _, total)`) |
| Igualdad `==` y `===` | `domain/model/Product.kt` y `domain/model/Customer.kt` (`equals`, `hashCode`); `domain/service/AdvancedReport.kt`, `buildProductEquality` |
| Jetpack Compose | `ui/home/HomeScreen.kt` (`LazyColumn`, `ElevatedCard`, `@Preview`); `MainActivity.kt` (`Greeting`, `stringResource`) |
| `ViewModel` | `ui/home/HomeViewModel.kt`; `MainActivity.kt` (`by viewModels()`) |

## 7. Equivalencias de nombres

| Español | Código | Archivo |
|---|---|---|
| Usuario | `User` | `domain/model/User.kt` |
| Cliente | `Customer` | `domain/model/Customer.kt` |
| Repartidor | `DeliveryPerson` | `domain/model/DeliveryPerson.kt` |
| Pedido | `Order` | `domain/model/Order.kt` |
| Estado del pedido (`estadoPedido`) | `OrderStatus` | `domain/model/OrderStatus.kt` |
| Producto | `Product` | `domain/model/Product.kt` |
| Categoría de producto | `ProductCategory` | `domain/model/ProductCategory.kt` |
| Pizza | `Pizza` | `domain/model/Pizza.kt` |
| Pizza destacada | `FeaturedPizza` | `domain/model/FeaturedPizza.kt` |
| Bebida | `Beverage` | `domain/model/Beverage.kt` |
| Ingrediente adicional | `ExtraIngredient` | `domain/model/ExtraIngredient.kt` |
| Combo | `Combo` | `domain/model/Combo.kt` |
| `@Promocionable` | `@Promotional` | `domain/annotations/Promotional.kt` |
| `detallarProducto()` | `describeProduct()` | `domain/model/Product.kt` |
| `entregarPedido()` | `deliverOrder()` | `domain/model/DeliveryPerson.kt` |
| Combinar pedidos con `+` | `Order.plus` | `domain/model/Order.kt` |
| Generador de ids de pedido | `OrderIdGenerator` | `domain/service/OrderIdGenerator.kt` |
| Sección de reporte | `ReportSection` | `domain/service/Reports.kt` |
| Pantalla de inicio | `HomeScreen` | `ui/home/HomeScreen.kt` |

Ingredientes del inventario (clave → etiqueta): `dough` → masa, `sauce` → salsa, `cheese` → queso, `pepperoni` → pepperoni, `vegetables` → verduras.

## 8. Decisiones de diseño

### Separación dominio / interfaz

`domain` no depende de Android ni hace entrada o salida.

- Las funciones de lectura de consola del legado (`readInput`, `readValidated`, `readX`) se eliminaron; se conservaron las validaciones puras.
- Los reportes retornan `ReportSection(title, lines)` con el mismo texto que imprimía la consola.
- Las funciones que antes imprimían retornan su resultado: `deliverOrder` el mensaje, `combineOrders` un `Result` y `acceptOrder` un `OrderAcceptance`.
- La interfaz (`ui`) solo presenta lo que calcula el dominio.
- Una prueba verifica que generar los reportes no escribe en `System.out`.

### Generador de ids

`OrderIdGenerator` es la única fuente de ids, secuencial desde 1 con `AtomicInteger`.

- **Corrige un defecto del legado.** Antes el pedido combinado conservaba el id y la fecha del pedido izquierdo y no comparaba fechas: podía repetir ids y aplicar la promoción a productos de otra fecha. Ahora `plus` exige la misma fecha y genera un id nuevo, solo cuando la combinación es válida.
- **El contenido se calcula una vez.** Como el generador es estado global, `HomeViewModel` arma el contenido una sola vez y los ids no cambian al recomponer ni al rotar.
- **Pruebas deterministas:** usan `reset()`, que es `internal`.

### Formato de teléfono

Se reemplazó el formato chileno de 9 dígitos por uno internacional literal:

1. se quitan espacios, guiones, paréntesis y "+";
2. se exigen exactamente 12 dígitos (2 de código de país y 10 de número);
3. se retorna `+CC (AAA) BBB-CCCC` armado solo con esos dígitos.

No se agregan prefijos. Los números de 9 dígitos y los códigos de país de 1 o 3 dígitos son inválidos.

### Desugaring

No se habilita core library desugaring: `minSdk` es 26 y `java.time.LocalDate` está disponible de forma nativa desde API 26. Si se baja `minSdk` por debajo de 26, habrá que activarlo.

### Otras decisiones

- **`kotlin-reflect`** se declara con `version.ref = "kotlin"`, así siempre coincide con el compilador.
- **Versiones de pruebas instrumentadas.** Se actualizaron `espresso-core` (3.5.1 → 3.7.0) y `androidx.test.ext:junit` (1.1.5 → 1.3.0) de la plantilla. Espresso 3.5.1 falla en API 35 o superior (`InputManager.getInstance`).
- **Ejemplo fijo en lugar de la consola.** El pedido que antes se ingresaba por consola es el del README del legado: Ana Pérez, 4 Cuatro Quesos, 2026-11-10, "Sin cebolla".
- **Títulos de los reportes.** Vienen del dominio, porque son parte de los datos. Los textos fijos de la pantalla están en `strings.xml`.
