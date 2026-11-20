package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview

/**
 * Campo de texto con su error debajo. [error] es el mensaje a mostrar, o null si el campo es válido
 * o el usuario aún no lo ha tocado. [placeholder] sugiere el formato esperado.
 */
@Composable
fun ValidatedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = singleLine,
        modifier = modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true)
@Composable
fun ValidatedTextFieldPreview() {
    MaterialTheme {
        ValidatedTextField(
            value = "12345",
            onValueChange = {},
            label = "Teléfono",
            error = "el teléfono debe incluir código de país (2 dígitos) y 10 dígitos (ej. +52 555 123 4567)",
            placeholder = "+XX (XXX) XXX-XXXX"
        )
    }
}
