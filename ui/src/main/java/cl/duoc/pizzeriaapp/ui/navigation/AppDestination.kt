package cl.duoc.pizzeriaapp.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.ui.graphics.vector.ImageVector
import cl.duoc.pizzeriaapp.ui.R

/**
 * Pantallas de la app. Cada una es una Activity (ver `AppIntents` en `:app`); el destino da su título y su
 * ícono, que también usan los botones de Inicio.
 */
enum class AppDestination(@StringRes val labelRes: Int, val icon: ImageVector) {
    HOME(R.string.screen_home, Icons.Filled.Home),
    CUSTOMERS(R.string.screen_customers, Icons.Filled.People),
    PRODUCTS(R.string.screen_products, Icons.Filled.RestaurantMenu),
    ORDERS(R.string.screen_orders, Icons.AutoMirrored.Filled.ReceiptLong),
    DELIVERY(R.string.screen_delivery, Icons.Filled.DeliveryDining)
}

/**
 * Parte de una pantalla a la que se navega. En Clientes, Productos y Pedidos el formulario es el primer
 * ítem de la lista y el título del listado el segundo; [itemIndex] es null cuando no hay que desplazarse.
 */
enum class ScreenSection(val itemIndex: Int?) {
    TOP(null),
    FORM(0),
    LIST(1)
}

/** Destino de una opción del menú: la pantalla y la sección donde se abre. */
data class NavigationTarget(
    val destination: AppDestination,
    val section: ScreenSection = ScreenSection.TOP
)
