package cl.duoc.pizzeriaapp.ui.state

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Pruebas de [resolveOrderId]: el id del Intent explícito o, si falta, el del enlace externo. */
class OrderIdResolverTest {

    @Test
    fun `un extra valido tiene prioridad sobre el enlace`() {
        assertEquals(4, resolveOrderId(4, "pizzeriaapp://pedido/9"))
    }

    @Test
    fun `sin extra se usa el id del enlace`() {
        assertEquals(9, resolveOrderId(-1, "pizzeriaapp://pedido/9"))
        assertEquals(9, resolveOrderId(0, "pizzeriaapp://pedido/9/"))
    }

    @Test
    fun `sin extra valido ni enlace valido no hay id`() {
        assertNull(resolveOrderId(-1, null))
        assertNull(resolveOrderId(-1, "pizzeriaapp://pedido/abc"))
        assertNull(resolveOrderId(-1, "https://pedido/3"))
    }
}
