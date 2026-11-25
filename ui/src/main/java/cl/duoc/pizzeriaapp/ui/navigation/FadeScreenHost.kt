package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import cl.duoc.pizzeriaapp.ui.motion.ScreenEnter
import cl.duoc.pizzeriaapp.ui.motion.ScreenExit

/**
 * Muestra la pantalla de [currentDestination] con una transición Fade Out / Fade In (crossfade):
 * cada destino tiene su propio AnimatedVisibility y todos están apilados en un Box.
 *
 * Un AnimatedVisibility que nunca estuvo visible no compone su contenido, y uno que terminó su salida
 * lo quita de la composición: solo la pantalla actual y, durante la transición, la saliente están compuestas.
 * La pantalla inicial aparece sin animación (AnimatedVisibility no anima en su primera composición).
 */
@Composable
fun FadeScreenHost(
    currentDestination: AppDestination,
    modifier: Modifier = Modifier,
    content: @Composable (AppDestination) -> Unit
) {
    Box(modifier = modifier) {
        AppDestination.entries.forEach { destination ->
            key(destination) {
                AnimatedVisibility(
                    visible = destination == currentDestination,
                    enter = ScreenEnter,
                    exit = ScreenExit,
                    label = "screen_${destination.name.lowercase()}"
                ) {
                    content(destination)
                }
            }
        }
    }
}
