# Seguridad

## Medidas

| Medida | Cómo |
|---|---|
| Contraseñas | PBKDF2-HMAC-SHA256, sal aleatoria de 16 bytes y 120 000 vueltas; comparación en tiempo constante. Nunca en texto plano |
| Política | Mínimo 8 caracteres, con mayúscula, minúscula, número y símbolo, sin contener el correo |
| Bloqueo | 5 fallos seguidos bloquean la cuenta 5 minutos |
| Mensajes | El mismo para correo desconocido y contraseña errónea; pedir un código responde igual exista o no la cuenta |
| Recuperación | Código de 6 dígitos (`SecureRandom`), guardado como hash, vence en 10 min y admite 3 intentos |
| Sesión | En DataStore; expira con 15 min sin actividad |
| Pantallas | `FLAG_SECURE` en las pantallas con contraseñas |
| Datos | Sin copia de seguridad (`allowBackup=false`); no se escriben correos, contraseñas ni códigos en Logcat |

## Inicio de sesión

```mermaid
sequenceDiagram
  participant U as Usuario
  participant L as LoginActivity
  participant C as LoginUseCase
  participant R as Room / DataStore
  U->>L: correo y contraseña
  L->>C: login()
  C->>R: buscar cuenta
  alt bloqueada
    C-->>L: Locked(hasta)
  else contraseña incorrecta
    C->>R: sumar fallo (5 = bloqueo) y registrar evento
    C-->>L: Rejected (mensaje genérico)
  else correcta
    C->>R: guardar sesión y registrar evento
    C-->>L: Success(rol)
    L-->>U: inicio según el rol
  end
```

## Recuperación de contraseña

```mermaid
stateDiagram-v2
  [*] --> IngresarCorreo
  IngresarCorreo --> CodigoEnviado: solicitar código (respuesta genérica)
  CodigoEnviado --> NuevaContrasena: código válido y vigente
  CodigoEnviado --> CodigoEnviado: código incorrecto (quedan intentos)
  CodigoEnviado --> IngresarCorreo: vencido o sin intentos
  NuevaContrasena --> [*]: contraseña cambiada, sesión cerrada
```

El código llega como notificación del canal «Seguridad» (`RecoveryCodeSender`). Para enviarlo por correo basta cambiar ese adaptador.

## Permisos por rol

| Pantalla | Administrador | Cliente |
|---|---|---|
| Inicio, Pedidos, Clientes, Productos, Repartidores, detalle de cualquier pedido | Sí | No |
| Portal del cliente | No | Sí |
| Detalle de un pedido propio | Sí | Sí |
| Actividad y promociones | Sí | No |
| Notificaciones | Sí | Sí |
| Cambiar contraseña | Sí | Sí |

El rol repartidor no tiene acceso en esta versión. Sin sesión, con la sesión expirada o con otro rol, la app vuelve al inicio de sesión; un enlace `pizzeriaapp://pedido/{id}` continúa al pedido después de ingresar.
