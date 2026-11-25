package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import cl.duoc.pizzeriaapp.ui.motion.ItemEnter
import cl.duoc.pizzeriaapp.ui.motion.ItemExit

/** Elemento mostrado por [FadingColumnItems], con el estado de su animación. */
private class FadingEntry<T, K>(val key: K, val item: T, val state: MutableTransitionState<Boolean>)

/**
 * Columna (no perezosa, para listas cortas) cuyos elementos aparecen con Fade In al agregarse y
 * desaparecen con Fade Out al quitarse. Un elemento quitado se sigue mostrando en su posición
 * hasta que termina su salida. Los elementos presentes al componer por primera vez no se animan.
 *
 * Sirve donde no se puede usar `animateItem()` porque los elementos no son ítems de una LazyColumn.
 */
@Composable
fun <T, K : Any> FadingColumnItems(
    items: List<T>,
    key: (T) -> K,
    modifier: Modifier = Modifier,
    label: String = "fading_item",
    content: @Composable (T) -> Unit
) {
    var entries by remember {
        mutableStateOf(items.map { FadingEntry(key(it), it, MutableTransitionState(true)) })
    }

    // Combina la lista nueva con la que se muestra: los elementos nuevos entran, los quitados salen
    // conservando su posición y los que siguen se actualizan con su valor nuevo.
    LaunchedEffect(items) {
        val current = entries.associateBy { it.key }
        val newKeys = items.map(key).toSet()
        val merged = items.map { item ->
            val itemKey = key(item)
            val state = current[itemKey]?.state?.apply { targetState = true }
                ?: MutableTransitionState(false).apply { targetState = true }
            FadingEntry(itemKey, item, state)
        }.toMutableList()
        entries.forEachIndexed { index, entry ->
            if (entry.key !in newKeys) {
                entry.state.targetState = false
                merged.add(index.coerceAtMost(merged.size), entry)
            }
        }
        entries = merged
    }

    Column(modifier = modifier) {
        entries.forEach { entry ->
            key(entry.key) {
                AnimatedVisibility(visibleState = entry.state, enter = ItemEnter, exit = ItemExit, label = label) {
                    content(entry.item)
                }
                // Cuando termina la salida, el elemento deja de mostrarse.
                if (entry.state.isIdle && !entry.state.currentState && !entry.state.targetState) {
                    LaunchedEffect(entry) { entries = entries.filterNot { it === entry } }
                }
            }
        }
    }
}
