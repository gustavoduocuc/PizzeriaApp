package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import cl.duoc.pizzeriaapp.ui.R
import kotlinx.coroutines.delay

const val SEARCH_FIELD_TAG = "search_field"
const val DELETE_CONFIRM_TAG = "delete_confirm"
const val UNDO_BUTTON_TAG = "undo_button"

/** Campo de búsqueda que informa el texto 300 ms después de la última tecla. */
@Composable
fun SearchField(value: String, onSearch: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    var text by rememberSaveable(value) { mutableStateOf(value) }
    val search by rememberUpdatedState(onSearch)
    LaunchedEffect(text) {
        if (text != value) {
            delay(300)
            search(text)
        }
    }
    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = { Text(label) },
        singleLine = true,
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = if (text.isEmpty()) null else {
            { IconButton(onClick = { text = "" }) { Icon(Icons.Filled.Clear, stringResource(R.string.clear_search)) } }
        },
        modifier = modifier.fillMaxWidth().testTag(SEARCH_FIELD_TAG)
    )
}

/** Fila de chips que se acomoda en varias líneas; [isSelected] marca los activos. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> FilterChipsRow(
    options: List<T>,
    isSelected: (T) -> Boolean,
    label: (T) -> String,
    onToggle: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(selected = isSelected(option), onClick = { onToggle(option) }, label = { Text(label(option)) })
        }
    }
}

/** Menú de orden: elige el criterio y, con [onToggleDirection], invierte el sentido. */
@Composable
fun <T> SortMenu(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    ascending: Boolean? = null,
    onToggleDirection: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) {
            val arrow = when (ascending) { true -> " ↑"; false -> " ↓"; null -> "" }
            Text(stringResource(R.string.sort_by, label(selected)) + arrow)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(label(option)) }, onClick = { expanded = false; onSelect(option) })
            }
            if (ascending != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_reverse)) },
                    onClick = { expanded = false; onToggleDirection() }
                )
            }
        }
    }
}

/** Pide confirmación antes de eliminar. */
@Composable
fun ConfirmDeleteDialog(title: String, text: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.testTag(DELETE_CONFIRM_TAG)) {
                Text(stringResource(R.string.delete_button))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.keep_button)) } }
    )
}

/** Aviso con "Deshacer" durante 5 segundos; al vencer llama a [onTimeout]. */
@Composable
fun UndoSnackbar(message: String, onUndo: () -> Unit, onTimeout: () -> Unit, modifier: Modifier = Modifier) {
    val timeout by rememberUpdatedState(onTimeout)
    LaunchedEffect(message) {
        delay(5_000)
        timeout()
    }
    Snackbar(
        modifier = modifier.padding(12.dp),
        action = {
            TextButton(onClick = onUndo, modifier = Modifier.testTag(UNDO_BUTTON_TAG)) { Text(stringResource(R.string.undo_button)) }
        }
    ) { Text(message) }
}
