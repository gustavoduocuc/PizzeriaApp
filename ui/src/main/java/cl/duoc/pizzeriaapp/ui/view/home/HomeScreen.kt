package cl.duoc.pizzeriaapp.ui.view.home

import cl.duoc.pizzeriaapp.ui.viewmodel.DaySummary
import androidx.compose.material3.TextButton
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.components.BlockHeader
import cl.duoc.pizzeriaapp.ui.motion.HOME_ENTRANCE_BLOCKS
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.motion.HomeEntranceEnter
import cl.duoc.pizzeriaapp.ui.motion.TextCrossfade
import cl.duoc.pizzeriaapp.ui.state.HomeUiState
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation
import cl.duoc.pizzeriaapp.ui.state.SummaryCardState
import cl.duoc.pizzeriaapp.ui.components.rememberDelayedCard
import cl.duoc.pizzeriaapp.ui.view.messageRes
import cl.duoc.pizzeriaapp.utils.format.formatAmount
import java.time.LocalDate

/** Etiqueta de pruebas de la tarjeta de resumen de Inicio. */
const val SUMMARY_CARD_TAG = "summary_card"

/** Etiqueta de pruebas de cada bloque de la entrada de Inicio, seguida de su índice (0, 1 o 2). */
const val HOME_ENTRANCE_TAG_PREFIX = "home_entrance_"

/**
 * true cuando el bloque de la entrada de Inicio terminó su Fade In. Las pruebas la usan porque
 * assertIsDisplayed no considera el alpha: un bloque con alpha 0 cuenta como mostrado.
 */
val HomeEntranceVisible = SemanticsPropertyKey<Boolean>("HomeEntranceVisible")

/**
 * Pantalla Inicio: encabezado (logotipo, saludo, texto y botones de acceso a cada sección, que llaman a
 * [onNavigate]), tarjeta de resumen y últimos pedidos (del más reciente al más antiguo), según [state]. El progreso de la tarjeta se muestra con el retraso anti-parpadeo; si la tarjeta está en error,
 * muestra el botón "Reintentar", que llama a [onRetry].
 *
 * Si [animateEntrance] es true, los tres bloques aparecen con un Fade In escalonado y se llama a
 * [onEntranceStarted] para que la entrada no se repita; si es false, se muestran de inmediato.
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
    onNavigate: (AppDestination) -> Unit = {},
    animateEntrance: Boolean = false,
    onEntranceStarted: () -> Unit = {},
    daySummary: DaySummary? = null,
    onActivity: (() -> Unit)? = null
) {
    val card = rememberDelayedCard(state.card)
    // Patrón para animar en la primera composición: el estado empieza en false y su destino es true.
    // Está en remember, así que la entrada sigue aunque animateEntrance cambie a false durante la animación.
    val entranceStates = remember {
        List(HOME_ENTRANCE_BLOCKS) { MutableTransitionState(!animateEntrance).apply { targetState = true } }
    }
    if (animateEntrance) {
        LaunchedEffect(Unit) { onEntranceStarted() }
    }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "greeting") {
            EntranceBlock(entranceStates, index = 0) { HomeHeader(onNavigate) }
        }
        // Siempre presente, aunque el resumen aún no llegue, para que su bloque exista desde el primer frame.
        item(key = "summary") {
            EntranceBlock(entranceStates, index = 1) {
                SummaryCard(card, onRetry = onRetry)
                if (daySummary != null && onActivity != null) DaySummaryCard(daySummary, onActivity)
            }
        }
        item(key = "recent_orders") {
            EntranceBlock(entranceStates, index = 2) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BlockHeader(stringResource(R.string.recent_orders_title))
                    // Mientras se cargan los datos no se afirma que no hay pedidos.
                    if (state.recentOrders.isEmpty() && card is SummaryCardState.Content) Text(stringResource(R.string.no_orders))
                    state.recentOrders.forEach { key(it.id) { RecentOrderCard(it) } }
                }
            }
        }
    }
}

/** Bloque de la entrada escalonada de Inicio: aparece con el Fade In de su posición ([index]). */
@Composable
private fun EntranceBlock(
    states: List<MutableTransitionState<Boolean>>,
    index: Int,
    content: @Composable () -> Unit
) {
    val state = states[index]
    AnimatedVisibility(
        visibleState = state,
        enter = HomeEntranceEnter[index],
        exit = ExitTransition.None,
        label = "home_entrance_$index",
        modifier = Modifier
            .testTag("$HOME_ENTRANCE_TAG_PREFIX$index")
            .semantics { this[HomeEntranceVisible] = state.isIdle && state.currentState }
    ) {
        content()
    }
}

/** Texto del resumen: totales y último cliente en líneas separadas, o el aviso de que no hay clientes. */
@Composable
fun summaryMessage(content: SummaryCardState.Content): String {
    val summary = content.summary
    val lastCustomerName = content.lastCustomerName
    return if (lastCustomerName == null) {
        stringResource(R.string.summary_empty)
    } else {
        listOf(
            stringResource(R.string.summary_customers, summary.totalCustomers),
            stringResource(R.string.summary_orders, summary.totalOrders),
            stringResource(R.string.summary_last_customer, lastCustomerName)
        ).joinToString("\n")
    }
}

/** Alto mínimo del contenido de la tarjeta de resumen: el de sus 3 líneas, para que el indicador no la achique. */
private val SUMMARY_CONTENT_MIN_HEIGHT = 80.dp

/** Etiqueta de pruebas del botón "Reintentar" de la tarjeta de resumen. */
const val SUMMARY_RETRY_BUTTON_TAG = "summary_retry_button"

/**
 * Tarjeta de resumen según [card]: con [SummaryCardState.Loading] muestra un indicador circular con el mensaje
 * de la operación; con [SummaryCardState.Error], el error con "Reintentar" ([onRetry]); con
 * [SummaryCardState.Content], el resumen. El cambio entre estados es un fundido secuencial, y el contenido
 * reserva un alto mínimo para que la tarjeta no cambie de tamaño.
 */
@Composable
fun SummaryCard(card: SummaryCardState, modifier: Modifier = Modifier, onRetry: () -> Unit = {}) {
    ElevatedCard(modifier = modifier.fillMaxWidth().testTag(SUMMARY_CARD_TAG)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.summary_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            AnimatedContent(
                targetState = card,
                transitionSpec = { TextCrossfade },
                label = "summary_content",
                modifier = Modifier.fillMaxWidth().heightIn(min = SUMMARY_CONTENT_MIN_HEIGHT)
            ) { shown ->
                when (shown) {
                    is SummaryCardState.Loading -> SummaryProgressContent(shown.operation.messageRes)
                    SummaryCardState.Error -> SummaryErrorContent(onRetry)
                    is SummaryCardState.Content -> Text(text = summaryMessage(shown), style = MaterialTheme.typography.bodyLarge)
                    SummaryCardState.Empty -> Unit
                }
            }
        }
    }
}

/** Mensaje de error y botón "Reintentar", centrados en la tarjeta de resumen. */
@Composable
private fun SummaryErrorContent(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.summary_error),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        OutlinedButton(onClick = onRetry, modifier = Modifier.testTag(SUMMARY_RETRY_BUTTON_TAG)) {
            Text(stringResource(R.string.summary_retry))
        }
    }
}

/** Indicador circular con el mensaje de la operación debajo, centrado en la tarjeta de resumen. */
@Composable
private fun SummaryProgressContent(@StringRes messageRes: Int) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircularProgressIndicator(modifier = Modifier.size(36.dp))
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen(HomeUiState(SummaryCardState.Content(PizzeriaSummary(3, 3, "Pedro Soto")), previewOrders))
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenEmptyPreview() {
    MaterialTheme {
        HomeScreen(HomeUiState(SummaryCardState.Content(PizzeriaSummary(0, 0, null))))
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenErrorPreview() {
    MaterialTheme {
        HomeScreen(HomeUiState(SummaryCardState.Error))
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenLoadingPreview() {
    MaterialTheme {
        HomeScreen(HomeUiState(SummaryCardState.Loading(LoadingOperation.LOADING_DATA)))
    }
}

/** Cifras del día y acceso al registro de actividad. */
@Composable
private fun DaySummaryCard(summary: DaySummary, onActivity: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.today_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.today_summary, summary.orders, summary.deliveries, summary.openAlerts))
            TextButton(onClick = onActivity) { Text(stringResource(R.string.view_activity_button)) }
        }
    }
}
