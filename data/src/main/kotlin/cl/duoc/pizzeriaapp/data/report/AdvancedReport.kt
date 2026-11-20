package cl.duoc.pizzeriaapp.data.report

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.sample.createCombinationDemoOrder
import cl.duoc.pizzeriaapp.data.sample.createDateExamples
import cl.duoc.pizzeriaapp.data.sample.createDifferentDateDemoOrder
import cl.duoc.pizzeriaapp.data.sample.createEmailExamples
import cl.duoc.pizzeriaapp.data.sample.createEqualityDemoCustomers
import cl.duoc.pizzeriaapp.data.sample.createEqualityDemoProducts
import cl.duoc.pizzeriaapp.data.sample.createPhoneExamples
import cl.duoc.pizzeriaapp.data.sample.createQuantityExamples
import cl.duoc.pizzeriaapp.data.service.CLASS_STRUCTURE_HEADER
import cl.duoc.pizzeriaapp.data.service.COMBINED_ORDERS_HEADER
import cl.duoc.pizzeriaapp.data.service.CustomerRegistry
import cl.duoc.pizzeriaapp.data.service.DESTRUCTURING_HEADER
import cl.duoc.pizzeriaapp.data.service.EQUALITY_HEADER
import cl.duoc.pizzeriaapp.data.service.INPUT_VALIDATIONS_HEADER
import cl.duoc.pizzeriaapp.data.service.INTEGRATED_SUMMARY_TITLE
import cl.duoc.pizzeriaapp.data.service.NO_EMAIL_LABEL
import cl.duoc.pizzeriaapp.data.service.NO_ORDER_REGISTERED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NO_PROMOTIONAL_PRODUCTS_MESSAGE
import cl.duoc.pizzeriaapp.data.service.PROMOTIONAL_PRODUCTS_HEADER
import cl.duoc.pizzeriaapp.data.service.PROMOTION_PERIOD
import cl.duoc.pizzeriaapp.data.service.ProductCatalog
import cl.duoc.pizzeriaapp.data.service.combineOrders
import cl.duoc.pizzeriaapp.data.service.describeDomainClassStructures
import cl.duoc.pizzeriaapp.data.service.findPromotionalProducts
import cl.duoc.pizzeriaapp.data.service.promotionDescription
import cl.duoc.pizzeriaapp.utils.format.formatAmount
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.INVALID_LABEL
import cl.duoc.pizzeriaapp.utils.validation.QUANTITY_RANGE
import cl.duoc.pizzeriaapp.utils.validation.VALID_LABEL
import cl.duoc.pizzeriaapp.utils.validation.formatPhone
import cl.duoc.pizzeriaapp.utils.validation.isValidEmail
import cl.duoc.pizzeriaapp.utils.validation.isValidQuantity
import java.time.LocalDate

// Resumen integrado: demuestra que las funcionalidades trabajan en conjunto.

/** Id, cliente y productos de un pedido en una línea. */
private fun describeOrderDetail(title: String, order: Order): String =
    "$title (#${order.id}, ${order.customer.name}): ${describePizzas(order)}"

/** Línea de error de una combinación rechazada. */
private fun describeCombinationError(result: OperationResult<Order>): String? =
    (result as? OperationResult.Failure)?.let { "Error: ${it.message}" }

/**
 * Sección 1: combina el primer pedido precargado en preparación con un pedido de demostración del mismo cliente
 * y fecha, y luego intenta combinarlo con el pedido de otro cliente y con uno de otra fecha.
 * Retorna la sección y el pedido combinado, o null si no se pudo combinar.
 */
private fun buildCombinedOrdersSection(menu: List<Product>, preloadedOrders: List<Order>): Pair<ReportSection, Order?> {
    val lines = mutableListOf<String>()
    val baseOrder = preloadedOrders.firstOrNull { it.status == OrderStatus.IN_PREPARATION }
    if (baseOrder == null) {
        lines += "No hay un pedido precargado en preparación para combinar."
        return ReportSection(COMBINED_ORDERS_HEADER, lines) to null
    }
    val otherCustomerOrder = preloadedOrders.firstOrNull { it.customer != baseOrder.customer }
    val demoOrder = createCombinationDemoOrder(menu)
    lines += describeOrderDetail("Pedido precargado", baseOrder)
    lines += describeOrderDetail("Pedido de demostración", demoOrder)
    val result = combineOrders(baseOrder, demoOrder)
    val combined = (result as? OperationResult.Success)?.value
    if (combined != null) {
        lines += "Pedido combinado (#${combined.id}, ${combined.customer.name}): ${describePizzas(combined)}"
        lines += buildOrderTotals(combined)
    }
    describeCombinationError(result)?.let { lines += it }
    if (otherCustomerOrder != null) {
        lines += "Intento con clientes distintos (#${baseOrder.id} + #${otherCustomerOrder.id}, " +
            "${otherCustomerOrder.customer.name}):"
        describeCombinationError(combineOrders(baseOrder, otherCustomerOrder))?.let { lines += it }
    }
    val differentDateOrder = createDifferentDateDemoOrder(menu)
    lines += "Intento con fechas distintas (#${baseOrder.id} ${baseOrder.date} + " +
        "#${differentDateOrder.id} ${differentDateOrder.date}):"
    describeCombinationError(combineOrders(baseOrder, differentDateOrder))?.let { lines += it }
    return ReportSection(COMBINED_ORDERS_HEADER, lines) to combined
}

/** Sección 2: desestructuración del cliente registrado y del pedido combinado. */
private fun buildDestructuringSection(customer: Customer, combinedOrder: Order?): ReportSection {
    val lines = mutableListOf<String>()
    val (name, email, phone) = customer
    lines += "Cliente registrado:"
    lines += "  Nombre: $name"
    lines += "  Correo: ${email ?: NO_EMAIL_LABEL}"
    lines += "  Teléfono: $phone"
    if (combinedOrder == null) {
        lines += "No hay pedido combinado para desestructurar."
        return ReportSection(DESTRUCTURING_HEADER, lines)
    }
    val (orderCustomer, orderProducts, orderTotal) = combinedOrder
    lines += "Pedido combinado:"
    lines += "  Cliente: ${orderCustomer.name}"
    lines += "  Productos: ${orderProducts.size}"
    lines += "  Total: ${formatAmount(orderTotal)}"
    return ReportSection(DESTRUCTURING_HEADER, lines)
}

/** Sección 3: productos promocionables del menú y promoción recibida por el pedido ingresado. */
private fun buildPromotionalSection(menu: List<Product>, newOrder: Order?, orderDate: LocalDate): ReportSection {
    val lines = mutableListOf<String>()
    lines += "Detectados en el menú por la anotación:"
    for (product in findPromotionalProducts(menu)) {
        lines += "  ${product.name}: ${promotionDescription(product)}"
    }
    lines += "Periodo de promoción: ${PROMOTION_PERIOD.start} a ${PROMOTION_PERIOD.endInclusive}"
    lines += "Fecha del pedido ingresado: $orderDate (${promotionPeriodLabel(orderDate)})"
    if (newOrder == null) {
        lines += NO_ORDER_REGISTERED_MESSAGE
        return ReportSection(PROMOTIONAL_PRODUCTS_HEADER, lines)
    }
    lines += "Descuento promoción aplicado: ${formatAmount(newOrder.calculatePromotionDiscount())}"
    if (findPromotionalProducts(newOrder.products).isEmpty()) {
        lines += NO_PROMOTIONAL_PRODUCTS_MESSAGE
    }
    return ReportSection(PROMOTIONAL_PRODUCTS_HEADER, lines)
}

/** Sección 4: estructura de las clases principales del dominio, separadas por una línea vacía. */
private fun buildClassStructureSection(): ReportSection {
    val lines = describeDomainClassStructures()
        .flatMapIndexed { index, structure -> (if (index > 0) listOf("") else emptyList()) + structure.lines() }
    return ReportSection(CLASS_STRUCTURE_HEADER, lines)
}

/** Igualdad de productos con == y ===, y el intento de agregar un duplicado a un catálogo. */
private fun buildProductEquality(menu: List<Product>): List<String> {
    val (pizza, featuredPizza, extraIngredient) = createEqualityDemoProducts()
    val sameReference = pizza
    val catalog = ProductCatalog()
    menu.forEach { catalog.add(it) }
    val added = catalog.add(featuredPizza)
    return listOf(
        "Productos:",
        "  $pizza == $featuredPizza: ${pizza == featuredPizza}",
        "  $pizza == $extraIngredient: ${pizza == extraIngredient}",
        "  Instancias distintas con == verdadero: === da ${pizza === featuredPizza}",
        "  Misma referencia: === da ${pizza === sameReference}",
        "  Agregar $featuredPizza al catálogo: ${if (added) "agregado" else "rechazado"}"
    )
}

/** Igualdad de clientes y el intento de registrar un cliente duplicado. */
private fun buildCustomerEquality(customerRegistry: CustomerRegistry): List<String> {
    val (customer, sameCustomerOtherFormat, otherEmailCustomer) = createEqualityDemoCustomers()
    customerRegistry.register(sameCustomerOtherFormat)
    return listOf(
        "Clientes:",
        "  ${customer.name} (${customer.email}) == ${sameCustomerOtherFormat.name} " +
            "(${sameCustomerOtherFormat.email}): ${customer == sameCustomerOtherFormat}",
        "  ${customer.name} (${customer.email}) == ${otherEmailCustomer.name} " +
            "(${otherEmailCustomer.email}): ${customer == otherEmailCustomer}",
        "  Clientes únicos registrados: ${customerRegistry.all.size}"
    )
}

/** Sección 5: igualdad de productos y clientes. */
private fun buildEqualitySection(menu: List<Product>, customerRegistry: CustomerRegistry): ReportSection =
    ReportSection(EQUALITY_HEADER, buildProductEquality(menu) + buildCustomerEquality(customerRegistry))

/** Sección 6: las 4 validaciones sobre ejemplos fijos válidos e inválidos. */
private fun buildInputValidationSection(): ReportSection {
    val lines = mutableListOf<String>()
    for (phone in createPhoneExamples()) {
        val formatted = formatPhone(phone)
        lines += "  Teléfono \"$phone\" -> ${if (formatted != null) "$VALID_LABEL: $formatted" else INVALID_LABEL}"
    }
    for (email in createEmailExamples()) {
        lines += "  Correo \"$email\" -> ${if (isValidEmail(email)) VALID_LABEL else INVALID_LABEL}"
    }
    for (quantity in createQuantityExamples()) {
        val result = if (isValidQuantity(quantity)) {
            "válida"
        } else {
            "inválida (rango ${QUANTITY_RANGE.first} a ${QUANTITY_RANGE.last})"
        }
        lines += "  Cantidad $quantity -> $result"
    }
    for (date in createDateExamples()) {
        lines += "  Fecha $date -> ${promotionPeriodLabel(date)}"
    }
    return ReportSection(INPUT_VALIDATIONS_HEADER, lines)
}

/**
 * Resumen integrado ([INTEGRATED_SUMMARY_TITLE]) en seis secciones, en orden: pedidos combinados,
 * desestructuración, promocionables, estructura de clases, igualdad y validaciones de entrada.
 * [newOrder] es null si el pedido ingresado no se registró.
 */
fun buildIntegratedSummary(
    menu: List<Product>,
    preloadedOrders: List<Order>,
    customerRegistry: CustomerRegistry,
    customer: Customer,
    newOrder: Order?,
    orderDate: LocalDate
): List<ReportSection> {
    val (combinedSection, combinedOrder) = buildCombinedOrdersSection(menu, preloadedOrders)
    return listOf(
        combinedSection,
        buildDestructuringSection(customer, combinedOrder),
        buildPromotionalSection(menu, newOrder, orderDate),
        buildClassStructureSection(),
        buildEqualitySection(menu, customerRegistry),
        buildInputValidationSection()
    )
}
