package cl.duoc.pizzeriaapp.ui.view.orderdetail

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
 * Detalle de un pedido. En esta fase solo muestra el número [orderId]: el detalle completo, compartir y el
 * estado "Pedido no encontrado" se agregan en la Fase 3.
 */
@Composable
fun OrderDetailScreen(orderId: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopStart) {
        Text(text = stringResource(R.string.order_detail_placeholder, orderId), style = MaterialTheme.typography.titleLarge)
    }
}

@Preview(showBackground = true)
@Composable
fun OrderDetailScreenPreview() {
    MaterialTheme { OrderDetailScreen(orderId = 5) }
}
