package cl.duoc.pizzeriaapp.persistence.repository

import androidx.room.withTransaction
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.repository.EventRecorder
import cl.duoc.pizzeriaapp.data.model.DeliveryPerson
import cl.duoc.pizzeriaapp.data.model.OrderStatus
import cl.duoc.pizzeriaapp.data.repository.DeliveryPersonRepository
import cl.duoc.pizzeriaapp.data.repository.DeliveryRepository
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import cl.duoc.pizzeriaapp.data.repository.toSnapshot
import cl.duoc.pizzeriaapp.data.service.NAME_REQUIRED_MESSAGE
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import cl.duoc.pizzeriaapp.persistence.PizzeriaDatabase
import cl.duoc.pizzeriaapp.persistence.mapping.toDomain
import cl.duoc.pizzeriaapp.persistence.mapping.toEntity
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import cl.duoc.pizzeriaapp.utils.validation.isNotBlankText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** [DeliveryRepository] sobre Room: cada repartidor activo con el pedido En camino que lleva, si lo hay. */
internal class RoomDeliveryRepository(
    private val db: PizzeriaDatabase,
    private val events: EventRecorder
) : DeliveryRepository {

    override val deliveryPeople: Flow<List<DeliveryStatus>> =
        combine(db.deliveryPersonDao().observeAll(), db.orderDao().observeWithDetails()) { people, orders ->
            people.map { person ->
                val mine = orders.filter { it.deliveryPerson?.id == person.id }
                val assigned = mine.firstOrNull { it.order.status == OrderStatus.ON_THE_WAY }
                DeliveryStatus(
                    person.name, person.phone, person.distanceKm, person.available, assigned?.toDomain()?.toSnapshot(),
                    id = person.id, isActive = person.active,
                    activeDeliveries = mine.count { it.order.status == OrderStatus.ON_THE_WAY || it.order.status == OrderStatus.READY }
                )
            }
        }

    override suspend fun setActive(id: Long, active: Boolean): OperationResult<Unit> {
        var name = ""
        return runDb("Repartidor no encontrado") {
            val dao = db.deliveryPersonDao()
            db.withTransaction {
                val person = requireNotNull(dao.findById(id)) { "Repartidor no encontrado" }
                name = person.name
                check(active || person.available) { "${person.name} lleva un pedido en camino" }
                dao.update(person.copy(active = active))
            }
        }.also {
            if (it is OperationResult.Success) {
                events.record(
                    EventType.DELIVERY_PERSON_UPDATED, "Repartidor $name ${if (active) "activado" else "desactivado"}",
                    entityType = "delivery_person", entityId = id
                )
            }
        }
    }
}

private const val PHONE_IN_USE_MESSAGE = "El teléfono ya pertenece a otro repartidor"

/** [DeliveryPersonRepository] sobre Room. */
internal class RoomDeliveryPersonRepository(
    db: PizzeriaDatabase,
    private val latency: SimulatedLatency
) : DeliveryPersonRepository {

    private val dao = db.deliveryPersonDao()

    override val people: Flow<List<DeliveryPerson>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun add(person: DeliveryPerson): OperationResult<DeliveryPerson> {
        delay(latency.write)
        return runDb(PHONE_IN_USE_MESSAGE) {
            require(isNotBlankText(person.name)) { NAME_REQUIRED_MESSAGE }
            val id = dao.insert(person.toEntity().copy(id = 0))
            requireNotNull(dao.findById(id)).toDomain()
        }
    }

    override suspend fun update(person: DeliveryPerson): OperationResult<DeliveryPerson> {
        delay(latency.write)
        return runDb(PHONE_IN_USE_MESSAGE) {
            require(isNotBlankText(person.name)) { NAME_REQUIRED_MESSAGE }
            requireNotNull(dao.findById(person.id)) { "Repartidor no encontrado" }
            dao.update(person.toEntity())
            requireNotNull(dao.findById(person.id)).toDomain()
        }
    }
}
