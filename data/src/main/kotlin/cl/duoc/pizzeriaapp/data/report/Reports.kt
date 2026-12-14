package cl.duoc.pizzeriaapp.data.report

import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.service.NO_EMAIL_LABEL
import cl.duoc.pizzeriaapp.data.service.NO_PROMOTIONAL_PRODUCTS_MESSAGE
import cl.duoc.pizzeriaapp.data.service.OUTSIDE_PROMOTION_LABEL
import cl.duoc.pizzeriaapp.data.service.PROMOTIONAL_MENU_LABEL
import cl.duoc.pizzeriaapp.data.service.TAX_RATE
import cl.duoc.pizzeriaapp.data.service.WITHIN_PROMOTION_LABEL
import cl.duoc.pizzeriaapp.data.service.findPromotionalProducts
import cl.duoc.pizzeriaapp.data.service.ingredientLabel
import cl.duoc.pizzeriaapp.data.service.isWithinPromotionPeriod
import cl.duoc.pizzeriaapp.data.service.promotionDescription
import cl.duoc.pizzeriaapp.data.service.restock
import cl.duoc.pizzeriaapp.utils.format.formatAmount
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.result.runOperation
import cl.duoc.pizzeriaapp.utils.validation.DEFAULT_EMAIL
import java.time.LocalDate

// Reportes de la pizzería como datos: cada línea tiene el mismo texto que mostraba la consola.

private const val SEPARATOR = "------------------------------"

/**
 * Sección de un reporte: [title] es el texto que en consola iba entre separadores
 * y [lines] son las líneas tal como se mostraban, con su sangría.
 */
data class ReportSection(val title: String, val lines: List<String>)

/** Inventario con las etiquetas de los ingredientes en español. */
fun buildInventory(inventory: Map<String, Int>): ReportSection =
    ReportSection(
        "Inventario",
        inventory.map { (ingredient, quantity) -> "  ${ingredientLabel(ingredient)}: $quantity" }
    )

/** Menú numerado usando describeProduct(), con la marca de los productos promocionables. */
fun buildMenu(menu: List<Product>): ReportSection {
    val lines = mutableListOf<String>()
    for ((index, product) in menu.withIndex()) {
        val promotion = promotionDescription(product)?.let { " - $PROMOTIONAL_MENU_LABEL: $it" } ?: ""
        lines += "  ${index + 1}. ${product.describeProduct()}$promotion"
    }
    return ReportSection("Menú", lines)
}

/** Productos promocionables, sin repetir por nombre, o el aviso de que no hay ninguno. */
fun buildPromotionalProducts(products: List<Product>): List<String> {
    val promotional = findPromotionalProducts(products).distinctBy { it.name }
    if (promotional.isEmpty()) {
        return listOf(NO_PROMOTIONAL_PRODUCTS_MESSAGE)
    }
    return listOf("Productos promocionables del pedido:") +
        promotional.map { "  ${it.name}: ${promotionDescription(it)}" }
}

/** Demuestra el error controlado del inventario al intentar reabastecer una cantidad no válida. */
fun buildInventoryErrorDemo(inventory: MutableMap<String, Int>): ReportSection {
    val line = when (val result = runOperation { restock(inventory, "cheese", -5) }) {
        is OperationResult.Success -> "Reabastecimiento registrado."
        is OperationResult.Failure -> "Error: ${result.message}"
    }
    return ReportSection("Demostración de error controlado de inventario", listOf(line))
}

/** Ingredientes faltantes de un pedido rechazado y los pasos para reabastecer. */
fun buildRejectedOrder(missing: Map<String, Int>): ReportSection {
    val missingIngredients: Set<String> = missing.keys
    val lines = mutableListOf<String>()
    for (ingredient in missingIngredients) {
        lines += "  ${ingredientLabel(ingredient)}: faltan ${missing[ingredient]} unidades"
    }
    lines += "Pasos para reabastecer:"
    lines += "  1) Solicitar al proveedor la cantidad faltante de: " +
        missingIngredients.joinToString(", ") { ingredientLabel(it) }
    lines += "  2) Registrar el ingreso en el inventario."
    lines += "  3) Reintentar el pedido."
    return ReportSection("Pedido rechazado: no hay ingredientes suficientes.", lines)
}

/**
 * Notificación para el cliente, solo si tiene un correo real: sin correo o con [DEFAULT_EMAIL]
 * retorna null.
 */
fun buildNotification(order: Order): String? =
    order.customer.email?.takeIf { it != DEFAULT_EMAIL }?.let {
        "Notificación enviada a $it: tu pedido #${order.id} está ${order.status.label}"
    }

/** Agrupa las pizzas por nombre, por ejemplo "Pepperoni x4". */
fun describePizzas(order: Order): String =
    order.products.groupBy { it.name }.entries.joinToString(", ") { (name, items) -> "$name x${items.size}" }

/** Indica si la fecha está dentro o fuera del periodo de promoción. */
fun promotionPeriodLabel(date: LocalDate): String =
    if (isWithinPromotionPeriod(date)) WITHIN_PROMOTION_LABEL else OUTSIDE_PROMOTION_LABEL

/** Subtotal, descuentos, IVA y total de un pedido. */
fun buildOrderTotals(order: Order): List<String> = listOf(
    "  Subtotal: ${formatAmount(order.calculateSubtotal())}",
    "  Descuento por cantidad: ${formatAmount(order.calculateQuantityDiscount())}",
    "  Descuento promoción: ${formatAmount(order.calculatePromotionDiscount())}",
    "  IVA (${(TAX_RATE * 100).toInt()}%): ${formatAmount(order.calculateTax())}",
    "  Total: ${formatAmount(order.calculateTotal())}"
)

/** Resumen de un pedido: cliente, productos, totales, estado, repartidor y notas. */
fun buildOrderSummary(order: Order): ReportSection {
    val lines = mutableListOf<String>()
    lines += "Fecha: ${order.date} (${promotionPeriodLabel(order.date)})"
    lines += SEPARATOR
    lines += "Cliente"
    lines += "  Nombre: ${order.customer.name}"
    lines += "  Dirección: ${order.customer.address}"
    lines += "  Teléfono: ${order.customer.phone}"
    lines += "  Correo: ${order.customer.email ?: NO_EMAIL_LABEL}"
    lines += SEPARATOR
    lines += "Productos"
    for ((name, items) in order.products.groupBy { it.name }) {
        lines += "  $name - ${formatAmount(items.first().price)} x ${items.size}"
    }
    lines += SEPARATOR
    lines += "Totales"
    lines += buildOrderTotals(order)
    lines += SEPARATOR
    lines += "Estado: ${order.status.label}"
    lines += "Repartidor: ${order.deliveryPerson?.name ?: "Sin asignar"}"
    lines += "Notas: ${order.notes ?: "Sin notas"}"
    return ReportSection("RESUMEN DEL PEDIDO #${order.id}", lines)
}

/** Reporte del día con los pedidos pendientes y completados. */
fun buildDailyReport(orders: Array<Order>): ReportSection {
    val lines = mutableListOf<String>()
    for (order in orders) {
        val (customer, _, total) = order
        lines += "Pedido #${order.id} | Cliente: ${customer.name} | Pizzas: ${describePizzas(order)} " +
            "| Total: ${formatAmount(total)} | Estado: ${order.status.label}"
    }
    val pendingOrders = orders.filter { it.status == OrderStatus.IN_PREPARATION }
    val completedOrders = orders.filter { it.status == OrderStatus.READY || it.status == OrderStatus.ON_THE_WAY || it.status == OrderStatus.DELIVERED }
    lines += SEPARATOR
    lines += "Pendientes (${pendingOrders.size}): " + pendingOrders.joinToString(", ") { "#${it.id}" }
    lines += "Completados (${completedOrders.size}): " + completedOrders.joinToString(", ") { "#${it.id}" }
    return ReportSection("REPORTE DE PEDIDOS DEL DÍA", lines)
}
