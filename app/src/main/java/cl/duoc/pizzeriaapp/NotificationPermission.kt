package cl.duoc.pizzeriaapp

import android.content.SharedPreferences
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.content.edit

/** Etiqueta de pruebas del botón que acepta la explicación. */
const val NOTIFICATION_PERMISSION_ALLOW_TAG = "notification_permission_allow"

/** Etiqueta de pruebas del botón que rechaza la explicación. */
const val NOTIFICATION_PERMISSION_NOT_NOW_TAG = "notification_permission_not_now"

/**
 * Indica si hay que explicar y pedir el permiso de notificaciones: solo en Android 13 (API 33) o superior,
 * si aún no está concedido y no se le ha preguntado antes al usuario.
 */
fun shouldExplainNotificationPermission(sdkInt: Int, granted: Boolean, alreadyAsked: Boolean): Boolean =
    sdkInt >= Build.VERSION_CODES.TIRAMISU && !granted && !alreadyAsked

/** Diálogo que explica para qué se pide el permiso de notificaciones, antes del pedido del sistema. */
@Composable
fun NotificationPermissionDialog(onAllow: () -> Unit, onNotNow: () -> Unit) {
    AlertDialog(
        onDismissRequest = onNotNow,
        title = { Text(stringResource(R.string.notification_permission_title)) },
        text = { Text(stringResource(R.string.notification_permission_message)) },
        confirmButton = {
            TextButton(onClick = onAllow, modifier = Modifier.testTag(NOTIFICATION_PERMISSION_ALLOW_TAG)) {
                Text(stringResource(R.string.notification_permission_allow))
            }
        },
        dismissButton = {
            TextButton(onClick = onNotNow, modifier = Modifier.testTag(NOTIFICATION_PERMISSION_NOT_NOW_TAG)) {
                Text(stringResource(R.string.notification_permission_not_now))
            }
        }
    )
}

/**
 * Pide el permiso de notificaciones con una explicación previa, una sola vez. Si el usuario lo rechaza, la app
 * sigue funcionando, solo que sin avisos visibles. No muestra nada si no hace falta (ver
 * [shouldExplainNotificationPermission]).
 */
@Composable
fun NotificationPermissionPrompt() {
    val context = LocalContext.current
    var preferences by remember { mutableStateOf<SharedPreferences?>(null) }
    var visible by rememberSaveable { mutableStateOf(false) }
    // Las preferencias se leen fuera del hilo principal.
    LaunchedEffect(context) {
        val loaded = withContext(Dispatchers.IO) {
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).also { it.contains(KEY_ASKED) }
        }
        preferences = loaded
        visible = shouldExplainNotificationPermission(
            sdkInt = Build.VERSION.SDK_INT,
            granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
            alreadyAsked = loaded.getBoolean(KEY_ASKED, false)
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    if (!visible) return
    NotificationPermissionDialog(
        onAllow = {
            preferences?.edit { putBoolean(KEY_ASKED, true) }
            visible = false
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        },
        onNotNow = {
            preferences?.edit { putBoolean(KEY_ASKED, true) }
            visible = false
        }
    )
}

private const val PREFERENCES = "pizzeria_preferences"
private const val KEY_ASKED = "notification_permission_asked"
