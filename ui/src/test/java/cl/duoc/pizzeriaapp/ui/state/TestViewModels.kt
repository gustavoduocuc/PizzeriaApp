package cl.duoc.pizzeriaapp.ui.state

import androidx.lifecycle.SavedStateHandle
import cl.duoc.pizzeriaapp.data.repository.CustomerRepository
import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.data.repository.inmemory.InMemoryRepositories
import cl.duoc.pizzeriaapp.data.repository.inmemory.createInMemoryRepositories
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.time.Duration

/** Repositorios en memoria que ejecutan sus operaciones en [dispatcher] (el de la prueba), sin latencia por defecto. */
internal fun testRepositories(
    dispatcher: CoroutineDispatcher,
    latency: SimulatedLatency = SimulatedLatency.NONE
): InMemoryRepositories = createInMemoryRepositories(dispatcher, latency)

/** ViewModel sobre las interfaces de [repositories]; se pueden reemplazar [customers] o [initializer] por dobles. */
internal fun testViewModel(
    repositories: InMemoryRepositories,
    handle: SavedStateHandle = SavedStateHandle(),
    summaryLatency: Duration = Duration.ZERO,
    customers: CustomerRepository = repositories.customers,
    initializer: DataInitializer = repositories.initializer
) = PizzeriaViewModel(
    customers,
    repositories.products,
    repositories.orders,
    initializer,
    summaryLatency,
    handle
)
