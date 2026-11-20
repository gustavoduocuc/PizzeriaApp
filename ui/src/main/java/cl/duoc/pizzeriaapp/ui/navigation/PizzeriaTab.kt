package cl.duoc.pizzeriaapp.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import cl.duoc.pizzeriaapp.ui.R

/** Pestañas de la barra de navegación inferior, en el orden en que se muestran. */
enum class PizzeriaTab(@StringRes val label: Int, @DrawableRes val icon: Int) {
    HOME(R.string.tab_home, R.drawable.ic_tab_home),
    CUSTOMERS(R.string.tab_customers, R.drawable.ic_tab_customers),
    PRODUCTS(R.string.tab_products, R.drawable.ic_tab_products),
    ORDERS(R.string.tab_orders, R.drawable.ic_tab_orders),
    CONCEPTS(R.string.tab_concepts, R.drawable.ic_tab_concepts)
}
