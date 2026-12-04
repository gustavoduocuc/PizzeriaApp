package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.data.store.PizzeriaStore

/** [DataInitializer] sobre el [PizzeriaStore]: carga los datos de ejemplo una sola vez. */
internal class InMemoryDataInitializer(private val store: PizzeriaStore) : DataInitializer {

    override suspend fun loadInitialData() = store.loadInitialData()

    override suspend fun refresh() = store.refresh()
}
