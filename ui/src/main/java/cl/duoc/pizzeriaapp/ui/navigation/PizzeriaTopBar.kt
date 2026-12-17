package cl.duoc.pizzeriaapp.ui.navigation

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.History
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.pizzeriaapp.ui.R

/**
 * Barra superior: el [title] de la pantalla, la flecha atrás "Volver" si [onBack] no es null (pantallas
 * secundarias) y el botón "Abrir menú" con el menú desplegable de accesos directos. [destination] es la
 * pantalla actual, para marcar su opción en el menú (null si ninguna opción la representa). [onOptionSelected]
 * recibe la opción elegida; el menú ya se cerró al llamarla.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaTopBar(
    title: String,
    destination: AppDestination?,
    onOptionSelected: (MenuOption) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    TopAppBar(
        modifier = modifier,
        title = { Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.navigate_back))
                }
            }
        },
        actions = {
            val account = LocalAccountActions.current
            account?.onNotifications?.let { open ->
                IconButton(onClick = open) {
                    BadgedBox(badge = { if (account.unread > 0) Badge { Text("${account.unread}") } }) {
                        Icon(Icons.Filled.Notifications, contentDescription = stringResource(R.string.screen_notifications))
                    }
                }
            }
            PizzeriaMenu(destination, onOptionSelected)
        }
    )
}

/**
 * Botón "Abrir menú" y su menú desplegable. Se cierra al elegir una opción, al tocar fuera o con el botón
 * atrás (lo hace el Popup de DropdownMenu). Su estado sobrevive a la rotación. La opción que representa
 * la pantalla actual se muestra en negrita, con una marca y como seleccionada para accesibilidad.
 *
 * La opción actual se fija al abrir el menú: al elegir otra, la navegación cambia el destino mientras
 * el menú todavía hace su Fade Out, y la marca no debe saltar a la opción elegida.
 */
@Composable
fun PizzeriaMenu(destination: AppDestination?, onOptionSelected: (MenuOption) -> Unit, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var openedOn by rememberSaveable { mutableStateOf(destination) }
    val current = openedOn?.let(::currentMenuOption)
    val account = LocalAccountActions.current
    Box(modifier = modifier) {
        IconButton(onClick = {
            openedOn = destination
            expanded = true
        }) {
            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.open_menu))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            val options = if (account?.showsAppMenu == false) emptyList() else menuOptions()
            options.groupBy { it.group }.values.forEachIndexed { index, options ->
                if (index > 0) HorizontalDivider()
                options.forEach { option ->
                    MenuOptionItem(option, isCurrent = option == current) {
                        expanded = false
                        onOptionSelected(option)
                    }
                }
            }
            if (account != null) {
                HorizontalDivider()
                account.onPromotions?.let { open ->
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.screen_promotions)) },
                        onClick = { expanded = false; open() },
                        leadingIcon = { Icon(Icons.Filled.LocalOffer, contentDescription = null) }
                    )
                }
                account.onActivity?.let { open ->
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.screen_activity)) },
                        onClick = { expanded = false; open() },
                        leadingIcon = { Icon(Icons.Filled.History, contentDescription = null) }
                    )
                }
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_change_password)) },
                    onClick = { expanded = false; account.onChangePassword() },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_sign_out)) },
                    onClick = { expanded = false; account.onSignOut() },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) }
                )
            }
        }
    }
}

/**
 * Opción del menú. Los íconos acompañan al texto, que ya describe la opción: no llevan descripción
 * para que TalkBack no la lea dos veces. La opción actual se anuncia como seleccionada.
 */
@Composable
private fun MenuOptionItem(option: MenuOption, isCurrent: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Text(
                text = stringResource(option.labelRes),
                fontWeight = if (isCurrent) FontWeight.Bold else null,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        onClick = onClick,
        leadingIcon = { Icon(option.icon, contentDescription = null) },
        trailingIcon = if (isCurrent) {
            { Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
        } else {
            null
        },
        modifier = Modifier
            .testTag("$MENU_OPTION_TAG_PREFIX${option.id}")
            .semantics { selected = isCurrent }
    )
}

@Preview(showBackground = true)
@Composable
fun PizzeriaTopBarPreview() {
    MaterialTheme {
        PizzeriaTopBar(title = "Pedidos", destination = AppDestination.ORDERS, onOptionSelected = {}, onBack = {})
    }
}
