package cl.duoc.pizzeriaapp.persistence.repository

import androidx.room.withTransaction
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.repository.CustomerRepository
import cl.duoc.pizzeriaapp.data.service.ADDRESS_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.CUSTOMER_ALREADY_REGISTERED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NAME_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import cl.duoc.pizzeriaapp.persistence.PizzeriaDatabase
import cl.duoc.pizzeriaapp.persistence.mapping.toDomain
import cl.duoc.pizzeriaapp.persistence.mapping.toEntity
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.EMAIL_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.PHONE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.formatPhone
import cl.duoc.pizzeriaapp.utils.validation.isNotBlankText
import cl.duoc.pizzeriaapp.utils.validation.isValidEmail
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Mensaje cuando el teléfono o el correo ya pertenecen a otro cliente. */
internal const val CUSTOMER_CONTACT_IN_USE_MESSAGE = "El teléfono o el correo ya pertenece a otro cliente"

/** [CustomerRepository] sobre Room. Con las mismas reglas que el repositorio en memoria. */
internal class RoomCustomerRepository(
    private val db: PizzeriaDatabase,
    private val latency: SimulatedLatency
) : CustomerRepository {

    private val dao = db.customerDao()

    override val customers: Flow<List<Customer>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun register(name: String, address: String, phone: String, email: String?): OperationResult<Customer> {
        delay(latency.write)
        return runDb(CUSTOMER_CONTACT_IN_USE_MESSAGE) {
            require(isNotBlankText(name)) { NAME_REQUIRED_MESSAGE }
            require(isNotBlankText(address)) { ADDRESS_REQUIRED_MESSAGE }
            val formattedPhone = requireNotNull(formatPhone(phone)) { PHONE_ERROR_MESSAGE }
            val validEmail = email?.trim()?.ifEmpty { null }
            require(validEmail == null || isValidEmail(validEmail)) { EMAIL_ERROR_MESSAGE }
            val customer = Customer(name.trim(), formattedPhone, validEmail, address.trim())
            db.withTransaction {
                val existing = dao.getAll().map { it.toDomain() }.firstOrNull { it == customer }
                require(existing == null) { "$CUSTOMER_ALREADY_REGISTERED_MESSAGE: ${existing?.name}" }
                customer.toEntity().let { row -> dao.insert(row).let { id -> row.copy(id = id).toDomain() } }
            }
        }
    }
}
