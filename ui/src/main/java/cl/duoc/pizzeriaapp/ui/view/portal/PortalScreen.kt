package cl.duoc.pizzeriaapp.ui.view.portal

import cl.duoc.pizzeriaapp.ui.components.EmptyState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.service.DateFilter
import cl.duoc.pizzeriaapp.data.service.OrderSort
import cl.duoc.pizzeriaapp.data.service.localDateTime
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.components.FilterChipsRow
import cl.duoc.pizzeriaapp.ui.components.ProductImage
import cl.duoc.pizzeriaapp.ui.components.SortMenu
import cl.duoc.pizzeriaapp.ui.components.ValidatedTextField
import cl.duoc.pizzeriaapp.ui.motion.MotionTokens
import cl.duoc.pizzeriaapp.ui.view.notifications.ChannelPreferences
import cl.duoc.pizzeriaapp.ui.viewmodel.PortalOrder
import cl.duoc.pizzeriaapp.ui.viewmodel.PortalUiState
import cl.duoc.pizzeriaapp.utils.format.formatAmount
import java.time.format.DateTimeFormatter

/** Secciones del portal del cliente. */
enum class PortalTab(val label: String, val icon: ImageVector) {
    ORDERS("Mis pedidos", Icons.AutoMirrored.Filled.ReceiptLong),
    HISTORY("Historial", Icons.Filled.History),
    PROMOTIONS("Promociones", Icons.Filled.LocalOffer),
    PROFILE("Perfil", Icons.Filled.Person)
}

/** Etiqueta de prueba del elemento. */
fun portalTabTag(tab: PortalTab) = "portal_tab_${tab.name}"
const val PORTAL_SAVE_TAG = "portal_save"

/** Acciones que dispara el portal. */
data class PortalActions(
    val onStatus: (OrderStatus) -> Unit = {},
    val onDates: (DateFilter) -> Unit = {},
    val onSort: (OrderSort) -> Unit = {},
    val onOpenOrder: (Int) -> Unit = {},
    val onShare: (OrderSnapshot) -> Unit = {},
    val onSaveProfile: (phone: String, address: String, favorite: String, promotions: Boolean) -> Unit = { _, _, _, _ -> },
    val onChannel: (NotificationChannelType, Boolean) -> Unit = { _, _ -> },
    val onNotifications: () -> Unit = {},
    val onChangePassword: () -> Unit = {},
    val onSignOut: () -> Unit = {}
)

/** Portal del cliente. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortalScreen(
    state: PortalUiState,
    unread: Int,
    channels: Map<NotificationChannelType, Boolean>,
    actions: PortalActions,
    snackbar: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    var tab by rememberSaveable { mutableStateOf(PortalTab.ORDERS) }
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(tab.label) },
                actions = {
                    IconButton(onClick = actions.onNotifications) {
                        BadgedBox(badge = { if (unread > 0) Badge { Text("$unread") } }) {
                            Icon(Icons.Filled.Notifications, contentDescription = stringResource(R.string.screen_notifications))
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                PortalTab.entries.forEach {
                    NavigationBarItem(
                        selected = it == tab, onClick = { tab = it }, modifier = Modifier.testTag(portalTabTag(it)),
                        icon = { Icon(it.icon, contentDescription = null) }, label = { Text(it.label, maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (tab) {
                PortalTab.ORDERS -> {
                    if (state.active.isEmpty()) item { EmptyState(stringResource(R.string.portal_no_active)) }
                    items(state.active, key = { "active_${it.order.id}" }) { ActiveOrderCard(it, actions.onOpenOrder) }
                }
                PortalTab.HISTORY -> {
                    item(key = "filters") {
                        Column {
                            FilterChipsRow(
                                listOf(OrderStatus.DELIVERED, OrderStatus.CANCELLED), { it in state.filter.statuses },
                                { it.label }, actions.onStatus
                            )
                            FilterChipsRow(DateFilter.entries, { it == state.filter.dates }, { it.label }, actions.onDates)
                            SortMenu(listOf(OrderSort.DATE, OrderSort.TOTAL), state.filter.sort, { it.label }, actions.onSort)
                        }
                    }
                    if (state.history.isEmpty()) item { EmptyState(stringResource(R.string.portal_no_history)) }
                    items(state.history, key = { "past_${it.id}" }) { HistoryCard(it, actions) }
                }
                PortalTab.PROMOTIONS -> {
                    if (state.promotions.isEmpty()) item { EmptyState(stringResource(R.string.no_promotions)) }
                    items(state.promotions, key = { "promo_${it.promotion.id}" }) { item ->
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                ProductImage(item.productName.orEmpty())
                                Column {
                                    if (item.isNew) Badge { Text(stringResource(R.string.new_badge)) }
                                    Text(item.promotion.title, style = MaterialTheme.typography.titleMedium)
                                    Text(item.promotion.description)
                                    Text(
                                        stringResource(
                                            R.string.promotion_summary, item.promotion.discountPercent,
                                            item.promotion.validFrom.toString(), item.promotion.validUntil.toString()
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
                PortalTab.PROFILE -> state.customer?.let { customer ->
                    item(key = "profile") { Profile(customer, channels, actions) }
                }
            }
        }
    }
}

@Composable
private fun ActiveOrderCard(item: PortalOrder, onOpen: (Int) -> Unit) {
    val order = item.order
    val colors = if (item.arriving) CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    else CardDefaults.elevatedCardColors()
    ElevatedCard(onClick = { onOpen(order.id) }, colors = colors, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (item.arriving) Text(stringResource(R.string.portal_arriving), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.order_detail_title, order.id), style = MaterialTheme.typography.titleMedium)
            Text(order.products)
            Text(stringResource(R.string.order_status, order.status.label))
            item.eta?.let { eta ->
                val progress by animateFloatAsState(eta.fraction, tween(MotionTokens.MEDIUM), label = "portal_eta")
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                Text(if (eta.isDue) stringResource(R.string.eta_due) else stringResource(R.string.eta_remaining, eta.label))
            }
            val format = DateTimeFormatter.ofPattern("dd-MM HH:mm")
            item.timeline.forEach {
                Text("${it.localDateTime().format(format)} · ${it.message}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun HistoryCard(order: OrderSnapshot, actions: PortalActions) {
    ElevatedCard(onClick = { actions.onOpenOrder(order.id) }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(stringResource(R.string.order_detail_title, order.id), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.order_card_description, order.status.label, formatAmount(order.total), order.date.toString()))
            Text(order.products)
            TextButton(onClick = { actions.onShare(order) }) { Text(stringResource(R.string.share_button)) }
        }
    }
}

@Composable
private fun Profile(customer: Customer, channels: Map<NotificationChannelType, Boolean>, actions: PortalActions) {
    var phone by rememberSaveable { mutableStateOf(customer.phone) }
    var address by rememberSaveable { mutableStateOf(customer.address) }
    var favorite by rememberSaveable { mutableStateOf(customer.preferences.favoritePizza.orEmpty()) }
    var promotions by rememberSaveable { mutableStateOf(customer.preferences.acceptsPromotions) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(customer.name, style = MaterialTheme.typography.titleLarge)
        ValidatedTextField(phone, { phone = it }, stringResource(R.string.customer_phone_label), error = null)
        ValidatedTextField(address, { address = it }, stringResource(R.string.customer_address_label), error = null)
        ValidatedTextField(favorite, { favorite = it }, stringResource(R.string.favorite_pizza_label), error = null)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(promotions, { promotions = it })
            Text(stringResource(R.string.filter_accepts_promotions))
        }
        Button(
            onClick = { actions.onSaveProfile(phone, address, favorite, promotions) },
            modifier = Modifier.fillMaxWidth().testTag(PORTAL_SAVE_TAG)
        ) { Text(stringResource(R.string.save_button)) }
        Text(stringResource(R.string.screen_notifications), style = MaterialTheme.typography.titleMedium)
        ChannelPreferences(channels.filterKeys { it == NotificationChannelType.ORDERS || it == NotificationChannelType.PROMOTIONS }, actions.onChannel)
        OutlinedButton(onClick = actions.onChangePassword, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.menu_change_password))
        }
        OutlinedButton(onClick = actions.onSignOut, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.menu_sign_out))
        }
    }
}
