package cl.duoc.pizzeriaapp.data.repository.inmemory

import cl.duoc.pizzeriaapp.data.repository.DeliveryRepository
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import cl.duoc.pizzeriaapp.data.store.PizzeriaStore
import kotlinx.coroutines.flow.Flow

/** [DeliveryRepository] sobre el [PizzeriaStore]: reexpone el flujo que el almacén publica junto con los pedidos. */
internal class InMemoryDeliveryRepository(store: PizzeriaStore) : DeliveryRepository {

    override val deliveryPeople: Flow<List<DeliveryStatus>> = store.deliveryStatuses
}
