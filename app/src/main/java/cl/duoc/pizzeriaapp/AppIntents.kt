package cl.duoc.pizzeriaapp

import android.content.Context
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.state.resolveOrderId

/**
 * Constructores de los Intents **explícitos** con los que se abre cada Activity de la app. Son explícitos
 * (llevan la clase destino) porque las Activities son internas: ninguna app externa puede abrirlas. Las
 * Routes de `:ui` no conocen Android y reciben la navegación como lambdas; las Activities las construyen
 * con estas funciones.
 *
 * Los extras se definen como constantes con el prefijo del paquete, para que no choquen con los de otras apps.
 */
object AppIntents {

    /** Extra con el nombre de la [ScreenSection] a la que desplazarse al abrir Pedidos, Clientes o Productos. */
    const val EXTRA_SECTION = "cl.duoc.pizzeriaapp.extra.SECTION"

    /** Extra con el id (Int) del pedido que muestra [OrderDetailActivity]. */
    const val EXTRA_ORDER_ID = "cl.duoc.pizzeriaapp.extra.ORDER_ID"

    /** Extra booleano: Inicio debe recargar el resumen al recibir el Intent. */
    const val EXTRA_REFRESH = "cl.duoc.pizzeriaapp.extra.REFRESH"

    /**
     * Abre Inicio. Usa `CLEAR_TOP` y `SINGLE_TOP` para volver a la Inicio que ya existe en la pila, cerrando las
     * Activities que tenga encima, en vez de apilar otra copia; si [refresh] es true, Inicio recarga el resumen.
     */
    fun home(context: Context, refresh: Boolean = false): Intent =
        Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(EXTRA_REFRESH, refresh)

    /** Abre el inicio de sesión limpiando la pila; [pendingOrderId] se abre después de ingresar. */
    fun login(context: Context, pendingOrderId: Int? = null): Intent =
        Intent(context, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            .apply { pendingOrderId?.let { putExtra(EXTRA_ORDER_ID, it) } }

    /** Abre la recuperación de contraseña. */
    fun recovery(context: Context): Intent = Intent(context, RecoveryActivity::class.java)

    /** Abre el cambio de contraseña. */
    fun changePassword(context: Context): Intent = Intent(context, ChangePasswordActivity::class.java)

    /** Abre Pedidos, desplazada a [section]. */
    fun orders(context: Context, section: ScreenSection = ScreenSection.TOP): Intent =
        Intent(context, OrdersActivity::class.java).putExtra(EXTRA_SECTION, section.name)

    /** Abre Clientes, desplazada a [section]. */
    fun customers(context: Context, section: ScreenSection = ScreenSection.TOP): Intent =
        Intent(context, CustomersActivity::class.java).putExtra(EXTRA_SECTION, section.name)

    /** Abre Productos, desplazada a [section]. */
    fun products(context: Context, section: ScreenSection = ScreenSection.TOP): Intent =
        Intent(context, ProductsActivity::class.java).putExtra(EXTRA_SECTION, section.name)

    /** Abre el seguimiento de repartidores. */
    fun delivery(context: Context): Intent = Intent(context, DeliveryActivity::class.java)

    /** Abre el detalle del pedido [orderId]. */
    fun orderDetail(context: Context, orderId: Int): Intent =
        Intent(context, OrderDetailActivity::class.java).putExtra(EXTRA_ORDER_ID, orderId)

    /**
     * Intent **implícito** para compartir [text] como texto plano (`ACTION_SEND`), envuelto en el selector de
     * aplicaciones del sistema para que el usuario elija a dónde enviarlo.
     */
    fun share(text: String): Intent {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        return Intent.createChooser(send, null)
    }

    /**
     * Intent **implícito** que abre la app de correo (`ACTION_SENDTO` con `mailto:`, que solo atienden las apps
     * de correo) con [subject] como asunto y [body] como cuerpo, sin destinatario.
     */
    fun email(subject: String, body: String): Intent =
        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
            .putExtra(Intent.EXTRA_SUBJECT, subject)
            .putExtra(Intent.EXTRA_TEXT, body)

    /** Intent de la pantalla a la que lleva un botón de acceso de Inicio. */
    fun forDestination(context: Context, destination: AppDestination): Intent = when (destination) {
        AppDestination.HOME -> home(context)
        AppDestination.ORDERS -> orders(context)
        AppDestination.CUSTOMERS -> customers(context)
        AppDestination.PRODUCTS -> products(context)
        AppDestination.DELIVERY -> delivery(context)
    }

    /**
     * Intent de una opción del menú desplegable: abre la pantalla de la opción en su sección y, con `CLEAR_TOP`,
     * vuelve a ella si ya está en la pila (cerrando las que tenga encima) en vez de apilar otra copia.
     */
    fun forMenuOption(context: Context, option: MenuOption): Intent {
        val section = option.target.section
        val intent = when (option.target.destination) {
            AppDestination.HOME -> return home(context, refresh = option.refreshesData)
            AppDestination.ORDERS -> orders(context, section)
            AppDestination.CUSTOMERS -> customers(context, section)
            AppDestination.PRODUCTS -> products(context, section)
            AppDestination.DELIVERY -> delivery(context)
        }
        return intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }

    /** Sección pedida por [intent] (la del extra [EXTRA_SECTION]), o [ScreenSection.TOP] si falta o no es válida. */
    fun sectionOf(intent: Intent): ScreenSection =
        intent.getStringExtra(EXTRA_SECTION)?.let { name -> ScreenSection.entries.find { it.name == name } } ?: ScreenSection.TOP

    /** Id de pedido del extra [EXTRA_ORDER_ID] de [intent], o -1 si falta. */
    fun orderIdOf(intent: Intent): Int = intent.getIntExtra(EXTRA_ORDER_ID, -1)

    /** Id de pedido de [intent]: el extra [EXTRA_ORDER_ID] o, si falta, el enlace `pizzeriaapp://pedido/{id}` de sus datos. */
    fun resolvedOrderIdOf(intent: Intent): Int? = resolveOrderId(orderIdOf(intent), intent.dataString)
}

/**
 * Lanza [intent] y retorna true, o retorna false si ninguna aplicación puede atenderlo
 * ([ActivityNotFoundException]), para que quien llama avise al usuario en vez de cerrarse.
 */
fun Context.startActivityOrFalse(intent: Intent): Boolean =
    try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
