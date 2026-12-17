package cl.duoc.pizzeriaapp.ui.view.orders

import androidx.compose.animation.AnimatedContent
import cl.duoc.pizzeriaapp.ui.motion.TextCrossfade
import cl.duoc.pizzeriaapp.ui.components.AddFab
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import cl.duoc.pizzeriaapp.ui.components.EmptyState
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.service.DateFilter
import cl.duoc.pizzeriaapp.data.service.OrderFilter
import cl.duoc.pizzeriaapp.data.service.OrderSort
import cl.duoc.pizzeriaapp.utils.format.normalizeText
import cl.duoc.pizzeriaapp.ui.components.ConfirmDeleteDialog
import cl.duoc.pizzeriaapp.ui.components.SearchField
import cl.duoc.pizzeriaapp.ui.components.FilterChipsRow
import cl.duoc.pizzeriaapp.ui.components.SortMenu
import cl.duoc.pizzeriaapp.ui.components.UndoSnackbar
import cl.duoc.pizzeriaapp.ui.components.ProductImage
import cl.duoc.pizzeriaapp.ui.viewmodel.OrderListUiState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.data.cart.CartLine
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.data.service.OrderTotals
import cl.duoc.pizzeriaapp.data.service.calculateOrderTotals
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.components.FadingColumnItems
import cl.duoc.pizzeriaapp.ui.components.FieldError
import cl.duoc.pizzeriaapp.ui.components.rememberLastNonNull
import cl.duoc.pizzeriaapp.ui.motion.EmptyStateEnter
import cl.duoc.pizzeriaapp.ui.motion.ItemEnter
import cl.duoc.pizzeriaapp.ui.motion.ItemExit
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.state.CartLineUi
import cl.duoc.pizzeriaapp.ui.state.OrderField
import cl.duoc.pizzeriaapp.ui.state.canAdvance
import cl.duoc.pizzeriaapp.ui.state.canCancel
import cl.duoc.pizzeriaapp.ui.state.OrderFormUiState
import cl.duoc.pizzeriaapp.ui.navigation.ScrollToSectionEffect
import cl.duoc.pizzeriaapp.ui.components.OptionSelector
import cl.duoc.pizzeriaapp.ui.components.SectionCard
import cl.duoc.pizzeriaapp.ui.components.ValidatedTextField
import cl.duoc.pizzeriaapp.ui.components.BlockHeader
import cl.duoc.pizzeriaapp.utils.format.formatAmount
import java.time.LocalDate

/** Etiquetas de pruebas de la pestaña Pedidos. */
const val ORDER_QUANTITY_FIELD_TAG = "order_quantity_field"
const val ORDER_FILTERS_TAG = "order_filters"
const val ADD_TO_CART_BUTTON_TAG = "add_to_cart_button"
const val CONFIRM_ORDER_BUTTON_TAG = "confirm_order_button"

/** Etiquetas de pruebas de la tarjeta de un pedido y de sus botones, según el id del pedido. */
fun orderCardTag(orderId: Int) = "order_card_$orderId"
/** Etiqueta de prueba del elemento. */
fun orderAdvanceTag(orderId: Int) = "order_advance_$orderId"
/** Etiqueta de prueba del elemento. */
fun orderCancelTag(orderId: Int) = "order_cancel_$orderId"
/** Etiqueta de prueba del elemento. */
fun orderShareTag(orderId: Int) = "order_share_$orderId"
/** Etiqueta de prueba del elemento. */
fun orderEditTag(orderId: Int) = "order_edit_$orderId"
/** Etiqueta de prueba del elemento. */
fun orderDeleteTag(orderId: Int) = "order_delete_$orderId"
/** Etiqueta de prueba del elemento. */
fun orderAssignTag(orderId: Int) = "order_assign_$orderId"
const val AUTO_ASSIGN_TAG = "auto_assign"

/** Etiquetas de pruebas del diálogo de confirmación de cancelación. */
/** Etiqueta de pruebas del botón "Exportar pedidos". */
const val EXPORT_ORDERS_TAG = "export_orders"

const val CANCEL_DIALOG_CONFIRM_TAG = "cancel_dialog_confirm"
const val CANCEL_DIALOG_DISMISS_TAG = "cancel_dialog_dismiss"

/**
 * Pestaña Pedidos: formulario de pedido con carrito y vista previa de totales, y la lista de pedidos
 * (del más reciente al más antiguo) con el botón para avanzar su estado. El estado del formulario, el carrito
 * y los totales vienen del ViewModel ([form]), igual que las acciones.
 *
 * Si [section] es el formulario o el listado, la pantalla se desplaza hasta él y llama a [onSectionShown].
 * Mientras un pedido se procesa o se actualiza ([OrderFormUiState.busy]), los botones de envío están
 * deshabilitados. Cada tarjeta abre el detalle con [onOpenDetail]; "Cancelar" pide confirmación en un diálogo
 * y solo llama a [onCancel] si el usuario confirma.
 */
@Composable
fun OrdersScreen(
    customers: List<Customer>,
    products: List<Product>,
    orders: List<OrderSnapshot>,
    form: OrderFormUiState,
    onCustomerSelected: (Int) -> Unit,
    onDateChanged: (String) -> Unit,
    onProductSelected: (Int) -> Unit,
    onQuantityChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onAddToCart: () -> Unit,
    onRemoveFromCart: (line: CartLineUi) -> Unit,
    onConfirm: () -> Unit,
    onAdvanceStatus: (orderId: Int) -> Unit,
    onCancel: (orderId: Int) -> Unit,
    onShare: (order: OrderSnapshot) -> Unit,
    onOpenDetail: (orderId: Int) -> Unit,
    modifier: Modifier = Modifier,
    onExport: () -> Unit = {},
    section: ScreenSection = ScreenSection.TOP,
    onSectionShown: () -> Unit = {},
    sectionRequestId: Int = 0,
    list: OrderListUiState = OrderListUiState(orders = orders, total = orders.size),
    listActions: OrderListActions = OrderListActions(),
    formActions: OrderFormActions = OrderFormActions()
) {
    var pendingDeleteId by rememberSaveable { mutableStateOf<Int?>(null) }
    pendingDeleteId?.let { orderId ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_order_title, orderId),
            text = stringResource(R.string.delete_order_text),
            onConfirm = {
                pendingDeleteId = null
                listActions.onDelete(orderId)
            },
            onDismiss = { pendingDeleteId = null }
        )
    }
    var assigningId by rememberSaveable { mutableStateOf<Int?>(null) }
    assigningId?.let { orderId ->
        AssignCourierDialog(
            couriers = list.couriers,
            onAssign = { assigningId = null; listActions.onAssign(orderId, it) },
            onDismiss = { assigningId = null }
        )
    }
    val scope = rememberCoroutineScope()
    // Los filtros se pliegan para dejar los pedidos a la vista; con un filtro puesto siempre se muestran.
    var filtersExpanded by rememberSaveable { mutableStateOf(false) }
    val showFilters = filtersExpanded || list.filter != OrderFilter()
    val listState = rememberLazyListState()
    ScrollToSectionEffect(listState, section, onSectionShown, sectionRequestId)
    var pendingCancelId by rememberSaveable { mutableStateOf<Int?>(null) }
    pendingCancelId?.let { orderId ->
        CancelOrderDialog(
            orderId = orderId,
            onConfirm = {
                pendingCancelId = null
                onCancel(orderId)
            },
            onDismiss = { pendingCancelId = null }
        )
    }
    Box(modifier = modifier) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "form") {
            OrderForm(
                state = form,
                customers = customers,
                products = products,
                onCustomerSelected = onCustomerSelected,
                onDateChanged = onDateChanged,
                onProductSelected = onProductSelected,
                onQuantityChanged = onQuantityChanged,
                onNotesChanged = onNotesChanged,
                onAddToCart = onAddToCart,
                onRemoveFromCart = onRemoveFromCart,
                onConfirm = onConfirm,
                actions = formActions
            )
        }
        item(key = "list_title") {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                BlockHeader(stringResource(R.string.orders_list_title), modifier = Modifier.weight(1f))
                TextButton(onClick = { filtersExpanded = !showFilters }, modifier = Modifier.testTag(ORDER_FILTERS_TAG)) {
                    Text(stringResource(R.string.filters_button))
                }
                TextButton(onClick = onExport, enabled = list.total > 0, modifier = Modifier.testTag(EXPORT_ORDERS_TAG)) {
                    Text(stringResource(R.string.export_orders_button))
                }
            }
        }
        if (showFilters) item(key = "filters") { OrderFilters(list.filter, listActions) }
        if (list.orders.isEmpty() && list.total > 0) {
            item(key = "no_match") { EmptyState(stringResource(R.string.no_orders_match)) }
        }
        val card: @Composable (OrderSnapshot, Modifier) -> Unit = { order, itemModifier ->
            SwipeToDelete(onSwiped = { pendingDeleteId = order.id }, modifier = itemModifier) {
                OrderCard(
                    order = order,
                    onAdvanceStatus = { onAdvanceStatus(order.id) },
                    onCancel = { pendingCancelId = order.id },
                    onShare = { onShare(order) },
                    onClick = { onOpenDetail(order.id) },
                    busy = form.busy,
                    onEdit = {
                        formActions.onEdit(order.id)
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    onDelete = { pendingDeleteId = order.id },
                    onAssign = { assigningId = order.id }
                )
            }
        }
        if (list.filter.grouped) {
            list.orders.groupBy { it.status }.toSortedMap().forEach { (status, group) ->
                stickyHeader(key = "header_${status.name}") {
                    Surface(Modifier.fillMaxWidth()) {
                        Text("${status.label} (${group.size})", style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
                items(group, key = { it.id }) { card(it, Modifier.animateItem()) }
            }
        } else {
            items(list.orders, key = { it.id }) { card(it, Modifier.animateItem()) }
        }
    }
    val formHidden by remember { derivedStateOf { listState.firstVisibleItemIndex > 1 } }
    if (formHidden && list.deletedOrderId == null) {
        AddFab({ scope.launch { listState.animateScrollToItem(0) } }, Modifier.align(Alignment.BottomEnd))
    }
    list.deletedOrderId?.let { id ->
        UndoSnackbar(
            message = stringResource(R.string.order_deleted, id),
            onUndo = listActions.onUndo,
            onTimeout = listActions.onUndoExpired,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
    }
}

/** Acciones de búsqueda, filtros, orden y eliminación del listado. */
data class OrderListActions(
    val onQuery: (String) -> Unit = {},
    val onStatus: (OrderStatus) -> Unit = {},
    val onDates: (DateFilter) -> Unit = {},
    val onSort: (OrderSort) -> Unit = {},
    val onDirection: () -> Unit = {},
    val onGrouped: () -> Unit = {},
    val onDelete: (Int) -> Unit = {},
    val onUndo: () -> Unit = {},
    val onUndoExpired: () -> Unit = {},
    val onAssign: (Int, Long?) -> Unit = { _, _ -> }
)

/** Acciones del formulario sobre tamaño, extras, entrega y edición. */
data class OrderFormActions(
    val onSize: (PizzaSize) -> Unit = {},
    val onExtra: (Product) -> Unit = {},
    val onDeliveryType: (DeliveryType) -> Unit = {},
    val onAddress: (String) -> Unit = {},
    val onInstructions: (String) -> Unit = {},
    val onTime: (String) -> Unit = {},
    val onEdit: (Int) -> Unit = {},
    val onCancelEdit: () -> Unit = {}
)

@Composable
private fun OrderFilters(filter: OrderFilter, actions: OrderListActions) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SearchField(filter.query, actions.onQuery, stringResource(R.string.search_orders))
        FilterChipsRow(OrderStatus.entries, { it in filter.statuses }, { it.label }, actions.onStatus)
        FilterChipsRow(DateFilter.entries, { it == filter.dates }, { it.label }, actions.onDates)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SortMenu(OrderSort.entries, filter.sort, { it.label }, actions.onSort, filter.ascending, actions.onDirection)
            FilterChip(filter.grouped, actions.onGrouped, { Text(stringResource(R.string.group_by_status)) })
        }
    }
}

/** Deslizar la tarjeta pide eliminarla; la confirmación decide, así que la tarjeta vuelve a su sitio. */
@Composable
private fun SwipeToDelete(onSwiped: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val state = rememberSwipeToDismissBoxState()
    val scope = rememberCoroutineScope()
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        onDismiss = {
            onSwiped()
            scope.launch { state.reset() }
        },
        backgroundContent = {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.CenterEnd) {
                Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            }
        }
    ) { content() }
}

/**
 * Formulario de pedido sin estado: cliente, fecha, carrito, notas, vista previa y confirmación
 * (deshabilitada mientras hay un pedido procesándose, [OrderFormUiState.busy]).
 */
@Composable
fun OrderForm(
    state: OrderFormUiState,
    customers: List<Customer>,
    products: List<Product>,
    onCustomerSelected: (Int) -> Unit,
    onDateChanged: (String) -> Unit,
    onProductSelected: (Int) -> Unit,
    onQuantityChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onAddToCart: () -> Unit,
    onRemoveFromCart: (CartLineUi) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    actions: OrderFormActions = OrderFormActions()
) {
    val title = state.editingId?.let { stringResource(R.string.edit_order_title, it) } ?: stringResource(R.string.new_order_title)
    val homeLabel = stringResource(R.string.delivery_home)
    val pickupLabel = stringResource(R.string.delivery_pickup)
    SectionCard(title = title, modifier = modifier) {
        var customerQuery by rememberSaveable { mutableStateOf("") }
        var searching by rememberSaveable { mutableStateOf(false) }
        if (searching) SearchField(customerQuery, { customerQuery = it }, stringResource(R.string.search_customer))
        val matching = customers.filter { customerQuery.isBlank() || normalizeText(it.name).contains(normalizeText(customerQuery)) }
        Row(verticalAlignment = Alignment.CenterVertically) {
        OptionSelector(
            label = stringResource(R.string.order_customer_label),
            options = matching,
            selectedIndex = state.customerIndex?.let { customers.getOrNull(it) }?.let { matching.indexOf(it) }?.takeIf { it >= 0 },
            optionLabel = { it.name },
            onSelect = { index -> onCustomerSelected(customers.indexOf(matching[index])) },
            modifier = Modifier.weight(1f)
        )
            IconButton(onClick = { searching = !searching; customerQuery = "" }) {
                Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search_customer))
            }
        }
        ValidatedTextField(
            value = state.date,
            onValueChange = onDateChanged,
            label = stringResource(R.string.order_date_label),
            error = state.visibleError(OrderField.DATE)
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OptionSelector(
                label = stringResource(R.string.order_product_label),
                options = products,
                selectedIndex = state.productIndex,
                optionLabel = { it.name },
                onSelect = onProductSelected,
                modifier = Modifier.weight(1f),
                optionContent = { product -> ProductOption(product, state.promotionPercentOf(product)) }
            )
            ValidatedTextField(
                value = state.quantity,
                onValueChange = onQuantityChanged,
                label = stringResource(R.string.order_quantity_label),
                error = null,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.width(110.dp).testTag(ORDER_QUANTITY_FIELD_TAG)
            )
        }
        FieldError(state.visibleError(OrderField.QUANTITY))
        state.productIndex?.let { products.getOrNull(it) }?.let { selected ->
            state.promotionPercentOf(selected)?.let { percent -> PromotionPrice(selected.price, percent) }
        }
        if (state.productIndex?.let { products.getOrNull(it) }?.category == ProductCategory.PIZZA) {
            Text(stringResource(R.string.size_label), style = MaterialTheme.typography.titleSmall)
            FilterChipsRow(PizzaSize.entries, { it == state.size }, { it.label }, actions.onSize)
            val extras = products.filter { it.category == ProductCategory.EXTRA_INGREDIENT }
            if (extras.isNotEmpty()) {
                Text(stringResource(R.string.extras_label), style = MaterialTheme.typography.titleSmall)
                extras.forEach { extra ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(extra in state.extras, { actions.onExtra(extra) })
                        Text("${extra.name} (${formatAmount(extra.price)})")
                    }
                }
            }
        }
        OutlinedButton(
            onClick = onAddToCart,
            enabled = state.canAddToCart,
            modifier = Modifier.fillMaxWidth().testTag(ADD_TO_CART_BUTTON_TAG)
        ) {
            Text(stringResource(R.string.add_to_cart_button))
        }
        CartLines(state.cartLines, onRemoveFromCart)
        ValidatedTextField(
            value = state.notes,
            onValueChange = onNotesChanged,
            label = stringResource(R.string.order_notes_label),
            error = null,
            singleLine = false
        )
        var deliveryExpanded by rememberSaveable { mutableStateOf(false) }
        val showDelivery = deliveryExpanded || state.editingId != null || state.hasTimeError ||
            state.deliveryType != DeliveryType.DELIVERY || state.instructions.isNotEmpty() || state.preferredTime.isNotEmpty()
        TextButton(onClick = { deliveryExpanded = !showDelivery }) { Text(stringResource(R.string.delivery_options_button)) }
        if (showDelivery) {
            Text(stringResource(R.string.delivery_label), style = MaterialTheme.typography.titleSmall)
            FilterChipsRow(
                DeliveryType.entries, { it == state.deliveryType },
                { if (it == DeliveryType.DELIVERY) homeLabel else pickupLabel }, actions.onDeliveryType
            )
            if (state.deliveryType == DeliveryType.DELIVERY) {
                ValidatedTextField(state.address, actions.onAddress, stringResource(R.string.delivery_address), error = null)
                ValidatedTextField(state.instructions, actions.onInstructions, stringResource(R.string.delivery_instructions), error = null)
            }
            ValidatedTextField(
                state.preferredTime, actions.onTime, stringResource(R.string.delivery_time),
                error = if (state.hasTimeError) stringResource(R.string.delivery_time_error) else null
            )
        }
        val totals = state.totals
        // Mientras sale, sigue mostrando los últimos totales calculados.
        val shownTotals = rememberLastNonNull(totals)
        AnimatedVisibility(visible = totals != null, enter = ItemEnter, exit = ItemExit, label = "totals_preview") {
            shownTotals?.let { TotalsPreview(it, state.taxPercent) }
        }
        Button(
            onClick = onConfirm,
            enabled = state.canConfirm,
            modifier = Modifier.fillMaxWidth().testTag(CONFIRM_ORDER_BUTTON_TAG)
        ) {
            Text(stringResource(if (state.editingId == null) R.string.confirm_order_button else R.string.save_order_button))
        }
        if (state.editingId != null) {
            TextButton(onClick = actions.onCancelEdit) { Text(stringResource(R.string.cancel_edit_button)) }
        }
    }
}

/** Etiqueta de pruebas de la fila de precios con promoción de un producto. */
const val PROMOTION_PRICE_TAG = "promotion_price"

/** Opción del selector de productos: el nombre y, si tiene promoción, su precio con descuento. */
@Composable
private fun ProductOption(product: Product, percent: Int?) {
    Column {
        Text(product.name)
        if (percent != null) PromotionPrice(product.price, percent)
    }
}

/** Precio original tachado, precio con descuento y la etiqueta "-X %". */
@Composable
fun PromotionPrice(price: Double, percent: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.testTag(PROMOTION_PRICE_TAG),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(formatAmount(price), style = MaterialTheme.typography.bodySmall, textDecoration = TextDecoration.LineThrough)
        Text(formatAmount(price * (100 - percent) / 100.0), style = MaterialTheme.typography.bodyMedium)
        Text(
            stringResource(R.string.promotion_percent_label, percent),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Líneas del carrito con su subtotal y el botón para quitarlas, o el aviso de carrito vacío.
 * Las líneas y el aviso aparecen y desaparecen con fade.
 */
@Composable
fun CartLines(lines: List<CartLineUi>, onRemove: (CartLineUi) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = stringResource(R.string.cart_title), style = MaterialTheme.typography.titleSmall)
        // El aviso entra después de que termina la salida de la última línea, para no superponerse con ella.
        AnimatedVisibility(visible = lines.isEmpty(), enter = EmptyStateEnter, exit = ItemExit, label = "cart_empty") {
            Text(text = stringResource(R.string.cart_empty), style = MaterialTheme.typography.bodyMedium)
        }
        FadingColumnItems(items = lines, key = { Triple(it.product, it.size, it.extras) }, label = "cart_line") { line ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(
                        R.string.cart_line,
                        lineName(line),
                        line.quantity,
                        formatAmount(line.subtotal)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { onRemove(line) }) {
                    Text(stringResource(R.string.remove_button))
                }
            }
        }
    }
}

private fun lineName(line: CartLineUi): String {
    val detail = listOfNotNull(line.size.label.takeIf { line.size != PizzaSize.MEDIUM }) + line.extras.map { "+ ${it.name}" }
    return if (detail.isEmpty()) line.product.name else "${line.product.name} (${detail.joinToString(", ")})"
}

/** Vista previa de los totales del carrito, calculada con las mismas reglas que un pedido confirmado. */
@Composable
fun TotalsPreview(totals: OrderTotals, taxPercent: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = stringResource(R.string.totals_preview_title), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(R.string.totals_subtotal, formatAmount(totals.subtotal)))
        Text(stringResource(R.string.totals_quantity_discount, formatAmount(totals.quantityDiscount)))
        Text(stringResource(R.string.totals_promotion_discount, formatAmount(totals.promotionDiscount)))
        if (totals.campaignDiscount > 0.0) {
            Text(stringResource(R.string.totals_campaign_discount, formatAmount(totals.campaignDiscount)))
        }
        Text(stringResource(R.string.totals_tax, taxPercent, formatAmount(totals.tax)))
        Text(
            text = stringResource(R.string.totals_total, formatAmount(totals.total)),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

/**
 * Tarjeta de un pedido: el cliente como título y, como descripción, el estado, el total y la fecha, más los
 * productos y el repartidor. Tocarla llama a [onClick]. "Actualizar" avanza el estado y "Cancelar" lo cancela
 * (cada uno solo si el estado lo permite y no hay una operación de pedidos en curso, [busy]); "Compartir"
 * siempre está disponible.
 */
@Composable
fun OrderCard(
    order: OrderSnapshot,
    onAdvanceStatus: () -> Unit,
    onCancel: () -> Unit,
    onShare: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    onAssign: () -> Unit = {}
) {
    ElevatedCard(onClick = onClick, modifier = modifier.fillMaxWidth().testTag(orderCardTag(order.id))) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProductImage(order.lines.firstOrNull()?.productName ?: order.products)
                Text(text = order.customerName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (order.status == OrderStatus.IN_PREPARATION) {
                    IconButton(onClick = onEdit, enabled = !busy, modifier = Modifier.testTag(orderEditTag(order.id))) {
                        Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit_button))
                    }
                }
                IconButton(onClick = onDelete, enabled = !busy, modifier = Modifier.testTag(orderDeleteTag(order.id))) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete_button))
                }
            }
            AnimatedContent(order.status, transitionSpec = { TextCrossfade }, label = "order_status") { status ->
                Text(
                    text = stringResource(R.string.order_card_description, status.label, formatAmount(order.total), order.date.toString()),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Text(text = stringResource(R.string.order_card_number, order.id), style = MaterialTheme.typography.bodySmall)
            Text(text = order.products, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.order_delivery_person, order.deliveryPersonName ?: stringResource(R.string.unassigned)),
                style = MaterialTheme.typography.bodyMedium
            )
            if (order.status == OrderStatus.READY && order.deliveryType == DeliveryType.DELIVERY) {
                TextButton(onClick = onAssign, enabled = !busy, modifier = Modifier.testTag(orderAssignTag(order.id))) {
                    Text(stringResource(R.string.assign_courier_button))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                OrderActionButton(
                    text = stringResource(R.string.update_order_button),
                    onClick = onAdvanceStatus,
                    enabled = order.canAdvance && !busy,
                    modifier = Modifier.weight(1f).testTag(orderAdvanceTag(order.id))
                )
                OrderActionButton(
                    text = stringResource(R.string.cancel_order_button),
                    onClick = onCancel,
                    enabled = order.canCancel && !busy,
                    modifier = Modifier.weight(1f).testTag(orderCancelTag(order.id))
                )
                OrderActionButton(
                    text = stringResource(R.string.share_button),
                    onClick = onShare,
                    enabled = true,
                    modifier = Modifier.weight(1f).testTag(orderShareTag(order.id))
                )
            }
        }
    }
}

@Composable
private fun OrderActionButton(text: String, onClick: () -> Unit, enabled: Boolean, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 8.dp),
        modifier = modifier
    ) {
        Text(text = text, maxLines = 1)
    }
}

/** Diálogo que pide confirmar la cancelación del pedido [orderId]; cancelar es irreversible. */
@Composable
fun CancelOrderDialog(orderId: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.cancel_dialog_title, orderId)) },
        text = { Text(stringResource(R.string.cancel_dialog_text)) },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.testTag(CANCEL_DIALOG_CONFIRM_TAG)) {
                Text(stringResource(R.string.cancel_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag(CANCEL_DIALOG_DISMISS_TAG)) {
                Text(stringResource(R.string.cancel_dialog_dismiss))
            }
        }
    )
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
fun OrdersScreenPreview() {
    val menu = createMenu()
    val cart = Cart(listOf(CartLine(menu[1], 2), CartLine(menu[4], 1)))
    MaterialTheme {
        OrdersScreen(
            customers = listOf(Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100")),
            products = menu,
            orders = listOf(
                OrderSnapshot(8, LocalDate.of(2026, 11, 5), "Luis Rojas", "Pepperoni x2", 21396.20, OrderStatus.READY, null)
            ),
            form = OrderFormUiState(cart = cart, totals = calculateOrderTotals(cart.products(), LocalDate.of(2026, 11, 5))),
            onCustomerSelected = {}, onDateChanged = {}, onProductSelected = {}, onQuantityChanged = {},
            onNotesChanged = {}, onAddToCart = {}, onRemoveFromCart = {}, onConfirm = {}, onAdvanceStatus = {},
            onCancel = {}, onShare = {}, onOpenDetail = {}
        )
    }
}

/** Lista de repartidores disponibles con su carga, y la asignación automática (null). */
@Composable
private fun AssignCourierDialog(couriers: List<DeliveryStatus>, onAssign: (Long?) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.assign_courier_button)) },
        text = {
            Column {
                if (couriers.isEmpty()) Text(stringResource(R.string.no_couriers))
                couriers.forEach { courier ->
                    TextButton(onClick = { onAssign(courier.id) }) {
                        Text(stringResource(R.string.courier_option, courier.name, courier.activeDeliveries, courier.distanceKm.toString()))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAssign(null) }, enabled = couriers.isNotEmpty(), modifier = Modifier.testTag(AUTO_ASSIGN_TAG)) {
                Text(stringResource(R.string.auto_assign_button))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.keep_button)) } }
    )
}
