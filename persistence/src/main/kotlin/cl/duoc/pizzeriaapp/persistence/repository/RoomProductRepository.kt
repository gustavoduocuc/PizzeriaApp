package cl.duoc.pizzeriaapp.persistence.repository

import cl.duoc.pizzeriaapp.data.service.PRODUCT_NOT_AVAILABLE_MESSAGE
import androidx.room.withTransaction
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.repository.EventRecorder
import cl.duoc.pizzeriaapp.data.repository.Removal
import cl.duoc.pizzeriaapp.utils.format.normalizeText
import cl.duoc.pizzeriaapp.data.model.Beverage
import cl.duoc.pizzeriaapp.data.model.Combo
import cl.duoc.pizzeriaapp.data.model.ExtraIngredient
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.repository.ProductListing
import cl.duoc.pizzeriaapp.data.repository.ProductRepository
import cl.duoc.pizzeriaapp.data.service.INVALID_PRICE_MESSAGE
import cl.duoc.pizzeriaapp.data.service.NAME_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.PRODUCT_ALREADY_REGISTERED_MESSAGE
import cl.duoc.pizzeriaapp.data.service.isPromotional
import cl.duoc.pizzeriaapp.data.service.promotionDescription
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import cl.duoc.pizzeriaapp.persistence.PizzeriaDatabase
import cl.duoc.pizzeriaapp.persistence.mapping.toDomain
import cl.duoc.pizzeriaapp.persistence.mapping.toEntity
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.isNotBlankText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** [ProductRepository] sobre Room. La marca de promocionable se calcula en el dominio, como en memoria. */
internal class RoomProductRepository(
    private val db: PizzeriaDatabase,
    private val latency: SimulatedLatency,
    private val events: EventRecorder
) : ProductRepository {

    private val dao = db.productDao()

    override val products: Flow<List<ProductListing>> = dao.observeAll().map { rows ->
        rows.map { row ->
            row.toDomain().let { ProductListing(it, isPromotional(it), promotionDescription(it), row.id, row.available) }
        }
    }

    override suspend fun add(name: String, price: Double, category: ProductCategory): OperationResult<Product> {
        delay(latency.write)
        return runOperationOrConflict(name, price, category)
            .also { if (it is OperationResult.Success) record(EventType.PRODUCT_CREATED, "Producto ${it.value.name} agregado") }
    }

    override suspend fun update(id: Long, name: String, price: Double): OperationResult<Product> {
        delay(latency.write)
        return runDb("$PRODUCT_ALREADY_REGISTERED_MESSAGE: ${name.trim()}") {
            require(isNotBlankText(name)) { NAME_REQUIRED_MESSAGE }
            require(price > 0.0) { INVALID_PRICE_MESSAGE }
            val row = requireNotNull(dao.findById(id)) { PRODUCT_NOT_AVAILABLE_MESSAGE }
            val updated = row.copy(name = name.trim(), nameKey = normalizeText(name), price = price)
            dao.update(updated)
            updated.toDomain()
        }.also { if (it is OperationResult.Success) record(EventType.PRODUCT_UPDATED, "Producto ${it.value.name} actualizado", id) }
    }

    override suspend fun setAvailable(id: Long, available: Boolean): OperationResult<Unit> {
        delay(latency.write)
        var name = ""
        return runDb(PRODUCT_NOT_AVAILABLE_MESSAGE) {
            val row = requireNotNull(dao.findById(id)) { PRODUCT_NOT_AVAILABLE_MESSAGE }
            name = row.name
            dao.update(row.copy(available = available))
        }.also {
            if (it is OperationResult.Success) {
                record(EventType.PRODUCT_UPDATED, "Producto $name ${if (available) "disponible" else "no disponible"}", id)
            }
        }
    }

    override suspend fun delete(id: Long): OperationResult<Removal> {
        delay(latency.write)
        var name = ""
        return runDb(PRODUCT_NOT_AVAILABLE_MESSAGE) {
            db.withTransaction {
                val row = requireNotNull(dao.findById(id)) { PRODUCT_NOT_AVAILABLE_MESSAGE }
                name = row.name
                val used = db.orderDao().allItems().any { it.productId == id || id in it.extraIds }
                if (used) {
                    dao.update(row.copy(available = false))
                    Removal.DEACTIVATED
                } else {
                    dao.delete(row)
                    Removal.DELETED
                }
            }
        }.also { if (it is OperationResult.Success) record(EventType.PRODUCT_DELETED, "Producto $name eliminado", id) }
    }

    private suspend fun record(type: EventType, message: String, id: Long? = null) =
        events.record(type, message, entityType = "product", entityId = id)

    private suspend fun runOperationOrConflict(name: String, price: Double, category: ProductCategory): OperationResult<Product> {
        var attempted: Product? = null
        return runDb("$PRODUCT_ALREADY_REGISTERED_MESSAGE: ${name.trim()}") {
            require(isNotBlankText(name)) { NAME_REQUIRED_MESSAGE }
            require(price > 0.0) { INVALID_PRICE_MESSAGE }
            val product = createProduct(name.trim(), price, category).also { attempted = it }
            dao.insert(product.toEntity())
            product
        }.let { result ->
            // El índice único (nombre + categoría) rechazó el duplicado: se informa con el texto del producto.
            if (result is OperationResult.Failure && attempted != null && result.message.startsWith(PRODUCT_ALREADY_REGISTERED_MESSAGE)) {
                OperationResult.Failure("$PRODUCT_ALREADY_REGISTERED_MESSAGE: $attempted")
            } else {
                result
            }
        }
    }

    private fun createProduct(name: String, price: Double, category: ProductCategory): Product = when (category) {
        ProductCategory.PIZZA -> Pizza(name, price, emptyMap())
        ProductCategory.BEVERAGE -> Beverage(name, price)
        ProductCategory.EXTRA_INGREDIENT -> ExtraIngredient(name, price, emptyMap())
        ProductCategory.COMBO -> Combo(name, price, emptyMap())
    }
}
