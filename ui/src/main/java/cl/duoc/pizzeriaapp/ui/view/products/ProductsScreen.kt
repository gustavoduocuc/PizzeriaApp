package cl.duoc.pizzeriaapp.ui.view.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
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
import cl.duoc.pizzeriaapp.ui.navigation.ScrollToSectionEffect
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
    sectionRequestId: Int = 0
) {
    val listState = rememberLazyListState()
    ScrollToSectionEffect(listState, section, onSectionShown, sectionRequestId)
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "form") {
            ProductForm(
                state = form,
                onNameChanged = onNameChanged,
                onPriceChanged = onPriceChanged,
                onCategorySelected = onCategorySelected,
                onSubmit = onAddProduct
            )
        }
        item(key = "list_title") { BlockHeader(stringResource(R.string.products_list_title)) }
        itemsIndexed(products, key = { index, listing -> "product_${index}_${listing.product.name}" }) { _, listing ->
            MenuItemCard(listing.toMenuItem())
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
