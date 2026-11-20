package cl.duoc.pizzeriaapp.data.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Pruebas del periodo de promoción del negocio. */
class PromotionPeriodTest {

    @Test
    fun `los extremos del periodo de promoción están dentro`() {
        assertTrue(isWithinPromotionPeriod(LocalDate.of(2026, 11, 1)))
        assertTrue(isWithinPromotionPeriod(LocalDate.of(2026, 11, 30)))
    }

    @Test
    fun `las fechas vecinas al periodo están fuera`() {
        assertFalse(isWithinPromotionPeriod(LocalDate.of(2026, 10, 31)))
        assertFalse(isWithinPromotionPeriod(LocalDate.of(2026, 12, 1)))
    }
}
