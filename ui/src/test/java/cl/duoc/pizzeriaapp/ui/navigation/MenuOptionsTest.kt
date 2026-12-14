package cl.duoc.pizzeriaapp.ui.navigation

import cl.duoc.pizzeriaapp.ui.R
import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas del contenido del menú desplegable y su mapeo a destinos. */
class MenuOptionsTest {

    private val options = menuOptions()

    @Test
    fun `hay siete opciones con ids unicos`() {
        assertEquals(7, options.size)
        assertEquals(7, options.map { it.id }.toSet().size)
    }

    @Test
    fun `cada opcion lleva a su destino y seccion`() {
        val expected = listOf(
            Triple(R.string.menu_register_customer, AppDestination.CUSTOMERS, ScreenSection.FORM),
            Triple(R.string.menu_view_customers, AppDestination.CUSTOMERS, ScreenSection.LIST),
            Triple(R.string.menu_add_product, AppDestination.PRODUCTS, ScreenSection.FORM),
            Triple(R.string.menu_view_menu, AppDestination.PRODUCTS, ScreenSection.LIST),
            Triple(R.string.menu_new_order, AppDestination.ORDERS, ScreenSection.FORM),
            Triple(R.string.menu_view_orders, AppDestination.ORDERS, ScreenSection.LIST),
            Triple(R.string.menu_refresh_summary, AppDestination.HOME, ScreenSection.TOP)
        )
        assertEquals(expected, options.map { Triple(it.labelRes, it.target.destination, it.target.section) })
    }

    @Test
    fun `las opciones estan en cuatro grupos`() {
        assertEquals(
            listOf(MenuGroup.CUSTOMERS, MenuGroup.CUSTOMERS, MenuGroup.PRODUCTS, MenuGroup.PRODUCTS, MenuGroup.ORDERS, MenuGroup.ORDERS, MenuGroup.GENERAL),
            options.map { it.group }
        )
    }

    @Test
    fun `solo actualizar resumen recarga los datos`() {
        assertEquals(listOf("refresh_summary"), options.filter { it.refreshesData }.map { it.id })
    }

    @Test
    fun `cada pantalla tiene una opcion actual`() {
        val expected = mapOf(
            AppDestination.HOME to "refresh_summary",
            AppDestination.CUSTOMERS to "view_customers",
            AppDestination.PRODUCTS to "view_menu",
            AppDestination.ORDERS to "view_orders",
            AppDestination.DELIVERY to null
        )
        assertEquals(expected, AppDestination.entries.associateWith { currentMenuOption(it)?.id })
    }
}
