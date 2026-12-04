package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.repository.CustomerRepository
import cl.duoc.pizzeriaapp.data.service.ADDRESS_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.CUSTOMER_ALREADY_REGISTERED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NAME_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.data.store.PizzeriaStore
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.result.runOperation
import cl.duoc.pizzeriaapp.utils.validation.EMAIL_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.PHONE_ERROR_MESSAGE
import cl.duoc.pizzeriaapp.utils.validation.formatPhone
import cl.duoc.pizzeriaapp.utils.validation.isNotBlankText
import cl.duoc.pizzeriaapp.utils.validation.isValidEmail
import kotlinx.coroutines.flow.Flow

/** [CustomerRepository] sobre el [PizzeriaStore]. */
internal class InMemoryCustomerRepository(private val store: PizzeriaStore) : CustomerRepository {

    override val customers: Flow<List<Customer>> = store.customers

    override suspend fun register(name: String, address: String, phone: String, email: String?): OperationResult<Customer> =
        store.write {
            runOperation {
                require(isNotBlankText(name)) { NAME_REQUIRED_MESSAGE }
                require(isNotBlankText(address)) { ADDRESS_REQUIRED_MESSAGE }
                val formattedPhone = requireNotNull(formatPhone(phone)) { PHONE_ERROR_MESSAGE }
                val validEmail = email?.trim()?.ifEmpty { null }
                require(validEmail == null || isValidEmail(validEmail)) { EMAIL_ERROR_MESSAGE }
                val customer = Customer(name.trim(), formattedPhone, validEmail, address.trim())
                val registered = customerRegistry.register(customer)
                require(registered === customer) { "$CUSTOMER_ALREADY_REGISTERED_MESSAGE: ${registered.name}" }
                customer
            }
        }
}
