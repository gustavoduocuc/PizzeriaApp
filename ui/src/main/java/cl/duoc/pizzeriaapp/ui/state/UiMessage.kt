package cl.duoc.pizzeriaapp.ui.state

import cl.duoc.pizzeriaapp.data.model.OrderStatus

/** Resultado de una acción, en forma semántica: la View lo traduce al texto de `strings.xml`. */
sealed interface UiMessage {

    /** Se registró el cliente [name]. */
    data class CustomerRegistered(val name: String) : UiMessage

    /** Se agregó el producto [name]. */
    data class ProductAdded(val name: String) : UiMessage

    /** Se creó el pedido [orderId]. */
    data class OrderCreated(val orderId: Int) : UiMessage

    /** El pedido [orderId] avanzó a [status]. */
    data class OrderAdvanced(val orderId: Int, val status: OrderStatus) : UiMessage

    /** Se canceló el pedido [orderId]. */
    data class OrderCancelled(val orderId: Int) : UiMessage
    data class OrderUpdated(val orderId: Int) : UiMessage
    /** Confirmación ya redactada de una operación de gestión de datos. */
    data class Done(val text: String) : UiMessage

    /** Se entregó el pedido [orderId]. */
    data class OrderDelivered(val orderId: Int) : UiMessage

    /** Ninguna aplicación del dispositivo puede atender la acción de compartir o enviar por correo. */
    data object NoAppAvailable : UiMessage

    /**
     * La acción falló. [reason] es el motivo que dio el Model (ya en español) o el texto de un error
     * inesperado; vacío si el error no tenía texto, y entonces la View muestra uno genérico.
     */
    data class Failure(val reason: String) : UiMessage
}
