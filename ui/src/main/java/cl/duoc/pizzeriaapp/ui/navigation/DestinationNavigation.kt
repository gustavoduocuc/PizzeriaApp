package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** Ancho mínimo desde el que la barra inferior se reemplaza por un riel lateral (límite compacto/mediano de Material). */
val WIDE_LAYOUT_MIN_WIDTH = 600.dp

/** Alto por debajo del cual el riel se compacta (límite de alto compacto de Material). */
val COMPACT_HEIGHT_MAX = 480.dp

/** Ancho máximo del contenido de cada pantalla (límite de la clase de ancho expandida de Material). */
val CONTENT_MAX_WIDTH = 840.dp

/** Prefijo de la etiqueta de pruebas de cada destino de la barra o el riel, seguido del nombre del destino. */
const val DESTINATION_TAG_PREFIX = "destination_"

/** Etiqueta de pruebas del destino [destination] en la barra o el riel. */
fun destinationTag(destination: AppDestination): String = "$DESTINATION_TAG_PREFIX${destination.name.lowercase()}"

// En la barra y el riel, la etiqueta ya describe el destino: el ícono es decorativo y no lleva descripción.

/** Barra de navegación inferior con los cinco destinos (pantallas angostas). */
@Composable
fun DestinationNavigationBar(
    current: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        AppDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = destination == current,
                onClick = { onNavigate(destination) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(stringResource(destination.labelRes), maxLines = 1) },
                modifier = Modifier.testTag(destinationTag(destination))
            )
        }
    }
}

/**
 * Riel de navegación lateral con los cinco destinos (pantallas anchas). Con [compact] (teléfono en
 * horizontal, alto menor a [COMPACT_HEIGHT_MAX]) solo el destino seleccionado muestra su etiqueta y no hay
 * espacio extra entre destinos, para que quepan en el alto útil. Si aun así no caben, se pueden desplazar.
 */
@Composable
fun DestinationNavigationRail(
    current: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    // El Scaffold ya descuenta las barras del sistema (innerPadding): sin windowInsets propios, el riel no
    // vuelve a restarlas arriba y abajo, y gana ~48 dp de alto en un teléfono en horizontal.
    NavigationRail(modifier = modifier, windowInsets = WindowInsets(0)) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(if (compact) 0.dp else 4.dp)
        ) {
            AppDestination.entries.forEach { destination ->
                NavigationRailItem(
                    selected = destination == current,
                    onClick = { onNavigate(destination) },
                    icon = { Icon(destination.icon, contentDescription = null) },
                    label = { Text(stringResource(destination.labelRes), maxLines = 1) },
                    alwaysShowLabel = !compact,
                    modifier = Modifier.testTag(destinationTag(destination))
                )
            }
        }
    }
}
