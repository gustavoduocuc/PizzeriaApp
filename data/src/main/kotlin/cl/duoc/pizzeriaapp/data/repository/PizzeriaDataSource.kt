package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import java.time.LocalDate

/**
 * Operaciones de la fuente de datos de la pizzería que usa la capa de estado. [PizzeriaRepository] es la
 * implementación en memoria; la interfaz permite reemplazarla en pruebas (por ejemplo, por una que falle).
 */
interface PizzeriaDataSource {

    /** Carga los datos iniciales (menú, clientes y pedidos de ejemplo). Llamarla de nuevo no hace nada. */
    suspend fun loadInitialData()

    /** Genera el resumen de la pizzería: total de clientes, total de pedidos y último cliente registrado. */
    suspend fun generateSummary(): PizzeriaSummary

    suspend fun registerCustomer(name: String, address: String, phone: String, email: String?): OperationResult<Customer>

    suspend fun addProduct(name: String, price: Double, category: ProductCategory): OperationResult<Product>

    suspend fun createOrder(customer: Customer, products: List<Product>, date: LocalDate, notes: String?): OperationResult<OrderSnapshot>

    suspend fun advanceOrderStatus(orderId: Int): OperationResult<OrderSnapshot>

    suspend fun customers(): List<Customer>

    suspend fun products(): List<Product>

    suspend fun orders(): List<OrderSnapshot>

    suspend fun inventory(): Map<String, Int>

    suspend fun summary(): PizzeriaSummary
}
