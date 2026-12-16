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
    val promotionDescription: String?,
    val id: Long = 0,
    val isAvailable: Boolean = true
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

    /** Cambia nombre y precio de un producto. */
    suspend fun update(id: Long, name: String, price: Double): OperationResult<Product> = OperationResult.Failure("Operación no disponible")

    suspend fun setAvailable(id: Long, available: Boolean): OperationResult<Unit> = OperationResult.Failure("Operación no disponible")

    /** Elimina el producto; si algún pedido lo usa, no se elimina y queda no disponible. */
    suspend fun delete(id: Long): OperationResult<Removal> = OperationResult.Failure("Operación no disponible")
}

/** Qué pasó al pedir eliminar algo que puede tener historial. */
enum class Removal { DELETED, DEACTIVATED }
