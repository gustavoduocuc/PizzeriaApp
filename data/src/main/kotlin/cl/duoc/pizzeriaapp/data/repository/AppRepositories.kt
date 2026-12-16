package cl.duoc.pizzeriaapp.data.repository

/**
 * Todos los repositorios de la app, creados sobre la misma fuente de datos. Quien los consume solo conoce los
 * puertos; el adaptador (hoy Room, en `:persistence`) decide dónde viven los datos.
 */
class AppRepositories(
    val customers: CustomerRepository,
    val products: ProductRepository,
    val orders: OrderRepository,
    val delivery: DeliveryRepository,
    val initializer: DataInitializer,
    val users: UserRepository,
    val deliveryPeople: DeliveryPersonRepository,
    val events: ActivityEventRepository,
    val notifications: NotificationRepository,
    val promotions: PromotionRepository
)
