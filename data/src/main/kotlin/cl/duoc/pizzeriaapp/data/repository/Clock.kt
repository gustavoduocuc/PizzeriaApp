package cl.duoc.pizzeriaapp.data.repository

/** Fuente de la hora actual. Los casos de uso la reciben para que las pruebas controlen el tiempo. */
interface Clock {

    /** Milisegundos desde el 1 de enero de 1970 (UTC). */
    fun nowMillis(): Long
}

/** [Clock] con la hora real del sistema. */
object SystemTimeClock : Clock {
    override fun nowMillis(): Long = System.currentTimeMillis()
}
