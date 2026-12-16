package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cl.duoc.pizzeriaapp.data.model.Role

/** Portal del cliente. Por ahora solo confirma el ingreso y permite cerrar la sesión. */
class CustomerPortalActivity : AuthenticatedActivity() {

    override val allowedRoles = setOf(Role.CUSTOMER)

    override fun onAuthenticated(savedInstanceState: Bundle?) {
        setAppContent {
            Surface(Modifier.fillMaxSize()) {
                Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.portal_title))
                    Button(onClick = ::signOut) { Text(stringResource(R.string.sign_out)) }
                }
            }
        }
    }
}
