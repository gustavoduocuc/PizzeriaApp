package cl.duoc.pizzeriaapp.data.sample

import cl.duoc.pizzeriaapp.data.model.Beverage
import cl.duoc.pizzeriaapp.data.model.Combo
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.DeliveryPerson
import cl.duoc.pizzeriaapp.data.model.ExtraIngredient
import cl.duoc.pizzeriaapp.data.model.FeaturedPizza
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.service.CustomerRegistry
import cl.duoc.pizzeriaapp.data.service.OrderIdGenerator
import cl.duoc.pizzeriaapp.data.service.ProductCatalog
import cl.duoc.pizzeriaapp.data.service.SAMPLE_ORDER_QUANTITY
import java.time.LocalDate

// Datos fijos de la pizzería

/** Inventario inicial: ingrediente -> unidades disponibles. */
fun createInitialInventory(): MutableMap<String, Int> = mutableMapOf(
    "dough" to 20,
    "sauce" to 20,
    "cheese" to 20,
    "pepperoni" to 10,
    "vegetables" to 10
)

/** Menú de productos con los ingredientes que consume cada uno, cargado sin duplicados. */
fun createMenu(): List<Product> {
    val catalog = ProductCatalog()
    catalog.add(Pizza("Pepperoni", 8990.0, mapOf("dough" to 1, "sauce" to 1, "cheese" to 2, "pepperoni" to 2)))
    catalog.add(FeaturedPizza("Cuatro Quesos", 9990.0, mapOf("dough" to 1, "sauce" to 1, "cheese" to 4)))
    catalog.add(Pizza("Vegetariana", 8490.0, mapOf("dough" to 1, "sauce" to 1, "cheese" to 1, "vegetables" to 3)))
    catalog.add(Combo("Combo Familiar", 19990.0, mapOf("dough" to 2, "sauce" to 2, "cheese" to 4, "pepperoni" to 4)))
    catalog.add(Beverage("Bebida 1.5L", 2490.0))
    catalog.add(ExtraIngredient("Pepperoni extra", 1500.0, mapOf("pepperoni" to 1)))
    return catalog.all.toList()
}

/** Repartidores con distintas distancias y disponibilidad. */
fun createDeliveryPeople(): List<DeliveryPerson> = listOf(
    DeliveryPerson("Carlos", "+56 (911) 111-1111", null, 5.0, true),
    DeliveryPerson("Valentina", "+56 (922) 222-2222", null, 2.0, false),
    DeliveryPerson("Matías", "+56 (933) 333-3333", null, 3.0, true)
)

/**
 * Tres pedidos del día ya registrados, con estados distintos y ids de [OrderIdGenerator];
 * sus clientes pasan por [customerRegistry]. El pedido en camino lo lleva Valentina, tomada de
 * [deliveryPeople] (la lista de repartidores del almacén, que ya la tiene no disponible).
 */
fun createPreloadedOrders(
    menu: List<Product>,
    customerRegistry: CustomerRegistry,
    deliveryPeople: List<DeliveryPerson> = createDeliveryPeople()
): List<Order> {
    val inPreparation = Order(
        OrderIdGenerator.nextId(), customerRegistry.register(Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100")),
        listOf(menu[0], menu[0]), null, LocalDate.of(2026, 11, 5)
    )
    val ready = Order(
        OrderIdGenerator.nextId(), customerRegistry.register(Customer("Marta Silva", "+56 (955) 555-5555", "marta@mail.com", "Calle Norte 25")),
        listOf(menu[1]), "Sin cebolla", LocalDate.of(2026, 10, 20)
    )
    ready.changeStatus(OrderStatus.READY)
    val onTheWay = Order(
        OrderIdGenerator.nextId(), customerRegistry.register(Customer("Pedro Soto", "+56 (966) 666-6666", "pedro@mail.com", "Pasaje Sur 7")),
        listOf(menu[2], menu[2], menu[0]), null, LocalDate.of(2026, 11, 20)
    )
    onTheWay.deliveryPerson = deliveryPeople.first { it.name == "Valentina" }
    onTheWay.changeStatus(OrderStatus.READY)
    onTheWay.changeStatus(OrderStatus.ON_THE_WAY)
    return listOf(inPreparation, ready, onTheWay)
}

/**
 * Pedido de demostración de Luis Rojas con 2 Vegetariana, en preparación y con la misma fecha que su pedido
 * precargado (2026-11-05), para combinarlo con él.
 * El cliente es una instancia nueva (no pasa por el registro): es igual al del pedido precargado por nombre y correo.
 */
fun createCombinationDemoOrder(menu: List<Product>): Order = Order(
    OrderIdGenerator.nextId(), Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100"),
    listOf(menu[2], menu[2]), null, LocalDate.of(2026, 11, 5)
)

/**
 * Pedido de demostración de Luis Rojas con 2 Vegetariana y fecha 2026-12-05, distinta de la de su pedido
 * precargado, para mostrar que no se pueden combinar pedidos de fechas distintas.
 */
fun createDifferentDateDemoOrder(menu: List<Product>): Order = Order(
    OrderIdGenerator.nextId(), Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100"),
    listOf(menu[2], menu[2]), null, LocalDate.of(2026, 12, 5)
)

/** Cliente de ejemplo que reemplaza al que se registraba por consola. */
fun createSampleCustomer(): Customer =
    Customer("Ana Pérez", "+56 (912) 345-6789", "ana@mail.com", "Av. Siempre Viva 742")

/**
 * Pedido de ejemplo que reemplaza al que se ingresaba por consola: 4 Cuatro Quesos (producto 2 del menú)
 * de [customer], dentro del periodo de promoción y en preparación, listo para aceptarse. Su id viene de
 * [OrderIdGenerator]: es el #4 si se crea justo después de los pedidos precargados.
 */
fun createSampleOrder(menu: List<Product>, customer: Customer): Order = Order(
    OrderIdGenerator.nextId(), customer, List(SAMPLE_ORDER_QUANTITY) { menu[1] }, "Sin cebolla", LocalDate.of(2026, 11, 10)
)

/** Productos para demostrar la igualdad: pizza, pizza destacada con el mismo nombre e ingrediente adicional. */
fun createEqualityDemoProducts(): List<Product> = listOf(
    Pizza("Pepperoni", 8990.0, mapOf("dough" to 1, "sauce" to 1, "cheese" to 2, "pepperoni" to 2)),
    FeaturedPizza("pepperoni", 10990.0, mapOf("dough" to 1, "sauce" to 1, "cheese" to 2, "pepperoni" to 2)),
    ExtraIngredient("Pepperoni", 1500.0, mapOf("pepperoni" to 1))
)

/** Clientes para demostrar la igualdad: Luis, el mismo Luis con otro formato y Luis con otro correo. */
fun createEqualityDemoCustomers(): List<Customer> = listOf(
    Customer("Luis Rojas", "+56 (944) 444-4444", "luis@mail.com", "Av. Central 100"),
    Customer("luis rojas", "+56 (911) 111-1111", "LUIS@mail.com", "Otra calle 1"),
    Customer("Luis Rojas", "+56 (944) 444-4444", "luis.rojas@mail.com", "Av. Central 100")
)

/** Teléfonos de ejemplo: tres válidos en distintos formatos y tres inválidos (9, 5 y 11 dígitos). */
fun createPhoneExamples(): List<String> = listOf(
    "+52 555 123 4567", "525551234567", "+56 (944) 444-4444", "930815676", "12345", "+52 555 123 456"
)

/** Correos de ejemplo: uno válido y uno inválido. */
fun createEmailExamples(): List<String> = listOf("juan@mail.com", "juan@")

/** Cantidades de ejemplo: los dos extremos válidos del rango y dos fuera de él. */
fun createQuantityExamples(): List<Int> = listOf(1, 100, 0, 101)

/** Fechas de ejemplo: los dos extremos del periodo de promoción y dos fuera de él. */
fun createDateExamples(): List<LocalDate> = listOf(
    LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), LocalDate.of(2026, 10, 31), LocalDate.of(2026, 12, 5)
)
