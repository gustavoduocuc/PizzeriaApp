package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.Flow

/** Acceso a los clientes de la pizzería. */
interface CustomerRepository {

    /** Clientes registrados, en orden de registro; emite cada vez que cambian. */
    val customers: Flow<List<Customer>>

    /**
     * Registra un cliente: nombre y dirección obligatorios, teléfono con formato internacional de 12 dígitos
     * (se guarda formateado) y correo opcional (vacío o nulo significa sin correo). Si ya existe un cliente
     * igual (mismo nombre y correo), falla con "Cliente ya registrado: <nombre>" sin cambiar nada.
     */
    suspend fun register(name: String, address: String, phone: String, email: String?): OperationResult<Customer>

    /** Guarda los cambios de un cliente existente (identificado por su id), con las reglas de [register]. */
    suspend fun update(customer: Customer): OperationResult<Customer> = OperationResult.Failure("Operación no disponible")

    /**
     * Elimina un cliente. Falla si tiene pedidos activos; si solo tiene historial, queda inactivo y lo conserva.
     */
    suspend fun delete(id: Long): OperationResult<Removal> = OperationResult.Failure("Operación no disponible")
}
