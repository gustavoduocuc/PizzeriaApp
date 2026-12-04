package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.motion.IndicatorEnter
import cl.duoc.pizzeriaapp.ui.motion.IndicatorExit
import cl.duoc.pizzeriaapp.ui.motion.MotionTokens
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation
import cl.duoc.pizzeriaapp.ui.state.LoadingState
import cl.duoc.pizzeriaapp.ui.state.SummaryCardState
import cl.duoc.pizzeriaapp.ui.view.messageRes
import kotlinx.coroutines.delay

/** Etiqueta de pruebas del indicador lineal bajo la barra superior. */
const val PROGRESS_BANNER_TAG = "progress_banner"

/**
 * [state] con retraso: un [LoadingState.Loading] se devuelve recién cuando lleva [MotionTokens.SHORT] ms
 * publicado, para que una operación rápida no haga parpadear el indicador. [LoadingState.Idle] se
 * devuelve de inmediato.
 */
@Composable
fun rememberDelayedLoading(state: LoadingState): LoadingState {
    var shown by remember { mutableStateOf<LoadingState>(LoadingState.Idle) }
    LaunchedEffect(state) {
        if (state is LoadingState.Loading) delay(MotionTokens.SHORT.toLong())
        shown = state
    }
    return shown
}

/**
 * [card] con retraso: un [SummaryCardState.Loading] se muestra recién cuando lleva [MotionTokens.SHORT] ms
 * publicado; mientras tanto sigue el estado anterior (vacío en el primer frame). Los demás estados se muestran
 * de inmediato.
 */
@Composable
fun rememberDelayedCard(card: SummaryCardState): SummaryCardState {
    var shown by remember { mutableStateOf(if (card is SummaryCardState.Loading) SummaryCardState.Empty else card) }
    LaunchedEffect(card) {
        if (card is SummaryCardState.Loading) delay(MotionTokens.SHORT.toLong())
        shown = card
    }
    return shown
}

/**
 * Indicador lineal indeterminado con el mensaje de la operación en curso, que aparece y desaparece con fade.
 * Se superpone al borde superior del contenido, para no desplazarlo.
 * [loading] ya debe venir con el retraso de [rememberDelayedLoading]; null lo oculta.
 */
@Composable
fun ProgressBanner(loading: LoadingState.Loading?, modifier: Modifier = Modifier) {
    val shown = rememberLastNonNull(loading)
    AnimatedVisibility(
        visible = loading != null,
        enter = IndicatorEnter,
        exit = IndicatorExit,
        label = "progress_banner",
        modifier = modifier.testTag(PROGRESS_BANNER_TAG)
    ) {
        // Fondo opaco: la barra se superpone al contenido de la pantalla.
        Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer)) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            shown?.let {
                Text(
                    text = stringResource(it.operation.messageRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProgressBannerPreview() {
    MaterialTheme {
        ProgressBanner(LoadingState.Loading(LoadingOperation.REGISTERING_CUSTOMER))
    }
}
