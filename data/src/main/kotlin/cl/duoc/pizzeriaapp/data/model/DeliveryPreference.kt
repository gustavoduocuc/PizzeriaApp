package cl.duoc.pizzeriaapp.data.model

import java.time.LocalTime

/** Forma de entrega de un pedido: a domicilio o retiro en el local. */
enum class DeliveryType(val label: String) {
    DELIVERY("Reparto"),
    PICKUP("Retiro en local")
}

/**
 * Preferencia de entrega de un pedido: [type], [address] (solo reparto), [instructions] para el repartidor y una
 * [preferredTime] opcional.
 */
data class DeliveryPreference(
    val type: DeliveryType = DeliveryType.DELIVERY,
    val address: String? = null,
    val instructions: String? = null,
    val preferredTime: LocalTime? = null
)
