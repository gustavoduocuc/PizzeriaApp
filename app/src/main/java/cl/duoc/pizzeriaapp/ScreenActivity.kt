package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.navigation.MenuOption
import cl.duoc.pizzeriaapp.ui.navigation.ScreenSection
import cl.duoc.pizzeriaapp.ui.navigation.SectionRequest
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme

/**
 * Base de las Activities secundarias con secciones (Pedidos, Clientes y Productos). Solo aplica el tema y
 * aloja el Route de [Content]; la lógica vive en `:ui` y en `:data`.
 *
 * **Ciclo de vida:** la sección pedida por el Intent ([AppIntents.EXTRA_SECTION]) se aplica solo cuando la
 * Activity se crea de cero. Si se recrea (rotación), arranca en [ScreenSection.TOP] y no se repite el
 * desplazamiento. Elegir en el menú una opción de la pantalla actual no abre otra Activity: pide un
 * desplazamiento nuevo con [onSameScreenOption].
 */
abstract class ScreenActivity : ComponentActivity() {

    /** Pantalla que representa esta Activity, para distinguir las opciones del menú que apuntan a ella. */
    protected abstract val destination: AppDestination

    /** Pedido de desplazamiento vigente. */
    protected var sectionRequest by mutableStateOf(SectionRequest())
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) sectionRequest = SectionRequest(AppIntents.sectionOf(intent), 0)
        setContent { PizzeriaAppTheme { Content() } }
    }

    /** Route de la pantalla. */
    @Composable
    protected abstract fun Content()

    /** Abre la pantalla de la opción del menú, o desplaza esta si la opción es de esta misma pantalla. */
    protected fun onMenuOption(option: MenuOption) {
        if (option.target.destination == destination) onSameScreenOption(option) else startActivity(AppIntents.forMenuOption(this, option))
    }

    private fun onSameScreenOption(option: MenuOption) {
        sectionRequest = SectionRequest(option.target.section, sectionRequest.id + 1)
    }
}
