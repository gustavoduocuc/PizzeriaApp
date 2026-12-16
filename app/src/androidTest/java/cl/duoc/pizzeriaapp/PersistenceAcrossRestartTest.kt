package cl.duoc.pizzeriaapp

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * Comprueba que un pedido sobrevive a que el proceso termine. Un solo proceso de prueba no puede reiniciarse a sí
 * mismo, así que son dos fases que ejecuta `scripts/verify-persistence.sh`, con `am force-stop` en medio:
 * 1. `-e persistencePhase create`: reinicia los datos y crea un pedido;
 * 2. `-e persistencePhase verify`: sin reiniciar nada, comprueba que el pedido sigue ahí y que los datos de ejemplo
 *    no se volvieron a cargar.
 * En una ejecución normal de `connectedDebugAndroidTest` no se pasa el argumento y las dos pruebas se omiten.
 */
@RunWith(AndroidJUnit4::class)
class PersistenceAcrossRestartTest {

    private val phase: String? = InstrumentationRegistry.getArguments().getString("persistencePhase")

    @Test
    fun fase1CreaUnPedido() = runBlocking {
        assumeTrue(phase == "create")
        val container = testContainer()
        container.resetState()
        val repositories = container.repositories
        repositories.initializer.loadInitialData()
        val luis = repositories.customers.customers.first().first { it.name == "Luis Rojas" }
        val pepperoni = repositories.products.products.first().first { it.product.name == "Pepperoni" }.product
        repositories.orders.create(luis, listOf(pepperoni, pepperoni), LocalDate.of(2026, 12, 1), "Persistencia")
        assertEquals(4, repositories.orders.orders.first().size)
    }

    @Test
    fun fase2VerificaElPedidoDespuesDeReiniciar() = runBlocking {
        assumeTrue(phase == "verify")
        val repositories = testContainer().repositories
        repositories.initializer.loadInitialData()
        val orders = repositories.orders.orders.first()
        assertEquals("Debe haber 4 pedidos: 3 de ejemplo y el creado antes del reinicio", 4, orders.size)
        val created = orders.last()
        assertEquals(4, created.id)
        assertEquals("Luis Rojas", created.customerName)
        assertEquals("Pepperoni x2", created.products)
        assertEquals(OrderStatus.IN_PREPARATION, created.status)
    }
}
