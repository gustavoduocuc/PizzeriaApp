package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.ui.customers.CustomersScreen
import cl.duoc.pizzeriaapp.ui.home.ConceptsScreen
import cl.duoc.pizzeriaapp.ui.home.HomeSummaryScreen
import cl.duoc.pizzeriaapp.ui.home.HomeViewModel
import cl.duoc.pizzeriaapp.ui.orders.OrdersScreen
import cl.duoc.pizzeriaapp.ui.products.ProductsScreen
import cl.duoc.pizzeriaapp.ui.state.PizzeriaViewModel
import kotlinx.coroutines.launch

/**
 * Composable raíz de la app: barra superior con el menú desplegable, navegación entre los cinco destinos
 * (barra inferior, o riel lateral en pantallas anchas), Snackbar para los mensajes de resultado y el
 * contenido del destino actual, con transición Fade Out / Fade In.
 * Obtiene los ViewModels y observa sus LiveData; las pantallas reciben datos simples. El destino
 * vive en [PizzeriaViewModel] y toda navegación pasa por [PizzeriaViewModel.navigateTo].
 */
@Composable
fun PizzeriaApp(modifier: Modifier = Modifier) {
    // El orden importa: el contenido de Conceptos se crea primero y usa los ids #1 a #7 de la secuencia
    // global de pedidos; el repositorio se crea después y sus pedidos empiezan en #8.
    val conceptsViewModel: HomeViewModel = viewModel()
    val pizzeriaViewModel: PizzeriaViewModel = viewModel(factory = PizzeriaViewModel.Factory)

    val summary by pizzeriaViewModel.summary.observeAsState()
    val orders by pizzeriaViewModel.orders.observeAsState(emptyList())
    val customers by pizzeriaViewModel.customers.observeAsState(emptyList())
    val products by pizzeriaViewModel.products.observeAsState(emptyList())
    val cart by pizzeriaViewModel.cart.observeAsState(Cart())
    val message by pizzeriaViewModel.message.observeAsState()
    val navigationTarget by pizzeriaViewModel.navigationTarget.observeAsState(NavigationTarget(AppDestination.HOME))

    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()

    // El Snackbar se lanza en su propio scope: al consumir el mensaje cambia la clave del efecto,
    // lo que cancelaría un showSnackbar lanzado dentro de él.
    LaunchedEffect(message) {
        message?.let {
            snackbarScope.launch { snackbarHostState.showSnackbar(it) }
            pizzeriaViewModel.onMessageShown()
        }
    }

    val destination = navigationTarget.destination
    val navigate = { target: AppDestination -> pizzeriaViewModel.navigateTo(NavigationTarget(target)) }

    // Con 600 dp o más (tablet o teléfono en horizontal), la barra inferior pasa a ser un riel lateral.
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= WIDE_LAYOUT_MIN_WIDTH
        Scaffold(
            topBar = {
                PizzeriaTopBar(
                    destination = destination,
                    onOptionSelected = { option ->
                        if (option.refreshesData) pizzeriaViewModel.refreshData()
                        else pizzeriaViewModel.navigateTo(option.target)
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) DestinationNavigationBar(current = destination, onNavigate = navigate)
            }
        ) { innerPadding ->
            Row(modifier = Modifier.padding(innerPadding)) {
                if (useRail) DestinationNavigationRail(current = destination, onNavigate = navigate)
                AppContent(
                    navigationTarget = navigationTarget,
                    pizzeriaViewModel = pizzeriaViewModel,
                    conceptsViewModel = conceptsViewModel,
                    summary = summary,
                    orders = orders,
                    customers = customers,
                    products = products,
                    cart = cart,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Contenido del destino actual, con la transición Fade Out / Fade In entre pantallas. */
@Composable
private fun AppContent(
    navigationTarget: NavigationTarget,
    pizzeriaViewModel: PizzeriaViewModel,
    conceptsViewModel: HomeViewModel,
    summary: PizzeriaSummary?,
    orders: List<OrderSnapshot>,
    customers: List<Customer>,
    products: List<Product>,
    cart: Cart,
    modifier: Modifier = Modifier
) {
    val section = navigationTarget.section
    FadeScreenHost(
        currentDestination = navigationTarget.destination,
        modifier = modifier
    ) { destination ->
        when (destination) {
            AppDestination.HOME -> HomeSummaryScreen(
                summary = summary,
                orders = orders,
                animateEntrance = !pizzeriaViewModel.introPlayed,
                onEntranceStarted = pizzeriaViewModel::onIntroPlayed
            )
            AppDestination.CUSTOMERS -> CustomersScreen(
                customers = customers,
                onRegister = { form, onSuccess ->
                    pizzeriaViewModel.registerCustomer(form.name, form.address, form.phone, form.email, onSuccess)
                },
                section = section,
                onSectionShown = pizzeriaViewModel::onSectionShown
            )
            AppDestination.PRODUCTS -> ProductsScreen(
                products = products,
                onAddProduct = pizzeriaViewModel::addProduct,
                section = section,
                onSectionShown = pizzeriaViewModel::onSectionShown
            )
            AppDestination.ORDERS -> OrdersScreen(
                customers = customers,
                products = products,
                cart = cart,
                orders = orders,
                onAddToCart = pizzeriaViewModel::addToCart,
                onRemoveFromCart = pizzeriaViewModel::removeFromCart,
                onConfirm = pizzeriaViewModel::createOrder,
                onAdvanceStatus = pizzeriaViewModel::advanceOrderStatus,
                section = section,
                onSectionShown = pizzeriaViewModel::onSectionShown
            )
            AppDestination.CONCEPTS -> ConceptsScreen(conceptsViewModel.content)
        }
    }
}
