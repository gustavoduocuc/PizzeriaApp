package cl.duoc.pizzeriaapp.persistence

import cl.duoc.pizzeriaapp.data.model.Customer
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.repository.AppRepositories
import cl.duoc.pizzeriaapp.data.security.Pbkdf2PasswordHasher
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

/** Pruebas de los repositorios Room: datos iniciales, reglas de pedidos, restricciones y persistencia. */
class RoomRepositoriesTest {

    @get:Rule val rule = DatabaseTestRule()
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val hasher = Pbkdf2PasswordHasher(iterations = 1_000)
    private val extraDatabases = mutableListOf<PizzeriaDatabase>()

    private fun repos(db: PizzeriaDatabase = rule.db): AppRepositories = RoomRepositories.create(db, hasher = hasher, auth = AuthStores(context))

    private suspend fun seeded(): AppRepositories = repos().also { it.initializer.loadInitialData() }

    @After
    fun cleanUp() {
        extraDatabases.forEach { it.close() }
        context.deleteDatabase(TEST_FILE)
    }

    private fun <T> OperationResult<T>.value(): T = (this as OperationResult.Success).value
    private fun OperationResult<*>.message(): String = (this as OperationResult.Failure).message

    // ---- Datos iniciales ----

    @Test
    fun elPrimerInicioCargaMenuClientesPedidosYRepartidores() = runTest {
        val repos = seeded()
        assertEquals(listOf("Luis Rojas", "Marta Silva", "Pedro Soto"), repos.customers.customers.first().map { it.name })
        assertEquals(6, repos.products.products.first().size)
        assertEquals(
            listOf(OrderStatus.IN_PREPARATION, OrderStatus.READY, OrderStatus.ON_THE_WAY),
            repos.orders.orders.first().map { it.status }
        )
        assertEquals(listOf(1, 2, 3), repos.orders.orders.first().map { it.id })
        val delivery = repos.delivery.deliveryPeople.first().associateBy { it.name }
        assertFalse(delivery.getValue("Valentina").isAvailable)
        assertEquals(3, delivery.getValue("Valentina").order?.id)
        assertTrue(delivery.getValue("Carlos").isAvailable)
    }

    @Test
    fun cargarDosVecesNoDuplicaLosDatos() = runTest {
        val repos = seeded()
        repos.initializer.loadInitialData()
        repos().initializer.loadInitialData()
        assertEquals(3, repos.orders.orders.first().size)
        assertEquals(3, repos.users.users.first().size)
    }

    @Test
    fun lasCuentasDeDemostracionTienenSuRolSuPerfilYContrasenaHasheada() = runTest {
        val users = seeded().users.users.first().associateBy { it.email }
        assertEquals(Role.ADMIN, users.getValue("admin@pizzeria.cl").role)
        assertEquals(Role.DELIVERY, users.getValue("carlos@pizzeria.cl").role)
        assertEquals(Role.CUSTOMER, users.getValue("marta@mail.com").role)
        assertNotNull(users.getValue("carlos@pizzeria.cl").deliveryPersonId)
        assertNotNull(users.getValue("marta@mail.com").customerId)
        users.values.forEach { assertFalse(it.passwordHash.contains("#2026")) }
        assertTrue(hasher.verify("Admin#2026", users.getValue("admin@pizzeria.cl").passwordHash))
        assertTrue(hasher.verify("Reparto#2026", users.getValue("carlos@pizzeria.cl").passwordHash))
        assertTrue(hasher.verify("Cliente#2026", users.getValue("marta@mail.com").passwordHash))
        assertFalse(hasher.verify("otra", users.getValue("admin@pizzeria.cl").passwordHash))
    }

    @Test
    fun elCorreoDeUnaCuentaSeBuscaSinDistinguirMayusculas() = runTest {
        assertEquals(Role.ADMIN, seeded().users.findByEmail("ADMIN@Pizzeria.cl")?.role)
    }

    // ---- Pedidos ----

    private suspend fun AppRepositories.luis() = customers.customers.first().first { it.name == "Luis Rojas" }
    private suspend fun AppRepositories.pepperoni() = products.products.first().first { it.product.name == "Pepperoni" }.product

    @Test
    fun crearUnPedidoLoGuardaYDescuentaElInventario() = runTest {
        val repos = seeded()
        val snapshot = repos.orders.create(repos.luis(), listOf(repos.pepperoni(), repos.pepperoni()), LocalDate.of(2026, 12, 1), " Sin sal ").value()
        assertEquals(4, snapshot.id)
        assertEquals(OrderStatus.IN_PREPARATION, snapshot.status)
        assertEquals("Pepperoni x2", snapshot.products)
        assertEquals(4, repos.orders.orders.first().size)
        val inventory = rule.db.inventoryDao().getAll().associate { it.ingredient to it.units }
        assertEquals(20 - 2, inventory["dough"])
        assertEquals(10 - 4, inventory["pepperoni"])
    }

    @Test
    fun unaPromocionVigenteSeAplicaAlCrearElPedidoYSeGuardaSinRecalcularse() = runTest {
        val repos = seeded()
        val date = LocalDate.of(2026, 12, 10)
        val listing = repos.products.products.first().first { it.product.name == "Pepperoni" }
        repos.promotions.save(Promotion(title = "Pepperoni", description = "", discountPercent = 20, productId = listing.id,
            validFrom = LocalDate.of(2026, 12, 1), validUntil = LocalDate.of(2026, 12, 31), isPublished = true)).value()

        val withPromo = repos.orders.create(repos.luis(), listOf(repos.pepperoni()), date, null).value()
        val discount = 8990.0 * 0.20
        assertEquals(discount, withPromo.promotionDiscount, 0.001)
        assertEquals((8990.0 - discount) * 1.19, withPromo.total, 0.01)

        // Quitar la promoción no cambia el pedido ya creado; uno nuevo ya no la recibe.
        repos.promotions.delete(repos.promotions.promotions.first().single().id).value()
        assertEquals(withPromo.total, repos.orders.orders.first().first { it.id == withPromo.id }.total, 0.001)
        val without = repos.orders.create(repos.luis(), listOf(repos.pepperoni()), date, null).value()
        assertEquals(0.0, without.promotionDiscount, 0.0)
        assertEquals(8990.0 * 1.19, without.total, 0.01)
    }

    @Test
    fun conUnDescuentoMayorPorCantidadLaPromocionNoSeAcumula() = runTest {
        val repos = seeded()
        val listing = repos.products.products.first().first { it.product.name == "Pepperoni" }
        repos.promotions.save(Promotion(title = "5", description = "", discountPercent = 5, productId = listing.id,
            validFrom = LocalDate.of(2026, 12, 1), validUntil = LocalDate.of(2026, 12, 31), isPublished = true)).value()
        val order = repos.orders.create(repos.luis(), List(4) { repos.pepperoni() }, LocalDate.of(2026, 12, 10), null).value()
        assertEquals(0.0, order.promotionDiscount, 0.0)
        assertEquals(4 * 8990.0 * 0.9 * 1.19, order.total, 0.01)
    }

    @Test
    fun sinStockElPedidoFallaYNoCambiaElInventario() = runTest {
        val repos = seeded()
        val pepperoni = repos.pepperoni() // 2 de pepperoni por unidad; hay 10
        val result = repos.orders.create(repos.luis(), List(6) { pepperoni }, LocalDate.of(2026, 12, 1), null)
        assertTrue(result.message(), result.message().startsWith("No hay ingredientes suficientes"))
        assertEquals(3, repos.orders.orders.first().size)
        assertEquals(10, rule.db.inventoryDao().getAll().first { it.ingredient == "pepperoni" }.units)
    }

    @Test
    fun noSeCreaUnPedidoSinProductosNiDeUnClienteNoRegistrado() = runTest {
        val repos = seeded()
        assertEquals("el pedido debe tener al menos un producto", repos.orders.create(repos.luis(), emptyList(), LocalDate.of(2026, 12, 1), null).message())
        val stranger = cl.duoc.pizzeriaapp.data.model.Customer("Nadie", "+56 (900) 000-0000", "nadie@mail.com", "Calle")
        assertTrue(repos.orders.create(stranger, listOf(repos.pepperoni()), LocalDate.of(2026, 12, 1), null).message().startsWith("Cliente no registrado"))
        assertEquals(3, repos.orders.orders.first().size)
    }

    @Test
    fun avanzarUnPedidoLoAsignaAlRepartidorDisponibleMasCercano() = runTest {
        val repos = seeded()
        assertEquals(OrderStatus.READY, repos.orders.advanceStatus(1).value().status)
        val onTheWay = repos.orders.advanceStatus(1).value()
        assertEquals(OrderStatus.ON_THE_WAY, onTheWay.status)
        // Valentina (2 km) no está disponible: el más cercano libre es Matías (3 km).
        assertEquals("Matías", onTheWay.deliveryPersonName)
        val delivery = repos.delivery.deliveryPeople.first().associateBy { it.name }
        assertFalse(delivery.getValue("Matías").isAvailable)
        assertEquals(1, delivery.getValue("Matías").order?.id)
    }

    @Test
    fun entregarUnPedidoLiberaAlRepartidorYConservaSuNombre() = runTest {
        val repos = seeded()
        val delivered = repos.orders.markDelivered(3).value()
        assertEquals(OrderStatus.DELIVERED, delivered.status)
        assertEquals("Valentina", delivered.deliveryPersonName)
        assertTrue(repos.delivery.deliveryPeople.first().first { it.name == "Valentina" }.isAvailable)
    }

    @Test
    fun cancelarSoloFuncionaAntesDeSalirARepartir() = runTest {
        val repos = seeded()
        assertEquals(OrderStatus.CANCELLED, repos.orders.cancel(1).value().status)
        assertEquals(OrderStatus.CANCELLED, repos.orders.cancel(2).value().status)
        assertTrue(repos.orders.cancel(3).message().startsWith("Transición no permitida"))
        assertTrue(repos.orders.cancel(99).message().startsWith("Pedido no encontrado"))
        assertEquals(OrderStatus.ON_THE_WAY, repos.orders.orders.first().first { it.id == 3 }.status)
    }

    @Test
    fun sinRepartidoresDisponiblesElPedidoQuedaListo() = runTest {
        val repos = seeded()
        rule.db.deliveryPersonDao().getAll().forEach { rule.db.deliveryPersonDao().setAvailable(it.id, false) }
        assertEquals("No hay repartidores disponibles", repos.orders.advanceStatus(2).message())
        assertEquals(OrderStatus.READY, repos.orders.orders.first().first { it.id == 2 }.status)
    }

    @Test
    fun lasOperacionesDeUnPedidoQuedanEnLaActividad() = runTest {
        val repos = seeded()
        repos.orders.create(repos.luis(), listOf(repos.pepperoni()), LocalDate.of(2026, 12, 1), null)
        repos.orders.advanceStatus(1)
        repos.orders.cancel(2)
        repos.orders.markDelivered(3)
        val types = repos.events.events.first().map { it.type }
        assertTrue(types.containsAll(listOf(EventType.ORDER_CREATED, EventType.ORDER_STATUS_CHANGED, EventType.ORDER_CANCELLED, EventType.ORDER_DELIVERED)))
    }

    // ---- Clientes y productos ----

    @Test
    fun editarSoloElTelefonoLaDireccionOElCorreoSeGuardaYSeVeEnLaLista() = runTest {
        val repos = seeded()
        val luis = repos.luis()
        repos.customers.update(Customer(luis.name, "+52 555 777 8888", luis.email, luis.address, luis.id, luis.preferences)).value()
        assertEquals("+52 (555) 777-8888", repos.luis().phone)
        val again = repos.luis()
        repos.customers.update(Customer(again.name, again.phone, again.email, "Calle Nueva 1", again.id, again.preferences)).value()
        assertEquals("Calle Nueva 1", repos.luis().address)
        val third = repos.luis()
        repos.customers.update(Customer(third.name, third.phone, "nuevo@mail.com", third.address, third.id, third.preferences)).value()
        assertEquals("nuevo@mail.com", repos.luis().email)
    }

    @Test
    fun registrarUnClienteRepetidoOConElMismoTelefonoFalla() = runTest {
        val repos = seeded()
        assertTrue(repos.customers.register("Luis Rojas", "Otra", "+52 555 000 1111", "luis@mail.com").message().startsWith("Cliente ya registrado"))
        val ok = repos.customers.register("Ana Pérez", "Calle 5", "+52 555 123 4567", "ana@mail.com").value()
        assertEquals("Ana Pérez", ok.name)
        assertEquals("El teléfono o el correo ya pertenece a otro cliente", repos.customers.register("Otra Ana", "Calle 6", "+52 555 123 4567", "otra@mail.com").message())
        assertEquals(4, repos.customers.customers.first().size)
    }

    @Test
    fun agregarUnProductoRepetidoFalla() = runTest {
        val repos = seeded()
        assertEquals("Pizza Hawaiana", repos.products.add(" Pizza Hawaiana ", 9500.0, ProductCategory.PIZZA).value().name)
        assertTrue(repos.products.add("pizza hawaiana", 9500.0, ProductCategory.PIZZA).message().startsWith("Producto ya registrado"))
        assertEquals("el precio debe ser mayor que 0", repos.products.add("X", 0.0, ProductCategory.PIZZA).message())
        assertEquals(7, repos.products.products.first().size)
    }

    @Test
    fun laPizzaDestacadaConservaSuMarcaDePromocionable() = runTest {
        val listings = seeded().products.products.first().associateBy { it.product.name }
        assertTrue(listings.getValue("Cuatro Quesos").isPromotional)
        assertTrue(listings.getValue("Combo Familiar").isPromotional)
        assertFalse(listings.getValue("Pepperoni").isPromotional)
        assertTrue(listings.getValue("Pepperoni").product is Pizza)
    }

    // ---- Reinicio de datos y persistencia ----

    @Test
    fun borrarYVolverACargarReiniciaLosIdsDeLosPedidos() = runTest {
        val repos = seeded()
        repos.orders.create(repos.luis(), listOf(repos.pepperoni()), LocalDate.of(2026, 12, 1), null)
        rule.db.wipe()
        val fresh = seeded()
        assertEquals(listOf(1, 2, 3), fresh.orders.orders.first().map { it.id })
        assertEquals(4, fresh.orders.create(fresh.luis(), listOf(fresh.pepperoni()), LocalDate.of(2026, 12, 1), null).value().id)
    }

    @Test
    fun losDatosSobrevivenAlCerrarYReabrirLaBase() = runTest {
        val first = PizzeriaDatabase.create(context, TEST_FILE).also { extraDatabases += it }
        val repos = repos(first)
        repos.initializer.loadInitialData()
        val created = repos.orders.create(repos.luis(), listOf(repos.pepperoni()), LocalDate.of(2026, 12, 1), "Persistente").value()
        first.close() // equivale a que el proceso termine

        val reopened = PizzeriaDatabase.create(context, TEST_FILE).also { extraDatabases += it }
        val afterRestart = repos(reopened)
        afterRestart.initializer.loadInitialData() // no debe volver a cargar los datos de ejemplo
        val orders = afterRestart.orders.orders.first()
        assertEquals(4, orders.size)
        assertEquals(created.id, orders.last().id)
        assertEquals(3, afterRestart.users.users.first().size)
    }

    private companion object {
        const val TEST_FILE = "persistence-test.db"
    }
}
