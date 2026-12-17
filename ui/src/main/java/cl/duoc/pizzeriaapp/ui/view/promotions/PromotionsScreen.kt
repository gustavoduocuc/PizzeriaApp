package cl.duoc.pizzeriaapp.ui.view.promotions

import cl.duoc.pizzeriaapp.ui.components.EmptyState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.service.PromotionStatus
import cl.duoc.pizzeriaapp.data.service.promotionStatus
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.components.ConfirmDeleteDialog
import cl.duoc.pizzeriaapp.ui.components.FilterChipsRow
import cl.duoc.pizzeriaapp.ui.components.OptionSelector
import cl.duoc.pizzeriaapp.ui.viewmodel.PromotionsUiState
import cl.duoc.pizzeriaapp.utils.validation.parseIsoDate
import java.time.LocalDate

const val NEW_PROMOTION_TAG = "new_promotion"
const val PROMOTION_TITLE_TAG = "promotion_title"
/** Etiqueta de prueba del elemento. */
fun publishPromotionTag(id: Long) = "publish_promotion_$id"

/** Listado y edición de promociones. */
@Composable
fun PromotionsScreen(
    state: PromotionsUiState,
    onFilter: (PromotionStatus) -> Unit,
    onSave: (Promotion) -> Unit,
    onPublish: (Promotion) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    editingId?.let { id ->
        PromotionDialog(
            state.promotions.find { it.id == id }, state,
            onSave = { editingId = null; onSave(it) }, onDismiss = { editingId = null }
        )
    }
    state.promotions.find { it.id == deletingId }?.let { promotion ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_product_title, promotion.title),
            text = stringResource(R.string.delete_promotion_text),
            onConfirm = { deletingId = null; onDelete(promotion.id) },
            onDismiss = { deletingId = null }
        )
    }
    LazyColumn(modifier, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "tools") {
            Column {
                Button(onClick = { editingId = 0 }, modifier = Modifier.fillMaxWidth().testTag(NEW_PROMOTION_TAG)) {
                    Text(stringResource(R.string.new_promotion_button))
                }
                FilterChipsRow(PromotionStatus.entries, { it == state.filter }, { it.label }, onFilter)
            }
        }
        if (state.promotions.isEmpty()) item(key = "empty") { EmptyState(stringResource(R.string.no_promotions)) }
        items(state.promotions, key = { it.id }) { promotion ->
            ElevatedCard(Modifier.fillMaxWidth().animateItem()) {
                Column(Modifier.padding(12.dp)) {
                    Text(promotion.title, style = MaterialTheme.typography.titleMedium)
                    Text(promotion.description)
                    Text(
                        stringResource(
                            R.string.promotion_summary, promotion.discountPercent,
                            promotion.validFrom.toString(), promotion.validUntil.toString()
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(promotionStatus(promotion, LocalDate.now()).label, style = MaterialTheme.typography.labelMedium)
                    Row {
                        if (!promotion.isPublished) {
                            TextButton(onClick = { onPublish(promotion) }, modifier = Modifier.testTag(publishPromotionTag(promotion.id))) {
                                Text(stringResource(R.string.publish_button))
                            }
                        }
                        TextButton(onClick = { editingId = promotion.id }) { Text(stringResource(R.string.edit_button)) }
                        TextButton(onClick = { deletingId = promotion.id }) { Text(stringResource(R.string.delete_button)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PromotionDialog(existing: Promotion?, state: PromotionsUiState, onSave: (Promotion) -> Unit, onDismiss: () -> Unit) {
    var title by rememberSaveable { mutableStateOf(existing?.title.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(existing?.description.orEmpty()) }
    var discount by rememberSaveable { mutableStateOf(existing?.discountPercent?.toString() ?: "10") }
    var from by rememberSaveable { mutableStateOf((existing?.validFrom ?: LocalDate.now()).toString()) }
    var until by rememberSaveable { mutableStateOf((existing?.validUntil ?: LocalDate.now().plusDays(7)).toString()) }
    var productId by rememberSaveable { mutableStateOf(existing?.productId) }
    val start = parseIsoDate(from)
    val end = parseIsoDate(until)
    val percent = discount.toIntOrNull()?.takeIf { it in 1..100 }
    val valid = title.isNotBlank() && percent != null && start != null && end != null && !end.isBefore(start)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.new_promotion_button)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(title, { title = it }, label = { Text(stringResource(R.string.promotion_title)) },
                    modifier = Modifier.testTag(PROMOTION_TITLE_TAG))
                OutlinedTextField(description, { description = it }, label = { Text(stringResource(R.string.promotion_description)) })
                OutlinedTextField(discount, { discount = it }, label = { Text(stringResource(R.string.promotion_discount)) },
                    isError = percent == null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(from, { from = it }, label = { Text(stringResource(R.string.promotion_from)) }, isError = start == null)
                OutlinedTextField(until, { until = it }, label = { Text(stringResource(R.string.promotion_until)) }, isError = end == null)
                OptionSelector(
                    label = stringResource(R.string.order_product_label),
                    options = state.products,
                    selectedIndex = state.products.indexOfFirst { it.id == productId }.takeIf { it >= 0 },
                    optionLabel = { it.product.name },
                    onSelect = { productId = state.products[it].id },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        Promotion(existing?.id ?: 0, title.trim(), description.trim(), percent!!, productId, start!!, end!!,
                            existing?.isPublished ?: false)
                    )
                },
                enabled = valid
            ) { Text(stringResource(R.string.save_button)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.keep_button)) } }
    )
}
