package cl.duoc.pizzeriaapp.ui.view.concepts

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cl.duoc.pizzeriaapp.ui.viewmodel.ConceptsViewModel

/** Conecta [ConceptsScreen] con [ConceptsViewModel]. */
@Composable
fun ConceptsRoute(viewModel: ConceptsViewModel, modifier: Modifier = Modifier) {
    ConceptsScreen(viewModel.content, modifier)
}
