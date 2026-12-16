# Manejo de errores

```mermaid
flowchart LR
  E[Excepción en un adaptador] --> M[appErrorOf]
  M --> R[OperationResult.Failure]
  R --> VM[ViewModel]
  VM --> UI[Mensaje]
  C[Falla la carga inicial] --> RE[Mensaje + Reintentar]
  E2[Excepción no capturada] --> H[CrashRecovery] --> L[Reinicio en el acceso + alerta en la actividad]
```

| Error | Mensaje | Recuperación |
|---|---|---|
| Validation | El de la regla que falló | Corregir el dato |
| NotFound | No se encontró lo que buscabas | Volver a la lista |
| Conflict | La operación choca con datos que ya existen | Cambiar el dato duplicado |
| Unauthorized | No tienes permiso para hacer esto | Ingresar con otra cuenta |
| SessionExpired | La sesión expiró; vuelve a ingresar | Ingresar de nuevo |
| Storage | No se pudo acceder a los datos. Revisa el espacio disponible e inténtalo de nuevo | Reintentar |
| Unexpected | Ocurrió un error inesperado. Inténtalo de nuevo | Reintentar |

- Los ViewModels lanzan con `launchSafely` o con el seguimiento de progreso: ninguna excepción llega a la interfaz.
- `RemindersWorker` devuelve `Result.retry()`.
- Ante una excepción no capturada la app anota solo el tipo de error, vuelve al acceso y avisa. Si falla otra vez en menos de 10 s, deja actuar al sistema.
- En debug, `StrictMode` avisa en Logcat del acceso a disco o red en el hilo principal.
- Si la base no se puede abrir o está dañada al arrancar, se muestra una pantalla con "Reintentar" y "Restablecer datos" (pide confirmación, borra la base y la sesión y vuelve a cargar los datos iniciales). El archivo dañado no se borra solo, y el evento queda en la actividad cuando la base vuelve a abrirse. Un daño que aparezca con la app en uso no pasa por esta pantalla.
- Prueba de estrés: [`evidencias/v2/monkey.txt`](evidencias/v2/monkey.txt) (5000 eventos, sin cierres).
