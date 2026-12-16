package cl.duoc.pizzeriaapp.persistence

import cl.duoc.pizzeriaapp.data.repository.AppRepositories
import cl.duoc.pizzeriaapp.data.repository.Clock
import cl.duoc.pizzeriaapp.data.repository.RepositoryEventRecorder
import cl.duoc.pizzeriaapp.data.repository.SystemTimeClock
import cl.duoc.pizzeriaapp.data.security.PasswordHasher
import cl.duoc.pizzeriaapp.data.security.Pbkdf2PasswordHasher
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import cl.duoc.pizzeriaapp.persistence.repository.RoomActivityEventRepository
import cl.duoc.pizzeriaapp.persistence.repository.RoomCustomerRepository
import cl.duoc.pizzeriaapp.persistence.repository.RoomDataInitializer
import cl.duoc.pizzeriaapp.persistence.repository.RoomDeliveryPersonRepository
import cl.duoc.pizzeriaapp.persistence.repository.RoomDeliveryRepository
import cl.duoc.pizzeriaapp.persistence.repository.RoomNotificationRepository
import cl.duoc.pizzeriaapp.persistence.repository.RoomOrderRepository
import cl.duoc.pizzeriaapp.persistence.repository.RoomProductRepository
import cl.duoc.pizzeriaapp.persistence.repository.RoomPromotionRepository
import cl.duoc.pizzeriaapp.persistence.repository.RoomUserRepository

/** Crea los repositorios de la app sobre una base Room. Es lo único de `:persistence` que necesita conocer `:app`. */
object RoomRepositories {

    /**
     * Repositorios sobre [db]. [latency] simula el tiempo de respuesta (solo en debug); [clock] y [hasher] se
     * reemplazan en las pruebas. Los eventos de pedidos se guardan en el mismo [db].
     */
    fun create(
        db: PizzeriaDatabase,
        latency: SimulatedLatency = SimulatedLatency.NONE,
        clock: Clock = SystemTimeClock,
        hasher: PasswordHasher = Pbkdf2PasswordHasher(),
        auth: AuthStores
    ): AppRepositories {
        val events = RoomActivityEventRepository(db)
        val recorder = RepositoryEventRecorder(events, clock) { auth.read()?.userId }
        return AppRepositories(
            customers = RoomCustomerRepository(db, latency, recorder),
            products = RoomProductRepository(db, latency, recorder),
            orders = RoomOrderRepository(db, latency, clock, recorder),
            delivery = RoomDeliveryRepository(db, recorder),
            initializer = RoomDataInitializer(db, latency, clock, hasher),
            users = RoomUserRepository(db),
            deliveryPeople = RoomDeliveryPersonRepository(db, latency),
            events = events,
            notifications = RoomNotificationRepository(db),
            promotions = RoomPromotionRepository(db),
            sessions = auth,
            recoveryCodes = auth,
            passwordHasher = hasher
        )
    }
}
