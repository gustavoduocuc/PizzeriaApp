package cl.duoc.pizzeriaapp.ui.view.delivery

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.R

/**
 * Pantalla de seguimiento de repartidores. En esta fase solo muestra un aviso: la lista de repartidores
 * con su disponibilidad y su pedido asignado se agrega en la Fase 3.
 */
@Composable
fun DeliveryScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopStart) {
        Text(text = stringResource(R.string.delivery_placeholder), style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
fun DeliveryScreenPreview() {
    MaterialTheme { DeliveryScreen() }
}
