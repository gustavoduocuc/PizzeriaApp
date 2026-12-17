package cl.duoc.pizzeriaapp.ui.view.delivery

import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.components.FilterChipsRow
import cl.duoc.pizzeriaapp.ui.motion.MotionTokens
import cl.duoc.pizzeriaapp.ui.viewmodel.DeliveryPanelUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.LiveDelivery

/** Etiqueta de prueba del elemento. */
fun liveDeliveryTag(orderId: Int) = "live_delivery_$orderId"

/** Encabezado del panel: tiempos de demostración y filtro por estado. */
@Composable
fun DeliveryPanelHeader(state: DeliveryPanelUiState, onStatus: (OrderStatus?) -> Unit, onDemoTimes: (Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.live_deliveries_title), style = MaterialTheme.typography.titleLarge)
        // Toda la fila activa el interruptor: objetivo táctil amplio y una sola etiqueta para lectores de pantalla.
        Row(
            Modifier.fillMaxWidth().toggleable(state.demoTimes, role = Role.Switch, onValueChange = onDemoTimes),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Switch(state.demoTimes, null)
            Text(stringResource(R.string.demo_times_label))
        }
        FilterChipsRow(listOf(OrderStatus.READY, OrderStatus.ON_THE_WAY), { it == state.status }, { it.label }, { onStatus(it) })
        if (state.deliveries.isEmpty()) Text(stringResource(R.string.no_live_deliveries))
    }
}

/** Tarjeta en vivo de una entrega, con barra de avance y tiempo estimado. */
@Composable
fun LiveDeliveryCard(delivery: LiveDelivery, modifier: Modifier = Modifier) {
    val order = delivery.order
    ElevatedCard(modifier.fillMaxWidth().testTag(liveDeliveryTag(order.id))) {
        Column(Modifier.padding(12.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.delivery_assigned_order, order.id, order.customerName), style = MaterialTheme.typography.titleMedium)
            Text("${order.status.label} · ${order.deliveryPersonName ?: stringResource(R.string.unassigned)}")
            order.address?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            delivery.eta?.let { eta ->
                val progress by animateFloatAsState(eta.fraction, tween(MotionTokens.MEDIUM), label = "eta")
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                Text(if (eta.isDue) stringResource(R.string.eta_due) else stringResource(R.string.eta_remaining, eta.label))
            }
        }
    }
}
