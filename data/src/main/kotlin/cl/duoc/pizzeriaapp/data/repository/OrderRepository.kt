package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Customer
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
}
