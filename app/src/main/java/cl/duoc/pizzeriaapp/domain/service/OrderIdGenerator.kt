package cl.duoc.pizzeriaapp.domain.service

import java.util.concurrent.atomic.AtomicInteger

/**
 * Única fuente de ids de pedido: entrega ids secuenciales a partir de 1, de modo que
 * dos pedidos (precargados, de ejemplo, de demostración o combinados) nunca compartan id.
 */
object OrderIdGenerator {
    private val lastId = AtomicInteger(0)

    /** Retorna el siguiente id de la secuencia. */
    fun nextId(): Int = lastId.incrementAndGet()

    /** Reinicia la secuencia para que las pruebas sean deterministas. */
    internal fun reset() {
        lastId.set(0)
    }
}
