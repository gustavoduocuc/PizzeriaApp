package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.home.Greeting
import cl.duoc.pizzeriaapp.ui.home.HomeScreen
import cl.duoc.pizzeriaapp.ui.home.HomeViewModel
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme

class MainActivity : ComponentActivity() {

    /** Contenido de la pantalla de inicio, calculado una sola vez. */
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        Greeting(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp))
                        HomeScreen(content = viewModel.content, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
