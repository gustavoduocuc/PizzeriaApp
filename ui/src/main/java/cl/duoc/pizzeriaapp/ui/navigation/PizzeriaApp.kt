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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.ui.customers.CustomersScreen
import cl.duoc.pizzeriaapp.ui.home.ConceptsScreen
import cl.duoc.pizzeriaapp.ui.home.HomeSummaryScreen
import cl.duoc.pizzeriaapp.ui.home.HomeViewModel
import cl.duoc.pizzeriaapp.ui.orders.OrdersScreen
import cl.duoc.pizzeriaapp.ui.products.ProductsScreen
import cl.duoc.pizzeriaapp.ui.state.PizzeriaViewModel
import kotlinx.coroutines.launch

/**
 * Composable raíz de la app: barra de navegación inferior con las cinco pestañas, Snackbar para los
 * mensajes de resultado y el contenido del destino actual, con transición Fade Out / Fade In.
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = destination == navigationTarget.destination,
                        onClick = { pizzeriaViewModel.navigateTo(NavigationTarget(destination)) },
                        // La etiqueta ya describe la pestaña; el ícono es decorativo.
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(stringResource(destination.labelRes)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        val section = navigationTarget.section
        FadeScreenHost(
            currentDestination = navigationTarget.destination,
            modifier = Modifier.padding(innerPadding)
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
}
