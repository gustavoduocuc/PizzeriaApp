package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.service.OrderIdGenerator
import cl.duoc.pizzeriaapp.data.store.PizzeriaStore
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope

/** Almacén real con los 4 repositorios sobre él, para probarlos juntos (sin latencia, salvo que se indique). */
internal class RepositoryFixture(
    dispatcher: CoroutineDispatcher,
    latency: SimulatedLatency = SimulatedLatency.NONE
) {
    val store = PizzeriaStore(dispatcher, latency)
    val customers = InMemoryCustomerRepository(store)
    val products = InMemoryProductRepository(store)
    val orders = InMemoryOrderRepository(store)
    val initializer = InMemoryDataInitializer(store)

    suspend fun customerList(): List<Customer> = customers.customers.first()

    suspend fun productList(): List<Product> = products.products.first().map { it.product }

    suspend fun luis(): Customer = customerList().first { it.name == "Luis Rojas" }

    suspend fun product(name: String): Product = productList().first { it.name == name }
}

/** Reinicia la secuencia de ids de pedido, para que los ids de las pruebas sean deterministas. */
internal fun resetOrderIds() = OrderIdGenerator.reset()

/** Fixture con los datos de ejemplo cargados, que ejecuta sus operaciones en el planificador de la prueba. */
internal suspend fun TestScope.loadedFixture(): RepositoryFixture =
    RepositoryFixture(StandardTestDispatcher(testScheduler)).apply { initializer.loadInitialData() }

/** Retorna el valor de un éxito o falla la prueba con el mensaje del fallo. */
internal fun <T> OperationResult<T>.value(): T = when (this) {
    is OperationResult.Success -> value
    is OperationResult.Failure -> throw AssertionError("Se esperaba éxito: $message")
}
