package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import cl.duoc.pizzeriaapp.ui.motion.MotionTokens
import kotlinx.coroutines.delay

/**
 * Pedido de desplazamiento a una [section]. [id] distingue pedidos repetidos de la misma sección (elegir dos
 * veces "Ver pedidos" desplaza dos veces) y no cambia con la rotación: tras recrear la Activity el pedido
 * vuelve a ser [ScreenSection.TOP] con id 0, así que no se repite el desplazamiento.
 */
data class SectionRequest(val section: ScreenSection = ScreenSection.TOP, val id: Int = 0)

/**
 * Desplaza [listState] hasta el ítem de [section] después del Fade In de la pantalla y llama a
 * [onSectionShown]. Con [ScreenSection.TOP] no hace nada. Se repite si cambia [requestId].
 */
@Composable
fun ScrollToSectionEffect(listState: LazyListState, section: ScreenSection, onSectionShown: () -> Unit, requestId: Int = 0) {
    val currentOnSectionShown by rememberUpdatedState(onSectionShown)
    LaunchedEffect(section, requestId) {
        val index = section.itemIndex ?: return@LaunchedEffect
        delay(MotionTokens.MEDIUM.toLong())
        listState.animateScrollToItem(index)
        currentOnSectionShown()
    }
}
