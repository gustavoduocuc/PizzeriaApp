package cl.duoc.pizzeriaapp.ui.view.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.pizzeriaapp.ui.R

/** Saludo de bienvenida de la pizzería. */
@Composable
fun Greeting(modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = stringResource(R.string.greeting),
        style = MaterialTheme.typography.titleLarge,
        textAlign = textAlign,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MaterialTheme {
        Greeting()
    }
}
