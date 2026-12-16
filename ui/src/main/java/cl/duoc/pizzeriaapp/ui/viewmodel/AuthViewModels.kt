package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.auth.ChangePasswordUseCase
import cl.duoc.pizzeriaapp.data.auth.CodeCheck
import cl.duoc.pizzeriaapp.data.auth.LoginResult
import cl.duoc.pizzeriaapp.data.auth.LoginUseCase
import cl.duoc.pizzeriaapp.data.auth.PasswordPolicy
import cl.duoc.pizzeriaapp.data.auth.RecoveryUseCase
import cl.duoc.pizzeriaapp.data.auth.SessionManager
import cl.duoc.pizzeriaapp.data.auth.SessionStore
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.isValidEmail
import kotlinx.coroutines.launch

/** Error bajo un campo del formulario de acceso; la pantalla lo traduce a texto. */
enum class FieldError { REQUIRED, INVALID, MISMATCH }

/** Estado de la pantalla de inicio de sesión. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val remember: Boolean = false,
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    /** Mensaje del intento fallido (siempre genérico). */
    val message: String? = null,
    val lockedUntilMillis: Long? = null,
    val inProgress: Boolean = false,
    /** Cuenta que acaba de entrar; la Activity navega a su inicio. */
    val signedIn: Role? = null,
    /** Cambia en cada error, para animar el formulario. */
    val errorCount: Int = 0
)

/** Inicio de sesión, con bloqueo por intentos fallidos. */
class LoginViewModel(
    private val initializer: DataInitializer,
    private val login: LoginUseCase,
    private val sessions: SessionStore
) : ViewModel() {

    private val _state = MutableLiveData(LoginUiState())
    val state: LiveData<LoginUiState> = _state
    private val current get() = _state.value!!

    init {
        launchSafely {
            initializer.loadInitialData()
            sessions.rememberedEmail()?.let { _state.value = current.copy(email = it, remember = true) }
        }
    }

    fun onEmail(value: String) { _state.value = current.copy(email = value, emailError = null, message = null) }
    fun onPassword(value: String) { _state.value = current.copy(password = value, passwordError = null, message = null) }
    fun onRemember(value: Boolean) { _state.value = current.copy(remember = value) }

    fun submit() {
        val form = current
        if (form.inProgress) return
        val emailError = when {
            form.email.isBlank() -> FieldError.REQUIRED
            !isValidEmail(form.email.trim()) -> FieldError.INVALID
            else -> null
        }
        val passwordError = if (form.password.isEmpty()) FieldError.REQUIRED else null
        if (emailError != null || passwordError != null) {
            _state.value = form.copy(emailError = emailError, passwordError = passwordError, errorCount = form.errorCount + 1)
            return
        }
        _state.value = form.copy(inProgress = true, message = null)
        launchSafely {
            initializer.loadInitialData()
            when (val result = login.login(form.email, form.password)) {
                is LoginResult.Success -> {
                    sessions.rememberEmail(form.email.trim().takeIf { form.remember })
                    _state.value = current.copy(inProgress = false, password = "", signedIn = result.user.role)
                }
                is LoginResult.Rejected -> _state.value =
                    current.copy(inProgress = false, message = result.message, errorCount = current.errorCount + 1)
                is LoginResult.Locked -> _state.value =
                    current.copy(inProgress = false, password = "", lockedUntilMillis = result.untilMillis, errorCount = current.errorCount + 1)
            }
        }
    }

    fun onLockExpired() { _state.value = current.copy(lockedUntilMillis = null) }

    fun onNavigated() { _state.value = current.copy(signedIn = null) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                LoginViewModel(container.repositories.initializer, container.auth.login, container.repositories.sessions)
            }
        }
    }
}

/** Pasos de la recuperación de contraseña. */
enum class RecoveryStep { EMAIL, CODE, PASSWORD, DONE }

/** Paso y errores de la recuperación de contraseña. */
data class RecoveryUiState(
    val step: RecoveryStep = RecoveryStep.EMAIL,
    val email: String = "",
    val code: String = "",
    val password: String = "",
    val confirmation: String = "",
    val emailError: FieldError? = null,
    val confirmationError: FieldError? = null,
    val attemptsLeft: Int? = null,
    val expired: Boolean = false,
    val message: String? = null,
    val inProgress: Boolean = false
)

/** Recuperación de contraseña por código. */
class RecoveryViewModel(
    private val initializer: DataInitializer,
    private val recovery: RecoveryUseCase,
    private val sessions: SessionManager
) : ViewModel() {

    private val _state = MutableLiveData(RecoveryUiState())
    val state: LiveData<RecoveryUiState> = _state
    private val current get() = _state.value!!

    fun onEmail(value: String) { _state.value = current.copy(email = value, emailError = null) }
    fun onCode(value: String) { _state.value = current.copy(code = value.filter(Char::isDigit).take(6), attemptsLeft = null) }
    fun onPassword(value: String) { _state.value = current.copy(password = value, message = null) }
    fun onConfirmation(value: String) { _state.value = current.copy(confirmation = value, confirmationError = null) }

    fun sendCode() = run {
        if (!isValidEmail(current.email.trim())) {
            _state.value = current.copy(emailError = FieldError.INVALID)
            return@run
        }
        launchOnce {
            initializer.loadInitialData()
            recovery.requestCode(current.email)
            _state.value = current.copy(step = RecoveryStep.CODE, code = "", expired = false, attemptsLeft = null)
        }
    }

    fun verifyCode() = launchOnce {
        when (val check = recovery.verifyCode(current.email, current.code)) {
            CodeCheck.Valid -> _state.value = current.copy(step = RecoveryStep.PASSWORD, attemptsLeft = null)
            is CodeCheck.Wrong -> _state.value = current.copy(attemptsLeft = check.attemptsLeft)
            CodeCheck.Expired -> _state.value = current.copy(step = RecoveryStep.EMAIL, expired = true, code = "")
        }
    }

    fun savePassword() {
        val form = current
        if (form.password != form.confirmation) {
            _state.value = form.copy(confirmationError = FieldError.MISMATCH)
            return
        }
        launchOnce {
            when (val result = recovery.reset(form.email, form.code, form.password, sessions)) {
                is OperationResult.Success -> _state.value = RecoveryUiState(step = RecoveryStep.DONE)
                is OperationResult.Failure -> _state.value = current.copy(message = result.message)
            }
        }
    }

    /** Ejecuta una acción a la vez: un doble toque no la repite. */
    private fun launchOnce(block: suspend () -> Unit) {
        if (current.inProgress) return
        _state.value = current.copy(inProgress = true)
        launchSafely {
            try {
                block()
            } finally {
                _state.value = current.copy(inProgress = false)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                RecoveryViewModel(container.repositories.initializer, container.auth.recovery, container.auth.sessions)
            }
        }
    }
}

/** Formulario de cambio de contraseña. */
data class ChangePasswordUiState(
    val currentPassword: String = "",
    val password: String = "",
    val confirmation: String = "",
    val confirmationError: FieldError? = null,
    val message: String? = null,
    val done: Boolean = false,
    val inProgress: Boolean = false
)

/** Cambio de contraseña del usuario con sesión. */
class ChangePasswordViewModel(
    private val changePassword: ChangePasswordUseCase,
    private val sessions: SessionManager
) : ViewModel() {

    private val _state = MutableLiveData(ChangePasswordUiState())
    val state: LiveData<ChangePasswordUiState> = _state
    private val current get() = _state.value!!

    fun onCurrent(value: String) { _state.value = current.copy(currentPassword = value, message = null) }
    fun onPassword(value: String) { _state.value = current.copy(password = value, message = null) }
    fun onConfirmation(value: String) { _state.value = current.copy(confirmation = value, confirmationError = null) }

    fun save() {
        val form = current
        if (form.inProgress) return
        if (form.password != form.confirmation) {
            _state.value = form.copy(confirmationError = FieldError.MISMATCH)
            return
        }
        _state.value = form.copy(inProgress = true)
        launchSafely {
            val userId = sessions.current()?.userId
            val result = if (userId == null) OperationResult.Failure("La sesión expiró") else
                changePassword.change(userId, form.currentPassword, form.password)
            _state.value = when (result) {
                is OperationResult.Success -> ChangePasswordUiState(done = true)
                is OperationResult.Failure -> current.copy(inProgress = false, message = result.message)
            }
        }
    }

    /** Fortaleza de 0 a 4 de una contraseña, según [PasswordPolicy]. */
    fun strengthOf(password: String): Int = PasswordPolicy.strength(password)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                ChangePasswordViewModel(container.auth.changePassword, container.auth.sessions)
            }
        }
    }
}
