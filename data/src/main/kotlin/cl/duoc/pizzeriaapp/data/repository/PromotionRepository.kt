package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.Flow

/** Acceso a las promociones. */
interface PromotionRepository {

    /** Promociones en orden de creación; emite cada vez que cambian. */
    val promotions: Flow<List<Promotion>>

    /** Guarda una promoción nueva (id 0) o reemplaza una existente. Falla si el título está vacío, el descuento no está entre 1 y 100 o la vigencia termina antes de empezar. */
    suspend fun save(promotion: Promotion): OperationResult<Promotion>

    /** Elimina una promoción. Falla si no existe. */
    suspend fun delete(promotionId: Long): OperationResult<Unit>
}
