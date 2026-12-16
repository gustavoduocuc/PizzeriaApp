package cl.duoc.pizzeriaapp.ui.view

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.state.LoadingOperation
import cl.duoc.pizzeriaapp.ui.state.UiMessage

// Traducción de los tipos semánticos de los ViewModels a los textos de strings.xml: la View es la única
// que conoce los recursos.

/** Texto de progreso de la operación, por ejemplo "Registrando cliente...". */
@get:StringRes
val LoadingOperation.messageRes: Int
    get() = when (this) {
        LoadingOperation.LOADING_DATA -> R.string.progress_loading_data
        LoadingOperation.GENERATING_SUMMARY -> R.string.progress_generating_summary
        LoadingOperation.REGISTERING_CUSTOMER -> R.string.progress_registering_customer
        LoadingOperation.ADDING_PRODUCT -> R.string.progress_adding_product
        LoadingOperation.PROCESSING_ORDER -> R.string.progress_processing_order
        LoadingOperation.UPDATING_ORDER_STATUS -> R.string.progress_updating_order_status
        LoadingOperation.CANCELLING_ORDER -> R.string.progress_cancelling_order
        LoadingOperation.CONFIRMING_DELIVERY -> R.string.progress_confirming_delivery
    }

/** Texto del mensaje de resultado para el Snackbar. */
@Composable
fun UiMessage.asText(): String = when (this) {
    is UiMessage.CustomerRegistered -> stringResource(R.string.message_customer_registered, name)
    is UiMessage.ProductAdded -> stringResource(R.string.message_product_added, name)
    is UiMessage.OrderCreated -> stringResource(R.string.message_order_created, orderId)
    is UiMessage.OrderUpdated -> stringResource(R.string.message_order_updated, orderId)
    is UiMessage.Done -> text
    is UiMessage.OrderAdvanced -> stringResource(R.string.message_order_status, orderId, status.label)
    is UiMessage.OrderCancelled -> stringResource(R.string.message_order_cancelled, orderId)
    is UiMessage.OrderDelivered -> stringResource(R.string.message_order_delivered, orderId)
    UiMessage.NoAppAvailable -> stringResource(R.string.message_no_app_available)
    is UiMessage.Failure -> reason.ifBlank { stringResource(R.string.message_unexpected_error) }
}
