package cl.duoc.pizzeriaapp.ui.fakes

import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer

/** Observa un [LiveData] durante la prueba y guarda cada valor que recibe, en orden. */
class Observed<T>(private val liveData: LiveData<T>) {
    val values = mutableListOf<T>()
    private val observer = Observer<T> { values += it }

    init {
        liveData.observeForever(observer)
    }

    /** Último valor recibido. */
    val value: T get() = values.last()

    fun stop() = liveData.removeObserver(observer)
}

fun <T> LiveData<T>.observe(): Observed<T> = Observed(this)
