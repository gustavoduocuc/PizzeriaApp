package cl.duoc.pizzeriaapp.persistence.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import cl.duoc.pizzeriaapp.data.model.DeliveryType
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventStatus
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.model.NotificationChannelType
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.model.PizzaSize
import cl.duoc.pizzeriaapp.data.model.ProductCategory
import cl.duoc.pizzeriaapp.data.model.Role
import java.time.LocalDate
import java.time.LocalTime

// Tablas de la base. Los correos usan NOCASE para que "A@x.cl" y "a@x.cl" sean el mismo correo.

/** Cliente. Teléfono y correo son únicos (varios clientes sin correo conviven: NULL no entra en la unicidad). */
@Entity(
    tableName = "customers",
    indices = [Index("phone", unique = true), Index("email", unique = true)]
/** Fila de un cliente. */
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    @ColumnInfo(collate = ColumnInfo.NOCASE) val email: String?,
    val address: String,
    val favoritePizza: String? = null,
    val preferredSize: PizzaSize? = null,
    val preferenceNotes: String? = null,
    val acceptsPromotions: Boolean = false,
    val active: Boolean = true
)

/** Producto del menú. [kind] distingue la clase de dominio (por ejemplo, pizza destacada). */
@Entity(
    tableName = "products",
    indices = [Index("nameKey", "category", unique = true)]
/** Fila de un producto. */
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Nombre normalizado (sin espacios en los bordes y en minúsculas), para detectar duplicados. */
    val nameKey: String,
    val price: Double,
    val category: ProductCategory,
    val kind: ProductKind,
    val ingredients: Map<String, Int> = emptyMap(),
    val available: Boolean = true
)

/** Clase de dominio con la que se reconstruye un producto. */
enum class ProductKind { PIZZA, FEATURED_PIZZA, COMBO, BEVERAGE, EXTRA_INGREDIENT }

/** Unidades disponibles de un ingrediente. */
@Entity(tableName = "inventory")
data class InventoryEntity(@PrimaryKey val ingredient: String, val units: Int)

/** Repartidor. */
@Entity(tableName = "delivery_people", indices = [Index("phone", unique = true)])
data class DeliveryPersonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val email: String?,
    val distanceKm: Double,
    val available: Boolean,
    val vehicle: String? = null,
    val active: Boolean = true
)

/** Cuenta de acceso; apunta a su perfil de cliente o de repartidor. */
@Entity(
    tableName = "users",
    foreignKeys = [
        ForeignKey(CustomerEntity::class, ["id"], ["customerId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(DeliveryPersonEntity::class, ["id"], ["deliveryPersonId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("email", unique = true), Index("customerId"), Index("deliveryPersonId")]
/** Fila de una cuenta. */
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(collate = ColumnInfo.NOCASE) val email: String,
    val displayName: String,
    val passwordHash: String,
    val role: Role,
    val active: Boolean = true,
    val mustChangePassword: Boolean = false,
    val failedAttempts: Int = 0,
    val lockedUntilMillis: Long? = null,
    val customerId: Long? = null,
    val deliveryPersonId: Long? = null
)

/** Pedido. No se puede borrar un cliente con pedidos (RESTRICT); si se borra un repartidor, el pedido queda sin él. */
@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(CustomerEntity::class, ["id"], ["customerId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(DeliveryPersonEntity::class, ["id"], ["deliveryPersonId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("status"), Index("customerId"), Index("createdAt"), Index("deliveryPersonId")]
/** Fila de un pedido. */
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val deliveryPersonId: Long? = null,
    val notes: String? = null,
    val date: LocalDate,
    val status: OrderStatus = OrderStatus.IN_PREPARATION,
    val deliveryType: DeliveryType = DeliveryType.DELIVERY,
    val deliveryAddress: String? = null,
    val deliveryInstructions: String? = null,
    val preferredTime: LocalTime? = null,
    val createdAt: Long,
    /** Descuento de promociones del administrador aplicado al crear el pedido; no se recalcula después. */
    @ColumnInfo(defaultValue = "0") val promotionDiscount: Double = 0.0
)

/** Línea de un pedido. Un producto no se puede borrar mientras algún pedido lo use (RESTRICT). */
@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(OrderEntity::class, ["id"], ["orderId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(ProductEntity::class, ["id"], ["productId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("orderId"), Index("productId")]
/** Línea de un pedido. */
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val productId: Long,
    val size: PizzaSize = PizzaSize.MEDIUM,
    /** Ids de los productos extra de una unidad. */
    val extraIds: List<Long> = emptyList(),
    val quantity: Int,
    val unitPrice: Double
)

/** Evento de actividad. */
@Entity(
    tableName = "events",
    foreignKeys = [ForeignKey(UserEntity::class, ["id"], ["actorUserId"], onDelete = ForeignKey.SET_NULL)],
    indices = [Index("timestamp"), Index("type"), Index("actorUserId")]
/** Fila de un evento de actividad. */
)
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val type: EventType,
    val severity: EventSeverity,
    val actorUserId: Long?,
    val entityType: String?,
    val entityId: Long?,
    val message: String,
    val status: EventStatus
)

/** Aviso de la bandeja de un usuario. */
@Entity(
    tableName = "notifications",
    foreignKeys = [ForeignKey(UserEntity::class, ["id"], ["recipientUserId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("recipientUserId", "read")]
/** Fila de un aviso. */
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipientUserId: Long,
    val channel: NotificationChannelType,
    val title: String,
    val body: String,
    val createdAt: Long,
    val read: Boolean = false,
    val targetType: String? = null,
    val targetId: Long? = null
)

/** Promoción; si se borra su producto, la promoción queda sin producto. */
@Entity(
    tableName = "promotions",
    foreignKeys = [ForeignKey(ProductEntity::class, ["id"], ["productId"], onDelete = ForeignKey.SET_NULL)],
    indices = [Index("productId")]
/** Fila de una promoción. */
)
data class PromotionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val discountPercent: Int,
    val productId: Long? = null,
    val validFrom: LocalDate,
    val validUntil: LocalDate,
    val published: Boolean = false
)

/** Marcas de la base, por ejemplo si los datos iniciales ya se cargaron. */
@Entity(tableName = "meta")
data class MetaEntity(@PrimaryKey val key: String, val value: String)
