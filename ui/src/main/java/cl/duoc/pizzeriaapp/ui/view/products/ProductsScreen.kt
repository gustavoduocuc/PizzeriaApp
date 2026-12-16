package cl.duoc.pizzeriaapp.ui.view.products

import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import cl.duoc.pizzeriaapp.ui.motion.MotionTokens
import cl.duoc.pizzeriaapp.ui.components.ConfirmDeleteDialog
import cl.duoc.pizzeriaapp.ui.components.FilterChipsRow
import cl.duoc.pizzeriaapp.ui.components.ProductImage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.repository.ProductListing
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.data.service.isPromotional
import cl.duoc.pizzeriaapp.data.service.promotionDescription
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.state.PRODUCT_FORM_CATEGORIES
import cl.duoc.pizzeriaapp.ui.state.ProductField
import cl.duoc.pizzeriaapp.ui.state.ProductFormUiState
import cl.duoc.pizzeriaapp.ui.components.OptionSelector
import cl.duoc.pizzeriaapp.ui.components.SectionCard
import cl.duoc.pizzeriaapp.ui.components.ValidatedTextField
import cl.duoc.pizzeriaapp.ui.components.BlockHeader
import cl.duoc.pizzeriaapp.ui.components.MenuItemCard
import cl.duoc.pizzeriaapp.ui.components.toMenuItem

/** Etiquetas de pruebas de los campos y el botón del formulario de producto. */
const val PRODUCT_NAME_FIELD_TAG = "product_name_field"
const val PRODUCT_PRICE_FIELD_TAG = "product_price_field"
const val ADD_PRODUCT_BUTTON_TAG = "add_product_button"

/**
 * Pestaña Productos: formulario para agregar un producto y el menú con categoría, precio y la marca de
 * promoción que calcula el Model. El estado del formulario y sus acciones vienen del ViewModel.
 *
 * Si [section] es el formulario o el listado, la pantalla se desplaza hasta él y llama a [onSectionShown].
 * Mientras se agrega un producto ([ProductFormUiState.busy]), el botón de envío está deshabilitado.
 */
@Composable
fun ProductsScreen(
    products: List<ProductListing>,
    form: ProductFormUiState,
    onNameChanged: (String) -> Unit,
    onPriceChanged: (String) -> Unit,
    onCategorySelected: (ProductCategory) -> Unit,
    onAddProduct: () -> Unit,
    modifier: Modifier = Modifier,
    section: ScreenSection = ScreenSection.TOP,
    onSectionShown: () -> Unit = {},
    sectionRequestId: Int = 0,
    actions: ProductActions = ProductActions()
) {
    val gridState = rememberLazyGridState()
    val listState = remember(gridState) { gridState }
    LaunchedEffect(section, sectionRequestId) {
        val index = section.itemIndex ?: return@LaunchedEffect
        delay(MotionTokens.MEDIUM.toLong())
        listState.animateScrollToItem(index)
        onSectionShown()
    }
    var tab by rememberSaveable { mutableStateOf(ProductTab.ALL) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    products.find { it.id == editingId }?.let { listing ->
        EditProductDialog(
            listing,
            onSave = { name, price -> editingId = null; actions.onEdit(listing.id, name, price) },
            onDismiss = { editingId = null }
        )
    }
    products.find { it.id == deletingId }?.let { listing ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_product_title, listing.product.name),
            text = stringResource(R.string.delete_product_text),
            onConfirm = { deletingId = null; actions.onDelete(listing.id, listing.product.name) },
            onDismiss = { deletingId = null }
        )
    }
    val shown = products.filter { tab.categories.isEmpty() || it.product.category in tab.categories }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(300.dp),
        modifier = modifier,
        state = gridState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "form", span = { GridItemSpan(maxLineSpan) }) {
            ProductForm(
                state = form,
                onNameChanged = onNameChanged,
                onPriceChanged = onPriceChanged,
                onCategorySelected = onCategorySelected,
                onSubmit = onAddProduct
            )
        }
        item(key = "list_title", span = { GridItemSpan(maxLineSpan) }) {
            Column {
                BlockHeader(stringResource(R.string.products_list_title))
                FilterChipsRow(ProductTab.entries, { it == tab }, { it.label }, { tab = it })
            }
        }
        itemsIndexed(shown, key = { index, listing -> "product_${index}_${listing.product.name}" }) { _, listing ->
            Column {
                MenuItemCard(listing.toMenuItem())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProductImage(listing.product.name)
                    Switch(listing.isAvailable, { actions.onAvailability(listing.id, it) })
                    Text(stringResource(R.string.available_label), modifier = Modifier.weight(1f))
                    IconButton(onClick = { editingId = listing.id }) {
                        Icon(Icons.Filled.Edit, stringResource(R.string.edit_named, listing.product.name))
                    }
                    IconButton(onClick = { deletingId = listing.id }) {
                        Icon(Icons.Filled.Delete, stringResource(R.string.delete_named, listing.product.name))
                    }
                }
            }
        }
    }
}

/**
 * Formulario de producto sin estado: nombre, precio y categoría; habilita el botón si los datos son válidos
 * y no hay un producto agregándose.
 */
@Composable
fun ProductForm(
    state: ProductFormUiState,
    onNameChanged: (String) -> Unit,
    onPriceChanged: (String) -> Unit,
    onCategorySelected: (ProductCategory) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionCard(title = stringResource(R.string.new_product_title), modifier = modifier) {
        ValidatedTextField(
            value = state.name,
            onValueChange = onNameChanged,
            label = stringResource(R.string.product_name_label),
            error = state.visibleError(ProductField.NAME),
            modifier = Modifier.testTag(PRODUCT_NAME_FIELD_TAG)
        )
        ValidatedTextField(
            value = state.price,
            onValueChange = onPriceChanged,
            label = stringResource(R.string.product_price_label),
            error = state.visibleError(ProductField.PRICE),
            keyboardType = KeyboardType.Decimal,
            modifier = Modifier.testTag(PRODUCT_PRICE_FIELD_TAG)
        )
        OptionSelector(
            label = stringResource(R.string.product_category_label),
            options = PRODUCT_FORM_CATEGORIES,
            selectedIndex = PRODUCT_FORM_CATEGORIES.indexOf(state.category),
            optionLabel = { it.label },
            onSelect = { onCategorySelected(PRODUCT_FORM_CATEGORIES[it]) },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onSubmit,
            enabled = state.canSubmit,
            modifier = Modifier.fillMaxWidth().testTag(ADD_PRODUCT_BUTTON_TAG)
        ) {
            Text(stringResource(R.string.add_product_button))
        }
    }
}

/** Pestañas del menú; sin categorías muestra todo. */
enum class ProductTab(val label: String, val categories: Set<ProductCategory>) {
    ALL("Todos", emptySet()),
    PIZZAS("Pizzas", setOf(ProductCategory.PIZZA, ProductCategory.COMBO)),
    DRINKS("Bebidas", setOf(ProductCategory.BEVERAGE)),
    INGREDIENTS("Ingredientes", setOf(ProductCategory.EXTRA_INGREDIENT))
}

/** Acciones sobre los productos del menú. */
data class ProductActions(
    val onAvailability: (Long, Boolean) -> Unit = { _, _ -> },
    val onEdit: (Long, String, String) -> Unit = { _, _, _ -> },
    val onDelete: (Long, String) -> Unit = { _, _ -> }
)

@Composable
private fun EditProductDialog(listing: ProductListing, onSave: (String, String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(listing.product.name) }
    var price by rememberSaveable { mutableStateOf(listing.product.price.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_product_title)) },
        text = {
            Column {
                ValidatedTextField(name, { name = it }, stringResource(R.string.product_name_label), error = null)
                ValidatedTextField(price, { price = it }, stringResource(R.string.product_price_label), error = null,
                    keyboardType = KeyboardType.Decimal)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name, price) }) { Text(stringResource(R.string.save_button)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.keep_button)) } }
    )
}

@Preview(showBackground = true)
@Composable
fun ProductsScreenPreview() {
    MaterialTheme {
        ProductsScreen(
            products = createMenu().map { ProductListing(it, isPromotional(it), promotionDescription(it)) },
            form = ProductFormUiState(),
            onNameChanged = {}, onPriceChanged = {}, onCategorySelected = {}, onAddProduct = {}
        )
    }
}
