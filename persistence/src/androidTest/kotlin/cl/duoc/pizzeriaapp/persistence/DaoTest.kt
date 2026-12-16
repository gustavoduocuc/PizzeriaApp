package cl.duoc.pizzeriaapp.persistence

import android.database.sqlite.SQLiteConstraintException
import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventStatus
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.persistence.entity.CustomerEntity
import cl.duoc.pizzeriaapp.persistence.entity.DeliveryPersonEntity
import cl.duoc.pizzeriaapp.persistence.entity.EventEntity
import cl.duoc.pizzeriaapp.persistence.entity.NotificationEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderItemEntity
import cl.duoc.pizzeriaapp.persistence.entity.ProductEntity
import cl.duoc.pizzeriaapp.persistence.entity.ProductKind
import cl.duoc.pizzeriaapp.persistence.entity.PromotionEntity
import cl.duoc.pizzeriaapp.persistence.entity.UserEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

/** Pruebas de los DAOs con una base en memoria: CRUD, restricciones, claves foráneas e índices. */
class DaoTest {

    @get:Rule val rule = DatabaseTestRule()
    private val db get() = rule.db

    private fun customer(name: String = "Ana", phone: String = "+56 (912) 345-6789", email: String? = "ana@mail.com") =
        CustomerEntity(name = name, phone = phone, email = email, address = "Calle 1")

    private fun product(name: String = "Pepperoni", category: ProductCategory = ProductCategory.PIZZA) =
        ProductEntity(name = name, nameKey = name.trim().lowercase(), price = 8990.0, category = category, kind = ProductKind.PIZZA)

    private inline fun assertConstraintViolation(block: () -> Unit) {
        try {
            block()
            fail("Se esperaba una violación de restricción")
        } catch (expected: SQLiteConstraintException) {
            // correcto
        }
    }

    // ---- Clientes ----

    @Test
    fun clientesCrudCompleto() = runTest {
        val dao = db.customerDao()
        val id = dao.insert(customer())
        assertEquals("Ana", dao.findById(id)?.name)
        dao.update(dao.findById(id)!!.copy(address = "Calle 2", acceptsPromotions = true, preferredSize = PizzaSize.LARGE))
        val updated = dao.findById(id)!!
        assertEquals("Calle 2", updated.address)
        assertTrue(updated.acceptsPromotions)
        assertEquals(PizzaSize.LARGE, updated.preferredSize)
        dao.delete(updated)
        assertNull(dao.findById(id))
        assertEquals(0, dao.count())
    }

    @Test
    fun elTelefonoDeUnClienteEsUnico() = runTest {
        db.customerDao().insert(customer())
        assertConstraintViolation { runBlockingInsert(customer(name = "Otra", email = "otra@mail.com")) }
    }

    @Test
    fun elCorreoDeUnClienteEsUnicoSinDistinguirMayusculas() = runTest {
        db.customerDao().insert(customer())
        assertConstraintViolation { runBlockingInsert(customer(name = "Otra", phone = "+56 (900) 000-0000", email = "ANA@MAIL.COM")) }
    }

    @Test
    fun variosClientesSinCorreoConviven() = runTest {
        val dao = db.customerDao()
        dao.insert(customer(name = "A", phone = "+56 (911) 111-1111", email = null))
        dao.insert(customer(name = "B", phone = "+56 (922) 222-2222", email = null))
        assertEquals(2, dao.count())
    }

    // ---- Productos e inventario ----

    @Test
    fun elMismoNombreEnLaMismaCategoriaEsUnico() = runTest {
        db.productDao().insert(product())
        assertConstraintViolation { runBlockingInsertProduct(product(name = " pepperoni ")) }
        // En otra categoría sí puede existir.
        db.productDao().insert(product(name = "Pepperoni", category = ProductCategory.EXTRA_INGREDIENT).copy(kind = ProductKind.EXTRA_INGREDIENT))
        assertEquals(2, db.productDao().getAll().size)
    }

    @Test
    fun losIngredientesDeUnProductoSeGuardanYSeLeen() = runTest {
        val id = db.productDao().insert(product().copy(ingredients = mapOf("dough" to 1, "cheese" to 4)))
        assertEquals(mapOf("dough" to 1, "cheese" to 4), db.productDao().findById(id)?.ingredients)
    }

    // ---- Pedidos ----

    private suspend fun insertOrder(customerId: Long, status: OrderStatus = OrderStatus.IN_PREPARATION, createdAt: Long = 1L): Long =
        db.orderDao().insert(OrderEntity(customerId = customerId, date = LocalDate.of(2026, 12, 1), status = status, createdAt = createdAt))

    @Test
    fun unPedidoGuardaSusLineasConTamanoExtrasYHora() = runTest {
        val customerId = db.customerDao().insert(customer())
        val productId = db.productDao().insert(product())
        val extraId = db.productDao().insert(product(name = "Queso extra", category = ProductCategory.EXTRA_INGREDIENT))
        val orderId = db.orderDao().insert(
            OrderEntity(
                customerId = customerId, date = LocalDate.of(2026, 12, 1), deliveryType = DeliveryType.PICKUP,
                preferredTime = LocalTime.of(20, 30), createdAt = 5L
            )
        )
        db.orderDao().insertItems(
            listOf(OrderItemEntity(orderId = orderId, productId = productId, size = PizzaSize.FAMILY, extraIds = listOf(extraId), quantity = 2, unitPrice = 14000.0))
        )
        val details = db.orderDao().findWithDetails(orderId)!!
        assertEquals(DeliveryType.PICKUP, details.order.deliveryType)
        assertEquals(LocalTime.of(20, 30), details.order.preferredTime)
        assertEquals("Ana", details.customer.name)
        val line = details.items.single()
        assertEquals("Pepperoni", line.product.name)
        assertEquals(PizzaSize.FAMILY, line.item.size)
        assertEquals(listOf(extraId), line.item.extraIds)
        assertEquals(2, line.item.quantity)
    }

    @Test
    fun noSePuedeBorrarUnClienteConPedidos() = runTest {
        val customerId = db.customerDao().insert(customer())
        insertOrder(customerId)
        assertConstraintViolation { runBlockingDeleteCustomer(customerId) }
    }

    @Test
    fun noSePuedeCrearUnPedidoDeUnClienteInexistente() = runTest {
        assertConstraintViolation { runBlockingInsertOrder(999L) }
    }

    @Test
    fun borrarUnPedidoBorraSusLineas() = runTest {
        val customerId = db.customerDao().insert(customer())
        val productId = db.productDao().insert(product())
        val orderId = insertOrder(customerId)
        db.orderDao().insertItems(listOf(OrderItemEntity(orderId = orderId, productId = productId, quantity = 1, unitPrice = 1.0)))
        db.orderDao().deleteById(orderId)
        assertNull(db.orderDao().findWithDetails(orderId))
        assertEquals(0, db.orderDao().observeWithDetails().first().size)
        db.query("SELECT COUNT(*) FROM order_items", null).use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
    }

    @Test
    fun noSePuedeBorrarUnProductoUsadoEnUnPedido() = runTest {
        val customerId = db.customerDao().insert(customer())
        val productId = db.productDao().insert(product())
        val orderId = insertOrder(customerId)
        db.orderDao().insertItems(listOf(OrderItemEntity(orderId = orderId, productId = productId, quantity = 1, unitPrice = 1.0)))
        assertConstraintViolation { runBlockingDeleteProduct(productId) }
    }

    @Test
    fun alBorrarUnRepartidorSuPedidoQuedaSinRepartidor() = runTest {
        val customerId = db.customerDao().insert(customer())
        val personId = db.deliveryPersonDao().insert(DeliveryPersonEntity(name = "Carlos", phone = "+56 (911) 111-1111", email = null, distanceKm = 5.0, available = true))
        val orderId = db.orderDao().insert(OrderEntity(customerId = customerId, deliveryPersonId = personId, date = LocalDate.of(2026, 12, 1), createdAt = 1L))
        db.openHelper.writableDatabase.execSQL("DELETE FROM delivery_people WHERE id = $personId")
        assertNull(db.orderDao().findById(orderId)?.deliveryPersonId)
    }

    @Test
    fun losPedidosSeFiltranPorEstado() = runTest {
        val customerId = db.customerDao().insert(customer())
        insertOrder(customerId, OrderStatus.READY, createdAt = 1)
        insertOrder(customerId, OrderStatus.DELIVERED, createdAt = 2)
        insertOrder(customerId, OrderStatus.READY, createdAt = 3)
        val ready = db.orderDao().findByStatus(listOf(OrderStatus.READY))
        assertEquals(2, ready.size)
        assertEquals(listOf(3L, 1L), ready.map { it.createdAt })
        assertEquals(3, db.orderDao().countByCustomer(customerId))
    }

    // ---- Repartidores, cuentas, eventos, avisos y promociones ----

    @Test
    fun elTelefonoDeUnRepartidorEsUnico() = runTest {
        val person = DeliveryPersonEntity(name = "Carlos", phone = "+56 (911) 111-1111", email = null, distanceKm = 5.0, available = true)
        db.deliveryPersonDao().insert(person)
        assertConstraintViolation { runBlockingInsertPerson(person.copy(name = "Otro")) }
    }

    private fun user(email: String = "admin@pizzeria.cl") =
        UserEntity(email = email, displayName = "Admin", passwordHash = "hash", role = Role.ADMIN)

    @Test
    fun elCorreoDeUnaCuentaEsUnicoSinDistinguirMayusculas() = runTest {
        db.userDao().insert(user())
        assertConstraintViolation { runBlockingInsertUser(user("ADMIN@pizzeria.CL")) }
        assertNotNull(db.userDao().findByEmail("Admin@Pizzeria.cl"))
    }

    @Test
    fun losEventosSeGuardanYSeResuelven() = runTest {
        val dao = db.eventDao()
        val id = dao.insert(
            EventEntity(timestamp = 10, type = EventType.ACCOUNT_LOCKED, severity = EventSeverity.ALERT, actorUserId = null,
                entityType = "user", entityId = 1, message = "Cuenta bloqueada", status = EventStatus.OPEN)
        )
        dao.insert(EventEntity(timestamp = 20, type = EventType.LOGIN_SUCCESS, severity = EventSeverity.INFO, actorUserId = null,
            entityType = null, entityId = null, message = "Ingreso", status = EventStatus.OPEN))
        assertEquals(listOf(EventType.LOGIN_SUCCESS, EventType.ACCOUNT_LOCKED), dao.observeAll().first().map { it.type })
        assertEquals(1, dao.findByTypes(listOf(EventType.ACCOUNT_LOCKED)).size)
        dao.setStatus(id, EventStatus.RESOLVED)
        assertEquals(EventStatus.RESOLVED, dao.findById(id)?.status)
    }

    @Test
    fun losAvisosSeCuentanComoNoLeidosHastaMarcarlos() = runTest {
        val userId = db.userDao().insert(user())
        val dao = db.notificationDao()
        repeat(3) { dao.insert(NotificationEntity(recipientUserId = userId, channel = NotificationChannelType.ORDERS, title = "t$it", body = "b", createdAt = it.toLong())) }
        assertEquals(3, dao.observeUnreadCount(userId).first())
        dao.markRead(dao.observeFor(userId).first().first().id)
        assertEquals(2, dao.observeUnreadCount(userId).first())
        dao.markAllRead(userId)
        assertEquals(0, dao.observeUnreadCount(userId).first())
    }

    @Test
    fun alBorrarUnaCuentaSeBorranSusAvisos() = runTest {
        val userId = db.userDao().insert(user())
        db.notificationDao().insert(NotificationEntity(recipientUserId = userId, channel = NotificationChannelType.SECURITY, title = "t", body = "b", createdAt = 1))
        db.openHelper.writableDatabase.execSQL("DELETE FROM users WHERE id = $userId")
        assertEquals(0, db.notificationDao().observeFor(userId).first().size)
    }

    @Test
    fun laPromocionSeGuardaYAlBorrarSuProductoQuedaSinProducto() = runTest {
        val productId = db.productDao().insert(product())
        val promoId = db.promotionDao().upsert(
            PromotionEntity(title = "2x1", description = "Martes", discountPercent = 50, productId = productId,
                validFrom = LocalDate.of(2026, 12, 1), validUntil = LocalDate.of(2026, 12, 10), published = true)
        )
        assertEquals(LocalDate.of(2026, 12, 10), db.promotionDao().findById(promoId)?.validUntil)
        db.openHelper.writableDatabase.execSQL("DELETE FROM products WHERE id = $productId")
        assertNull(db.promotionDao().findById(promoId)?.productId)
    }

    // ---- Índices ----

    @Test
    fun existenLosIndicesDelPlan() {
        val indices = mutableSetOf<String>()
        db.query("SELECT name FROM sqlite_master WHERE type = 'index'", null).use { cursor ->
            while (cursor.moveToNext()) indices += cursor.getString(0)
        }
        listOf(
            "index_orders_status", "index_orders_customerId", "index_orders_createdAt",
            "index_events_timestamp", "index_events_type", "index_notifications_recipientUserId_read",
            "index_customers_phone", "index_customers_email", "index_users_email"
        ).forEach { assertTrue("Falta el índice $it", it in indices) }
    }

    // Room no permite operaciones suspendidas dentro de la lambda inline de assertConstraintViolation sin runBlocking:
    private fun runBlockingInsert(row: CustomerEntity) = kotlinx.coroutines.runBlocking { db.customerDao().insert(row) }
    private fun runBlockingInsertProduct(row: ProductEntity) = kotlinx.coroutines.runBlocking { db.productDao().insert(row) }
    private fun runBlockingInsertPerson(row: DeliveryPersonEntity) = kotlinx.coroutines.runBlocking { db.deliveryPersonDao().insert(row) }
    private fun runBlockingInsertUser(row: UserEntity) = kotlinx.coroutines.runBlocking { db.userDao().insert(row) }
    private fun runBlockingInsertOrder(customerId: Long) = kotlinx.coroutines.runBlocking {
        db.orderDao().insert(OrderEntity(customerId = customerId, date = LocalDate.of(2026, 12, 1), createdAt = 1))
    }
    private fun runBlockingDeleteCustomer(id: Long) = kotlinx.coroutines.runBlocking { db.customerDao().delete(db.customerDao().findById(id)!!) }
    private fun runBlockingDeleteProduct(id: Long) = kotlinx.coroutines.runBlocking { db.productDao().delete(db.productDao().findById(id)!!) }
}
