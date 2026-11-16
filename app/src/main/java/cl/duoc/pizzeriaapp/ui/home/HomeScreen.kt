package cl.duoc.pizzeriaapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.R
import cl.duoc.pizzeriaapp.domain.service.ReportSection
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme

/** Etiqueta de pruebas de la lista desplazable de la pantalla de inicio. */
const val HOME_LIST_TAG = "home_list"

/**
 * Lista desplazable de la pantalla de inicio: menú, resumen de los pedidos de ejemplo y resumen integrado.
 * Solo presenta [content]; los cálculos los hace el dominio.
 */
@Composable
fun HomeScreen(content: HomeContent, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.testTag(HOME_LIST_TAG),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "menu_title") { BlockHeader(stringResource(R.string.menu_title)) }
        itemsIndexed(content.menu, key = { index, item -> "menu_${index}_${item.name}" }) { _, item ->
            MenuItemCard(item)
        }
        item(key = "orders_title") { BlockHeader(stringResource(R.string.orders_title)) }
        itemsIndexed(content.orderSummaries, key = { index, section -> "order_${index}_${section.title}" }) { _, section ->
            ReportSectionCard(section)
        }
        item(key = "integrated_title") { BlockHeader(stringResource(R.string.integrated_summary_title)) }
        itemsIndexed(content.integratedSummary, key = { index, section -> "summary_${index}_${section.title}" }) { _, section ->
            ReportSectionCard(section)
        }
    }
}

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

/** Tarjeta de una sección de reporte: título y líneas en fuente monoespaciada para conservar la sangría. */
@Composable
fun ReportSectionCard(section: ReportSection, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = section.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = section.lines.joinToString("\n"),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

/** Contenido fijo para los previews, sin depender del generador de ids ni de reflection. */
private val previewMenuItem = MenuItem("Cuatro Quesos", "Pizza", "$9990.00", "Pizza destacada del mes")

private val previewSection = ReportSection(
    "RESUMEN DEL PEDIDO #4",
    listOf("Cliente", "  Nombre: Ana Pérez", "Totales", "  Total: $35664.30", "Estado: En camino")
)

@Preview(showBackground = true)
@Composable
fun MenuItemCardPreview() {
    PizzeriaAppTheme {
        MenuItemCard(previewMenuItem)
    }
}

@Preview(showBackground = true)
@Composable
fun ReportSectionCardPreview() {
    PizzeriaAppTheme {
        ReportSectionCard(previewSection)
    }
}

@Preview(showBackground = true, heightDp = 640)
@Composable
fun HomeScreenPreview() {
    PizzeriaAppTheme {
        HomeScreen(
            HomeContent(
                menu = listOf(MenuItem("Pepperoni", "Pizza", "$8990.00", null), previewMenuItem),
                orderSummaries = listOf(previewSection),
                integratedSummary = listOf(
                    ReportSection("VALIDACIONES DE ENTRADA", listOf("  Cantidad 0 -> inválida (rango 1 a 100)"))
                )
            )
        )
    }
}
