package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus

/** Repartidor para asignar solo: disponible, con menos entregas activas y, a igual carga, el más cercano. */
fun bestCourier(people: List<DeliveryStatus>): DeliveryStatus? =
    people.filter { it.isActive && it.isAvailable }.minWithOrNull(compareBy({ it.activeDeliveries }, { it.distanceKm }))

/** Avance de una entrega: [fraction] de 0 a 1 y lo que falta en segundos. */
data class Eta(val fraction: Float, val remainingSeconds: Long) {
    val isDue: Boolean get() = remainingSeconds <= 0

    /** Texto "m:ss" de lo que falta. */
    val label: String get() = "%d:%02d".format(remainingSeconds / 60, remainingSeconds % 60)
}

/** Duración estimada de una entrega: 10 minutos, o 1 minuto con tiempos de demostración. */
fun deliveryMillis(demoTimes: Boolean): Long = if (demoTimes) 60_000L else 10 * 60_000L

/** Estado de una entrega que salió en [dispatchedAtMillis] y dura [totalMillis]. */
fun etaOf(dispatchedAtMillis: Long, totalMillis: Long, nowMillis: Long): Eta {
    val elapsed = (nowMillis - dispatchedAtMillis).coerceIn(0, totalMillis)
    return Eta(elapsed.toFloat() / totalMillis, (totalMillis - elapsed + 999) / 1000)
}
