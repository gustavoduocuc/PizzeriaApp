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
}
