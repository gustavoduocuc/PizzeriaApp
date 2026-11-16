package cl.duoc.pizzeriaapp.ui.home

import androidx.lifecycle.ViewModel

/**
 * Conserva el contenido de la pantalla de inicio durante recomposiciones y rotaciones,
 * para que se calcule una sola vez y los ids de los pedidos no cambien.
 */
class HomeViewModel : ViewModel() {

    /** Contenido calculado al crear el ViewModel. */
    val content: HomeContent = buildHomeContent()
}
