package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.model.Customer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** El estado de la lista debe distinguir cambios en cualquier dato del cliente, no solo en nombre y correo. */
class CustomerListUiStateTest {

    private val base = Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100", id = 1)

    private fun state(vararg customers: Customer) = CustomerListUiState(customers = customers.toList())

    @Test
    fun `cambiar solo telefono direccion o correo hace distinto al estado`() {
        assertNotEquals(state(base), state(Customer(base.name, "+56 (955) 555-5555", base.email, base.address, base.id)))
        assertNotEquals(state(base), state(Customer(base.name, base.phone, base.email, "Otra 1", base.id)))
        assertNotEquals(state(base), state(Customer(base.name, base.phone, null, base.address, base.id)))
    }

    @Test
    fun `los mismos datos dan estados iguales`() {
        val copy = Customer(base.name, base.phone, base.email, base.address, base.id)
        assertEquals(state(base), state(copy))
        assertEquals(state(base).hashCode(), state(copy).hashCode())
    }

    @Test
    fun `la igualdad de Customer sigue ignorando telefono y direccion`() {
        assertEquals(base, Customer(base.name, "+56 (900) 000-0000", base.email, "Otra 2", id = 9))
    }
}
