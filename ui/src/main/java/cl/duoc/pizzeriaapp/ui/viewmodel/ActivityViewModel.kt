package cl.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.repository.ActivityEventRepository
import cl.duoc.pizzeriaapp.data.repository.UserRepository
import cl.duoc.pizzeriaapp.data.service.DateFilter
import cl.duoc.pizzeriaapp.data.service.EventFilter
import cl.duoc.pizzeriaapp.data.service.SYSTEM_ACTOR
import cl.duoc.pizzeriaapp.data.service.eventsCsv
import cl.duoc.pizzeriaapp.data.service.filterEvents
import cl.duoc.pizzeriaapp.ui.container.appContainer
import cl.duoc.pizzeriaapp.ui.state.UiMessage
import cl.duoc.pizzeriaapp.ui.state.UserMessages
import cl.duoc.pizzeriaapp.utils.result.OperationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Estado del registro de actividad: filtro y eventos visibles. */
data class ActivityUiState(
    val filter: EventFilter = EventFilter(),
    val events: List<ActivityEvent> = emptyList(),
    /** Cuántos eventos hay de cada severidad, sin contar el filtro de severidad. */
    val severityCounts: Map<EventSeverity, Int> = emptyMap(),
    /** Actores presentes en el registro, con su nombre. */
    val actors: Map<Long, String> = emptyMap(),
    val entityTypes: List<String> = emptyList()
)

/** Registro de actividad con filtros combinables. */
class ActivityViewModel(
    private val saved: SavedStateHandle,
    private val repository: ActivityEventRepository,
    users: UserRepository,
    private val messages: UserMessages
) : ViewModel() {

    private val filter = MutableStateFlow(restore())

    val state: LiveData<ActivityUiState> = combine(repository.events, users.users, filter) { events, accounts, criteria ->
        val today = LocalDate.now()
        val names = accounts.associate { it.id to it.displayName } + (SYSTEM_ACTOR to "Sistema")
        ActivityUiState(
            filter = criteria,
            events = filterEvents(events, criteria, today),
            severityCounts = filterEvents(events, criteria.copy(severity = null), today).groupingBy { it.severity }.eachCount(),
            actors = events.map { it.actorUserId ?: SYSTEM_ACTOR }.distinct().associateWith { names[it] ?: "Usuario $it" },
            entityTypes = events.mapNotNull { it.entityType }.distinct()
        )
    }.asLiveData()

    fun onQueryChanged(query: String) = change { copy(query = query) }
    fun onTypeToggled(type: EventType) = change { copy(types = if (type in types) types - type else types + type) }
    fun onSeverityToggled(value: EventSeverity) = change { copy(severity = value.takeIf { it != severity }) }
    fun onActorToggled(id: Long) = change { copy(actorId = id.takeIf { it != actorId }) }
    fun onEntityToggled(type: String) = change { copy(entityType = type.takeIf { it != entityType }) }
    fun onDateFilterSelected(dates: DateFilter) = change { copy(dates = dates) }
    fun onOpenAlertsToggled() = change { copy(onlyOpenAlerts = !onlyOpenAlerts) }
    fun onClearFilters() = change { EventFilter() }

    fun onResolve(eventId: Long) {
        launchSafely(messages) {
            val result = repository.resolve(eventId)
            if (result is OperationResult.Failure) messages.show(UiMessage.Failure(result.message))
        }
    }

    /** CSV de lo que se está viendo. */
    fun csv(): String = eventsCsv(state.value?.events.orEmpty())

    fun onNoAppAvailable() = messages.show(UiMessage.NoAppAvailable)

    private fun change(transform: EventFilter.() -> EventFilter) {
        val next = filter.value.transform()
        filter.value = next
        saved["query"] = next.query
        saved["types"] = next.types.joinToString(",") { it.name }
        saved["severity"] = next.severity?.name
        saved["actor"] = next.actorId
        saved["entity"] = next.entityType
        saved["dates"] = next.dates.name
        saved["openAlerts"] = next.onlyOpenAlerts
    }

    private fun restore() = EventFilter(
        query = saved["query"] ?: "",
        types = saved.get<String>("types").orEmpty().split(",").filter { it.isNotEmpty() }.map(EventType::valueOf).toSet(),
        severity = saved.get<String>("severity")?.let(EventSeverity::valueOf),
        actorId = saved["actor"],
        entityType = saved["entity"],
        dates = saved.get<String>("dates")?.let(DateFilter::valueOf) ?: DateFilter.ALL,
        onlyOpenAlerts = saved["openAlerts"] ?: false
    )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                ActivityViewModel(
                    createSavedStateHandle(), container.repositories.events, container.repositories.users, container.userMessages
                )
            }
        }
    }
}
