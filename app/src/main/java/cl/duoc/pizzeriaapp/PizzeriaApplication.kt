package cl.duoc.pizzeriaapp

import android.app.Application
import cl.duoc.pizzeriaapp.ui.container.AppContainer
import cl.duoc.pizzeriaapp.ui.container.AppContainerProvider

/** Aplicación de la pizzería: contiene el [AppContainer] del que los ViewModels obtienen sus dependencias. */
class PizzeriaApplication : Application(), AppContainerProvider {

    override val container: AppContainer = AppContainer()
}
