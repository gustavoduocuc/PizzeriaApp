package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/** Pruebas de [InMemoryOrderRepository] con el almacén real. */
class OrderRepositoryTest {

    private val date = LocalDate.of(2026, 11, 20)

    @Before
    fun resetIds() = resetOrderIds()

    @Test
    fun `crear un pedido actualiza el flujo y descuenta el inventario`() = runTest {
        val fixture = loadedFixture()
        val order = fixture.orders.create(fixture.luis(), List(2) { fixture.product("Pepperoni") }, date, " Sin cebolla ").value()
        assertEquals(4, order.id)
        assertEquals(OrderStatus.IN_PREPARATION, order.status)
        assertEquals("Pepperoni x2", order.products)
        assertEquals(4, fixture.orders.orders.first().size)
        val inventory = fixture.store.inventorySnapshot()
        assertEquals(16, inventory["cheese"])
        assertEquals(6, inventory["pepperoni"])
    }

    @Test
    fun `sin stock falla y no se descuenta el inventario ni se crea el pedido`() = runTest {
        val fixture = loadedFixture()
        val result = fixture.orders.create(fixture.luis(), List(11) { fixture.product("Pepperoni") }, date, null)
        assertEquals(OperationResult.Failure("No hay ingredientes suficientes: queso (faltan 2), pepperoni (faltan 12)"), result)
        assertEquals(3, fixture.orders.orders.first().size)
        assertEquals(createInitialInventory(), fixture.store.inventorySnapshot())
    }

    @Test
    fun `un pedido vacío, con cantidad fuera de rango o de un cliente no registrado se rechaza`() = runTest {
        val fixture = loadedFixture()
        val beverage = fixture.product("Bebida 1.5L")
        assertEquals(OperationResult.Failure("el pedido debe tener al menos un producto"), fixture.orders.create(fixture.luis(), emptyList(), date, null))
        assertEquals(OperationResult.Failure(QUANTITY_ERROR_MESSAGE), fixture.orders.create(fixture.luis(), List(101) { beverage }, date, null))
        val stranger = Customer("Ana Pérez", "+56 (912) 345-6789", null, "Calle 1")
        assertEquals(OperationResult.Failure("Cliente no registrado: Ana Pérez"), fixture.orders.create(stranger, listOf(beverage), date, null))
        assertEquals(3, fixture.orders.orders.first().size)
    }

    @Test
    fun `avanzar dos veces deja el pedido en camino con el repartidor más cercano`() = runTest {
        val fixture = loadedFixture()
        val order = fixture.orders.create(fixture.luis(), listOf(fixture.product("Pepperoni")), date, null).value()
        assertEquals(OrderStatus.READY, fixture.orders.advanceStatus(order.id).value().status)
        val onTheWay = fixture.orders.advanceStatus(order.id).value()
        assertEquals(OrderStatus.ON_THE_WAY, onTheWay.status)
        assertEquals("Matías", onTheWay.deliveryPersonName)
        assertEquals(OrderStatus.ON_THE_WAY, fixture.orders.orders.first().first { it.id == order.id }.status)
    }

    @Test
    fun `un pedido en camino no avanza`() = runTest {
        val fixture = loadedFixture()
        assertEquals(OperationResult.Failure("El pedido #3 ya está en camino"), fixture.orders.advanceStatus(3))
        assertEquals(OrderStatus.ON_THE_WAY, fixture.orders.orders.first().first { it.id == 3 }.status)
    }

    @Test
    fun `sin repartidores disponibles el pedido queda listo`() = runTest {
        val fixture = loadedFixture()
        val pepperoni = fixture.product("Pepperoni")
        val ids = List(3) { fixture.orders.create(fixture.luis(), listOf(pepperoni), date, null).value().id }
        ids.forEach { fixture.orders.advanceStatus(it).value() }
        fixture.orders.advanceStatus(ids[0]).value()
        fixture.orders.advanceStatus(ids[1]).value()
        assertEquals(OperationResult.Failure("No hay repartidores disponibles"), fixture.orders.advanceStatus(ids[2]))
        assertEquals(OrderStatus.READY, fixture.orders.orders.first().first { it.id == ids[2] }.status)
    }

    @Test
    fun `un pedido inexistente no se puede avanzar`() = runTest {
        assertEquals(OperationResult.Failure("Pedido no encontrado: #999"), loadedFixture().orders.advanceStatus(999))
    }

    @Test
    fun `cancelar un pedido en preparación o listo lo deja cancelado`() = runTest {
        val fixture = loadedFixture()
        val pepperoni = fixture.product("Pepperoni")
        val inPreparation = fixture.orders.create(fixture.luis(), listOf(pepperoni), date, null).value()
        val ready = fixture.orders.create(fixture.luis(), listOf(pepperoni), date, null).value()
        fixture.orders.advanceStatus(ready.id).value()
        assertEquals(OrderStatus.CANCELLED, fixture.orders.cancel(inPreparation.id).value().status)
        assertEquals(OrderStatus.CANCELLED, fixture.orders.cancel(ready.id).value().status)
        val states = fixture.orders.orders.first().associate { it.id to it.status }
        assertEquals(OrderStatus.CANCELLED, states[inPreparation.id])
        assertEquals(OrderStatus.CANCELLED, states[ready.id])
    }

    @Test
    fun `cancelar un pedido en camino falla y no cambia a los repartidores`() = runTest {
        val fixture = loadedFixture()
        assertEquals(
            OperationResult.Failure("Transición no permitida: En camino -> Cancelado"),
            fixture.orders.cancel(3)
        )
        assertEquals(OrderStatus.ON_THE_WAY, fixture.orders.orders.first().first { it.id == 3 }.status)
        assertEquals(listOf(true, false, true), fixture.store.deliveryStatuses.value.map { it.isAvailable })
        assertEquals("Valentina", fixture.orders.orders.first().first { it.id == 3 }.deliveryPersonName)
    }

    @Test
    fun `cancelar un pedido inexistente falla`() = runTest {
        assertEquals(OperationResult.Failure("Pedido no encontrado: #999"), loadedFixture().orders.cancel(999))
    }

    @Test
    fun `entregar un pedido en camino lo entrega y libera al repartidor`() = runTest {
        val fixture = loadedFixture()
        val order = fixture.orders.create(fixture.luis(), listOf(fixture.product("Pepperoni")), date, null).value()
        fixture.orders.advanceStatus(order.id).value()
        val onTheWay = fixture.orders.advanceStatus(order.id).value()
        val courier = onTheWay.deliveryPersonName
        assertEquals(false, fixture.store.deliveryStatuses.value.first { it.name == courier }.isAvailable)
        val delivered = fixture.orders.markDelivered(order.id).value()
        assertEquals(OrderStatus.DELIVERED, delivered.status)
        assertEquals(courier, delivered.deliveryPersonName)
        assertEquals(true, fixture.store.deliveryStatuses.value.first { it.name == courier }.isAvailable)
    }

    @Test
    fun `entregar un pedido que no está en camino o ya entregado falla`() = runTest {
        val fixture = loadedFixture()
        val ready = fixture.orders.orders.first().first { it.status == OrderStatus.READY }
        assertEquals(
            OperationResult.Failure("Transición no permitida: Listo -> Entregado"),
            fixture.orders.markDelivered(ready.id)
        )
        fixture.orders.markDelivered(3).value()
        val availability = fixture.store.deliveryStatuses.value.map { it.isAvailable }
        assertEquals(
            OperationResult.Failure("Transición no permitida: Entregado -> Entregado"),
            fixture.orders.markDelivered(3)
        )
        assertEquals(availability, fixture.store.deliveryStatuses.value.map { it.isAvailable })
    }

    @Test
    fun `entregar un pedido inexistente falla`() = runTest {
        assertEquals(OperationResult.Failure("Pedido no encontrado: #999"), loadedFixture().orders.markDelivered(999))
    }

    @Test
    fun `un pedido entregado o cancelado ya no avanza`() = runTest {
        val fixture = loadedFixture()
        fixture.orders.markDelivered(3).value()
        assertEquals(OperationResult.Failure("El pedido #3 ya terminó y no puede avanzar"), fixture.orders.advanceStatus(3))
    }

    @Test
    fun `los repositorios comparten estado`() = runTest {
        val fixture = loadedFixture()
        // Un producto agregado por ProductRepository se puede pedir con OrderRepository, y el pedido descuenta
        // el inventario del mismo almacén.
        val pizza = fixture.products.add("Hawaiana", 9490.0, cl.duoc.pizzeriaapp.data.model.ProductCategory.PIZZA).value()
        fixture.orders.create(fixture.luis(), listOf(fixture.product("Pepperoni")), date, null).value()
        val order = fixture.orders.orders.first().last()
        assertEquals("Pepperoni x1", order.products)
        assertEquals(pizza, fixture.product("Hawaiana"))
        assertEquals(18, fixture.store.inventorySnapshot()["cheese"])
    }
}
