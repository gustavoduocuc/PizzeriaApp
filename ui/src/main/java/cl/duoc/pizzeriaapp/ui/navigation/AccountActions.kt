package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.runtime.compositionLocalOf

/** Acciones de la cuenta en el menú ⋮. Las provee la Activity que exige sesión. */
class AccountActions(
    val onChangePassword: () -> Unit,
    val onSignOut: () -> Unit,
    /** Solo para el administrador. */
    val onActivity: (() -> Unit)? = null,
    val onPromotions: (() -> Unit)? = null,
    val onNotifications: (() -> Unit)? = null,
    /** Avisos sin leer, para la insignia de la barra superior. */
    val unread: Int = 0,
    /** false para el cliente: el menú no ofrece las pantallas del personal. */
    val showsAppMenu: Boolean = true
)

/** null en vistas previas y pruebas de pantallas sueltas: entonces el menú no muestra la cuenta. */
val LocalAccountActions = compositionLocalOf<AccountActions?> { null }
