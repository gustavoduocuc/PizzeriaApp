package cl.duoc.pizzeriaapp.ui.view.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.WIDE_LAYOUT_MIN_WIDTH

/** Etiqueta de pruebas del logotipo de Inicio. */
const val HOME_LOGO_TAG = "home_logo"

/** Prefijo de la etiqueta de pruebas de cada botón de acceso de Inicio, seguido del nombre del destino en minúsculas. */
const val HOME_BUTTON_TAG_PREFIX = "home_button_"

/** Destinos de los botones de acceso de Inicio, en orden de aparición. */
val HOME_BUTTON_DESTINATIONS = listOf(
    AppDestination.ORDERS,
    AppDestination.CUSTOMERS,
    AppDestination.DELIVERY,
    AppDestination.PRODUCTS
)

/** Cantidad de columnas de los botones de Inicio: 2 con menos de [WIDE_LAYOUT_MIN_WIDTH] de ancho, 4 con más. */
fun homeButtonColumns(isWide: Boolean): Int = if (isWide) 4 else 2

/**
 * Encabezado de Inicio: logotipo, saludo, texto de presentación y los botones que abren cada sección
 * ([onNavigate]). Los botones se ordenan en [homeButtonColumns] columnas según el ancho disponible.
 */
@Composable
fun HomeHeader(onNavigate: (AppDestination) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_pizzeria_logo),
            contentDescription = stringResource(R.string.logo_description),
            modifier = Modifier.size(96.dp).testTag(HOME_LOGO_TAG)
        )
        Greeting(textAlign = TextAlign.Center)
        Text(
            text = stringResource(R.string.home_intro),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = homeButtonColumns(isWide = maxWidth >= WIDE_LAYOUT_MIN_WIDTH)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HOME_BUTTON_DESTINATIONS.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { destination ->
                            HomeButton(destination, { onNavigate(destination) }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/** Botón de acceso a una sección: ícono y nombre en una sola línea. */
@Composable
private fun HomeButton(destination: AppDestination, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp).testTag("$HOME_BUTTON_TAG_PREFIX${destination.name.lowercase()}")
    ) {
        Icon(destination.icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(destination.labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
fun HomeHeaderCompactPreview() {
    MaterialTheme { HomeHeader(onNavigate = {}) }
}

@Preview(showBackground = true, widthDp = 1000)
@Composable
fun HomeHeaderWidePreview() {
    MaterialTheme { HomeHeader(onNavigate = {}) }
}
