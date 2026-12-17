package cl.duoc.pizzeriaapp.notification

import android.content.Context
import cl.duoc.pizzeriaapp.data.auth.RecoveryCodeSender

/** [RecoveryCodeSender] que muestra el código como notificación del canal "Seguridad". */
class NotificationRecoveryCodeSender(private val context: Context) : RecoveryCodeSender {
    override fun send(email: String, code: String) = NotificationHelper.showRecoveryCode(context, code)
}
