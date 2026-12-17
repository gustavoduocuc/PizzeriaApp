# Registro de cambios

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/). Cada etapa agrega aquí sus cambios.

## 2.0.0 (en desarrollo)

### Agregado
- Pantalla de recuperación con "Reintentar" y "Restablecer datos" cuando la base no se puede abrir o está dañada; la app ya no se cierra ni borra el archivo sin avisar.
- Baseline Profile (módulo `:baselineprofile` y `profileinstaller`) y comparación de release frente a debug en `docs/rendimiento.md`.
- Instrucciones para grabar la demostración con el build debug; captura 24 con un error real.
- Guardar una promoción dos veces seguidas ya no puede duplicarla.
- `scripts/demo-reset.sh --debug` para grabar las pantallas de acceso; medición de cuadros con GPU por hardware en `docs/rendimiento.md`.
- Guiones de humo y demostración, capturas y documentación reorganizada; versión 2.0.0.
- Manejo central de errores, "Reintentar", recuperación ante cierres, estados vacíos, botón "Agregar" y release firmado.
- Avisos automáticos con bandeja y preferencias, promociones publicables y portal del cliente.
- Asignación de repartidor, panel de entregas en vivo con tiempo estimado, línea de tiempo del pedido, registro de actividad con filtros y exportación, y resumen del día.
- Pedidos con tamaños, extras y preferencia de entrega; edición, eliminación con "Deshacer", búsqueda, filtros, orden y agrupación.
- Edición y eliminación de clientes y productos, disponibilidad del menú y activación de repartidores.
- Inicio de sesión con roles (administrador y cliente), bloqueo por intentos, sesión con expiración, recuperación y cambio de contraseña, y cierre de sesión (`docs/seguridad.md`).
- Persistencia con Room en el módulo nuevo `:persistence`: los pedidos, clientes, productos, repartidores, cuentas, eventos, avisos y promociones se guardan y sobreviven a cerrar la app. El esquema (versión 1) se exporta a `persistence/schemas`.
- Modelo ampliado en `:data`: tamaños de pizza (`PizzaSize`) con precio, líneas de pedido con extras (`OrderItem`), preferencia de entrega, preferencias del cliente, roles y cuentas, eventos de actividad, avisos y promociones.
- Máquina de estados del pedido (`OrderTransitions`), con retiro en local (Listo → Entregado).
- Puertos nuevos: `UserRepository`, `DeliveryPersonRepository`, `ActivityEventRepository`, `NotificationRepository`, `PromotionRepository`, `Clock`, `EventRecorder` y `PasswordHasher`.
- Datos iniciales en el primer inicio, con las cuentas de demostración (contraseñas hasheadas con PBKDF2).
- `docs/arquitectura.md` con los módulos, las capas y el modelo de datos.
- `scripts/verify-persistence.sh`: comprueba que un pedido sobrevive a `am force-stop`.

### Cambiado
- La entrega simulada solo ocurre con los tiempos de demostración activados.
- La app abre en el inicio de sesión; las pantallas exigen sesión y rol. Sin copia de seguridad de los datos.
- `AppContainer` recibe una fábrica de repositorios; la app usa los de Room. Los repositorios en memoria quedan solo como dobles de prueba.
- Crear, avanzar, cancelar y entregar un pedido quedan registrados como eventos.

### Corregido
- Botones de Inicio en pantallas compactas horizontales: las columnas se eligen según el ancho disponible, ninguna etiqueta se corta y se respetan los insets `safeDrawing`.

### Cambiado
- Se protegen en `.gitignore` los archivos de firma (`*.jks`, `*.keystore`, `keystore.properties`) y los `*.apk`.
