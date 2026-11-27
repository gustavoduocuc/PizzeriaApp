package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.data.service.OrderIdGenerator
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.EMAIL_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.PHONE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_ERROR_MESSAGE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds

/** Pruebas del repositorio en memoria de la pizzería. */
class PizzeriaRepositoryTest {

    private val date = LocalDate.of(2026, 11, 20)

    @Before
    fun resetIds() = OrderIdGenerator.reset()

    /** Repositorio con los datos de ejemplo cargados, que ejecuta sus operaciones en el planificador de la prueba. */
    private suspend fun TestScope.repository() =
        PizzeriaRepository(StandardTestDispatcher(testScheduler)).apply { loadInitialData() }

    /** Retorna el valor de un éxito o falla la prueba con el mensaje del fallo. */
    private fun <T> OperationResult<T>.value(): T = when (this) {
        is OperationResult.Success -> value
        is OperationResult.Failure -> throw AssertionError("Se esperaba éxito: $message")
    }

    private suspend fun PizzeriaRepository.luis(): Customer = customers().first { it.name == "Luis Rojas" }

    private suspend fun PizzeriaRepository.product(name: String): Product = products().first { it.name == name }

    @Test
    fun `el estado inicial tiene los datos de ejemplo`() = runTest {
        val repository = repository()
        assertEquals(PizzeriaSummary(3, 3, "Pedro Soto"), repository.summary())
        assertEquals(6, repository.products().size)
        assertEquals(listOf(1, 2, 3), repository.orders().map { it.id })
        assertEquals(createInitialInventory(), repository.inventory())
    }

    @Test
    fun `registrar un cliente aumenta el total y cambia el último cliente`() = runTest {
        val repository = repository()
        val customer = repository.registerCustomer("Ana Pérez", "Av. Siempre Viva 742", "+56 9 1234 5678 9", "ana@mail.com").value()
        assertEquals("+56 (912) 345-6789", customer.phone)
        assertEquals(PizzeriaSummary(4, 3, "Ana Pérez"), repository.summary())
        assertEquals("Ana Pérez", repository.customers().last().name)
    }

    @Test
    fun `un correo vacío se registra como sin correo`() = runTest {
        val customer = repository().registerCustomer("Ana Pérez", "Av. Siempre Viva 742", "569123456789", "  ").value()
        assertNull(customer.email)
    }

    @Test
    fun `un cliente duplicado no cambia nada`() = runTest {
        val repository = repository()
        val result = repository.registerCustomer("luis rojas", "Otra calle 1", "569111111111", "LUIS@mail.com")
        assertEquals(OperationResult.Failure("Cliente ya registrado: Luis Rojas"), result)
        assertEquals(PizzeriaSummary(3, 3, "Pedro Soto"), repository.summary())
    }

    @Test
    fun `un duplicado después de un registro no cambia el último cliente`() = runTest {
        val repository = repository()
        repository.registerCustomer("Ana Pérez", "Av. Siempre Viva 742", "569123456789", null).value()
        repository.registerCustomer("Luis Rojas", "Av. Central 100", "569444444444", "luis@mail.com")
        assertEquals("Ana Pérez", repository.summary().lastCustomerName)
    }

    @Test
    fun `datos inválidos de cliente se rechazan con su mensaje`() = runTest {
        val repository = repository()
        assertEquals(OperationResult.Failure(PHONE_ERROR_MESSAGE), repository.registerCustomer("Ana", "Calle 1", "12345", null))
        assertEquals(OperationResult.Failure(EMAIL_ERROR_MESSAGE), repository.registerCustomer("Ana", "Calle 1", "569123456789", "juan@"))
        assertEquals(OperationResult.Failure("el nombre es obligatorio"), repository.registerCustomer(" ", "Calle 1", "569123456789", null))
        assertEquals(OperationResult.Failure("la dirección es obligatoria"), repository.registerCustomer("Ana", "", "569123456789", null))
        assertEquals(3, repository.summary().totalCustomers)
    }

    @Test
    fun `agregar un producto crea la clase de su categoría`() = runTest {
        val repository = repository()
        val product = repository.addProduct("Hawaiana", 9490.0, ProductCategory.PIZZA).value()
        assertTrue(product is Pizza)
        assertEquals(7, repository.products().size)
        assertEquals("Hawaiana", repository.products().last().name)
    }

    @Test
    fun `un producto duplicado o con precio inválido se rechaza`() = runTest {
        val repository = repository()
        assertEquals(
            OperationResult.Failure("Producto ya registrado: pepperoni (Pizza)"),
            repository.addProduct("pepperoni", 5000.0, ProductCategory.PIZZA)
        )
        assertEquals(OperationResult.Failure("el precio debe ser mayor que 0"), repository.addProduct("Nueva", 0.0, ProductCategory.BEVERAGE))
        assertEquals(6, repository.products().size)
    }

    @Test
    fun `crear un pedido aumenta el total y descuenta el inventario`() = runTest {
        val repository = repository()
        val order = repository.createOrder(repository.luis(), List(2) { repository.product("Pepperoni") }, date, " Sin cebolla ").value()
        assertEquals(4, order.id)
        assertEquals(OrderStatus.IN_PREPARATION, order.status)
        assertEquals("Pepperoni x2", order.products)
        assertEquals(4, repository.summary().totalOrders)
        val inventory = repository.inventory()
        assertEquals(16, inventory["cheese"])
        assertEquals(6, inventory["pepperoni"])
    }

    @Test
    fun `sin stock no se crea el pedido ni cambia el inventario`() = runTest {
        val repository = repository()
        val result = repository.createOrder(repository.luis(), List(11) { repository.product("Pepperoni") }, date, null)
        assertEquals(OperationResult.Failure("No hay ingredientes suficientes: queso (faltan 2), pepperoni (faltan 12)"), result)
        assertEquals(3, repository.summary().totalOrders)
        assertEquals(createInitialInventory(), repository.inventory())
    }

    @Test
    fun `un pedido vacío, con cantidad fuera de rango o de un cliente no registrado se rechaza`() = runTest {
        val repository = repository()
        val beverage = repository.product("Bebida 1.5L")
        assertEquals(OperationResult.Failure("el pedido debe tener al menos un producto"), repository.createOrder(repository.luis(), emptyList(), date, null))
        assertEquals(OperationResult.Failure(QUANTITY_ERROR_MESSAGE), repository.createOrder(repository.luis(), List(101) { beverage }, date, null))
        val stranger = Customer("Ana Pérez", "+56 (912) 345-6789", null, "Calle 1")
        assertEquals(OperationResult.Failure("Cliente no registrado: Ana Pérez"), repository.createOrder(stranger, listOf(beverage), date, null))
        assertEquals(3, repository.summary().totalOrders)
    }

    @Test
    fun `avanzar dos veces deja el pedido en camino con el repartidor más cercano`() = runTest {
        val repository = repository()
        val order = repository.createOrder(repository.luis(), listOf(repository.product("Pepperoni")), date, null).value()
        assertEquals(OrderStatus.READY, repository.advanceOrderStatus(order.id).value().status)
        val onTheWay = repository.advanceOrderStatus(order.id).value()
        assertEquals(OrderStatus.ON_THE_WAY, onTheWay.status)
        assertEquals("Matías", onTheWay.deliveryPersonName)
    }

    @Test
    fun `un pedido en camino no avanza`() = runTest {
        val repository = repository()
        assertEquals(OperationResult.Failure("El pedido #3 ya está en camino"), repository.advanceOrderStatus(3))
        assertEquals(OrderStatus.ON_THE_WAY, repository.orders().first { it.id == 3 }.status)
    }

    @Test
    fun `sin repartidores disponibles el pedido queda listo`() = runTest {
        val repository = repository()
        val pepperoni = repository.product("Pepperoni")
        val ids = List(3) { repository.createOrder(repository.luis(), listOf(pepperoni), date, null).value().id }
        ids.forEach { repository.advanceOrderStatus(it).value() }
        repository.advanceOrderStatus(ids[0]).value()
        repository.advanceOrderStatus(ids[1]).value()
        assertEquals(OperationResult.Failure("No hay repartidores disponibles"), repository.advanceOrderStatus(ids[2]))
        assertEquals(OrderStatus.READY, repository.orders().first { it.id == ids[2] }.status)
    }

    @Test
    fun `un pedido inexistente no se puede avanzar`() = runTest {
        assertEquals(OperationResult.Failure("Pedido no encontrado: #999"), repository().advanceOrderStatus(999))
    }

    @Test
    fun `los registros simultáneos no se pierden`() = runTest {
        val repository = PizzeriaRepository(Dispatchers.Default).apply { loadInitialData() }
        coroutineScope {
            (1..50).map { i ->
                async { repository.registerCustomer("Cliente $i", "Calle $i", "569" + "%09d".format(i), "cliente$i@mail.com") }
            }.awaitAll()
        }
        assertEquals(53, repository.summary().totalCustomers)
    }

    @Test
    fun `antes de la carga inicial no hay clientes, productos ni pedidos`() = runTest {
        val repository = PizzeriaRepository(StandardTestDispatcher(testScheduler))
        assertEquals(PizzeriaSummary(0, 0, null), repository.summary())
        assertTrue(repository.products().isEmpty())
        assertEquals(createInitialInventory(), repository.inventory())
    }

    @Test
    fun `cargar los datos dos veces no los duplica`() = runTest {
        val repository = repository()
        repository.loadInitialData()
        assertEquals(PizzeriaSummary(3, 3, "Pedro Soto"), repository.summary())
        assertEquals(6, repository.products().size)
    }

    @Test
    fun `el resumen generado es igual al consultado`() = runTest {
        val repository = repository()
        repository.registerCustomer("Ana Pérez", "Av. Siempre Viva 742", "569123456789", null)
        assertEquals(repository.summary(), repository.generateSummary())
    }

    @Test
    fun `la carga y el resumen esperan la latencia de lectura y los registros la de escritura`() = runTest {
        val repository = PizzeriaRepository(
            StandardTestDispatcher(testScheduler),
            SimulatedLatency(read = 1200.milliseconds, write = 600.milliseconds)
        )
        val start = currentTime
        repository.loadInitialData()
        assertEquals(1200, currentTime - start)
        repository.generateSummary()
        assertEquals(2400, currentTime - start)
        repository.registerCustomer("Ana Pérez", "Av. Siempre Viva 742", "569123456789", null)
        assertEquals(3000, currentTime - start)
        repository.customers()
        assertEquals(3000, currentTime - start)
        assertEquals(PizzeriaSummary(4, 3, "Ana Pérez"), repository.summary())
    }
}
