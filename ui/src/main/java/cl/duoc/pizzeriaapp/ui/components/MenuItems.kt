package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.repository.ProductListing
import cl.duoc.pizzeriaapp.data.service.promotionDescription
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.utils.format.formatAmount

/** Producto del menú listo para mostrar: [promotion] es la descripción de la promoción, o null si no tiene. */
data class MenuItem(val name: String, val category: String, val price: String, val promotion: String?)

/** Convierte un producto del listado del Model (que ya trae la marca de promocionable) en un ítem del menú. */
fun ProductListing.toMenuItem(): MenuItem =
    MenuItem(product.name, product.category.label, formatAmount(product.price), promotionDescription)

/** Convierte un producto del dominio en un ítem del menú; la promoción se detecta por su anotación. */
fun Product.toMenuItem(): MenuItem =
    MenuItem(name, category.label, formatAmount(price), promotionDescription(this))

/** Título de un bloque de la pantalla. */
@Composable
fun BlockHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}

/** Tarjeta de un producto del menú: nombre, categoría, precio y la marca de promoción si la tiene. */
@Composable
fun MenuItemCard(item: MenuItem, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = item.name, style = MaterialTheme.typography.titleMedium)
            Text(text = "${item.category} · ${item.price}", style = MaterialTheme.typography.bodyMedium)
            item.promotion?.let {
                Text(
                    text = stringResource(R.string.promotional_label, it),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MenuItemCardPreview() {
    MaterialTheme {
        MenuItemCard(MenuItem("Cuatro Quesos", "Pizza", "$9990.00", "Pizza destacada del mes"))
    }
}
