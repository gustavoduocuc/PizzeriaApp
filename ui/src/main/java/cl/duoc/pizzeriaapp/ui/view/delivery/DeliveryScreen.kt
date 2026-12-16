package cl.duoc.pizzeriaapp.ui.view.delivery

import cl.duoc.pizzeriaapp.ui.viewmodel.DeliveryPanelUiState
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Switch
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.ui.R
import java.time.LocalDate

/** Etiquetas de pruebas de la tarjeta de un repartidor (por nombre) y de su botón de entrega (por pedido). */
fun deliveryCardTag(name: String) = "delivery_card_$name"
/** Etiqueta de prueba del elemento. */
fun confirmDeliveryTag(orderId: Int) = "confirm_delivery_$orderId"

/**
 * Seguimiento de repartidores sin estado: una tarjeta por repartidor con su disponibilidad y, si lleva un
 * pedido, su número y cliente con el botón "Confirmar entrega" ([onConfirmDelivery]), deshabilitado mientras
 * hay una entrega confirmándose ([busy]).
 */
@Composable
fun DeliveryScreen(
    deliveryPeople: List<DeliveryStatus>,
    onConfirmDelivery: (orderId: Int) -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false,
    onActiveChanged: (id: Long, active: Boolean) -> Unit = { _, _ -> },
    panel: DeliveryPanelUiState? = null,
    onPanelStatus: (OrderStatus?) -> Unit = {},
    onDemoTimes: (Boolean) -> Unit = {}
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(deliveryPeople, key = { it.name }) { person ->
            DeliveryCard(person, onConfirmDelivery, busy, onActiveChanged)
        }
        // El panel entra después de los repartidores: si apareciera antes, la lista quedaría anclada en él.
        if (panel != null && deliveryPeople.isNotEmpty()) {
            item(key = "panel") { DeliveryPanelHeader(panel, onPanelStatus, onDemoTimes) }
            items(panel.deliveries, key = { "live_${it.order.id}" }) { LiveDeliveryCard(it, Modifier.animateItem()) }
        }
    }
}

@Composable
private fun DeliveryCard(
    person: DeliveryStatus,
    onConfirmDelivery: (Int) -> Unit,
    busy: Boolean,
    onActiveChanged: (Long, Boolean) -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth().testTag(deliveryCardTag(person.name))) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(person.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(if (person.isAvailable) R.string.delivery_available else R.string.delivery_busy),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(stringResource(R.string.delivery_distance, person.distanceKm.toString()), style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Switch(person.isActive, { onActiveChanged(person.id, it) })
                Text(stringResource(if (person.isActive) R.string.person_active else R.string.person_inactive))
            }
            val order = person.order
            if (order == null) {
                Text(stringResource(R.string.delivery_no_order), style = MaterialTheme.typography.bodyMedium)
            } else {
                Text(
                    stringResource(R.string.delivery_assigned_order, order.id, order.customerName),
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedButton(
                    onClick = { onConfirmDelivery(order.id) },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag(confirmDeliveryTag(order.id))
                ) {
                    Text(stringResource(R.string.confirm_delivery_button))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DeliveryScreenPreview() {
    val order = OrderSnapshot(3, LocalDate.of(2026, 11, 20), "Pedro Soto", "Pepperoni x2", 21396.20, OrderStatus.ON_THE_WAY, "Valentina")
    MaterialTheme {
        DeliveryScreen(
            deliveryPeople = listOf(
                DeliveryStatus("Carlos", "+56 (911) 111-1111", 5.0, true, null),
                DeliveryStatus("Valentina", "+56 (922) 222-2222", 2.0, false, order)
            ),
            onConfirmDelivery = {}
        )
    }
}
