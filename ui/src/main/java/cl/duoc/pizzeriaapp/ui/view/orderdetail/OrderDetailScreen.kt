package cl.duoc.pizzeriaapp.ui.view.orderdetail

import androidx.compose.animation.AnimatedContent
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import cl.duoc.pizzeriaapp.ui.motion.TextCrossfade
import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.data.service.localDateTime
import java.time.format.DateTimeFormatter
import cl.duoc.pizzeriaapp.ui.components.ProductImage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.state.OrderDetailUiState
import cl.duoc.pizzeriaapp.utils.format.formatAmount
import java.time.LocalDate

const val ORDER_DETAIL_TAG = "order_detail"
const val ORDER_DETAIL_SHARE_TAG = "order_detail_share"
const val ORDER_DETAIL_EMAIL_TAG = "order_detail_email"
const val ORDER_NOT_FOUND_TAG = "order_not_found"
const val ORDER_NOT_FOUND_HOME_TAG = "order_not_found_home"
const val ORDER_DETAIL_LOADING_TAG = "order_detail_loading"

/**
 * Detalle de un pedido sin estado: según [state] muestra un indicador mientras cargan los datos, todos los
 * datos del pedido con los botones de compartir y enviar por correo, o "Pedido no encontrado" con un botón
 * para volver a Inicio ([onBackHome]).
 */
@Composable
fun OrderDetailScreen(
    state: OrderDetailUiState,
    onShare: () -> Unit,
    onEmail: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
    timeline: List<ActivityEvent> = emptyList()
) {
    when (state) {
        OrderDetailUiState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(modifier = Modifier.testTag(ORDER_DETAIL_LOADING_TAG))
        }
        is OrderDetailUiState.Found -> OrderDetailContent(state.order, onShare, onEmail, modifier, timeline)
        OrderDetailUiState.NotFound -> OrderNotFound(onBackHome, modifier)
    }
}

@Composable
private fun OrderDetailContent(
    order: OrderSnapshot, onShare: () -> Unit, onEmail: () -> Unit, modifier: Modifier, timeline: List<ActivityEvent>
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ElevatedCard(modifier = Modifier.fillMaxWidth().testTag(ORDER_DETAIL_TAG)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OrderHeader(order)
                Text(stringResource(R.string.order_detail_customer, order.customerName), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.order_detail_date, order.date.toString()), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.order_detail_products, order.products), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.totals_total, formatAmount(order.total)), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.order_status, order.status.label), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.order_delivery_person, order.deliveryPersonName ?: stringResource(R.string.unassigned)),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f).testTag(ORDER_DETAIL_SHARE_TAG)) {
                Text(stringResource(R.string.share_button), maxLines = 1)
            }
            Button(onClick = onEmail, modifier = Modifier.weight(1f).testTag(ORDER_DETAIL_EMAIL_TAG)) {
                Text(stringResource(R.string.email_button), maxLines = 1)
            }
        }
        if (timeline.isNotEmpty()) {
            Text(stringResource(R.string.timeline_title), style = MaterialTheme.typography.titleMedium)
            val format = DateTimeFormatter.ofPattern("dd-MM HH:mm")
            timeline.forEach { event ->
                Text("${event.localDateTime().format(format)} · ${event.message}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun OrderNotFound(onBackHome: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.order_not_found),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.testTag(ORDER_NOT_FOUND_TAG)
        )
        Button(onClick = onBackHome, modifier = Modifier.testTag(ORDER_NOT_FOUND_HOME_TAG)) {
            Text(stringResource(R.string.back_home_button))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OrderDetailScreenPreview() {
    val order = OrderSnapshot(5, LocalDate.of(2026, 11, 20), "Pedro Soto", "Pepperoni x2", 21396.20, OrderStatus.ON_THE_WAY, "Valentina")
    MaterialTheme { OrderDetailScreen(OrderDetailUiState.Found(order), onShare = {}, onEmail = {}, onBackHome = {}) }
}

@Preview(showBackground = true)
@Composable
fun OrderNotFoundPreview() {
    MaterialTheme { OrderDetailScreen(OrderDetailUiState.NotFound, onShare = {}, onEmail = {}, onBackHome = {}) }
}

/** Encabezado: imagen a la izquierda y, junto a ella, el número y el estado. */
@Composable
private fun OrderHeader(order: OrderSnapshot) {
    ConstraintLayout(Modifier.fillMaxWidth()) {
        val (image, title, status) = createRefs()
        ProductImage(
            order.lines.firstOrNull()?.productName ?: order.products,
            Modifier.constrainAs(image) {
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
            }
        )
        Text(
            stringResource(R.string.order_detail_title, order.id),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.constrainAs(title) {
                top.linkTo(parent.top)
                start.linkTo(image.end, margin = 12.dp)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )
        AnimatedContent(
            order.status, transitionSpec = { TextCrossfade }, label = "detail_status",
            modifier = Modifier.constrainAs(status) {
                top.linkTo(title.bottom)
                start.linkTo(title.start)
            }
        ) { Text(it.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
    }
}
