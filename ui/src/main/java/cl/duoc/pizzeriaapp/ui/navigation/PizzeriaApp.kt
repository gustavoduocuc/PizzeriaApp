package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.home.ConceptsScreen
import cl.duoc.pizzeriaapp.ui.home.HomeSummaryScreen
import cl.duoc.pizzeriaapp.ui.home.HomeViewModel
import cl.duoc.pizzeriaapp.ui.placeholder.PlaceholderScreen
import cl.duoc.pizzeriaapp.ui.state.PizzeriaViewModel

/**
 * Composable raíz de la app: barra de navegación inferior con las cinco pestañas, Snackbar para los
 * mensajes de resultado y el contenido de la pestaña seleccionada. Obtiene los ViewModels y observa
 * sus LiveData; las pantallas reciben datos simples.
 */
@Composable
fun PizzeriaApp(modifier: Modifier = Modifier) {
    // El orden importa: el contenido de Conceptos se crea primero y usa los ids #1 a #7 de la secuencia
    // global de pedidos; el repositorio se crea después y sus pedidos empiezan en #8.
    val conceptsViewModel: HomeViewModel = viewModel()
    val pizzeriaViewModel: PizzeriaViewModel = viewModel(factory = PizzeriaViewModel.Factory)

    val summary by pizzeriaViewModel.summary.observeAsState()
    val orders by pizzeriaViewModel.orders.observeAsState(emptyList())
    val message by pizzeriaViewModel.message.observeAsState()

    var selectedTab by rememberSaveable { mutableStateOf(PizzeriaTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            pizzeriaViewModel.onMessageShown()
            snackbarHostState.showSnackbar(it)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                PizzeriaTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            PizzeriaTab.HOME -> HomeSummaryScreen(summary, orders, contentModifier)
            PizzeriaTab.CUSTOMERS, PizzeriaTab.PRODUCTS, PizzeriaTab.ORDERS ->
                PlaceholderScreen(stringResource(selectedTab.label), contentModifier)
            PizzeriaTab.CONCEPTS -> ConceptsScreen(conceptsViewModel.content, contentModifier)
        }
    }
}
