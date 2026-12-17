package cl.duoc.pizzeriaapp.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.R

/** Ilustración que corresponde al nombre de un producto del menú. */
@DrawableRes
fun productIcon(name: String): Int {
    val key = name.lowercase()
    return when {
        "pepperoni" in key -> R.drawable.ic_pizza_pepperoni
        "queso" in key -> R.drawable.ic_pizza_cheese
        "vegetar" in key -> R.drawable.ic_pizza_vegetable
        "bebida" in key -> R.drawable.ic_drink
        else -> R.drawable.ic_pizza_classic
    }
}

/** Ilustración decorativa del producto; el nombre ya se lee junto a ella. */
@Composable
fun ProductImage(name: String, modifier: Modifier = Modifier) {
    Image(painterResource(productIcon(name)), contentDescription = null, modifier = modifier.size(48.dp))
}
