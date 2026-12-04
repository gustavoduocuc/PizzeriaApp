package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Pruebas de [buildSummary]. */
class PizzeriaSummaryTest {

    private val luis = Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100")
    private val pedro = Customer("Pedro Soto", "+56 (966) 666-6666", null, "Calle Sur 5")
    private val order = OrderSnapshot(1, LocalDate.of(2026, 11, 5), "Luis Rojas", "Pepperoni x2", 21396.20, OrderStatus.READY, null)

    @Test
    fun `calcula los totales y el último cliente`() {
        assertEquals(PizzeriaSummary(2, 1, "Pedro Soto"), buildSummary(listOf(luis, pedro), listOf(order)))
    }

    @Test
    fun `sin clientes ni pedidos el último cliente es nulo`() {
        assertEquals(PizzeriaSummary(0, 0, null), buildSummary(emptyList(), emptyList()))
    }
}
