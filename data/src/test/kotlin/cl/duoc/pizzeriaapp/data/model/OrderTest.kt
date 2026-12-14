package cl.duoc.pizzeriaapp.data.model

import cl.duoc.pizzeriaapp.data.sample.createCombinationDemoOrder
import cl.duoc.pizzeriaapp.data.sample.createDeliveryPeople
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.data.sample.createPreloadedOrders
import cl.duoc.pizzeriaapp.data.sample.createSampleCustomer
import cl.duoc.pizzeriaapp.data.sample.createSampleOrder
import cl.duoc.pizzeriaapp.data.service.CustomerRegistry
import cl.duoc.pizzeriaapp.data.service.DIFFERENT_CUSTOMER_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.data.service.DIFFERENT_DATE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NOT_IN_PREPARATION_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.data.service.OrderAcceptance
import cl.duoc.pizzeriaapp.data.service.OrderIdGenerator
import cl.duoc.pizzeriaapp.data.service.acceptOrder
import cl.duoc.pizzeriaapp.data.service.combineOrders
import cl.duoc.pizzeriaapp.utils.format.formatAmount
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Pruebas del pedido: estados, desestructuración, entrega, operador + y aceptación. */
class OrderTest {

    private val menu = createMenu()
    private val pepperoni = menu[0]
    private val vegetarian = menu[2]
    private val outsidePromotion = LocalDate.of(2026, 12, 5)

    @Before
    fun resetIds() = OrderIdGenerator.reset()

    private fun customer(email: String? = "luis@mail.com") =
        Customer("Luis Rojas", "+56 (944) 444-4444", email, "Av. Central 100")

    private fun order(
        products: List<Product>,
        customer: Customer = customer(),
        notes: String? = null,
        date: LocalDate = outsidePromotion
    ) = Order(OrderIdGenerator.nextId(), customer, products, notes, date)

    @Test
    fun `un pedido nuevo está en preparación y sin repartidor`() {
        val order = order(listOf(pepperoni))
        assertEquals(OrderStatus.IN_PREPARATION, order.status)
        assertNull(order.deliveryPerson)
    }

    @Test
    fun `las transiciones válidas llegan a En camino`() {
        val order = order(listOf(pepperoni))
        order.changeStatus(OrderStatus.READY)
        order.changeStatus(OrderStatus.ON_THE_WAY)
        assertEquals(OrderStatus.ON_THE_WAY, order.status)
    }

    @Test
    fun `saltar de En preparación a En camino falla`() {
        val order = order(listOf(pepperoni))
        val error = assertThrows(IllegalStateException::class.java) { order.changeStatus(OrderStatus.ON_THE_WAY) }
        assertEquals("Transición no permitida: En preparación -> En camino", error.message)
        assertEquals(OrderStatus.IN_PREPARATION, order.status)
    }

    @Test
    fun `un pedido En camino solo puede pasar a Entregado`() {
        val order = order(listOf(pepperoni))
        order.changeStatus(OrderStatus.READY)
        order.changeStatus(OrderStatus.ON_THE_WAY)
        for (status in OrderStatus.entries - OrderStatus.DELIVERED) {
            assertThrows(IllegalStateException::class.java) { order.changeStatus(status) }
        }
        assertEquals(OrderStatus.ON_THE_WAY, order.status)
    }

    @Test
    fun `volver a En preparación desde Listo falla`() {
        val order = order(listOf(pepperoni))
        order.changeStatus(OrderStatus.READY)
        assertThrows(IllegalStateException::class.java) { order.changeStatus(OrderStatus.IN_PREPARATION) }
    }

    private fun orderIn(status: OrderStatus): Order {
        val order = order(listOf(pepperoni))
        val path = when (status) {
            OrderStatus.IN_PREPARATION -> emptyList()
            OrderStatus.READY -> listOf(OrderStatus.READY)
            OrderStatus.ON_THE_WAY -> listOf(OrderStatus.READY, OrderStatus.ON_THE_WAY)
            OrderStatus.DELIVERED -> listOf(OrderStatus.READY, OrderStatus.ON_THE_WAY, OrderStatus.DELIVERED)
            OrderStatus.CANCELLED -> listOf(OrderStatus.CANCELLED)
        }
        path.forEach(order::changeStatus)
        return order
    }

    @Test
    fun `la cadena completa llega a Entregado`() {
        val order = orderIn(OrderStatus.ON_THE_WAY)
        order.changeStatus(OrderStatus.DELIVERED)
        assertEquals(OrderStatus.DELIVERED, order.status)
    }

    @Test
    fun `se puede cancelar desde En preparación y desde Listo`() {
        listOf(OrderStatus.IN_PREPARATION, OrderStatus.READY).forEach { from ->
            val order = orderIn(from)
            order.changeStatus(OrderStatus.CANCELLED)
            assertEquals(OrderStatus.CANCELLED, order.status)
        }
    }

    @Test
    fun `solo las transiciones permitidas son válidas y las demás fallan`() {
        val allowed = mapOf(
            OrderStatus.IN_PREPARATION to setOf(OrderStatus.READY, OrderStatus.CANCELLED),
            OrderStatus.READY to setOf(OrderStatus.ON_THE_WAY, OrderStatus.CANCELLED),
            OrderStatus.ON_THE_WAY to setOf(OrderStatus.DELIVERED),
            OrderStatus.DELIVERED to emptySet(),
            OrderStatus.CANCELLED to emptySet()
        )
        for (from in OrderStatus.entries) for (to in OrderStatus.entries) {
            val order = orderIn(from)
            if (to in allowed.getValue(from)) {
                order.changeStatus(to)
                assertEquals("$from -> $to", to, order.status)
            } else {
                val error = assertThrows("$from -> $to", IllegalStateException::class.java) { order.changeStatus(to) }
                assertEquals("Transición no permitida: ${from.label} -> ${to.label}", error.message)
                assertEquals(from, order.status)
            }
        }
    }

    @Test
    fun `desestructurar un pedido entrega cliente, productos y total`() {
        val customer = customer()
        val (orderCustomer, products, total) = order(List(4) { pepperoni }, customer)
        assertSame(customer, orderCustomer)
        assertEquals(4, products.size)
        assertEquals(38513.16, total, 0.001)
    }

    @Test
    fun `desestructurar un cliente entrega nombre, correo y teléfono`() {
        val (name, email, phone) = customer()
        assertEquals("Luis Rojas", name)
        assertEquals("luis@mail.com", email)
        assertEquals("+56 (944) 444-4444", phone)
    }

    @Test
    fun `desestructurar un cliente sin correo entrega correo nulo`() {
        val (_, email, _) = customer(email = null)
        assertNull(email)
    }

    @Test
    fun `el repartidor entrega un pedido listo`() {
        createPreloadedOrders(menu, CustomerRegistry())
        val order = createSampleOrder(menu, createSampleCustomer())
        val matias = DeliveryPerson("Matías", "+56 (933) 333-3333", null, 3.0, true)
        order.changeStatus(OrderStatus.READY)
        val message = matias.deliverOrder(order)
        assertEquals("Matías lleva el pedido #4 a Av. Siempre Viva 742.", message)
        assertEquals(OrderStatus.ON_THE_WAY, order.status)
        assertFalse(matias.isAvailable)
    }

    @Test
    fun `combinar pedidos del mismo cliente suma productos y recalcula el total`() {
        val preloaded = createPreloadedOrders(menu, CustomerRegistry())
        val base = preloaded[0]
        val demo = createCombinationDemoOrder(menu)
        val combined = base + demo
        assertNotEquals(base.id, combined.id)
        assertNotEquals(demo.id, combined.id)
        assertEquals(listOf(pepperoni, pepperoni, vegetarian, vegetarian), combined.products)
        assertEquals("$37442.16", formatAmount(combined.calculateTotal()))
        assertEquals(OrderStatus.IN_PREPARATION, combined.status)
        assertNull(combined.deliveryPerson)
    }

    @Test
    fun `el pedido combinado recibe un id nuevo y no repetido`() {
        val base = order(listOf(pepperoni))
        val other = order(listOf(vegetarian))
        val combined = base + other
        assertEquals(listOf(1, 2), listOf(base.id, other.id))
        assertEquals(3, combined.id)
        assertEquals(4, OrderIdGenerator.nextId())
    }

    @Test
    fun `combinar no modifica los pedidos originales`() {
        val base = order(listOf(pepperoni, pepperoni))
        val other = order(listOf(vegetarian, vegetarian))
        base + other
        assertEquals(listOf(pepperoni, pepperoni), base.products)
        assertEquals(listOf(vegetarian, vegetarian), other.products)
        assertEquals(listOf(1, 2), listOf(base.id, other.id))
        assertEquals(OrderStatus.IN_PREPARATION, base.status)
        assertEquals(OrderStatus.IN_PREPARATION, other.status)
    }

    @Test
    fun `combinar pedidos de fechas distintas falla`() {
        val base = order(listOf(pepperoni), date = LocalDate.of(2026, 11, 5))
        val other = order(listOf(vegetarian), date = LocalDate.of(2026, 11, 6))
        val error = assertThrows(IllegalArgumentException::class.java) { base + other }
        assertEquals(DIFFERENT_DATE_ERROR_MESSAGE, error.message)
    }

    @Test
    fun `no se combina un pedido en promoción con otro fuera de ella`() {
        val inPromotion = order(List(1) { menu[1] }, date = LocalDate.of(2026, 11, 15))
        val outOfPromotion = order(List(1) { menu[1] }, date = LocalDate.of(2026, 12, 5))
        val error = assertThrows(IllegalArgumentException::class.java) { inPromotion + outOfPromotion }
        assertEquals(DIFFERENT_DATE_ERROR_MESSAGE, error.message)
    }

    @Test
    fun `el cliente se valida antes que la fecha`() {
        val other = order(listOf(pepperoni), Customer("Marta Silva", "+56 (955) 555-5555", null, "Calle Norte 25"),
            date = LocalDate.of(2026, 11, 6))
        val error = assertThrows(IllegalArgumentException::class.java) { order(listOf(pepperoni)) + other }
        assertEquals(DIFFERENT_CUSTOMER_ERROR_MESSAGE, error.message)
    }

    @Test
    fun `la fecha se valida antes que el estado`() {
        val ready = order(listOf(pepperoni), date = LocalDate.of(2026, 11, 6))
        ready.changeStatus(OrderStatus.READY)
        val error = assertThrows(IllegalArgumentException::class.java) { order(listOf(pepperoni)) + ready }
        assertEquals(DIFFERENT_DATE_ERROR_MESSAGE, error.message)
    }

    @Test
    fun `una combinación rechazada no consume id`() {
        val base = order(listOf(pepperoni), date = LocalDate.of(2026, 11, 5))
        val other = order(listOf(pepperoni), date = LocalDate.of(2026, 11, 6))
        assertTrue(combineOrders(base, other) is OperationResult.Failure)
        assertEquals(3, OrderIdGenerator.nextId())
    }

    @Test
    fun `combinar une las notas no nulas`() {
        val combined = order(listOf(pepperoni), notes = "Sin cebolla") + order(listOf(pepperoni), notes = "Extra queso")
        assertEquals("Sin cebolla | Extra queso", combined.notes)
        assertNull((order(listOf(pepperoni)) + order(listOf(pepperoni))).notes)
    }

    @Test
    fun `combinar pedidos de clientes distintos falla`() {
        val preloaded = createPreloadedOrders(menu, CustomerRegistry())
        val error = assertThrows(IllegalArgumentException::class.java) { preloaded[0] + preloaded[1] }
        assertEquals(DIFFERENT_CUSTOMER_ERROR_MESSAGE, error.message)
    }

    @Test
    fun `combinar un pedido que no está en preparación falla`() {
        val ready = order(listOf(pepperoni))
        ready.changeStatus(OrderStatus.READY)
        val error = assertThrows(IllegalStateException::class.java) { order(listOf(pepperoni)) + ready }
        assertEquals(NOT_IN_PREPARATION_ERROR_MESSAGE, error.message)
    }

    @Test
    fun `combineOrders retorna el error controlado sin lanzarlo`() {
        val preloaded = createPreloadedOrders(menu, CustomerRegistry())
        val result = combineOrders(preloaded[0], preloaded[1])
        assertEquals(OperationResult.Failure(DIFFERENT_CUSTOMER_ERROR_MESSAGE), result)
        assertTrue(combineOrders(preloaded[0], createCombinationDemoOrder(menu)) is OperationResult.Success)
    }

    @Test
    fun `aceptar el pedido de ejemplo lo deja en camino con Matías y descuenta el inventario`() {
        createPreloadedOrders(menu, CustomerRegistry())
        val inventory = createInitialInventory()
        val order = createSampleOrder(menu, createSampleCustomer())
        val result = acceptOrder(order, inventory, createDeliveryPeople())
        assertTrue(result is OrderAcceptance.Accepted)
        result as OrderAcceptance.Accepted
        assertEquals(OrderStatus.ON_THE_WAY, order.status)
        assertEquals("Matías", order.deliveryPerson?.name)
        assertEquals(mapOf("dough" to 16, "sauce" to 16, "cheese" to 4, "pepperoni" to 10, "vegetables" to 10), inventory)
        assertEquals(
            listOf(
                "Pedido confirmado.",
                "Productos promocionables del pedido:",
                "  Cuatro Quesos: Pizza destacada del mes",
                "Matías lleva el pedido #4 a Av. Siempre Viva 742.",
                "Notificación enviada a ana@mail.com: tu pedido #4 está En camino"
            ),
            result.messages
        )
    }

    @Test
    fun `aceptar sin stock suficiente rechaza el pedido sin tocar el inventario`() {
        val inventory = createInitialInventory()
        val order = order(List(11) { pepperoni })
        val result = acceptOrder(order, inventory, createDeliveryPeople())
        assertEquals(OrderAcceptance.Rejected(mapOf("cheese" to 2, "pepperoni" to 12)), result)
        assertEquals(createInitialInventory(), inventory)
        assertEquals(OrderStatus.IN_PREPARATION, order.status)
    }

    @Test
    fun `aceptar sin repartidores disponibles deja el pedido listo`() {
        val order = order(listOf(pepperoni))
        val busy = listOf(DeliveryPerson("Valentina", "+56 (922) 222-2222", null, 2.0, false))
        val result = acceptOrder(order, createInitialInventory(), busy) as OrderAcceptance.Accepted
        assertEquals(OrderStatus.READY, order.status)
        assertNull(order.deliveryPerson)
        assertTrue("No hay repartidores disponibles: el pedido queda en estado Listo." in result.messages)
    }
}
