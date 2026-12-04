package cl.duoc.pizzeriaapp.data.repository.inmemory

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
import cl.duoc.pizzeriaapp.data.store.PizzeriaStore
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.result.runOperation
import cl.duoc.pizzeriaapp.utils.validation.isNotBlankText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** [ProductRepository] sobre el [PizzeriaStore]. La marca de promocionable se calcula aquí, en el Model. */
internal class InMemoryProductRepository(private val store: PizzeriaStore) : ProductRepository {

    override val products: Flow<List<ProductListing>> = store.products.map { products ->
        products.map { ProductListing(it, isPromotional(it), promotionDescription(it)) }
    }

    override suspend fun add(name: String, price: Double, category: ProductCategory): OperationResult<Product> =
        store.write {
            runOperation {
                require(isNotBlankText(name)) { NAME_REQUIRED_MESSAGE }
                require(price > 0.0) { INVALID_PRICE_MESSAGE }
                val product = createProduct(name.trim(), price, category)
                require(catalog.add(product)) { "$PRODUCT_ALREADY_REGISTERED_MESSAGE: $product" }
                product
            }
        }

    /** Crea el producto de la clase que corresponde a la categoría. */
    private fun createProduct(name: String, price: Double, category: ProductCategory): Product = when (category) {
        ProductCategory.PIZZA -> Pizza(name, price, emptyMap())
        ProductCategory.BEVERAGE -> Beverage(name, price)
        ProductCategory.EXTRA_INGREDIENT -> ExtraIngredient(name, price, emptyMap())
        ProductCategory.COMBO -> Combo(name, price, emptyMap())
    }
}
