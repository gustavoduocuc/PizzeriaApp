package cl.duoc.pizzeriaapp.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.ui.graphics.vector.ImageVector
import cl.duoc.pizzeriaapp.ui.R

/** Grupos del menú desplegable, en el orden en que se muestran (separados por un divisor). */
enum class MenuGroup { CUSTOMERS, PRODUCTS, ORDERS, GENERAL }

/**
 * Opción del menú desplegable de la barra superior. [id] es estable y forma su etiqueta de pruebas;
 * [refreshesData] indica que, además de navegar a [target], la opción recarga los datos.
 */
data class MenuOption(
    val id: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val group: MenuGroup,
    val target: NavigationTarget,
    val refreshesData: Boolean = false
)

/** Prefijo de la etiqueta de pruebas de cada opción del menú, seguido de su [MenuOption.id]. */
const val MENU_OPTION_TAG_PREFIX = "menu_option_"

private val MENU_OPTIONS = listOf(
    MenuOption(
        "register_customer", R.string.menu_register_customer, Icons.Filled.PersonAdd, MenuGroup.CUSTOMERS,
        NavigationTarget(AppDestination.CUSTOMERS, ScreenSection.FORM)
    ),
    MenuOption(
        "view_customers", R.string.menu_view_customers, Icons.Filled.People, MenuGroup.CUSTOMERS,
        NavigationTarget(AppDestination.CUSTOMERS, ScreenSection.LIST)
    ),
    MenuOption(
        "add_product", R.string.menu_add_product, Icons.Filled.AddCircle, MenuGroup.PRODUCTS,
        NavigationTarget(AppDestination.PRODUCTS, ScreenSection.FORM)
    ),
    MenuOption(
        "view_menu", R.string.menu_view_menu, Icons.Filled.RestaurantMenu, MenuGroup.PRODUCTS,
        NavigationTarget(AppDestination.PRODUCTS, ScreenSection.LIST)
    ),
    MenuOption(
        "new_order", R.string.menu_new_order, Icons.Filled.AddShoppingCart, MenuGroup.ORDERS,
        NavigationTarget(AppDestination.ORDERS, ScreenSection.FORM)
    ),
    MenuOption(
        "view_orders", R.string.menu_view_orders, Icons.AutoMirrored.Filled.ReceiptLong, MenuGroup.ORDERS,
        NavigationTarget(AppDestination.ORDERS, ScreenSection.LIST)
    ),
    MenuOption(
        "refresh_summary", R.string.menu_refresh_summary, Icons.Filled.Refresh, MenuGroup.GENERAL,
        NavigationTarget(AppDestination.HOME), refreshesData = true
    ),
    MenuOption(
        "kotlin_concepts", R.string.menu_kotlin_concepts, Icons.Filled.Info, MenuGroup.GENERAL,
        NavigationTarget(AppDestination.CONCEPTS)
    )
)

/** Las opciones del menú desplegable, ordenadas por grupo. */
fun menuOptions(): List<MenuOption> = MENU_OPTIONS

/**
 * Opción que representa la pantalla [destination]: la primera con ese destino que no lleva al formulario.
 * En Clientes, Productos y Pedidos es su opción "Ver…"; en Inicio, "Actualizar resumen".
 */
fun currentMenuOption(destination: AppDestination): MenuOption? =
    MENU_OPTIONS.firstOrNull { it.target.destination == destination && it.target.section != ScreenSection.FORM }
