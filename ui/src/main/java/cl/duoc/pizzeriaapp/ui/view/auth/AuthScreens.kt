package cl.duoc.pizzeriaapp.ui.view.auth

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.viewmodel.ChangePasswordUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.FieldError
import cl.duoc.pizzeriaapp.ui.viewmodel.LoginUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.RecoveryStep
import cl.duoc.pizzeriaapp.ui.viewmodel.RecoveryUiState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

const val LOGIN_EMAIL_TAG = "login_email"
const val LOGIN_PASSWORD_TAG = "login_password"
const val LOGIN_BUTTON_TAG = "login_button"
const val LOGIN_MESSAGE_TAG = "login_message"
const val RECOVERY_EMAIL_TAG = "recovery_email"
const val RECOVERY_CODE_TAG = "recovery_code"
const val PASSWORD_NEW_TAG = "password_new"
const val PASSWORD_CONFIRM_TAG = "password_confirm"
const val PASSWORD_CURRENT_TAG = "password_current"
const val PASSWORD_SAVE_TAG = "password_save"

/** Armazón de las pantallas de acceso: centrado, con ancho máximo y desplazable. */
@Composable
private fun AuthLayout(content: @Composable () -> Unit) {
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).widthIn(max = 420.dp).fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) { content() }
        }
    }
}

@Composable
private fun PasswordField(value: String, onValueChange: (String) -> Unit, label: String, tag: String, error: String? = null) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = stringResource(if (visible) R.string.login_hide_password else R.string.login_show_password)
                )
            }
        },
        modifier = Modifier.fillMaxWidth().testTag(tag)
    )
}

/** Segundos que faltan para [untilMillis]; avisa con [onDone] al llegar a cero. */
@Composable
private fun lockCountdown(untilMillis: Long, onDone: () -> Unit): String {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(untilMillis) {
        while (System.currentTimeMillis() < untilMillis) {
            now = System.currentTimeMillis()
            delay(1000)
        }
        onDone()
    }
    val seconds = ((untilMillis - now) / 1000).coerceAtLeast(0)
    return "%d:%02d".format(seconds / 60, seconds % 60)
}

/** Formulario de inicio de sesión. */
@Composable
fun LoginScreen(
    state: LoginUiState,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onRemember: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onForgot: () -> Unit,
    onLockExpired: () -> Unit
) {
    // Sacudida breve del formulario ante un error.
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.errorCount) {
        if (state.errorCount > 0) {
            shake.animateTo(0f, keyframes {
                durationMillis = 300
                12f at 50; -12f at 120; 8f at 190; -4f at 250
            })
        }
    }
    AuthLayout {
        Icon(Icons.Filled.LocalPizza, stringResource(R.string.logo_description), Modifier.size(88.dp), tint = MaterialTheme.colorScheme.primary)
        Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineSmall)
        Column(Modifier.offset { IntOffset(shake.value.roundToInt(), 0) }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.email,
                onValueChange = onEmail,
                label = { Text(stringResource(R.string.login_email)) },
                singleLine = true,
                isError = state.emailError != null,
                supportingText = state.emailError?.let {
                    { Text(stringResource(if (it == FieldError.REQUIRED) R.string.login_email_required else R.string.login_email_invalid)) }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth().testTag(LOGIN_EMAIL_TAG)
            )
            PasswordField(
                state.password, onPassword, stringResource(R.string.login_password), LOGIN_PASSWORD_TAG,
                state.passwordError?.let { stringResource(R.string.login_password_required) }
            )
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(state.remember, onRemember)
            Text(stringResource(R.string.login_remember))
        }
        val locked = state.lockedUntilMillis
        val message = if (locked != null) stringResource(R.string.login_locked, lockCountdown(locked, onLockExpired)) else state.message
        message?.let {
            Text(
                it, color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag(LOGIN_MESSAGE_TAG).semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        Button(onSubmit, Modifier.fillMaxWidth().testTag(LOGIN_BUTTON_TAG), enabled = !state.inProgress && locked == null) {
            Text(stringResource(R.string.login_button))
        }
        TextButton(onForgot) { Text(stringResource(R.string.login_forgot)) }
    }
}

/** Medidor de fortaleza de 0 a 4 con su etiqueta. */
@Composable
fun PasswordStrength(strength: Int) {
    val labels = listOf(
        R.string.password_strength_0, R.string.password_strength_1, R.string.password_strength_2,
        R.string.password_strength_3, R.string.password_strength_4
    )
    Column(Modifier.fillMaxWidth()) {
        LinearProgressIndicator(progress = { strength / 4f }, modifier = Modifier.fillMaxWidth())
        Text(stringResource(labels[strength.coerceIn(0, 4)]), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun NewPasswordFields(
    password: String, confirmation: String, mismatch: Boolean, strength: Int,
    onPassword: (String) -> Unit, onConfirmation: (String) -> Unit
) {
    PasswordField(password, onPassword, stringResource(R.string.password_new), PASSWORD_NEW_TAG)
    PasswordStrength(strength)
    PasswordField(
        confirmation, onConfirmation, stringResource(R.string.password_confirm), PASSWORD_CONFIRM_TAG,
        if (mismatch) stringResource(R.string.password_mismatch) else null
    )
}

/** Pasos de la recuperación de contraseña. */
@Composable
fun RecoveryScreen(
    state: RecoveryUiState,
    strength: Int,
    onEmail: (String) -> Unit,
    onCode: (String) -> Unit,
    onPassword: (String) -> Unit,
    onConfirmation: (String) -> Unit,
    onSendCode: () -> Unit,
    onVerifyCode: () -> Unit,
    onSave: () -> Unit,
    onBackToLogin: () -> Unit
) {
    AuthLayout {
        Text(stringResource(R.string.recovery_title), style = MaterialTheme.typography.headlineSmall)
        Crossfade(targetState = state.step, label = "recoveryStep") { step ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (step) {
                    RecoveryStep.EMAIL -> {
                        Text(stringResource(R.string.recovery_email_help))
                        if (state.expired) Text(stringResource(R.string.recovery_expired), color = MaterialTheme.colorScheme.error)
                        OutlinedTextField(
                            value = state.email,
                            onValueChange = onEmail,
                            label = { Text(stringResource(R.string.login_email)) },
                            singleLine = true,
                            isError = state.emailError != null,
                            supportingText = state.emailError?.let { { Text(stringResource(R.string.login_email_invalid)) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth().testTag(RECOVERY_EMAIL_TAG)
                        )
                        Button(onSendCode, Modifier.fillMaxWidth(), enabled = !state.inProgress) { Text(stringResource(R.string.recovery_send)) }
                    }
                    RecoveryStep.CODE -> {
                        Text(stringResource(R.string.recovery_sent))
                        OutlinedTextField(
                            value = state.code,
                            onValueChange = onCode,
                            label = { Text(stringResource(R.string.recovery_code)) },
                            singleLine = true,
                            isError = state.attemptsLeft != null,
                            supportingText = state.attemptsLeft?.let { { Text(stringResource(R.string.recovery_wrong_code, it)) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth().testTag(RECOVERY_CODE_TAG)
                        )
                        Button(onVerifyCode, Modifier.fillMaxWidth(), enabled = !state.inProgress && state.code.length == 6) {
                            Text(stringResource(R.string.recovery_verify))
                        }
                    }
                    RecoveryStep.PASSWORD -> {
                        NewPasswordFields(state.password, state.confirmation, state.confirmationError != null, strength, onPassword, onConfirmation)
                        state.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Button(onSave, Modifier.fillMaxWidth().testTag(PASSWORD_SAVE_TAG), enabled = !state.inProgress) {
                            Text(stringResource(R.string.password_save))
                        }
                    }
                    RecoveryStep.DONE -> Text(stringResource(R.string.recovery_done))
                }
            }
        }
        TextButton(onBackToLogin) { Text(stringResource(R.string.recovery_back_to_login)) }
    }
}

/** Formulario de cambio de contraseña. */
@Composable
fun ChangePasswordScreen(
    state: ChangePasswordUiState,
    strength: Int,
    onCurrent: (String) -> Unit,
    onPassword: (String) -> Unit,
    onConfirmation: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    AuthLayout {
        Text(stringResource(R.string.change_password_title), style = MaterialTheme.typography.headlineSmall)
        if (state.done) {
            Text(stringResource(R.string.password_changed))
        } else {
            PasswordField(state.currentPassword, onCurrent, stringResource(R.string.password_current), PASSWORD_CURRENT_TAG)
            NewPasswordFields(state.password, state.confirmation, state.confirmationError != null, strength, onPassword, onConfirmation)
            state.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onSave, Modifier.fillMaxWidth().testTag(PASSWORD_SAVE_TAG), enabled = !state.inProgress) {
                Text(stringResource(R.string.password_save))
            }
        }
        TextButton(onBack) { Text(stringResource(R.string.navigate_back)) }
    }
}
