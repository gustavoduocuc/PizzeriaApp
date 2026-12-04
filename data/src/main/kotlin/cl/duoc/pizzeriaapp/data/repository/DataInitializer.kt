package cl.duoc.pizzeriaapp.data.repository

/** Carga los datos iniciales de la pizzería. */
interface DataInitializer {

    /** Carga el menú, los clientes y los pedidos de ejemplo. Llamarla de nuevo no hace nada. */
    suspend fun loadInitialData()

    /**
     * Vuelve a leer los datos de la fuente ("Actualizar resumen" y "Reintentar"). Primero asegura la carga
     * inicial (si esta falló, se reintenta) y luego espera lo que tarda una lectura. Los flujos de los
     * repositorios ya emiten los cambios, así que no hay nada que volver a publicar.
     */
    suspend fun refresh()
}
