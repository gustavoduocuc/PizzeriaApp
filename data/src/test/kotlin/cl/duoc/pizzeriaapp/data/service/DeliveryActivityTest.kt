package cl.duoc.pizzeriaapp.data.service

import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventStatus
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.repository.DeliveryStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class DeliveryActivityTest {

    private fun courier(name: String, distance: Double, load: Int = 0, available: Boolean = true, active: Boolean = true) =
        DeliveryStatus(name, "", distance, available, null, id = name.hashCode().toLong(), isActive = active, activeDeliveries = load)

    @Test
    fun seAsignaElDeMenorCargaYAIgualCargaElMasCercano() {
        val people = listOf(courier("Lejos", 9.0), courier("Cerca cargado", 1.0, load = 2), courier("Medio", 4.0))
        assertEquals("Medio", bestCourier(people)?.name)
        assertNull(bestCourier(listOf(courier("Ocupado", 1.0, available = false), courier("Inactivo", 1.0, active = false))))
    }

    @Test
    fun elEtaBajaHastaCero() {
        assertEquals(Eta(0f, 600), etaOf(1_000, deliveryMillis(false), 1_000))
        assertEquals("0:30", etaOf(0, deliveryMillis(true), 30_000).label)
        val due = etaOf(0, deliveryMillis(true), 90_000)
        assertTrue(due.isDue)
        assertEquals(1f, due.fraction)
    }

    private val day = LocalDate.of(2026, 3, 10)
    private fun at(date: LocalDate) = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    private val login = ActivityEvent(1, at(day), EventType.LOGIN_SUCCESS, actorUserId = 1, message = "Ingreso de Ána")
    private val locked = ActivityEvent(
        2, at(day.minusDays(10)), EventType.ACCOUNT_LOCKED, EventSeverity.ALERT, message = "Cuenta bloqueada"
    )
    private val order = ActivityEvent(3, at(day), EventType.ORDER_CREATED, entityType = "order", entityId = 5, message = "Pedido #5")
    private val events = listOf(login, locked, order)

    private fun filtered(filter: EventFilter) = filterEvents(events, filter, day, ZoneOffset.UTC).map { it.id }

    @Test
    fun losFiltrosSeCombinan() {
        assertEquals(listOf(1L, 2L, 3L), filtered(EventFilter()))
        assertEquals(listOf(1L), filtered(EventFilter(query = "de ÁNA")))
        assertEquals(listOf(2L, 3L), filtered(EventFilter(actorId = SYSTEM_ACTOR)))
        assertEquals(listOf(3L), filtered(EventFilter(actorId = SYSTEM_ACTOR, dates = DateFilter.WEEK)))
        assertEquals(listOf(3L), filtered(EventFilter(entityType = "order", types = setOf(EventType.ORDER_CREATED))))
        assertEquals(listOf(2L), filtered(EventFilter(severity = EventSeverity.ALERT, onlyOpenAlerts = true)))
        assertTrue(filterEvents(listOf(locked.copy(status = EventStatus.RESOLVED)), EventFilter(onlyOpenAlerts = true), day).isEmpty())
    }

    @Test
    fun elCsvEscapaLasComillas() {
        val csv = eventsCsv(listOf(login.copy(message = "dijo \"hola\"")), ZoneOffset.UTC)
        assertTrue(csv.startsWith("fecha,tipo,severidad,estado,mensaje"))
        assertTrue(csv.contains("\"dijo \"\"hola\"\"\""))
    }
}
