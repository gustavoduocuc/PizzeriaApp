package cl.duoc.pizzeriaapp.ui.home

import cl.duoc.pizzeriaapp.domain.model.Product
import cl.duoc.pizzeriaapp.domain.service.CustomerRegistry
import cl.duoc.pizzeriaapp.domain.service.ReportSection
import cl.duoc.pizzeriaapp.domain.service.acceptOrder
import cl.duoc.pizzeriaapp.domain.service.buildIntegratedSummary
import cl.duoc.pizzeriaapp.domain.service.buildOrderSummary
import cl.duoc.pizzeriaapp.domain.service.createDeliveryPeople
import cl.duoc.pizzeriaapp.domain.service.createInitialInventory
import cl.duoc.pizzeriaapp.domain.service.createMenu
import cl.duoc.pizzeriaapp.domain.service.createPreloadedOrders
import cl.duoc.pizzeriaapp.domain.service.createSampleCustomer
import cl.duoc.pizzeriaapp.domain.service.createSampleOrder
import cl.duoc.pizzeriaapp.domain.service.formatAmount
import cl.duoc.pizzeriaapp.domain.service.promotionDescription

/** Producto del menú listo para mostrar: [promotion] es la descripción de la promoción, o null si no tiene. */
data class MenuItem(val name: String, val category: String, val price: String, val promotion: String?)

/** Todo lo que muestra la pantalla de inicio, calculado por el dominio. */
data class HomeContent(
    val menu: List<MenuItem>,
    val orderSummaries: List<ReportSection>,
    val integratedSummary: List<ReportSection>
)

/** Convierte un producto del dominio en un ítem del menú. */
private fun Product.toMenuItem(): MenuItem =
    MenuItem(name, category.label, formatAmount(price), promotionDescription(this))

/**
 * Arma el contenido de la pantalla con los datos de ejemplo, en el mismo orden que el flujo de la consola:
 * pedidos precargados, pedido de ejemplo aceptado, resumen de cada pedido y resumen integrado.
 * Consume ids de OrderIdGenerator, por lo que debe llamarse una sola vez (ver [HomeViewModel]).
 */
fun buildHomeContent(): HomeContent {
    val inventory = createInitialInventory()
    val menu = createMenu()
    val deliveryPeople = createDeliveryPeople()
    val customerRegistry = CustomerRegistry()
    val preloadedOrders = createPreloadedOrders(menu, customerRegistry)
    val customer = customerRegistry.register(createSampleCustomer())
    val sampleOrder = createSampleOrder(menu, customer)
    acceptOrder(sampleOrder, inventory, deliveryPeople)
    val dailyOrders = preloadedOrders + sampleOrder
    return HomeContent(
        menu = menu.map { it.toMenuItem() },
        orderSummaries = dailyOrders.map(::buildOrderSummary),
        integratedSummary = buildIntegratedSummary(
            menu, preloadedOrders, customerRegistry, customer, sampleOrder, sampleOrder.date
        )
    )
}
