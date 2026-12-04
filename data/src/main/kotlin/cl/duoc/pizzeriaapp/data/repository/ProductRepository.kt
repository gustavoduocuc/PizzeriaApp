package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.Flow

/** Producto del catálogo con su marca de promocionable, calculada en el Model. */
data class ProductListing(
    val product: Product,
    val isPromotional: Boolean,
    /** Descripción de la promoción, o null si el producto no es promocionable. */
    val promotionDescription: String?
)

/** Acceso al catálogo de productos. */
interface ProductRepository {

    /** Productos del catálogo con su marca de promocionable, en orden de registro; emite cada vez que cambian. */
    val products: Flow<List<ProductListing>>

    /**
     * Agrega al catálogo un producto de la [category] indicada, sin ingredientes. Falla si el nombre está
     * vacío, si el precio no es mayor que 0 o si ya existe un producto igual (mismo nombre y categoría).
     */
    suspend fun add(name: String, price: Double, category: ProductCategory): OperationResult<Product>
}
