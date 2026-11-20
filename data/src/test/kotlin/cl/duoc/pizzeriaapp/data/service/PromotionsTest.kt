package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.Combo
import cl.duoc.pizzeriaapp.data.sample.createMenu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de la detección de productos promocionables por anotación. */
class PromotionsTest {

    private val menu = createMenu()

    @Test
    fun `los promocionables del menú son Cuatro Quesos y Combo Familiar`() {
        assertEquals(listOf("Cuatro Quesos", "Combo Familiar"), findPromotionalProducts(menu).map { it.name })
    }

    @Test
    fun `isPromotional lee la anotación de la clase`() {
        assertTrue(isPromotional(menu[1]))
        assertFalse(isPromotional(menu[0]))
    }

    @Test
    fun `la descripción viene de la anotación`() {
        assertEquals(FEATURED_PIZZA_PROMOTION, promotionDescription(menu[1]))
        assertEquals(COMBO_PROMOTION, promotionDescription(menu[3]))
        assertNull(promotionDescription(menu[0]))
    }
}
