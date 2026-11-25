package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/** Contenedor sin estado observable: cambiarlo no provoca recomposición. */
private class LastValueHolder<T : Any>(var value: T? = null)

/**
 * Último valor no nulo recibido. Sirve para seguir mostrando un contenido mientras hace su Fade Out,
 * cuando el valor que lo origina ya es null.
 */
@Composable
fun <T : Any> rememberLastNonNull(value: T?): T? {
    val holder = remember { LastValueHolder<T>() }
    if (value != null) holder.value = value
    return holder.value
}
