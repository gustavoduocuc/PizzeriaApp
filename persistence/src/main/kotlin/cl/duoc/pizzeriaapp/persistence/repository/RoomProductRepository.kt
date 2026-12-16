package cl.duoc.pizzeriaapp.persistence.repository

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
    db: PizzeriaDatabase,
    private val latency: SimulatedLatency
) : ProductRepository {

    private val dao = db.productDao()

    override val products: Flow<List<ProductListing>> = dao.observeAll().map { rows ->
        rows.map { row -> row.toDomain().let { ProductListing(it, isPromotional(it), promotionDescription(it)) } }
    }

    override suspend fun add(name: String, price: Double, category: ProductCategory): OperationResult<Product> {
        delay(latency.write)
        return runOperationOrConflict(name, price, category)
    }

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
