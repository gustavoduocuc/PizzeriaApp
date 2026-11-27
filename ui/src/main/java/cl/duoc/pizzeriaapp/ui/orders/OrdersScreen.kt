package cl.duoc.pizzeriaapp.ui.orders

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
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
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
import cl.duoc.pizzeriaapp.data.service.TAX_RATE
import cl.duoc.pizzeriaapp.data.service.calculateOrderTotals
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.components.FadingColumnItems
import cl.duoc.pizzeriaapp.ui.components.FieldError
import cl.duoc.pizzeriaapp.ui.components.rememberLastNonNull
import cl.duoc.pizzeriaapp.ui.motion.EmptyStateEnter
import cl.duoc.pizzeriaapp.ui.motion.ItemEnter
import cl.duoc.pizzeriaapp.ui.motion.ItemExit
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.navigation.ScrollToSectionEffect
import cl.duoc.pizzeriaapp.ui.components.OptionSelector
import cl.duoc.pizzeriaapp.ui.components.SectionCard
import cl.duoc.pizzeriaapp.ui.components.ValidatedTextField
import cl.duoc.pizzeriaapp.ui.home.BlockHeader
import cl.duoc.pizzeriaapp.utils.format.formatAmount
import java.time.LocalDate

/** Etiquetas de pruebas de la pestaña Pedidos. */
const val ORDER_QUANTITY_FIELD_TAG = "order_quantity_field"
const val ADD_TO_CART_BUTTON_TAG = "add_to_cart_button"
const val CONFIRM_ORDER_BUTTON_TAG = "confirm_order_button"

/** Guarda el estado del formulario al rotar o recrear la pantalla. */
private val OrderFormStateSaver: Saver<OrderFormState, Any> = listSaver(
    save = {
        listOf(it.customerIndex ?: -1, it.date, it.notes, it.productIndex ?: -1, it.quantity, it.touched.map(OrderField::name))
    },
    restore = { values ->
        @Suppress("UNCHECKED_CAST")
        OrderFormState(
            customerIndex = (values[0] as Int).takeIf { it >= 0 },
            date = values[1] as String,
            notes = values[2] as String,
            productIndex = (values[3] as Int).takeIf { it >= 0 },
            quantity = values[4] as String,
            touched = (values[5] as List<String>).map(OrderField::valueOf).toSet()
        )
    }
)

/**
 * Pestaña Pedidos: formulario de pedido con carrito y vista previa de totales, y la lista de pedidos
 * (del más reciente al más antiguo) con el botón para avanzar su estado. El carrito vive en el ViewModel;
 * [onConfirm] recibe una función para limpiar las notas si el pedido se crea.
 *
 * Si [section] es el formulario o el listado, la pantalla se desplaza hasta él y llama a [onSectionShown].
 * Mientras [busy] es true (su operación está en curso), los botones de envío están deshabilitados.
 */
@Composable
fun OrdersScreen(
    customers: List<Customer>,
    products: List<Product>,
    cart: Cart,
    orders: List<OrderSnapshot>,
    onAddToCart: (product: Product, quantity: Int) -> Unit,
    onRemoveFromCart: (product: Product) -> Unit,
    onConfirm: (customer: Customer, date: LocalDate, notes: String?, onSuccess: () -> Unit) -> Unit,
    onAdvanceStatus: (orderId: Int) -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false,
    section: ScreenSection = ScreenSection.TOP,
    onSectionShown: () -> Unit = {}
) {
    var formState by rememberSaveable(stateSaver = OrderFormStateSaver) { mutableStateOf(OrderFormState()) }
    val listState = rememberLazyListState()
    ScrollToSectionEffect(listState, section, onSectionShown)
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "form") {
            OrderForm(
                state = formState,
                customers = customers,
                products = products,
                cart = cart,
                onStateChange = { formState = it },
                onAddToCart = {
                    val product = formState.productIndex?.let(products::getOrNull)
                    val quantity = formState.quantityValue
                    if (product != null && quantity != null) onAddToCart(product, quantity)
                },
                onRemoveFromCart = onRemoveFromCart,
                onConfirm = {
                    val customer = formState.customerIndex?.let(customers::getOrNull)
                    val date = formState.dateValue
                    if (customer != null && date != null) {
                        onConfirm(customer, date, formState.notes) { formState = formState.copy(notes = "") }
                    }
                },
                busy = busy
            )
        }
        item(key = "list_title") { BlockHeader(stringResource(R.string.orders_list_title)) }
        items(orders.reversed(), key = { it.id }) { order ->
            OrderCard(order, onAdvanceStatus = { onAdvanceStatus(order.id) }, busy = busy)
        }
    }
}

/**
 * Formulario de pedido sin estado: cliente, fecha, carrito, notas, vista previa y confirmación
 * (deshabilitada mientras hay un pedido procesándose, [busy]).
 */
@Composable
fun OrderForm(
    state: OrderFormState,
    customers: List<Customer>,
    products: List<Product>,
    cart: Cart,
    onStateChange: (OrderFormState) -> Unit,
    onAddToCart: () -> Unit,
    onRemoveFromCart: (Product) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false
) {
    SectionCard(title = stringResource(R.string.new_order_title), modifier = modifier) {
        OptionSelector(
            label = stringResource(R.string.order_customer_label),
            options = customers,
            selectedIndex = state.customerIndex,
            optionLabel = { it.name },
            onSelect = { onStateChange(state.copy(customerIndex = it)) },
            modifier = Modifier.fillMaxWidth()
        )
        ValidatedTextField(
            value = state.date,
            onValueChange = { onStateChange(state.update(OrderField.DATE, it)) },
            label = stringResource(R.string.order_date_label),
            error = state.visibleError(OrderField.DATE)
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OptionSelector(
                label = stringResource(R.string.order_product_label),
                options = products,
                selectedIndex = state.productIndex,
                optionLabel = { it.name },
                onSelect = { onStateChange(state.copy(productIndex = it)) },
                modifier = Modifier.weight(1f)
            )
            ValidatedTextField(
                value = state.quantity,
                onValueChange = { onStateChange(state.update(OrderField.QUANTITY, it)) },
                label = stringResource(R.string.order_quantity_label),
                error = null,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.width(110.dp).testTag(ORDER_QUANTITY_FIELD_TAG)
            )
        }
        FieldError(state.visibleError(OrderField.QUANTITY))
        OutlinedButton(
            onClick = onAddToCart,
            enabled = state.canAddToCart,
            modifier = Modifier.fillMaxWidth().testTag(ADD_TO_CART_BUTTON_TAG)
        ) {
            Text(stringResource(R.string.add_to_cart_button))
        }
        CartLines(cart, onRemoveFromCart)
        ValidatedTextField(
            value = state.notes,
            onValueChange = { onStateChange(state.copy(notes = it)) },
            label = stringResource(R.string.order_notes_label),
            error = null,
            singleLine = false
        )
        val date = state.dateValue
        val totals = if (!cart.isEmpty && date != null) calculateOrderTotals(cart.products(), date) else null
        // Mientras sale, sigue mostrando los últimos totales calculados.
        val shownTotals = rememberLastNonNull(totals)
        AnimatedVisibility(visible = totals != null, enter = ItemEnter, exit = ItemExit, label = "totals_preview") {
            shownTotals?.let { TotalsPreview(it) }
        }
        Button(
            onClick = onConfirm,
            enabled = state.canConfirm(cart.isEmpty) && !busy,
            modifier = Modifier.fillMaxWidth().testTag(CONFIRM_ORDER_BUTTON_TAG)
        ) {
            Text(stringResource(R.string.confirm_order_button))
        }
    }
}

/**
 * Líneas del carrito con su subtotal y el botón para quitarlas, o el aviso de carrito vacío.
 * Las líneas y el aviso aparecen y desaparecen con fade.
 */
@Composable
fun CartLines(cart: Cart, onRemove: (Product) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = stringResource(R.string.cart_title), style = MaterialTheme.typography.titleSmall)
        // El aviso entra después de que termina la salida de la última línea, para no superponerse con ella.
        AnimatedVisibility(visible = cart.isEmpty, enter = EmptyStateEnter, exit = ItemExit, label = "cart_empty") {
            Text(text = stringResource(R.string.cart_empty), style = MaterialTheme.typography.bodyMedium)
        }
        FadingColumnItems(items = cart.lines, key = { it.product }, label = "cart_line") { line ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(
                        R.string.cart_line,
                        line.product.name,
                        line.quantity,
                        formatAmount(line.product.price * line.quantity)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { onRemove(line.product) }) {
                    Text(stringResource(R.string.remove_button))
                }
            }
        }
    }
}

/** Vista previa de los totales del carrito, calculada con las mismas reglas que un pedido confirmado. */
@Composable
fun TotalsPreview(totals: OrderTotals, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = stringResource(R.string.totals_preview_title), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(R.string.totals_subtotal, formatAmount(totals.subtotal)))
        Text(stringResource(R.string.totals_quantity_discount, formatAmount(totals.quantityDiscount)))
        Text(stringResource(R.string.totals_promotion_discount, formatAmount(totals.promotionDiscount)))
        Text(stringResource(R.string.totals_tax, (TAX_RATE * 100).toInt(), formatAmount(totals.tax)))
        Text(
            text = stringResource(R.string.totals_total, formatAmount(totals.total)),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

/**
 * Tarjeta de un pedido con sus datos y el botón para avanzar su estado (deshabilitado si ya está en camino
 * o si hay una operación de pedidos en curso, [busy]).
 */
@Composable
fun OrderCard(order: OrderSnapshot, onAdvanceStatus: () -> Unit, modifier: Modifier = Modifier, busy: Boolean = false) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.order_title, order.id, order.date.toString()),
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = order.customerName, style = MaterialTheme.typography.bodyLarge)
            Text(text = order.products, style = MaterialTheme.typography.bodyMedium)
            Text(text = stringResource(R.string.totals_total, formatAmount(order.total)), style = MaterialTheme.typography.bodyMedium)
            Text(text = stringResource(R.string.order_status, order.status.label), style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.order_delivery_person, order.deliveryPersonName ?: stringResource(R.string.unassigned)),
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedButton(
                onClick = onAdvanceStatus,
                enabled = order.status != OrderStatus.ON_THE_WAY && !busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.advance_status_button))
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
fun OrdersScreenPreview() {
    val menu = createMenu()
    MaterialTheme {
        OrdersScreen(
            customers = listOf(Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100")),
            products = menu,
            cart = Cart(listOf(CartLine(menu[1], 2), CartLine(menu[4], 1))),
            orders = listOf(
                OrderSnapshot(8, LocalDate.of(2026, 11, 5), "Luis Rojas", "Pepperoni x2", 21396.20, OrderStatus.READY, null)
            ),
            onAddToCart = { _, _ -> },
            onRemoveFromCart = {},
            onConfirm = { _, _, _, _ -> },
            onAdvanceStatus = {}
        )
    }
}
