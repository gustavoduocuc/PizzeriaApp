package cl.duoc.pizzeriaapp.ui.view.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeriaapp.data.auth.PasswordPolicy
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.ui.viewmodel.ChangePasswordUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.ChangePasswordViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.LoginUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.LoginViewModel
import cl.duoc.pizzeriaapp.ui.viewmodel.RecoveryUiState
import cl.duoc.pizzeriaapp.ui.viewmodel.RecoveryViewModel

/** Inicio de sesión. [onSignedIn] navega al inicio del rol que entró. */
@Composable
fun LoginRoute(onSignedIn: (Role) -> Unit, onForgot: () -> Unit, viewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory)) {
    val state by viewModel.state.observeAsState(LoginUiState())
    LaunchedEffect(state.signedIn) {
        state.signedIn?.let {
            viewModel.onNavigated()
            onSignedIn(it)
        }
    }
    LoginScreen(state, viewModel::onEmail, viewModel::onPassword, viewModel::onRemember, viewModel::submit, onForgot, viewModel::onLockExpired)
}

/** Conecta la recuperación de contraseña con su ViewModel. */
@Composable
fun RecoveryRoute(onBackToLogin: () -> Unit, viewModel: RecoveryViewModel = viewModel(factory = RecoveryViewModel.Factory)) {
    val state by viewModel.state.observeAsState(RecoveryUiState())
    RecoveryScreen(
        state, PasswordPolicy.strength(state.password), viewModel::onEmail, viewModel::onCode, viewModel::onPassword,
        viewModel::onConfirmation, { viewModel.sendCode() }, { viewModel.verifyCode() }, viewModel::savePassword, onBackToLogin
    )
}

/** Conecta el cambio de contraseña con su ViewModel. */
@Composable
fun ChangePasswordRoute(onBack: () -> Unit, viewModel: ChangePasswordViewModel = viewModel(factory = ChangePasswordViewModel.Factory)) {
    val state by viewModel.state.observeAsState(ChangePasswordUiState())
    ChangePasswordScreen(
        state, viewModel.strengthOf(state.password), viewModel::onCurrent, viewModel::onPassword, viewModel::onConfirmation,
        viewModel::save, onBack
    )
}
