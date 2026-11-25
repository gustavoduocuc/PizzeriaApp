package cl.duoc.pizzeriaapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.motion.FieldErrorEnter
import cl.duoc.pizzeriaapp.ui.motion.FieldErrorExit

/**
 * Campo de texto con su error debajo. [error] es el mensaje a mostrar, o null si el campo es válido
 * o el usuario aún no lo ha tocado; el error aparece y desaparece con fade. [placeholder] sugiere
 * el formato esperado. [modifier] se aplica al campo (por ejemplo, su etiqueta de pruebas).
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
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it) } },
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = singleLine,
            modifier = modifier.fillMaxWidth()
        )
        FieldError(error)
    }
}

/**
 * Mensaje de error de un campo, que aparece con Fade In y desaparece con Fade Out. Mientras sale,
 * sigue mostrando el último error, para que el texto no desaparezca antes de terminar la animación.
 */
@Composable
fun FieldError(error: String?, modifier: Modifier = Modifier) {
    val lastError = rememberLastNonNull(error)
    AnimatedVisibility(
        visible = error != null,
        enter = FieldErrorEnter,
        exit = FieldErrorExit,
        label = "field_error",
        modifier = modifier
    ) {
        Text(
            text = lastError.orEmpty(),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
        )
    }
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
