package cl.duoc.pizzeriaapp.data.report

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.sample.createCombinationDemoOrder
import cl.duoc.pizzeriaapp.data.sample.createDeliveryPeople
import cl.duoc.pizzeriaapp.data.sample.createDifferentDateDemoOrder
import cl.duoc.pizzeriaapp.data.sample.createEqualityDemoCustomers
import cl.duoc.pizzeriaapp.data.sample.createInitialInventory
import cl.duoc.pizzeriaapp.data.sample.createMenu
import cl.duoc.pizzeriaapp.data.sample.createPreloadedOrders
import cl.duoc.pizzeriaapp.data.sample.createSampleCustomer
import cl.duoc.pizzeriaapp.data.sample.createSampleOrder
import cl.duoc.pizzeriaapp.data.service.CLASS_STRUCTURE_HEADER
import cl.duoc.pizzeriaapp.data.service.COMBINED_ORDERS_HEADER
import cl.duoc.pizzeriaapp.data.service.CustomerRegistry
import cl.duoc.pizzeriaapp.data.service.DESTRUCTURING_HEADER
import cl.duoc.pizzeriaapp.data.service.EQUALITY_HEADER
import cl.duoc.pizzeriaapp.data.service.INPUT_VALIDATIONS_HEADER
import cl.duoc.pizzeriaapp.data.service.OrderIdGenerator
import cl.duoc.pizzeriaapp.data.service.PROMOTIONAL_PRODUCTS_HEADER
import cl.duoc.pizzeriaapp.data.service.acceptOrder
import cl.duoc.pizzeriaapp.utils.validation.formatPhone
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Pruebas de los reportes como datos, con el mismo texto que la consola del legado. */
class ReportsTest {

    private val menu = createMenu()

    @Before
    fun resetIds() = OrderIdGenerator.reset()

    /** Pedido de ejemplo (#4, tras los precargados) aceptado con el inventario y los repartidores de ejemplo. */
    private fun acceptedSampleOrder(): Order {
        createPreloadedOrders(menu, CustomerRegistry())
        val order = createSampleOrder(menu, createSampleCustomer())
        acceptOrder(order, createInitialInventory(), createDeliveryPeople())
        return order
    }

    @Test
    fun `el inventario usa etiquetas en español`() {
        val section = buildInventory(createInitialInventory())
        assertEquals("Inventario", section.title)
        assertEquals(listOf("  masa: 20", "  salsa: 20", "  queso: 20", "  pepperoni: 10", "  verduras: 10"), section.lines)
    }

    @Test
    fun `el menú marca los productos promocionables`() {
        val lines = buildMenu(menu).lines
        assertEquals(6, lines.size)
        assertEquals(
            "  1. Pepperoni [Pizza] - $8990.00 (ingredientes: masa x1, salsa x1, queso x2, pepperoni x2)",
            lines[0]
        )
        assertEquals(
            "  2. Cuatro Quesos [Pizza] - $9990.00 (ingredientes: masa x1, salsa x1, queso x4) " +
                "- Promocionable: Pizza destacada del mes",
            lines[1]
        )
        assertEquals("  5. Bebida 1.5L [Bebida] - $2490.00 (ingredientes: sin ingredientes)", lines[4])
    }

    @Test
    fun `el resumen del pedido de ejemplo coincide con la consola`() {
        val section = buildOrderSummary(acceptedSampleOrder())
        assertEquals("RESUMEN DEL PEDIDO #4", section.title)
        assertEquals(
            listOf(
                "Fecha: 2026-11-10 (dentro del periodo de promoción)",
                "------------------------------",
                "Cliente",
                "  Nombre: Ana Pérez",
                "  Dirección: Av. Siempre Viva 742",
                "  Teléfono: +56 (912) 345-6789",
                "  Correo: ana@mail.com",
                "------------------------------",
                "Productos",
                "  Cuatro Quesos - $9990.00 x 4",
                "------------------------------",
                "Totales",
                "  Subtotal: $39960.00",
                "  Descuento por cantidad: $3996.00",
                "  Descuento promoción: $5994.00",
                "  IVA (19%): $5694.30",
                "  Total: $35664.30",
                "------------------------------",
                "Estado: En camino",
                "Repartidor: Matías",
                "Notas: Sin cebolla"
            ),
            section.lines
        )
    }

    @Test
    fun `un pedido sin repartidor ni notas usa los textos por defecto`() {
        val lines = buildOrderSummary(createPreloadedOrders(menu, CustomerRegistry())[0]).lines
        assertTrue("Repartidor: Sin asignar" in lines)
        assertTrue("Notas: Sin notas" in lines)
    }

    @Test
    fun `el reporte del día separa pendientes y completados`() {
        val sample = acceptedSampleOrder()
        OrderIdGenerator.reset()
        val preloaded = createPreloadedOrders(menu, CustomerRegistry())
        val section = buildDailyReport((preloaded + sample).toTypedArray())
        assertEquals("REPORTE DE PEDIDOS DEL DÍA", section.title)
        assertEquals(
            "Pedido #1 | Cliente: Luis Rojas | Pizzas: Pepperoni x2 | Total: $21396.20 | Estado: En preparación",
            section.lines[0]
        )
        assertEquals("Pendientes (1): #1", section.lines[section.lines.size - 2])
        assertEquals("Completados (3): #2, #3, #4", section.lines.last())
    }

    @Test
    fun `el pedido rechazado lista faltantes y pasos`() {
        val section = buildRejectedOrder(mapOf("cheese" to 2, "pepperoni" to 12))
        assertEquals("Pedido rechazado: no hay ingredientes suficientes.", section.title)
        assertEquals(
            listOf(
                "  queso: faltan 2 unidades",
                "  pepperoni: faltan 12 unidades",
                "Pasos para reabastecer:",
                "  1) Solicitar al proveedor la cantidad faltante de: queso, pepperoni",
                "  2) Registrar el ingreso en el inventario.",
                "  3) Reintentar el pedido."
            ),
            section.lines
        )
    }

    @Test
    fun `la demostración de inventario muestra el error controlado`() {
        val inventory = createInitialInventory()
        assertEquals(
            listOf("Error: La cantidad a reabastecer debe ser mayor que 0"),
            buildInventoryErrorDemo(inventory).lines
        )
        assertEquals(createInitialInventory(), inventory)
    }

    @Test
    fun `la notificación solo se genera con un correo real`() {
        val order = acceptedSampleOrder()
        assertEquals("Notificación enviada a ana@mail.com: tu pedido #4 está En camino", buildNotification(order))
        val marta = createPreloadedOrders(menu, CustomerRegistry())[1]
        val sinCorreo = Customer("Sin Correo", "+56 (900) 000-0000", null, "Calle Sin Número")
        assertEquals(null, buildNotification(Order(9, sinCorreo, marta.products, null, marta.date)))
    }

    @Test
    fun `el resumen integrado tiene seis secciones en orden`() {
        val sections = integratedSummary()
        assertEquals(
            listOf(
                COMBINED_ORDERS_HEADER, DESTRUCTURING_HEADER, PROMOTIONAL_PRODUCTS_HEADER,
                CLASS_STRUCTURE_HEADER, EQUALITY_HEADER, INPUT_VALIDATIONS_HEADER
            ),
            sections.map { it.title }
        )
    }

    @Test
    fun `la sección de pedidos combinados coincide con la consola`() {
        assertEquals(
            listOf(
                "Pedido precargado (#1, Luis Rojas): Pepperoni x2",
                "Pedido de demostración (#5, Luis Rojas): Vegetariana x2",
                "Pedido combinado (#6, Luis Rojas): Pepperoni x2, Vegetariana x2",
                "  Subtotal: $34960.00",
                "  Descuento por cantidad: $3496.00",
                "  Descuento promoción: $0.00",
                "  IVA (19%): $5978.16",
                "  Total: $37442.16",
                "Intento con clientes distintos (#1 + #2, Marta Silva):",
                "Error: Solo se pueden combinar pedidos del mismo cliente",
                "Intento con fechas distintas (#1 2026-11-05 + #7 2026-12-05):",
                "Error: Solo se pueden combinar pedidos de la misma fecha"
            ),
            integratedSummary()[0].lines
        )
    }

    @Test
    fun `las secciones de desestructuración, igualdad y validaciones usan los datos de ejemplo`() {
        val sections = integratedSummary()
        assertTrue("  Nombre: Ana Pérez" in sections[1].lines)
        assertTrue("  Total: $37442.16" in sections[1].lines)
        assertTrue("Descuento promoción aplicado: $5994.00" in sections[2].lines)
        assertTrue(sections[3].lines.containsAll(listOf("Clase: Order", "Clase: Product", "Clase: Customer")))
        assertTrue("  Agregar pepperoni (Pizza) al catálogo: rechazado" in sections[4].lines)
        assertTrue("  Clientes únicos registrados: 4" in sections[4].lines)
        assertTrue("  Cantidad 0 -> inválida (rango 1 a 100)" in sections[5].lines)
    }

    @Test
    fun `la sección de validaciones evalúa los seis teléfonos de ejemplo`() {
        assertEquals(
            listOf(
                "  Teléfono \"+52 555 123 4567\" -> válido: +52 (555) 123-4567",
                "  Teléfono \"525551234567\" -> válido: +52 (555) 123-4567",
                "  Teléfono \"+56 (944) 444-4444\" -> válido: +56 (944) 444-4444",
                "  Teléfono \"930815676\" -> inválido",
                "  Teléfono \"12345\" -> inválido",
                "  Teléfono \"+52 555 123 456\" -> inválido"
            ),
            integratedSummary()[5].lines.filter { it.startsWith("  Teléfono") }
        )
    }

    @Test
    fun `los teléfonos de los datos de ejemplo ya están formateados`() {
        val registry = CustomerRegistry()
        val preloaded = createPreloadedOrders(menu, registry)
        val phones = registry.all.map { it.phone } +
            createDeliveryPeople().map { it.phone } +
            preloaded.mapNotNull { it.deliveryPerson?.phone } +
            createSampleCustomer().phone +
            createCombinationDemoOrder(menu).customer.phone +
            createDifferentDateDemoOrder(menu).customer.phone +
            createEqualityDemoCustomers().map { it.phone }
        for (phone in phones) {
            assertEquals(phone, formatPhone(phone))
        }
    }

    @Test
    fun `generar los reportes no escribe en la salida estándar`() {
        val original = System.out
        val captured = ByteArrayOutputStream()
        System.setOut(PrintStream(captured))
        try {
            val inventory = createInitialInventory()
            buildInventory(inventory)
            buildMenu(menu)
            buildOrderSummary(acceptedSampleOrder())
            buildDailyReport(createPreloadedOrders(menu, CustomerRegistry()).toTypedArray())
            buildRejectedOrder(mapOf("cheese" to 2))
            buildInventoryErrorDemo(inventory)
            integratedSummary()
        } finally {
            System.setOut(original)
        }
        assertEquals("", captured.toString())
    }

    /** Resumen integrado con los datos de ejemplo, como lo arma la aplicación. */
    private fun integratedSummary(): List<ReportSection> {
        val registry = CustomerRegistry()
        val preloaded = createPreloadedOrders(menu, registry)
        val customer = registry.register(createSampleCustomer())
        val newOrder = createSampleOrder(menu, customer)
        acceptOrder(newOrder, createInitialInventory(), createDeliveryPeople())
        return buildIntegratedSummary(menu, preloaded, registry, customer, newOrder, newOrder.date)
    }
}
