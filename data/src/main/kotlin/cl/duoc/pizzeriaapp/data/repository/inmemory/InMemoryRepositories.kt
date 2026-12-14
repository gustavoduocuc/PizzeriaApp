package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.repository.CustomerRepository
import cl.duoc.pizzeriaapp.data.repository.DataInitializer
import cl.duoc.pizzeriaapp.data.repository.DeliveryRepository
import cl.duoc.pizzeriaapp.data.repository.OrderRepository
import cl.duoc.pizzeriaapp.data.repository.ProductRepository
import cl.duoc.pizzeriaapp.data.store.PizzeriaStore
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Los repositorios en memoria, todos sobre el mismo almacén. Solo exponen las interfaces, no el almacén. */
class InMemoryRepositories internal constructor(
    val customers: CustomerRepository,
    val products: ProductRepository,
    val orders: OrderRepository,
    val delivery: DeliveryRepository,
    val initializer: DataInitializer
)

/**
 * Crea un almacén nuevo y los repositorios en memoria que lo comparten. Sus operaciones se ejecutan en
 * [dispatcher] y esperan [latency], que simula una fuente de datos real.
 */
fun createInMemoryRepositories(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    latency: SimulatedLatency = SimulatedLatency.NONE
): InMemoryRepositories {
    val store = PizzeriaStore(dispatcher, latency)
    return InMemoryRepositories(
        customers = InMemoryCustomerRepository(store),
        products = InMemoryProductRepository(store),
        orders = InMemoryOrderRepository(store),
        delivery = InMemoryDeliveryRepository(store),
        initializer = InMemoryDataInitializer(store)
    )
}
