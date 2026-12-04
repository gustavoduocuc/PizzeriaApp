package cl.duoc.pizzeriaapp.ui.state

import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.cart.Cart
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.repository.CustomerRepository
import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.data.repository.ProductRepository
import cl.duoc.pizzeriaapp.data.repository.buildSummary
import cl.duoc.pizzeriaapp.data.repository.inmemory.createInMemoryRepositories
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import cl.duoc.pizzeriaapp.ui.BuildConfig
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.NavigationTarget
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Estado de la pizzería para la interfaz. Expone de solo lectura el resumen, los clientes, los productos,
 * los pedidos, el mensaje pendiente y el estado de carga; cada operación asíncrona se ejecuta en segundo
 * plano con los repositorios, con su mensaje de progreso, y al terminar publica su resultado y vuelve a leer
 * todos los datos.
 *
 * **Adaptador temporal** (Fase 1 de la reestructuración MVVM): conserva la API de antes sobre las nuevas
 * interfaces de repositorio; se reemplaza por un ViewModel por pantalla en la Fase 2. [summaryLatency] es la
 * espera de lectura de "Generando resumen...".
 *
 * También es la única fuente de verdad de la navegación: el destino actual y el flag de la animación
 * de entrada se guardan en [savedStateHandle], así que sobreviven a la rotación y a la recreación del proceso.
 */
class PizzeriaViewModel(
    private val customerRepository: CustomerRepository,
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
    private val dataInitializer: DataInitializer,
    private val summaryLatency: Duration = Duration.ZERO,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    private val _summary = MutableLiveData<PizzeriaSummary>()
    val summary: LiveData<PizzeriaSummary> = _summary

    private val _customers = MutableLiveData<List<Customer>>(emptyList())
    val customers: LiveData<List<Customer>> = _customers

    private val _products = MutableLiveData<List<Product>>(emptyList())
    val products: LiveData<List<Product>> = _products

    private val _orders = MutableLiveData<List<OrderSnapshot>>(emptyList())
    val orders: LiveData<List<OrderSnapshot>> = _orders

    private val _cart = MutableLiveData(Cart())

    /** Carrito del pedido que se está armando. */
    val cart: LiveData<Cart> = _cart

    private val _message = MutableLiveData<String?>(null)

    /** Mensaje de éxito o error de la última acción; null cuando no hay ninguno pendiente. */
    val message: LiveData<String?> = _message

    private val _loadingState = MutableLiveData<LoadingState>(LoadingState.Idle)

    /** Operación asíncrona en curso (la más reciente, si hay varias) o [LoadingState.Idle]. */
    val loadingState: LiveData<LoadingState> = _loadingState

    private val _summaryFailed = MutableLiveData(false)

    /**
     * true si la última carga inicial o generación del resumen falló; vuelve a false cuando una de ellas
     * termina bien. Los fallos de las demás operaciones no lo activan.
     */
    val summaryFailed: LiveData<Boolean> = _summaryFailed

    /** Mensajes de las operaciones en curso, en orden de inicio; identifican cada operación. */
    private val activeOperations = mutableListOf<Int>()

    private val _navigationTarget = MutableLiveData(restoreNavigationTarget())

    /** Pantalla y sección que la interfaz debe mostrar. */
    val navigationTarget: LiveData<NavigationTarget> = _navigationTarget

    /** true si la animación de entrada de Inicio ya se reprodujo en este inicio de la app. */
    val introPlayed: Boolean
        get() = savedStateHandle[KEY_INTRO_PLAYED] ?: false

    init {
        launchWithProgress(R.string.progress_loading_data, onFailure = { _summaryFailed.value = true }) {
            dataInitializer.loadInitialData()
            refresh()
            _summaryFailed.value = false
        }
    }

    /** Navega a [target]. La barra de navegación y el menú usan esta misma función. */
    fun navigateTo(target: NavigationTarget) {
        savedStateHandle[KEY_DESTINATION] = target.destination.name
        savedStateHandle[KEY_SECTION] = target.section.name
        _navigationTarget.value = target
    }

    /**
     * La pantalla llama a esta función después de desplazarse a la sección pedida: la sección vuelve a
     * [ScreenSection.TOP] para que una rotación no repita el desplazamiento.
     */
    fun onSectionShown() {
        val current = _navigationTarget.value ?: return
        if (current.section != ScreenSection.TOP) navigateTo(current.copy(section = ScreenSection.TOP))
    }

    /**
     * Navega a Inicio, genera el resumen y vuelve a cargar todos los datos ("Actualizar resumen" y
     * "Reintentar"). Antes asegura la carga inicial (pedirla de nuevo no hace nada), para que sirva también
     * cuando la carga inicial falló.
     */
    fun refreshData() {
        navigateTo(NavigationTarget(AppDestination.HOME))
        launchWithProgress(R.string.progress_generating_summary, onFailure = { _summaryFailed.value = true }) {
            dataInitializer.loadInitialData()
            delay(summaryLatency)
            refresh()
            _summaryFailed.value = false
        }
    }

    /** Marca la animación de entrada de Inicio como reproducida. */
    fun onIntroPlayed() {
        savedStateHandle[KEY_INTRO_PLAYED] = true
    }

    /** Destino guardado en [savedStateHandle]; Inicio si no hay ninguno o no es válido. */
    private fun restoreNavigationTarget(): NavigationTarget {
        val destination = savedStateHandle.get<String>(KEY_DESTINATION)
            ?.let { name -> AppDestination.entries.find { it.name == name } }
            ?: return NavigationTarget(AppDestination.HOME)
        val section = savedStateHandle.get<String>(KEY_SECTION)
            ?.let { name -> ScreenSection.entries.find { it.name == name } }
            ?: ScreenSection.TOP
        return NavigationTarget(destination, section)
    }

    /** Registra un cliente; el correo vacío significa sin correo. [onSuccess] se llama solo si se registró. */
    fun registerCustomer(name: String, address: String, phone: String, email: String, onSuccess: () -> Unit = {}) =
        runAction(
            progressMessage = R.string.progress_registering_customer,
            action = { customerRepository.register(name, address, phone, email) },
            successMessage = { "Cliente registrado: ${it.name}" },
            onSuccess = { onSuccess() }
        )

    /** Agrega un producto al catálogo. [onSuccess] se llama solo si se agregó. */
    fun addProduct(name: String, price: Double, category: ProductCategory, onSuccess: () -> Unit = {}) = runAction(
        progressMessage = R.string.progress_adding_product,
        action = { productRepository.add(name, price, category) },
        successMessage = { "Producto agregado: ${it.name}" },
        onSuccess = { onSuccess() }
    )

    /** Agrega [quantity] unidades de [product] al carrito; si la cantidad no es válida, publica el error. */
    fun addToCart(product: Product, quantity: Int) {
        when (val result = currentCart().add(product, quantity)) {
            is OperationResult.Success -> _cart.value = result.value
            is OperationResult.Failure -> _message.value = result.message
        }
    }

    /** Quita del carrito la línea de [product]. */
    fun removeFromCart(product: Product) {
        _cart.value = currentCart().remove(product)
    }

    /**
     * Crea un pedido con los productos del carrito. Si se crea, vacía el carrito y llama a [onSuccess];
     * si falla (por ejemplo, por falta de stock), el carrito se conserva.
     */
    fun createOrder(customer: Customer, date: LocalDate, notes: String?, onSuccess: () -> Unit = {}) {
        val products = currentCart().products()
        runAction(
            progressMessage = R.string.progress_processing_order,
            action = { orderRepository.create(customer, products, date, notes) },
            successMessage = { "Pedido #${it.id} creado" },
            onSuccess = {
                _cart.value = Cart()
                onSuccess()
            }
        )
    }

    private fun currentCart(): Cart = _cart.value ?: Cart()

    /** Avanza el pedido al siguiente estado. */
    fun advanceOrderStatus(orderId: Int) = runAction(
        progressMessage = R.string.progress_updating_order_status,
        action = { orderRepository.advanceStatus(orderId) },
        successMessage = { "Pedido #${it.id}: ${it.status.label}" }
    )

    /** La interfaz llama a esta función después de mostrar el mensaje, para no mostrarlo de nuevo. */
    fun onMessageShown() {
        _message.value = null
    }

    /**
     * Ejecuta [action] con el progreso [progressMessage], publica su mensaje, llama a [onSuccess] si tuvo
     * éxito y recarga los datos.
     */
    private fun <T> runAction(
        @StringRes progressMessage: Int,
        action: suspend () -> OperationResult<T>,
        successMessage: (T) -> String,
        onSuccess: (T) -> Unit = {}
    ) = launchWithProgress(progressMessage) {
        when (val result = action()) {
            is OperationResult.Success -> {
                _message.value = successMessage(result.value)
                onSuccess(result.value)
            }
            is OperationResult.Failure -> _message.value = result.message
        }
        refresh()
    }

    /**
     * Único camino para las operaciones asíncronas: publica [LoadingState.Loading] con [message], ejecuta
     * [block] en viewModelScope y, al terminar (también ante un error), vuelve al estado anterior o a
     * [LoadingState.Idle]. Una excepción inesperada publica su mensaje. Si la misma operación (el mismo
     * mensaje) sigue en curso, la nueva llamada se ignora. [onFailure] se llama si [block] falla con una
     * excepción inesperada.
     */
    private fun launchWithProgress(
        @StringRes message: Int,
        onFailure: () -> Unit = {},
        block: suspend () -> Unit
    ) {
        if (message in activeOperations) return
        activeOperations += message
        publishLoadingState()
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = e.message ?: UNEXPECTED_ERROR_MESSAGE
                onFailure()
            } finally {
                activeOperations -= message
                publishLoadingState()
            }
        }
    }

    private fun publishLoadingState() {
        _loadingState.value = activeOperations.lastOrNull()?.let { LoadingState.Loading(it) } ?: LoadingState.Idle
    }

    /** Vuelve a leer los datos observables de los repositorios y deriva el resumen con [buildSummary]. */
    private suspend fun refresh() {
        val customers = customerRepository.customers.first()
        val orders = orderRepository.orders.first()
        _summary.value = buildSummary(customers, orders)
        _customers.value = customers
        _products.value = productRepository.products.first().map { it.product }
        _orders.value = orders
    }

    companion object {

        /** Claves del estado guardado. */
        const val KEY_DESTINATION = "navigation_destination"
        const val KEY_SECTION = "navigation_section"
        const val KEY_INTRO_PLAYED = "intro_played"

        /** Mensaje de una excepción sin texto propio. */
        const val UNEXPECTED_ERROR_MESSAGE = "No se pudo completar la operación"

        /** Latencia que la factory aplica en debug. */
        private var debugLatency: SimulatedLatency = SimulatedLatency.DEBUG

        /**
         * Solo para pruebas: cambia la latencia simulada de los ViewModels que se creen desde ahora. Las
         * pruebas instrumentadas la alargan antes de abrir la app, para observar los estados de progreso sin
         * depender de la velocidad del dispositivo. No debe usarse en código de producción, y en release no
         * tiene efecto porque la [Factory] ignora la latencia de debug. Recibe milisegundos porque `:app` no
         * depende de `:data`.
         */
        @VisibleForTesting
        fun overrideDebugLatency(readMillis: Long, writeMillis: Long) {
            debugLatency = SimulatedLatency(read = readMillis.milliseconds, write = writeMillis.milliseconds)
        }

        /**
         * Solo para pruebas: vuelve a la latencia de debug por defecto ([SimulatedLatency.DEBUG]). Las pruebas
         * instrumentadas la llaman al terminar, para no afectar a las siguientes.
         */
        @VisibleForTesting
        fun resetDebugLatency() {
            debugLatency = SimulatedLatency.DEBUG
        }

        /**
         * Crea el ViewModel con el repositorio y el estado guardado de la pantalla. En debug el repositorio
         * simula la latencia de una fuente de datos real ([debugLatency]), para que el progreso se perciba.
         */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val latency = if (BuildConfig.DEBUG) debugLatency else SimulatedLatency.NONE
                val repositories = createInMemoryRepositories(latency = latency)
                PizzeriaViewModel(
                    repositories.customers,
                    repositories.products,
                    repositories.orders,
                    repositories.initializer,
                    latency.read,
                    createSavedStateHandle()
                )
            }
        }
    }
}
