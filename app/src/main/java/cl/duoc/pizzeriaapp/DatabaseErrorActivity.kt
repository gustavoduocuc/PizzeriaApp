package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import kotlinx.coroutines.launch

/** Se muestra en lugar de la app cuando la base de datos no se puede abrir o está dañada. No usa datos. */
class DatabaseErrorActivity : ComponentActivity() {

    private var failedAgain by mutableStateOf(false)
    private var resetting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme { DatabaseErrorScreen(failedAgain, onRetry = ::retry, onReset = ::reset) }
        }
    }

    private val app get() = application as PizzeriaApplication

    private fun retry() {
        if (app.retryDatabase()) openLogin() else failedAgain = true
    }

    private fun reset() {
        if (resetting) return
        resetting = true
        lifecycleScope.launch {
            if (app.resetDatabase()) openLogin() else failedAgain = true
            resetting = false
        }
    }

    private fun openLogin() {
        startActivity(AppIntents.login(this))
        finish()
    }
}

@Composable
internal fun DatabaseErrorScreen(failedAgain: Boolean, onRetry: () -> Unit, onReset: () -> Unit) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    Surface(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.database_error_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text(stringResource(R.string.database_error_message), textAlign = TextAlign.Center)
            if (failedAgain) {
                Text(stringResource(R.string.database_error_again), color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            }
            Button(onClick = onRetry) { Text(stringResource(R.string.database_error_retry)) }
            OutlinedButton(onClick = { confirming = true }) { Text(stringResource(R.string.database_error_reset)) }
        }
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.database_error_confirm_title)) },
            text = { Text(stringResource(R.string.database_error_confirm_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    onReset()
                }) { Text(stringResource(R.string.database_error_confirm)) }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text(stringResource(R.string.database_error_cancel)) } }
        )
    }
}
