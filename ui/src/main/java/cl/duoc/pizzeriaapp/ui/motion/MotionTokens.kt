package cl.duoc.pizzeriaapp.ui.motion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith

/** Duraciones (ms) y curva comunes a todas las animaciones de la app. */
object MotionTokens {
    const val SHORT = 150
    const val MEDIUM = 300
    val Easing: Easing = FastOutSlowInEasing
}

// Transiciones reutilizables. Son inmutables y se crean una sola vez, así que no se reconstruyen
// en cada recomposición. fadeIn/fadeOut animan solo el alpha (graphicsLayer), sin volver a medir.

/** Entrada de una pantalla en la transición entre pantallas. */
val ScreenEnter: EnterTransition = fadeIn(tween(MotionTokens.MEDIUM, easing = MotionTokens.Easing))

/** Salida de una pantalla en la transición entre pantallas. */
val ScreenExit: ExitTransition = fadeOut(tween(MotionTokens.MEDIUM, easing = MotionTokens.Easing))

/** Entrada de un mensaje de error bajo un campo. */
val FieldErrorEnter: EnterTransition =
    fadeIn(tween(MotionTokens.SHORT, easing = MotionTokens.Easing)) +
        expandVertically(tween(MotionTokens.SHORT, easing = MotionTokens.Easing))

/** Salida de un mensaje de error bajo un campo. */
val FieldErrorExit: ExitTransition =
    fadeOut(tween(MotionTokens.SHORT, easing = MotionTokens.Easing)) +
        shrinkVertically(tween(MotionTokens.SHORT, easing = MotionTokens.Easing))

/** Entrada de un elemento dinámico (línea del carrito, vista previa de totales). */
val ItemEnter: EnterTransition =
    fadeIn(tween(MotionTokens.MEDIUM, easing = MotionTokens.Easing)) +
        expandVertically(tween(MotionTokens.MEDIUM, easing = MotionTokens.Easing))

/** Salida de un elemento dinámico (línea del carrito, vista previa de totales). */
val ItemExit: ExitTransition =
    fadeOut(tween(MotionTokens.MEDIUM, easing = MotionTokens.Easing)) +
        shrinkVertically(tween(MotionTokens.MEDIUM, easing = MotionTokens.Easing))

/**
 * Entrada de un estado vacío (carrito vacío) que reemplaza al último elemento quitado: espera
 * [MotionTokens.MEDIUM] ms, lo que dura [ItemExit], para no verse superpuesto con el elemento que sale.
 */
val EmptyStateEnter: EnterTransition =
    fadeIn(tween(MotionTokens.MEDIUM, delayMillis = MotionTokens.MEDIUM, easing = MotionTokens.Easing)) +
        expandVertically(tween(MotionTokens.MEDIUM, delayMillis = MotionTokens.MEDIUM, easing = MotionTokens.Easing))

/** Entrada de un indicador de progreso. */
val IndicatorEnter: EnterTransition = fadeIn(tween(MotionTokens.SHORT, easing = MotionTokens.Easing))

/** Salida de un indicador de progreso. */
val IndicatorExit: ExitTransition = fadeOut(tween(MotionTokens.SHORT, easing = MotionTokens.Easing))

/** Cantidad de bloques de la entrada escalonada de Inicio: saludo, resumen y últimos pedidos. */
const val HOME_ENTRANCE_BLOCKS = 3

/**
 * Fade In de cada bloque de la entrada de Inicio, con [MotionTokens.SHORT] ms de retraso entre uno y otro:
 * el último empieza a los 300 ms y termina a los 600 ms (2 × [MotionTokens.SHORT] + [MotionTokens.MEDIUM]).
 */
val HomeEntranceEnter: List<EnterTransition> = List(HOME_ENTRANCE_BLOCKS) { index ->
    fadeIn(tween(MotionTokens.MEDIUM, delayMillis = index * MotionTokens.SHORT, easing = MotionTokens.Easing))
}

/**
 * Fundido secuencial de un texto que cambia de valor (título de la barra superior, tarjeta de resumen):
 * el texto anterior sale en [MotionTokens.SHORT] ms y recién entonces entra el nuevo, en
 * [MotionTokens.MEDIUM] ms, para que los dos nunca se vean superpuestos.
 */
val TextCrossfade: ContentTransform =
    fadeIn(tween(MotionTokens.MEDIUM, delayMillis = MotionTokens.SHORT, easing = MotionTokens.Easing)) togetherWith
        fadeOut(tween(MotionTokens.SHORT, easing = MotionTokens.Easing))
