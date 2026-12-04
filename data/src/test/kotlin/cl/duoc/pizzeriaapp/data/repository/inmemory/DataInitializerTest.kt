package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.repository.PizzeriaSummary
import cl.duoc.pizzeriaapp.data.repository.buildSummary
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds

/** Pruebas de [InMemoryDataInitializer] y de la latencia simulada del almacén. */
class DataInitializerTest {

    @Before
    fun resetIds() = resetOrderIds()

    @Test
    fun `el estado inicial tiene los datos de ejemplo`() = runTest {
        val fixture = loadedFixture()
        val summary = buildSummary(fixture.customerList(), fixture.orders.orders.first())
        assertEquals(PizzeriaSummary(3, 3, "Pedro Soto"), summary)
        assertEquals(6, fixture.productList().size)
        assertEquals(listOf(1, 2, 3), fixture.orders.orders.first().map { it.id })
        assertEquals(createInitialInventory(), fixture.store.inventorySnapshot())
    }

    @Test
    fun `antes de la carga inicial no hay clientes, productos ni pedidos`() = runTest {
        val fixture = RepositoryFixture(StandardTestDispatcher(testScheduler))
        assertTrue(fixture.customerList().isEmpty())
        assertTrue(fixture.productList().isEmpty())
        assertTrue(fixture.orders.orders.first().isEmpty())
        assertEquals(createInitialInventory(), fixture.store.inventorySnapshot())
    }

    @Test
    fun `cargar los datos dos veces no los duplica`() = runTest {
        val fixture = loadedFixture()
        fixture.initializer.loadInitialData()
        assertEquals(3, fixture.customerList().size)
        assertEquals(6, fixture.productList().size)
        assertEquals(3, fixture.orders.orders.first().size)
    }

    @Test
    fun `refresh asegura la carga inicial y espera la latencia de lectura`() = runTest {
        val fixture = RepositoryFixture(
            StandardTestDispatcher(testScheduler),
            SimulatedLatency(read = 1200.milliseconds, write = 600.milliseconds)
        )
        fixture.initializer.refresh()
        assertEquals(2400, currentTime)
        assertEquals(3, fixture.customerList().size)
        fixture.initializer.refresh()
        assertEquals(3600, currentTime)
    }

    @Test
    fun `la carga espera la latencia de lectura y los registros la de escritura`() = runTest {
        val fixture = RepositoryFixture(
            StandardTestDispatcher(testScheduler),
            SimulatedLatency(read = 1200.milliseconds, write = 600.milliseconds)
        )
        val start = currentTime
        fixture.initializer.loadInitialData()
        assertEquals(1200, currentTime - start)
        fixture.customers.register("Ana Pérez", "Av. Siempre Viva 742", "569123456789", null)
        assertEquals(1800, currentTime - start)
        fixture.customerList()
        fixture.orders.orders.first()
        assertEquals(1800, currentTime - start)
        assertEquals(4, fixture.customerList().size)
    }
}
