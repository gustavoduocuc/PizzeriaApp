package cl.duoc.pizzeriaapp.persistence.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import cl.duoc.pizzeriaapp.data.model.EventStatus
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.persistence.entity.CustomerEntity
import cl.duoc.pizzeriaapp.persistence.entity.DeliveryPersonEntity
import cl.duoc.pizzeriaapp.persistence.entity.EventEntity
import cl.duoc.pizzeriaapp.persistence.entity.InventoryEntity
import cl.duoc.pizzeriaapp.persistence.entity.MetaEntity
import cl.duoc.pizzeriaapp.persistence.entity.NotificationEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderItemEntity
import cl.duoc.pizzeriaapp.persistence.entity.ProductEntity
import cl.duoc.pizzeriaapp.persistence.entity.PromotionEntity
import cl.duoc.pizzeriaapp.persistence.entity.UserEntity
import kotlinx.coroutines.flow.Flow

/** Consultas de clientes. */
@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY id")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY id")
    suspend fun getAll(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun findById(id: Long): CustomerEntity?

    @Insert
    suspend fun insert(customer: CustomerEntity): Long

    @Update
    suspend fun update(customer: CustomerEntity)

    @Delete
    suspend fun delete(customer: CustomerEntity)

    @Query("SELECT COUNT(*) FROM customers")
    suspend fun count(): Int
}

/** Consultas de productos. */
@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY id")
    suspend fun getAll(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun findById(id: Long): ProductEntity?

    @Insert
    suspend fun insert(product: ProductEntity): Long

    @Update
    suspend fun update(product: ProductEntity)

    @Delete
    suspend fun delete(product: ProductEntity)
}

/** Consultas del inventario. */
@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory")
    suspend fun getAll(): List<InventoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(items: List<InventoryEntity>)
}

/** Consultas de repartidores. */
@Dao
interface DeliveryPersonDao {
    @Query("SELECT * FROM delivery_people ORDER BY id")
    fun observeAll(): Flow<List<DeliveryPersonEntity>>

    @Query("SELECT * FROM delivery_people ORDER BY id")
    suspend fun getAll(): List<DeliveryPersonEntity>

    @Query("SELECT * FROM delivery_people WHERE id = :id")
    suspend fun findById(id: Long): DeliveryPersonEntity?

    @Insert
    suspend fun insert(person: DeliveryPersonEntity): Long

    @Update
    suspend fun update(person: DeliveryPersonEntity)

    @Query("UPDATE delivery_people SET available = :available WHERE id = :id")
    suspend fun setAvailable(id: Long, available: Boolean)
}

/** Consultas de cuentas. */
@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY id")
    fun observeAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun findById(id: Long): UserEntity?

    @Insert
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)
}

/** Un producto de un pedido junto con su ficha del menú. */
data class OrderItemWithProduct(
    @Embedded val item: OrderItemEntity,
    @Relation(parentColumn = "productId", entityColumn = "id") val product: ProductEntity
)

/** Un pedido con su cliente, su repartidor y sus líneas, leídos en una sola consulta observable. */
data class OrderWithDetails(
    @Embedded val order: OrderEntity,
    @Relation(parentColumn = "customerId", entityColumn = "id") val customer: CustomerEntity,
    @Relation(parentColumn = "deliveryPersonId", entityColumn = "id") val deliveryPerson: DeliveryPersonEntity?,
    @Relation(entity = OrderItemEntity::class, parentColumn = "id", entityColumn = "orderId")
    val items: List<OrderItemWithProduct>
)

/** Consultas de pedidos. */
@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders ORDER BY id")
    fun observeWithDetails(): Flow<List<OrderWithDetails>>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun findWithDetails(id: Long): OrderWithDetails?

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun findById(id: Long): OrderEntity?

    @Query("SELECT * FROM orders WHERE status IN (:statuses) ORDER BY createdAt DESC")
    suspend fun findByStatus(statuses: List<OrderStatus>): List<OrderEntity>

    @Query("SELECT COUNT(*) FROM orders WHERE customerId = :customerId")
    suspend fun countByCustomer(customerId: Long): Int

    @Insert
    suspend fun insert(order: OrderEntity): Long

    @Insert
    suspend fun insertItems(items: List<OrderItemEntity>)

    @Update
    suspend fun update(order: OrderEntity)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM order_items WHERE orderId = :orderId ORDER BY id")
    suspend fun itemsOf(orderId: Long): List<OrderItemEntity>

    @Query("SELECT * FROM order_items")
    suspend fun allItems(): List<OrderItemEntity>

    @Query("DELETE FROM order_items WHERE orderId = :orderId")
    suspend fun deleteItems(orderId: Long)

    @Query("SELECT COUNT(*) FROM orders WHERE customerId = :customerId AND status IN (:statuses)")
    suspend fun countByCustomerWithStatus(customerId: Long, statuses: List<OrderStatus>): Int
}

/** Consultas de la actividad. */
@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY timestamp DESC, id DESC")
    fun observeAll(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE type IN (:types) ORDER BY timestamp DESC, id DESC")
    suspend fun findByTypes(types: List<cl.duoc.pizzeriaapp.data.model.EventType>): List<EventEntity>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun findById(id: Long): EventEntity?

    @Insert
    suspend fun insert(event: EventEntity): Long

    @Query("UPDATE events SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: EventStatus)
}

/** Consultas de avisos. */
@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE recipientUserId = :userId ORDER BY createdAt DESC, id DESC")
    fun observeFor(userId: Long): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE recipientUserId = :userId AND read = 0")
    fun observeUnreadCount(userId: Long): Flow<Int>

    @Query("SELECT * FROM notifications WHERE id = :id")
    suspend fun findById(id: Long): NotificationEntity?

    @Insert
    suspend fun insert(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET read = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("UPDATE notifications SET read = 1 WHERE recipientUserId = :userId AND read = 0")
    suspend fun markAllRead(userId: Long)
}

/** Consultas de promociones. */
@Dao
interface PromotionDao {
    @Query("SELECT * FROM promotions ORDER BY id")
    fun observeAll(): Flow<List<PromotionEntity>>

    @Query("SELECT * FROM promotions ORDER BY id")
    suspend fun getAll(): List<PromotionEntity>

    @Query("SELECT * FROM promotions WHERE id = :id")
    suspend fun findById(id: Long): PromotionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(promotion: PromotionEntity): Long

    @Query("DELETE FROM promotions WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}

/** Valores sueltos guardados por clave. */
@Dao
interface MetaDao {
    @Query("SELECT * FROM meta WHERE `key` LIKE :prefix || '%'")
    fun observeByPrefix(prefix: String): Flow<List<MetaEntity>>

    @Query("SELECT value FROM meta WHERE `key` = :key")
    suspend fun get(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(meta: MetaEntity)
}
