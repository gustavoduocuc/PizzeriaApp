package cl.duoc.pizzeriaapp.persistence.repository

import cl.duoc.pizzeriaapp.data.service.CUSTOMER_NOT_REGISTERED_MESSAGE
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.EventRecorder
import cl.duoc.pizzeriaapp.data.repository.Removal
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
    private val latency: SimulatedLatency,
    private val events: EventRecorder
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
        }.also { if (it is OperationResult.Success) record(EventType.CUSTOMER_CREATED, "Cliente ${it.value.name} registrado", it.value.id) }
    }

    override suspend fun update(customer: Customer): OperationResult<Customer> {
        delay(latency.write)
        return runDb(CUSTOMER_CONTACT_IN_USE_MESSAGE) {
            require(isNotBlankText(customer.name)) { NAME_REQUIRED_MESSAGE }
            require(isNotBlankText(customer.address)) { ADDRESS_REQUIRED_MESSAGE }
            val phone = requireNotNull(formatPhone(customer.phone)) { PHONE_ERROR_MESSAGE }
            val email = customer.email?.trim()?.ifEmpty { null }
            require(email == null || isValidEmail(email)) { EMAIL_ERROR_MESSAGE }
            db.withTransaction {
                requireNotNull(dao.findById(customer.id)) { CUSTOMER_NOT_REGISTERED_MESSAGE }
                val row = customer.toEntity().copy(
                    name = customer.name.trim(), phone = phone, email = email, address = customer.address.trim()
                )
                dao.update(row)
                row.toDomain()
            }
        }.also { if (it is OperationResult.Success) record(EventType.CUSTOMER_UPDATED, "Cliente ${it.value.name} actualizado", customer.id) }
    }

    override suspend fun delete(id: Long): OperationResult<Removal> {
        delay(latency.write)
        var name = ""
        return runDb("El cliente tiene pedidos asociados") {
            db.withTransaction {
                val row = requireNotNull(dao.findById(id)) { CUSTOMER_NOT_REGISTERED_MESSAGE }
                name = row.name
                val orders = db.orderDao()
                val active = orders.countByCustomerWithStatus(id, ACTIVE_STATUSES)
                check(active == 0) { "${row.name} tiene pedidos activos; termínalos o cancélalos primero" }
                if (orders.countByCustomer(id) > 0) {
                    dao.update(row.copy(active = false))
                    Removal.DEACTIVATED
                } else {
                    dao.delete(row)
                    Removal.DELETED
                }
            }
        }.also { if (it is OperationResult.Success) record(EventType.CUSTOMER_DELETED, "Cliente $name eliminado", id) }
    }

    private suspend fun record(type: EventType, message: String, id: Long) =
        events.record(type, message, entityType = "customer", entityId = id)

    private companion object {
        val ACTIVE_STATUSES = listOf(OrderStatus.IN_PREPARATION, OrderStatus.READY, OrderStatus.ON_THE_WAY)
    }
}
