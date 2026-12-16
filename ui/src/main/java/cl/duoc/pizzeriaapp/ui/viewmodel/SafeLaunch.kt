package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeriaapp.data.error.appErrorOf
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Lanza en el alcance del ViewModel; un error inesperado se convierte en un mensaje. */
internal fun ViewModel.launchSafely(messages: UserMessages? = null, block: suspend CoroutineScope.() -> Unit): Job =
    viewModelScope.launch(
        CoroutineExceptionHandler { _, error -> messages?.show(UiMessage.Failure(appErrorOf(error).message)) },
        block = block
    )
