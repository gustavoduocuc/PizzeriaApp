package cl.duoc.pizzeriaapp.ui.home

import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.report.ReportSection
import cl.duoc.pizzeriaapp.data.report.buildIntegratedSummary
import cl.duoc.pizzeriaapp.data.report.buildOrderSummary
import cl.duoc.pizzeriaapp.data.repository.ProductListing
import cl.duoc.pizzeriaapp.data.sample.createDeliveryPeople
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.data.sample.createPreloadedOrders
import cl.duoc.pizzeriaapp.data.sample.createSampleCustomer
import cl.duoc.pizzeriaapp.data.sample.createSampleOrder
import cl.duoc.pizzeriaapp.data.service.CustomerRegistry
import cl.duoc.pizzeriaapp.data.service.acceptOrder
import cl.duoc.pizzeriaapp.data.service.promotionDescription
import cl.duoc.pizzeriaapp.utils.format.formatAmount

/** Producto del menú listo para mostrar: [promotion] es la descripción de la promoción, o null si no tiene. */
data class MenuItem(val name: String, val category: String, val price: String, val promotion: String?)

/** Todo lo que muestra la pantalla de inicio, calculado por el dominio. */
data class HomeContent(
    val menu: List<MenuItem>,
    val orderSummaries: List<ReportSection>,
    val integratedSummary: List<ReportSection>
)

/** Convierte un producto del listado del Model (que ya trae la marca de promocionable) en un ítem del menú. */
internal fun ProductListing.toMenuItem(): MenuItem =
    MenuItem(product.name, product.category.label, formatAmount(product.price), promotionDescription)

/** Convierte un producto del dominio en un ítem del menú; la promoción se detecta por su anotación. */
internal fun Product.toMenuItem(): MenuItem =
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
