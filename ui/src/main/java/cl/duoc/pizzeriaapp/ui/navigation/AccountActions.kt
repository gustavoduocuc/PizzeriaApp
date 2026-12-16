package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.runtime.compositionLocalOf

/** Acciones de la cuenta en el menú ⋮. Las provee la Activity que exige sesión. */
class AccountActions(
    val onChangePassword: () -> Unit,
    val onSignOut: () -> Unit,
    /** Solo para el administrador. */
    val onActivity: (() -> Unit)? = null
)

/** null en vistas previas y pruebas de pantallas sueltas: entonces el menú no muestra la cuenta. */
val LocalAccountActions = compositionLocalOf<AccountActions?> { null }
