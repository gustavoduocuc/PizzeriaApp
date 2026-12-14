package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.model.OrderStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/** Pruebas de [InMemoryDeliveryRepository] con el almacén real. */
class DeliveryRepositoryTest {

    private val date = LocalDate.of(2026, 11, 20)

    @Before
    fun resetIds() = resetOrderIds()

    private suspend fun RepositoryFixture.deliveryPeople() = InMemoryDeliveryRepository(store).deliveryPeople.first()

    @Test
    fun `al inicio aparecen los tres repartidores y Valentina lleva el pedido en camino`() = runTest {
        val people = loadedFixture().deliveryPeople()
        assertEquals(listOf("Carlos", "Valentina", "Matías"), people.map { it.name })
        assertEquals(listOf(true, false, true), people.map { it.isAvailable })
        assertEquals(listOf<Int?>(null, 3, null), people.map { it.order?.id })
    }

    @Test
    fun `entregar el pedido precargado libera a Valentina`() = runTest {
        val fixture = loadedFixture()
        fixture.orders.markDelivered(3).value()
        val valentina = fixture.deliveryPeople().first { it.name == "Valentina" }
        assertEquals(true, valentina.isAvailable)
        assertNull(valentina.order)
    }

    @Test
    fun `un pedido en camino aparece asignado a su repartidor, que queda no disponible`() = runTest {
        val fixture = loadedFixture()
        val order = fixture.orders.create(fixture.luis(), listOf(fixture.product("Pepperoni")), date, null).value()
        fixture.orders.advanceStatus(order.id).value()
        fixture.orders.advanceStatus(order.id).value()
        val matias = fixture.deliveryPeople().first { it.name == "Matías" }
        assertEquals(false, matias.isAvailable)
        assertEquals(order.id, matias.order?.id)
        assertEquals(OrderStatus.ON_THE_WAY, matias.order?.status)
    }

    @Test
    fun `al entregar el repartidor queda disponible y sin pedido`() = runTest {
        val fixture = loadedFixture()
        val order = fixture.orders.create(fixture.luis(), listOf(fixture.product("Pepperoni")), date, null).value()
        fixture.orders.advanceStatus(order.id).value()
        fixture.orders.advanceStatus(order.id).value()
        fixture.orders.markDelivered(order.id).value()
        val matias = fixture.deliveryPeople().first { it.name == "Matías" }
        assertEquals(true, matias.isAvailable)
        assertNull(matias.order)
    }

    @Test
    fun `un pedido cancelado antes de salir no ocupa a ningún repartidor`() = runTest {
        val fixture = loadedFixture()
        val order = fixture.orders.create(fixture.luis(), listOf(fixture.product("Pepperoni")), date, null).value()
        fixture.orders.cancel(order.id).value()
        assertEquals(listOf(true, false, true), fixture.deliveryPeople().map { it.isAvailable })
        assertEquals(listOf<Int?>(null, 3, null), fixture.deliveryPeople().map { it.order?.id })
    }
}
