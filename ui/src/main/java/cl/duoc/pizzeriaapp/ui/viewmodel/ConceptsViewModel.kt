package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.ui.view.concepts.HomeContent
import cl.duoc.pizzeriaapp.ui.view.concepts.buildHomeContent

/**
 * Conserva el contenido de la pantalla Conceptos durante recomposiciones y rotaciones, para que se calcule
 * una sola vez y los ids de los pedidos no cambien. Antes se llamaba `HomeViewModel`.
 */
class ConceptsViewModel : ViewModel() {

    /** Contenido calculado al crear el ViewModel. */
    val content: HomeContent = buildHomeContent()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory { initializer { ConceptsViewModel() } }
    }
}
