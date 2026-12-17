package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.DeliveryPreference
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import cl.duoc.pizzeriaapp.data.model.Role
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Acceso a los pedidos de la pizzería. */
interface OrderRepository {

    /** Pedidos en orden de creación, como copias inmutables; emite cada vez que cambian. */
    val orders: Flow<List<OrderSnapshot>>

    /**
     * Crea un pedido en preparación para un cliente registrado, con productos del catálogo (la cantidad de
     * cada uno se representa repitiéndolo y debe estar en el rango permitido). Si el inventario alcanza,
     * descuenta los ingredientes; si no, falla indicando qué falta sin modificar el inventario.
     */
    suspend fun create(customer: Customer, products: List<Product>, date: LocalDate, notes: String?): OperationResult<OrderSnapshot>

    /**
     * Avanza el pedido al siguiente estado: En preparación → Listo → En camino. Al pasar a En camino asigna el
     * repartidor disponible más cercano; si no hay ninguno, falla y el pedido queda Listo.
     */
    suspend fun advanceStatus(orderId: Int): OperationResult<OrderSnapshot>

    /**
     * Cancela un pedido En preparación o Listo, que queda Cancelado. Si el pedido tuviera repartidor, vuelve a
     * estar disponible. Falla sin modificar nada si el pedido no existe o está en otro estado.
     */
    suspend fun cancel(orderId: Int): OperationResult<OrderSnapshot>

    /**
     * Marca como Entregado un pedido En camino y deja disponible a su repartidor; el pedido conserva el nombre
     * de quien lo entregó. Falla sin modificar nada si el pedido no existe o no está En camino.
     */
    suspend fun markDelivered(orderId: Int): OperationResult<OrderSnapshot>

    /** Crea un pedido con tamaños, extras y preferencia de entrega. Mismas reglas de stock que [create]. */
    suspend fun createDetailed(draft: OrderDraft): OperationResult<OrderSnapshot> = unsupported()

    /** Reemplaza las líneas, la entrega y las notas de un pedido En preparación, ajustando el inventario. */
    suspend fun update(orderId: Int, draft: OrderDraft): OperationResult<OrderSnapshot> = unsupported()

    /** Elimina un pedido (solo un administrador). El resultado permite deshacerlo con [restore]. */
    suspend fun delete(orderId: Int, actorRole: Role): OperationResult<DeletedOrder> = unsupported()

    /** Vuelve a crear, con el mismo id, un pedido eliminado con [delete]. */
    suspend fun restore(deleted: DeletedOrder): OperationResult<OrderSnapshot> = unsupported()

    /** Asigna un repartidor disponible a un pedido Listo con entrega a domicilio; queda En camino. */
    suspend fun assign(orderId: Int, deliveryPersonId: Long): OperationResult<OrderSnapshot> = unsupported()
}

private fun unsupported() = OperationResult.Failure("Operación no disponible")

/** Lo que se pide: cliente, líneas y entrega, identificando productos por id. */
data class OrderDraft(
    val customerId: Long,
    val items: List<DraftItem>,
    val delivery: DeliveryPreference,
    val notes: String?,
    val date: LocalDate
)

/** Producto pedido en un borrador, con tamaño y extras. */
data class DraftItem(val productId: Long, val size: PizzaSize, val extraIds: List<Long>, val quantity: Int)

/** Pedido eliminado; [payload] es lo que el adaptador necesita para restaurarlo. */
class DeletedOrder(val orderId: Int, val payload: Any)
