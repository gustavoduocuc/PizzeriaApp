package cl.duoc.pizzeriaapp.data.repository

/** Carga los datos iniciales de la pizzería. */
interface DataInitializer {

    /** Carga el menú, los clientes y los pedidos de ejemplo. Llamarla de nuevo no hace nada. */
    suspend fun loadInitialData()
}
