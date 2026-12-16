package cl.duoc.pizzeriaapp.data.repository

import cl.duoc.pizzeriaapp.data.model.UserAccount
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.Flow

/** Acceso a las cuentas de acceso a la app. */
interface UserRepository {

    /** Cuentas en orden de creación; emite cada vez que cambian. */
    val users: Flow<List<UserAccount>>

    /** Busca una cuenta por correo, sin distinguir mayúsculas; null si no existe. */
    suspend fun findByEmail(email: String): UserAccount?

    /** Busca una cuenta por id; null si no existe. */
    suspend fun findById(id: Long): UserAccount?

    /** Crea una cuenta. Falla si el correo ya está en uso. */
    suspend fun create(account: UserAccount): OperationResult<UserAccount>

    /** Reemplaza los datos de una cuenta existente (el id no cambia). Falla si no existe o el correo ya está en uso. */
    suspend fun update(account: UserAccount): OperationResult<UserAccount>
}
