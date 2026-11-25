package cl.duoc.pizzeriaapp.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.ui.graphics.vector.ImageVector
import cl.duoc.pizzeriaapp.ui.R

/** Pantallas principales de la app, en el orden en que se muestran en la barra de navegación. */
enum class AppDestination(@StringRes val labelRes: Int, val icon: ImageVector) {
    HOME(R.string.tab_home, Icons.Filled.Home),
    CUSTOMERS(R.string.tab_customers, Icons.Filled.People),
    PRODUCTS(R.string.tab_products, Icons.Filled.RestaurantMenu),
    ORDERS(R.string.tab_orders, Icons.AutoMirrored.Filled.ReceiptLong),
    CONCEPTS(R.string.tab_concepts, Icons.Filled.Info)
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

/** Destino de navegación: la pantalla y la sección donde se abre. */
data class NavigationTarget(
    val destination: AppDestination,
    val section: ScreenSection = ScreenSection.TOP
)
