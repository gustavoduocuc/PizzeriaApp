package cl.duoc.pizzeriaapp.ui.state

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
import cl.duoc.pizzeriaapp.data.repository.OrderSnapshot
import cl.duoc.pizzeriaapp.data.repository.PizzeriaRepository
import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.NavigationTarget
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Estado de la pizzería para la interfaz. Expone de solo lectura el resumen, los clientes, los productos,
 * los pedidos y el mensaje pendiente; cada acción se ejecuta en segundo plano con [repository] y,
 * al terminar, publica su mensaje y vuelve a cargar todos los datos.
 *
 * También es la única fuente de verdad de la navegación: el destino actual y el flag de la animación
 * de entrada se guardan en [savedStateHandle], así que sobreviven a la rotación y a la recreación del proceso.
 */
class PizzeriaViewModel(
    private val repository: PizzeriaRepository,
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

    private val _navigationTarget = MutableLiveData(restoreNavigationTarget())

    /** Pantalla y sección que la interfaz debe mostrar. */
    val navigationTarget: LiveData<NavigationTarget> = _navigationTarget

    /** true si la animación de entrada de Inicio ya se reprodujo en este inicio de la app. */
    val introPlayed: Boolean
        get() = savedStateHandle[KEY_INTRO_PLAYED] ?: false

    init {
        viewModelScope.launch { refresh() }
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

    /** Navega a Inicio y vuelve a cargar todos los datos desde el repositorio ("Actualizar resumen"). */
    fun refreshData() {
        navigateTo(NavigationTarget(AppDestination.HOME))
        viewModelScope.launch { refresh() }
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
            action = { repository.registerCustomer(name, address, phone, email) },
            successMessage = { "Cliente registrado: ${it.name}" },
            onSuccess = { onSuccess() }
        )

    /** Agrega un producto al catálogo. [onSuccess] se llama solo si se agregó. */
    fun addProduct(name: String, price: Double, category: ProductCategory, onSuccess: () -> Unit = {}) = runAction(
        action = { repository.addProduct(name, price, category) },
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
            action = { repository.createOrder(customer, products, date, notes) },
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
        action = { repository.advanceOrderStatus(orderId) },
        successMessage = { "Pedido #${it.id}: ${it.status.label}" }
    )

    /** La interfaz llama a esta función después de mostrar el mensaje, para no mostrarlo de nuevo. */
    fun onMessageShown() {
        _message.value = null
    }

    /**
     * Ejecuta [action] en segundo plano, publica su mensaje, llama a [onSuccess] si tuvo éxito
     * y recarga los datos.
     */
    private fun <T> runAction(
        action: suspend () -> OperationResult<T>,
        successMessage: (T) -> String,
        onSuccess: (T) -> Unit = {}
    ) {
        viewModelScope.launch {
            when (val result = action()) {
                is OperationResult.Success -> {
                    _message.value = successMessage(result.value)
                    onSuccess(result.value)
                }
                is OperationResult.Failure -> _message.value = result.message
            }
            refresh()
        }
    }

    /** Vuelve a cargar todos los datos observables desde el repositorio. */
    private suspend fun refresh() {
        _summary.value = repository.summary()
        _customers.value = repository.customers()
        _products.value = repository.products()
        _orders.value = repository.orders()
    }

    companion object {

        /** Claves del estado guardado. */
        const val KEY_DESTINATION = "navigation_destination"
        const val KEY_SECTION = "navigation_section"
        const val KEY_INTRO_PLAYED = "intro_played"

        /** Crea el ViewModel con el repositorio por defecto y el estado guardado de la pantalla. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { PizzeriaViewModel(PizzeriaRepository(), createSavedStateHandle()) }
        }
    }
}
