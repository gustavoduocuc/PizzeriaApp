package cl.duoc.pizzeriaapp.ui.navigation

import cl.duoc.pizzeriaapp.ui.components.LoadError
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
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
import cl.duoc.pizzeriaapp.ui.state.LoadingState
import cl.duoc.pizzeriaapp.ui.view.asText
import cl.duoc.pizzeriaapp.ui.viewmodel.AppShellViewModel
import kotlinx.coroutines.launch

/**
 * Armazón común de todas las pantallas (una por Activity): barra superior con [title], flecha atrás si
 * [onBack] no es null y menú desplegable, Snackbar para los mensajes de resultado, barra de progreso global
 * y el [content] centrado con un ancho máximo de [CONTENT_MAX_WIDTH] (la barra de progreso y los mensajes
 * ocupan todo el ancho). El contenido respeta los insets seguros (`safeDrawing`: barras del sistema, cámara
 * y teclado), también en horizontal. Obtiene [AppShellViewModel], que comparte el progreso y los mensajes con las demás
 * Activities mediante el contenedor.
 *
 * [hideProgressInSummaryCard] es true en Inicio: allí la carga y el resumen se muestran en la tarjeta de
 * resumen y no en la barra lineal, y [loadsData] es false porque Inicio carga sus datos con `MainViewModel`. [destination] es la pantalla actual para marcar su opción en el menú.
 */
@Composable
fun PizzeriaScreenScaffold(
    title: String,
    destination: AppDestination?,
    onMenuOption: (MenuOption) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    hideProgressInSummaryCard: Boolean = false,
    loadsData: Boolean = true,
    shell: AppShellViewModel = viewModel(factory = AppShellViewModel.Factory),
    content: @Composable () -> Unit
) {
    val loadingState by shell.loadingState.observeAsState(LoadingState.Idle)
    val message by shell.message.observeAsState()
    // Los indicadores aparecen solo si la operación dura más de 150 ms; los botones se bloquean de inmediato.
    val shownLoading = (rememberDelayedLoading(loadingState) as? LoadingState.Loading)
        ?.takeIf { !hideProgressInSummaryCard || !it.operation.showsInSummaryCard }

    // Inicio carga sus datos con su propio ViewModel (y muestra el progreso en su tarjeta); las demás, aquí.
    if (loadsData) LaunchedEffect(Unit) { shell.ensureDataLoaded() }

    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()

    // El Snackbar se lanza en su propio scope: al consumir el mensaje cambia la clave del efecto,
    // lo que cancelaría un showSnackbar lanzado dentro de él.
    val messageText = message?.message?.asText()
    LaunchedEffect(message?.id) {
        if (messageText != null) {
            snackbarScope.launch { snackbarHostState.showSnackbar(messageText) }
            shell.onMessageShown()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { PizzeriaTopBar(title, destination, onMenuOption, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        // La barra de progreso se superpone al borde superior del contenido: no lo desplaza al aparecer.
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Box(modifier = Modifier.widthIn(max = CONTENT_MAX_WIDTH).fillMaxWidth()) {
                    val loadError by shell.loadError.observeAsState()
                    loadError?.let { LoadError(it, shell::retryLoad) } ?: content()
                }
            }
            ProgressBanner(shownLoading, modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}
