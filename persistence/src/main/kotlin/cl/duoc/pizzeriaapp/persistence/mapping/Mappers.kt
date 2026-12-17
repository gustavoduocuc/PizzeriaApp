package cl.duoc.pizzeriaapp.persistence.mapping

import cl.duoc.pizzeriaapp.data.model.withPrice
import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.data.model.AppNotification
import cl.duoc.pizzeriaapp.data.model.Beverage
import cl.duoc.pizzeriaapp.data.model.Combo
import cl.duoc.pizzeriaapp.data.model.Customer
import cl.duoc.pizzeriaapp.data.model.CustomerPreferences
import cl.duoc.pizzeriaapp.data.model.DeliveryPerson
import cl.duoc.pizzeriaapp.data.model.ExtraIngredient
import cl.duoc.pizzeriaapp.data.model.FeaturedPizza
import cl.duoc.pizzeriaapp.data.model.Order
import cl.duoc.pizzeriaapp.data.model.Pizza
import cl.duoc.pizzeriaapp.data.model.Product
import cl.duoc.pizzeriaapp.data.model.Promotion
import cl.duoc.pizzeriaapp.data.model.UserAccount
import cl.duoc.pizzeriaapp.persistence.dao.OrderWithDetails
import cl.duoc.pizzeriaapp.persistence.entity.CustomerEntity
import cl.duoc.pizzeriaapp.persistence.entity.DeliveryPersonEntity
import cl.duoc.pizzeriaapp.persistence.entity.EventEntity
import cl.duoc.pizzeriaapp.persistence.entity.NotificationEntity
import cl.duoc.pizzeriaapp.persistence.entity.ProductEntity
import cl.duoc.pizzeriaapp.persistence.entity.ProductKind
import cl.duoc.pizzeriaapp.persistence.entity.PromotionEntity
import cl.duoc.pizzeriaapp.persistence.entity.UserEntity
import cl.duoc.pizzeriaapp.utils.format.normalizeText

// Conversión entre las filas de Room y los modelos de :data. Ningún modelo de :data conoce las entidades.

// Conversión entre las filas de la base y los modelos del dominio (toDomain / toEntity).

fun CustomerEntity.toDomain(): Customer = Customer(
    name = name, phone = phone, email = email, address = address, id = id,
    preferences = CustomerPreferences(favoritePizza, preferredSize, preferenceNotes, acceptsPromotions),
    isActive = active
)

fun Customer.toEntity(): CustomerEntity = CustomerEntity(
    id = id, name = name, phone = phone, email = email, address = address,
    favoritePizza = preferences.favoritePizza, preferredSize = preferences.preferredSize,
    preferenceNotes = preferences.notes, acceptsPromotions = preferences.acceptsPromotions, active = isActive
)

/** Crea el producto de la clase de dominio que indica [kind]; el id queda en la fila, no en el modelo. */
fun ProductEntity.toDomain(): Product = when (kind) {
    ProductKind.PIZZA -> Pizza(name, price, ingredients)
    ProductKind.FEATURED_PIZZA -> FeaturedPizza(name, price, ingredients)
    ProductKind.COMBO -> Combo(name, price, ingredients)
    ProductKind.BEVERAGE -> Beverage(name, price)
    ProductKind.EXTRA_INGREDIENT -> ExtraIngredient(name, price, ingredients)
}

fun Product.toEntity(id: Long = 0, available: Boolean = true): ProductEntity = ProductEntity(
    id = id, name = name, nameKey = normalizeText(name), price = price, category = category,
    kind = kind(), ingredients = ingredients, available = available
)

/** Clase de dominio del producto; [FeaturedPizza] va antes que [Pizza] porque la hereda. */
private fun Product.kind(): ProductKind = when (this) {
    is FeaturedPizza -> ProductKind.FEATURED_PIZZA
    is Pizza -> ProductKind.PIZZA
    is Combo -> ProductKind.COMBO
    is Beverage -> ProductKind.BEVERAGE
    is ExtraIngredient -> ProductKind.EXTRA_INGREDIENT
    else -> error("Producto sin clase de dominio conocida: $this")
}

fun DeliveryPersonEntity.toDomain(): DeliveryPerson =
    DeliveryPerson(name, phone, email, distanceKm, available, id, vehicle, active)

fun DeliveryPerson.toEntity(): DeliveryPersonEntity =
    DeliveryPersonEntity(id, name, phone, email, distanceKm, isAvailable, vehicle, isActive)

fun UserEntity.toDomain(): UserAccount = UserAccount(
    id, email, displayName, passwordHash, role, active, mustChangePassword, failedAttempts, lockedUntilMillis,
    customerId, deliveryPersonId
)

fun UserAccount.toEntity(): UserEntity = UserEntity(
    id, email, displayName, passwordHash, role, isActive, mustChangePassword, failedAttempts, lockedUntilMillis,
    customerId, deliveryPersonId
)

fun EventEntity.toDomain(): ActivityEvent =
    ActivityEvent(id, timestamp, type, severity, actorUserId, entityType, entityId, message, status)

fun ActivityEvent.toEntity(): EventEntity =
    EventEntity(id, timestampMillis, type, severity, actorUserId, entityType, entityId, message, status)

fun NotificationEntity.toDomain(): AppNotification =
    AppNotification(id, recipientUserId, channel, title, body, createdAt, read, targetType, targetId)

fun AppNotification.toEntity(): NotificationEntity =
    NotificationEntity(id, recipientUserId, channel, title, body, createdAtMillis, isRead, targetType, targetId)

fun PromotionEntity.toDomain(): Promotion =
    Promotion(id, title, description, discountPercent, productId, validFrom, validUntil, published)

fun Promotion.toEntity(): PromotionEntity =
    PromotionEntity(id, title, description, discountPercent, productId, validFrom, validUntil, isPublished)

/**
 * Reconstruye el pedido de dominio: cada línea se repite [cantidad] veces en `products`, como espera [Order]
 * (la cantidad de pizzas es la repetición del producto). El repartidor asignado queda en `deliveryPerson`.
 */
fun OrderWithDetails.toDomain(): Order {
    // El precio es el que se cobró en la línea (tamaño y extras), no el actual del menú.
    val products = items.sortedBy { it.item.id }.flatMap { line ->
        val product = line.product.toDomain()
        val charged = if (product.price == line.item.unitPrice) product else product.withPrice(line.item.unitPrice)
        List(line.item.quantity) { charged }
    }
    return Order(
        id = order.id.toInt(), customer = customer.toDomain(), products = products, notes = order.notes,
        date = order.date, initialStatus = order.status, deliveryType = order.deliveryType,
        campaignDiscount = order.promotionDiscount
    ).also { it.deliveryPerson = deliveryPerson?.toDomain() }
}
