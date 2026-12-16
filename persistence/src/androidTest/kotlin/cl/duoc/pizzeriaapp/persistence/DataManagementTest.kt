package cl.duoc.pizzeriaapp.persistence

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.model.DeliveryPreference
import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.repository.AppRepositories
import cl.duoc.pizzeriaapp.data.repository.DraftItem
import cl.duoc.pizzeriaapp.data.repository.OrderDraft
import cl.duoc.pizzeriaapp.data.repository.Removal
import cl.duoc.pizzeriaapp.data.security.Pbkdf2PasswordHasher
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Edición y eliminación de pedidos, clientes, productos y repartidores sobre la base real. */
@RunWith(AndroidJUnit4::class)
class DataManagementTest {

    @get:Rule val rule = DatabaseTestRule()

    private suspend fun seeded(): AppRepositories = RoomRepositories.create(
        rule.db, hasher = Pbkdf2PasswordHasher(iterations = 1_000),
        auth = AuthStores(ApplicationProvider.getApplicationContext<Context>())
    ).also { it.initializer.loadInitialData() }

    private fun <T> OperationResult<T>.value(): T = (this as OperationResult.Success).value

    private suspend fun AppRepositories.draft(quantity: Int = 1): OrderDraft {
        val menu = products.products.first().associateBy { it.product.name }
        return OrderDraft(
            customerId = customers.customers.first().first().id,
            items = listOf(
                DraftItem(menu.getValue("Pepperoni").id, PizzaSize.FAMILY, listOf(menu.getValue("Pepperoni extra").id), quantity)
            ),
            delivery = DeliveryPreference(DeliveryType.PICKUP),
            notes = "sin orégano",
            date = LocalDate.of(2026, 1, 10)
        )
    }

    @Test
    fun unPedidoConTamanoYExtrasConservaSuPrecioAunqueCambieElMenu() = runTest {
        val repos = seeded()
        val created = repos.orders.createDetailed(repos.draft()).value()
        assertEquals(8990.0 * 1.6 + 1500.0, created.lines.single().unitPrice, 0.01)
        assertEquals("Pepperoni (Familiar, + Pepperoni extra) x1", created.products)
        assertEquals(DeliveryType.PICKUP, created.deliveryType)
        val pepperoni = repos.products.products.first().first { it.product.name == "Pepperoni" }
        repos.products.update(pepperoni.id, "Pepperoni", 20000.0).value()
        assertEquals(created.total, repos.orders.orders.first().first { it.id == created.id }.total, 0.01)
    }

    @Test
    fun editarEliminarYDeshacerUnPedido() = runTest {
        val repos = seeded()
        val created = repos.orders.createDetailed(repos.draft()).value()
        val edited = repos.orders.update(created.id, repos.draft(quantity = 2)).value()
        assertEquals(2, edited.lines.single().quantity)
        assertTrue(repos.orders.delete(created.id, Role.CUSTOMER) is OperationResult.Failure)
        val deleted = repos.orders.delete(created.id, Role.ADMIN).value()
        assertTrue(repos.orders.orders.first().none { it.id == created.id })
        assertEquals(edited.total, repos.orders.restore(deleted).value().total, 0.01)
    }

    @Test
    fun soloSeEditaEnPreparacion() = runTest {
        val repos = seeded()
        val ready = repos.orders.orders.first()[1]
        assertTrue(repos.orders.update(ready.id, repos.draft()) is OperationResult.Failure)
    }

    @Test
    fun unClienteConPedidosActivosNoSeEliminaYConHistorialQuedaInactivo() = runTest {
        val repos = seeded()
        val luis = repos.customers.customers.first().first()
        assertTrue(repos.customers.delete(luis.id) is OperationResult.Failure)
        repos.orders.orders.first().filter { it.customerId == luis.id }.forEach {
            if (it.status.name == "ON_THE_WAY") repos.orders.markDelivered(it.id) else repos.orders.cancel(it.id)
        }
        assertEquals(Removal.DEACTIVATED, repos.customers.delete(luis.id).value())
        val new = repos.customers.register("Nueva Persona", "Calle 1", "+52 555 123 4567", null).value()
        assertEquals(Removal.DELETED, repos.customers.delete(new.id).value())
    }

    @Test
    fun unProductoUsadoQuedaNoDisponibleYUnoSinUsoSeElimina() = runTest {
        val repos = seeded()
        repos.orders.createDetailed(repos.draft()).value()
        val menu = repos.products.products.first().associateBy { it.product.name }
        assertEquals(Removal.DEACTIVATED, repos.products.delete(menu.getValue("Pepperoni extra").id).value())
        val drink = menu.getValue("Bebida 1.5L")
        val used = repos.orders.orders.first().any { order -> order.lines.any { it.productId == drink.id } }
        assertEquals(if (used) Removal.DEACTIVATED else Removal.DELETED, repos.products.delete(drink.id).value())
    }

    @Test
    fun unRepartidorEnCaminoNoSeDesactiva() = runTest {
        val repos = seeded()
        val people = repos.delivery.deliveryPeople.first()
        assertTrue(repos.delivery.setActive(people.first { !it.isAvailable }.id, false) is OperationResult.Failure)
        val free = people.first { it.isAvailable }
        repos.delivery.setActive(free.id, false).value()
        assertEquals(false, repos.delivery.deliveryPeople.first().first { it.id == free.id }.isActive)
    }
}
