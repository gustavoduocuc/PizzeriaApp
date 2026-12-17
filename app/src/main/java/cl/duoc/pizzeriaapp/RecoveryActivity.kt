package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import cl.duoc.pizzeriaapp.ui.view.auth.RecoveryRoute

/** Recuperación de contraseña en tres pasos. No exige sesión. */
class RecoveryActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectIfDatabaseBroken()) return
        secureWindow()
        enableEdgeToEdge()
        setContent { PizzeriaAppTheme { RecoveryRoute(onBackToLogin = ::finish) } }
    }
}
