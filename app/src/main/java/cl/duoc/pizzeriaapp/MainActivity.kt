package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cl.duoc.pizzeriaapp.ui.navigation.PizzeriaApp
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme

/** Punto de entrada: aplica el tema de la app y muestra el composable raíz de :ui. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                PizzeriaApp()
            }
        }
    }
}
