package cl.duoc.pizzeriaapp.ui.view.concepts

import cl.duoc.pizzeriaapp.data.report.ReportSection
import cl.duoc.pizzeriaapp.data.report.buildIntegratedSummary
import cl.duoc.pizzeriaapp.data.report.buildOrderSummary
import cl.duoc.pizzeriaapp.data.sample.createDeliveryPeople
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.data.sample.createPreloadedOrders
import cl.duoc.pizzeriaapp.data.sample.createSampleCustomer
import cl.duoc.pizzeriaapp.data.sample.createSampleOrder
import cl.duoc.pizzeriaapp.data.service.CustomerRegistry
import cl.duoc.pizzeriaapp.data.service.acceptOrder
import cl.duoc.pizzeriaapp.ui.components.MenuItem
import cl.duoc.pizzeriaapp.ui.components.toMenuItem

/** Todo lo que muestra la pantalla de inicio, calculado por el dominio. */
data class HomeContent(
    val menu: List<MenuItem>,
    val orderSummaries: List<ReportSection>,
    val integratedSummary: List<ReportSection>
)

/**
 * Arma el contenido de la pantalla con los datos de ejemplo, en el mismo orden que el flujo de la consola:
 * pedidos precargados, pedido de ejemplo aceptado, resumen de cada pedido y resumen integrado.
 * Consume ids de OrderIdGenerator, por lo que debe llamarse una sola vez (ver [cl.duoc.pizzeriaapp.ui.viewmodel.ConceptsViewModel]).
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
