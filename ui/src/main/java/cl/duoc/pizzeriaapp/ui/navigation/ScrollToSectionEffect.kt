package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import cl.duoc.pizzeriaapp.ui.motion.MotionTokens
import kotlinx.coroutines.delay

/**
 * Desplaza [listState] hasta el ítem de [section] después del Fade In de la pantalla y llama a
 * [onSectionShown] para consumir la sección. Con [ScreenSection.TOP] no hace nada.
 */
@Composable
fun ScrollToSectionEffect(listState: LazyListState, section: ScreenSection, onSectionShown: () -> Unit) {
    val currentOnSectionShown by rememberUpdatedState(onSectionShown)
    LaunchedEffect(section) {
        val index = section.itemIndex ?: return@LaunchedEffect
        delay(MotionTokens.MEDIUM.toLong())
        listState.animateScrollToItem(index)
        currentOnSectionShown()
    }
}
