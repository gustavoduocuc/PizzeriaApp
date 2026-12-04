package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.ui.components.ProgressBanner
import cl.duoc.pizzeriaapp.ui.components.rememberDelayedLoading
import cl.duoc.pizzeriaapp.ui.view.concepts.ConceptsRoute
import cl.duoc.pizzeriaapp.ui.view.customers.CustomersRoute
import cl.duoc.pizzeriaapp.ui.view.home.HomeRoute
import cl.duoc.pizzeriaapp.ui.view.orders.OrdersRoute
import cl.duoc.pizzeriaapp.ui.view.products.ProductsRoute
import cl.duoc.pizzeriaapp.ui.state.LoadingState
import cl.duoc.pizzeriaapp.ui.view.asText
import cl.duoc.pizzeriaapp.ui.viewmodel.AppNavigationViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.CatalogViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.ConceptsViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.MainViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.RegistrationViewModel
import kotlinx.coroutines.launch

/**
 * Composable raíz de la app: barra superior con el menú desplegable, navegación entre los cinco destinos
 * (barra inferior, o riel lateral en pantallas anchas), Snackbar para los mensajes de resultado y el
 * contenido del destino actual, con transición Fade Out / Fade In.
 * Obtiene los ViewModels y observa sus LiveData; las pantallas reciben datos simples. El destino
 * vive en [AppNavigationViewModel] y toda navegación pasa por [AppNavigationViewModel.navigateTo].
 */
@Composable
fun PizzeriaApp(modifier: Modifier = Modifier) {
    // El orden importa: el contenido de Conceptos se crea primero y usa los ids #1 a #7 de la secuencia
    // global de pedidos; los pedidos del repositorio se crean al cargar los datos, después, y empiezan en #8.
    val conceptsViewModel: ConceptsViewModel = viewModel(factory = ConceptsViewModel.Factory)
    val navigationViewModel: AppNavigationViewModel = viewModel(factory = AppNavigationViewModel.Factory)
    val mainViewModel: MainViewModel = viewModel(factory = MainViewModel.Factory)
    val registrationViewModel: RegistrationViewModel = viewModel(factory = RegistrationViewModel.Factory)
    val catalogViewModel: CatalogViewModel = viewModel(factory = CatalogViewModel.Factory)

    val navigationTarget by navigationViewModel.navigationTarget.observeAsState(NavigationTarget(AppDestination.HOME))
    val loadingState by navigationViewModel.loadingState.observeAsState(LoadingState.Idle)
    val message by navigationViewModel.message.observeAsState()
    // Los indicadores aparecen solo si la operación dura más de 150 ms; los botones se bloquean de inmediato.
    val shownLoading = rememberDelayedLoading(loadingState) as? LoadingState.Loading

    LaunchedEffect(Unit) { mainViewModel.onStart() }

    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()

    // El Snackbar se lanza en su propio scope: al consumir el mensaje cambia la clave del efecto,
    // lo que cancelaría un showSnackbar lanzado dentro de él.
    val messageText = message?.message?.asText()
    LaunchedEffect(message?.id) {
        if (messageText != null) {
            snackbarScope.launch { snackbarHostState.showSnackbar(messageText) }
            navigationViewModel.onMessageShown()
        }
    }

    val destination = navigationTarget.destination
    // En Inicio, la carga y el resumen se muestran en la tarjeta de resumen; el resto, en la barra lineal.
    val bannerProgress = shownLoading?.takeIf { destination != AppDestination.HOME || !it.operation.showsInSummaryCard }
    val navigate = { target: AppDestination -> navigationViewModel.navigateTo(NavigationTarget(target)) }

    // Con 600 dp o más (tablet o teléfono en horizontal), la barra inferior pasa a ser un riel lateral,
    // compacto si además el alto es bajo (teléfono en horizontal).
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= WIDE_LAYOUT_MIN_WIDTH
        val compactHeight = maxHeight < COMPACT_HEIGHT_MAX
        Scaffold(
            topBar = {
                PizzeriaTopBar(
                    destination = destination,
                    onOptionSelected = { option ->
                        if (option.refreshesData) {
                            navigationViewModel.navigateTo(NavigationTarget(AppDestination.HOME))
                            mainViewModel.onRefreshClicked()
                        } else {
                            navigationViewModel.navigateTo(option.target)
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) DestinationNavigationBar(current = destination, onNavigate = navigate)
            }
        ) { innerPadding ->
            // La barra de progreso se superpone al borde superior del contenido: no lo desplaza al aparecer.
            Box(modifier = Modifier.padding(innerPadding)) {
                Row {
                    if (useRail) DestinationNavigationRail(current = destination, onNavigate = navigate, compact = compactHeight)
                    AppContent(
                        navigationTarget = navigationTarget,
                        navigationViewModel = navigationViewModel,
                        mainViewModel = mainViewModel,
                        registrationViewModel = registrationViewModel,
                        catalogViewModel = catalogViewModel,
                        conceptsViewModel = conceptsViewModel,
                        modifier = Modifier.weight(1f)
                    )
                }
                ProgressBanner(bannerProgress, modifier = Modifier.align(Alignment.TopCenter))
            }
        }
    }
}

/** Contenido del destino actual, con la transición Fade Out / Fade In entre pantallas. */
@Composable
private fun AppContent(
    navigationTarget: NavigationTarget,
    navigationViewModel: AppNavigationViewModel,
    mainViewModel: MainViewModel,
    registrationViewModel: RegistrationViewModel,
    catalogViewModel: CatalogViewModel,
    conceptsViewModel: ConceptsViewModel,
    modifier: Modifier = Modifier
) {
    val section = navigationTarget.section
    val onSectionShown = navigationViewModel::onSectionShown
    // En pantallas anchas el contenido no pasa de CONTENT_MAX_WIDTH y queda centrado, para que se lea bien.
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        FadeScreenHost(
            currentDestination = navigationTarget.destination,
            modifier = Modifier.widthIn(max = CONTENT_MAX_WIDTH).fillMaxWidth()
        ) { destination ->
            when (destination) {
                AppDestination.HOME -> HomeRoute(mainViewModel, navigationViewModel)
                AppDestination.CUSTOMERS -> CustomersRoute(registrationViewModel, section, onSectionShown)
                AppDestination.PRODUCTS -> ProductsRoute(catalogViewModel, section, onSectionShown)
                AppDestination.ORDERS -> OrdersRoute(registrationViewModel, section, onSectionShown)
                AppDestination.CONCEPTS -> ConceptsRoute(conceptsViewModel)
            }
        }
    }
}
