package cl.duoc.pizzeriaapp.ui.products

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.navigation.ScrollToSectionEffect
import cl.duoc.pizzeriaapp.ui.components.OptionSelector
import cl.duoc.pizzeriaapp.ui.components.SectionCard
import cl.duoc.pizzeriaapp.ui.components.ValidatedTextField
import cl.duoc.pizzeriaapp.ui.home.BlockHeader
import cl.duoc.pizzeriaapp.ui.home.MenuItemCard
import cl.duoc.pizzeriaapp.ui.home.toMenuItem

/** Etiquetas de pruebas de los campos y el botón del formulario de producto. */
const val PRODUCT_NAME_FIELD_TAG = "product_name_field"
const val PRODUCT_PRICE_FIELD_TAG = "product_price_field"
const val ADD_PRODUCT_BUTTON_TAG = "add_product_button"

/** Guarda el estado del formulario al rotar o recrear la pantalla. */
private val ProductFormStateSaver: Saver<ProductFormState, Any> = listSaver(
    save = { listOf(it.name, it.price, it.category.name, it.touched.map(ProductField::name)) },
    restore = { values ->
        @Suppress("UNCHECKED_CAST")
        ProductFormState(
            name = values[0] as String,
            price = values[1] as String,
            category = ProductCategory.valueOf(values[2] as String),
            touched = (values[3] as List<String>).map(ProductField::valueOf).toSet()
        )
    }
)

/**
 * Pestaña Productos: formulario para agregar un producto y el menú con categoría, precio y la marca de
 * promoción detectada por anotación. [onAddProduct] recibe una función para limpiar el formulario si tiene éxito.
 *
 * Si [section] es el formulario o el listado, la pantalla se desplaza hasta él y llama a [onSectionShown].
 * Mientras [busy] es true (su operación está en curso), los botones de envío están deshabilitados.
 */
@Composable
fun ProductsScreen(
    products: List<Product>,
    onAddProduct: (name: String, price: Double, category: ProductCategory, onSuccess: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false,
    section: ScreenSection = ScreenSection.TOP,
    onSectionShown: () -> Unit = {}
) {
    var formState by rememberSaveable(stateSaver = ProductFormStateSaver) { mutableStateOf(ProductFormState()) }
    val listState = rememberLazyListState()
    ScrollToSectionEffect(listState, section, onSectionShown)
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "form") {
            ProductForm(
                state = formState,
                onStateChange = { formState = it },
                onSubmit = {
                    val price = formState.priceValue ?: return@ProductForm
                    onAddProduct(formState.name, price, formState.category) { formState = ProductFormState() }
                },
                busy = busy
            )
        }
        item(key = "list_title") { BlockHeader(stringResource(R.string.products_list_title)) }
        itemsIndexed(products, key = { index, product -> "product_${index}_${product.name}" }) { _, product ->
            MenuItemCard(product.toMenuItem())
        }
    }
}

/**
 * Formulario de producto sin estado: nombre, precio y categoría; habilita el botón si los datos son válidos
 * y no hay un producto agregándose ([busy]).
 */
@Composable
fun ProductForm(
    state: ProductFormState,
    onStateChange: (ProductFormState) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false
) {
    SectionCard(title = stringResource(R.string.new_product_title), modifier = modifier) {
        ValidatedTextField(
            value = state.name,
            onValueChange = { onStateChange(state.update(ProductField.NAME, it)) },
            label = stringResource(R.string.product_name_label),
            error = state.visibleError(ProductField.NAME),
            modifier = Modifier.testTag(PRODUCT_NAME_FIELD_TAG)
        )
        ValidatedTextField(
            value = state.price,
            onValueChange = { onStateChange(state.update(ProductField.PRICE, it)) },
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
            onSelect = { onStateChange(state.copy(category = PRODUCT_FORM_CATEGORIES[it])) },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onSubmit,
            enabled = state.isValid && !busy,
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
        ProductsScreen(products = createMenu(), onAddProduct = { _, _, _, _ -> })
    }
}
