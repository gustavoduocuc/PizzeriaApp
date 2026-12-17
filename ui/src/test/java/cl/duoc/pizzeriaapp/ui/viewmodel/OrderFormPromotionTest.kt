package cl.duoc.pizzeriaapp.ui.viewmodel

import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.service.TAX_RATE
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** La vista previa del pedido aplica las promociones del administrador con las mismas reglas que el pedido. */
class OrderFormPromotionTest {

    private val pepperoni = Pizza("Pepperoni", 10000.0, emptyMap())
    private val date = LocalDate.of(2026, 12, 10)
    private val promotion = Promotion(1, "Pepperoni", "", 20, 1, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), true)

    private fun presenter() = OrderFormPresenter().apply {
        onDateChanged(date.toString())
        onPromotionsChanged(listOf(promotion), mapOf(1L to pepperoni))
    }

    @Test
    fun `con promocion vigente el producto muestra su porcentaje`() {
        assertEquals(20, presenter().state.value.promotionPercentOf(pepperoni))
    }

    @Test
    fun `la vista previa descuenta la promocion del total`() {
        val presenter = presenter()
        presenter.onQuantityChanged("2")
        presenter.addToCart(pepperoni, 2)
        val totals = presenter.state.value.totals!!
        assertEquals(4000.0, totals.campaignDiscount, 0.001)
        assertEquals(16000.0 * (1 + TAX_RATE), totals.total, 0.001)
    }

    @Test
    fun `una fecha fuera de la vigencia no aplica la promocion`() {
        val presenter = presenter()
        presenter.addToCart(pepperoni, 1)
        presenter.onDateChanged("2027-02-01")
        assertNull(presenter.state.value.promotionPercentOf(pepperoni))
        assertEquals(0.0, presenter.state.value.totals!!.campaignDiscount, 0.0)
    }

    @Test
    fun `sin promociones la vista previa no cambia`() {
        val presenter = OrderFormPresenter().apply { onDateChanged(date.toString()) }
        presenter.addToCart(pepperoni, 1)
        assertEquals(0.0, presenter.state.value.totals!!.campaignDiscount, 0.0)
    }
}
