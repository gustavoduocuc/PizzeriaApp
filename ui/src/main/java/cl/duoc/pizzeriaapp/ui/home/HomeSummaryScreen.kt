package cl.duoc.pizzeriaapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.utils.format.formatAmount
import java.time.LocalDate

/** Etiqueta de pruebas de la tarjeta de resumen de Inicio. */
const val SUMMARY_CARD_TAG = "summary_card"

/** Cantidad máxima de pedidos recientes que muestra Inicio. */
private const val RECENT_ORDERS_LIMIT = 5

/**
 * Pestaña Inicio: saludo, tarjeta de resumen y últimos pedidos (del más reciente al más antiguo).
 * [summary] es null mientras se cargan los datos.
 */
@Composable
fun HomeSummaryScreen(summary: PizzeriaSummary?, orders: List<OrderSnapshot>, modifier: Modifier = Modifier) {
    val recentOrders = orders.takeLast(RECENT_ORDERS_LIMIT).reversed()
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "greeting") { Greeting() }
        if (summary != null) {
            item(key = "summary") { SummaryCard(summary) }
        }
        item(key = "recent_orders_title") { BlockHeader(stringResource(R.string.recent_orders_title)) }
        if (recentOrders.isEmpty()) {
            item(key = "no_orders") { Text(stringResource(R.string.no_orders)) }
        }
        items(recentOrders, key = { it.id }) { RecentOrderCard(it) }
    }
}

/** Texto del resumen: totales y último cliente en líneas separadas, o el aviso de que no hay clientes. */
@Composable
fun summaryMessage(summary: PizzeriaSummary): String {
    val lastCustomerName = summary.lastCustomerName
    return if (summary.totalCustomers == 0 || lastCustomerName == null) {
        stringResource(R.string.summary_empty)
    } else {
        listOf(
            stringResource(R.string.summary_customers, summary.totalCustomers),
            stringResource(R.string.summary_orders, summary.totalOrders),
            stringResource(R.string.summary_last_customer, lastCustomerName)
        ).joinToString("\n")
    }
}

/** Tarjeta con el mensaje de resumen. */
@Composable
fun SummaryCard(summary: PizzeriaSummary, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth().testTag(SUMMARY_CARD_TAG)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.summary_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = summaryMessage(summary), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/** Tarjeta de un pedido reciente: id, cliente, total y estado. */
@Composable
fun RecentOrderCard(order: OrderSnapshot, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.order_header, order.id, order.customerName),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(text = order.status.label, style = MaterialTheme.typography.bodyMedium)
            }
            Text(text = formatAmount(order.total), style = MaterialTheme.typography.titleSmall)
        }
    }
}

private val previewOrders = listOf(
    OrderSnapshot(1, LocalDate.of(2026, 11, 5), "Luis Rojas", "Pepperoni x2", 21396.20, OrderStatus.IN_PREPARATION, null),
    OrderSnapshot(2, LocalDate.of(2026, 10, 20), "Marta Silva", "Cuatro Quesos x1", 11888.10, OrderStatus.READY, null)
)

@Preview(showBackground = true)
@Composable
fun HomeSummaryScreenPreview() {
    MaterialTheme {
        HomeSummaryScreen(PizzeriaSummary(3, 3, "Pedro Soto"), previewOrders)
    }
}

@Preview(showBackground = true)
@Composable
fun HomeSummaryScreenEmptyPreview() {
    MaterialTheme {
        HomeSummaryScreen(PizzeriaSummary(0, 0, null), emptyList())
    }
}
