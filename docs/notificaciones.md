# Notificaciones automáticas

| Regla | Condición | Destinatario | Canal |
|---|---|---|---|
| Estado del pedido | En preparación, En camino o Entregado | Cliente | Pedidos |
| Por llegar | ETA ≤ 3 min (demostración: ≤ 15 s) | Cliente | Pedidos |
| Preparación demorada | En preparación > 20 min (demostración: 30 s) | Administrador | Alertas |
| Listo sin repartidor | Listo a domicilio > 10 min (demostración: 30 s) | Administrador | Recordatorios |
| Entrega atrasada | ETA vencido sin entregar | Administrador | Alertas |
| Promoción | Publicada y vigente | Clientes que aceptan promociones | Promociones |

Cada aviso se envía una sola vez (clave por regla y entidad), se guarda en la bandeja del destinatario salvo que haya desactivado el canal, y las alertas quedan además abiertas en la actividad. En el sistema solo se muestra lo dirigido a la cuenta con la sesión abierta. La cuenta bloqueada se registra como alerta en la actividad.

```mermaid
flowchart TD
  C[Cambian pedidos o promociones] --> D[NotificationDispatcher]
  W[RemindersWorker: cada 15 min o cada 15 s en demostración] --> D
  D --> R[NotificationRules.evaluate]
  R --> K{¿clave ya enviada?}
  K -- sí --> X[se ignora]
  K -- no --> A[alerta: evento abierto]
  K -- no --> P{¿canal activo?}
  P -- sí --> B[bandeja + aviso del sistema]
```

Los tiempos de demostración se activan en la pantalla Repartidores. Una promoción vigente con descuento asignada a un producto se aplica al crear un pedido (se guarda con él y no se recalcula después); si el producto ya recibe otro descuento por las reglas existentes, solo cuenta el mayor.
