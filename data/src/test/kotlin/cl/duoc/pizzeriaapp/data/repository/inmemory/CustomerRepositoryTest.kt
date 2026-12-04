package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.repository.buildSummary
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.EMAIL_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.PHONE_ERROR_MESSAGE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** Pruebas de [InMemoryCustomerRepository] con el almacén real. */
class CustomerRepositoryTest {

    @Before
    fun resetIds() = resetOrderIds()

    @Test
    fun `registrar un cliente actualiza el flujo de clientes`() = runTest {
        val fixture = loadedFixture()
        val customer = fixture.customers.register("Ana Pérez", "Av. Siempre Viva 742", "+56 9 1234 5678 9", "ana@mail.com").value()
        assertEquals("+56 (912) 345-6789", customer.phone)
        assertEquals(4, fixture.customerList().size)
        assertEquals("Ana Pérez", fixture.customerList().last().name)
    }

    @Test
    fun `un correo vacío se registra como sin correo`() = runTest {
        val customer = loadedFixture().customers.register("Ana Pérez", "Av. Siempre Viva 742", "569123456789", "  ").value()
        assertNull(customer.email)
    }

    @Test
    fun `un cliente duplicado falla y no cambia el flujo`() = runTest {
        val fixture = loadedFixture()
        val before = fixture.customerList()
        val result = fixture.customers.register("luis rojas", "Otra calle 1", "569111111111", "LUIS@mail.com")
        assertEquals(OperationResult.Failure("Cliente ya registrado: Luis Rojas"), result)
        assertEquals(before, fixture.customerList())
    }

    @Test
    fun `un duplicado después de un registro no cambia el último cliente`() = runTest {
        val fixture = loadedFixture()
        fixture.customers.register("Ana Pérez", "Av. Siempre Viva 742", "569123456789", null).value()
        fixture.customers.register("Luis Rojas", "Av. Central 100", "569444444444", "luis@mail.com")
        assertEquals("Ana Pérez", buildSummary(fixture.customerList(), emptyList()).lastCustomerName)
    }

    @Test
    fun `datos inválidos de cliente se rechazan con su mensaje`() = runTest {
        val fixture = loadedFixture()
        val customers = fixture.customers
        assertEquals(OperationResult.Failure(PHONE_ERROR_MESSAGE), customers.register("Ana", "Calle 1", "12345", null))
        assertEquals(OperationResult.Failure(EMAIL_ERROR_MESSAGE), customers.register("Ana", "Calle 1", "569123456789", "juan@"))
        assertEquals(OperationResult.Failure("el nombre es obligatorio"), customers.register(" ", "Calle 1", "569123456789", null))
        assertEquals(OperationResult.Failure("la dirección es obligatoria"), customers.register("Ana", "", "569123456789", null))
        assertEquals(3, fixture.customerList().size)
    }

    @Test
    fun `los registros simultáneos no se pierden`() = runTest {
        val fixture = RepositoryFixture(Dispatchers.Default).apply { initializer.loadInitialData() }
        coroutineScope {
            (1..50).map { i ->
                async { fixture.customers.register("Cliente $i", "Calle $i", "569" + "%09d".format(i), "cliente$i@mail.com") }
            }.awaitAll()
        }
        assertEquals(53, fixture.customerList().size)
    }

    @Test
    fun `dos registros en paralelo dejan exactamente dos clientes nuevos`() = runTest {
        val fixture = RepositoryFixture(Dispatchers.Default).apply { initializer.loadInitialData() }
        coroutineScope {
            listOf(
                async { fixture.customers.register("Ana Pérez", "Calle 1", "569123456789", "ana@mail.com") },
                async { fixture.customers.register("Beto Díaz", "Calle 2", "569987654321", "beto@mail.com") }
            ).awaitAll()
        }
        assertEquals(5, fixture.customerList().size)
    }
}
