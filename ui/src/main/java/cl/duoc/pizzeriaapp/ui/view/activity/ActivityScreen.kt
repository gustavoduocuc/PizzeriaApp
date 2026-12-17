package cl.duoc.pizzeriaapp.ui.view.activity

import cl.duoc.pizzeriaapp.ui.components.EmptyState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.data.model.ActivityEvent
import cl.duoc.pizzeriaapp.data.model.EventSeverity
import cl.duoc.pizzeriaapp.data.model.EventStatus
import cl.duoc.pizzeriaapp.data.model.EventType
import cl.duoc.pizzeriaapp.data.service.DateFilter
import cl.duoc.pizzeriaapp.data.service.isOpenAlert
import cl.duoc.pizzeriaapp.data.service.localDateTime
import cl.duoc.pizzeriaapp.ui.R
import cl.duoc.pizzeriaapp.ui.components.FilterChipsRow
import cl.duoc.pizzeriaapp.ui.components.SearchField
import cl.duoc.pizzeriaapp.ui.viewmodel.ActivityUiState
import java.time.format.DateTimeFormatter

const val ACTIVITY_FILTERS_TAG = "activity_filters"
const val ACTIVITY_EXPORT_TAG = "activity_export"
/** Etiqueta de prueba del elemento. */
fun activityEventTag(id: Long) = "activity_event_$id"
/** Etiqueta de prueba del elemento. */
fun resolveEventTag(id: Long) = "resolve_event_$id"

private val DAY = DateTimeFormatter.ofPattern("dd-MM-yyyy")
private val TIME = DateTimeFormatter.ofPattern("HH:mm:ss")

val EventType.label: String
    get() = when (this) {
        EventType.LOGIN_SUCCESS -> "Ingreso"
        EventType.LOGIN_FAILED -> "Ingreso fallido"
        EventType.ACCOUNT_LOCKED -> "Cuenta bloqueada"
        EventType.PASSWORD_RESET_REQUESTED -> "Recuperación pedida"
        EventType.PASSWORD_RESET_COMPLETED -> "Recuperación completada"
        EventType.PASSWORD_CHANGED -> "Contraseña cambiada"
        EventType.ORDER_CREATED -> "Pedido creado"
        EventType.ORDER_UPDATED -> "Pedido editado"
        EventType.ORDER_STATUS_CHANGED -> "Cambio de estado"
        EventType.ORDER_CANCELLED -> "Pedido cancelado"
        EventType.ORDER_DELIVERED -> "Pedido entregado"
        EventType.ORDER_DELETED -> "Pedido eliminado"
        EventType.CUSTOMER_CREATED -> "Cliente creado"
        EventType.CUSTOMER_UPDATED -> "Cliente editado"
        EventType.CUSTOMER_DELETED -> "Cliente eliminado"
        EventType.PRODUCT_CREATED -> "Producto creado"
        EventType.PRODUCT_UPDATED -> "Producto editado"
        EventType.PRODUCT_DELETED -> "Producto eliminado"
        EventType.DELIVERY_PERSON_CREATED -> "Repartidor creado"
        EventType.DELIVERY_PERSON_UPDATED -> "Repartidor editado"
        EventType.USER_CREATED -> "Usuario creado"
        EventType.USER_UPDATED -> "Usuario editado"
        EventType.SYSTEM_ERROR -> "Error del sistema"
    }

private fun entityLabel(type: String) = when (type) {
    "order" -> "Pedidos"
    "customer" -> "Clientes"
    "product" -> "Productos"
    "delivery_person" -> "Repartidores"
    "user" -> "Cuentas"
    else -> type
}

/** Acciones que dispara el registro de actividad. */
data class ActivityActions(
    val onQuery: (String) -> Unit = {},
    val onType: (EventType) -> Unit = {},
    val onSeverity: (EventSeverity) -> Unit = {},
    val onActor: (Long) -> Unit = {},
    val onEntity: (String) -> Unit = {},
    val onDates: (DateFilter) -> Unit = {},
    val onOpenAlerts: () -> Unit = {},
    val onClear: () -> Unit = {},
    val onResolve: (Long) -> Unit = {},
    val onOpen: (ActivityEvent) -> Unit = {},
    val onExport: () -> Unit = {}
)

/** Registro de actividad agrupado por día, con filtros y acciones sobre cada evento. */
@Composable
fun ActivityScreen(state: ActivityUiState, actions: ActivityActions, modifier: Modifier = Modifier) {
    var moreFilters by rememberSaveable { mutableStateOf(false) }
    LazyColumn(modifier, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "filters") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SearchField(state.filter.query, actions.onQuery, stringResource(R.string.search_activity))
                FilterChipsRow(
                    EventSeverity.entries, { it == state.filter.severity },
                    { "${it.label} (${state.severityCounts[it] ?: 0})" }, actions.onSeverity
                )
                FilterChip(state.filter.onlyOpenAlerts, actions.onOpenAlerts, { Text(stringResource(R.string.only_open_alerts)) })
                Row {
                    TextButton(onClick = { moreFilters = !moreFilters }, modifier = Modifier.testTag(ACTIVITY_FILTERS_TAG)) {
                        Text(stringResource(R.string.filters_button))
                    }
                    TextButton(onClick = actions.onClear) { Text(stringResource(R.string.clear_filters)) }
                    TextButton(
                        onClick = actions.onExport, enabled = state.events.isNotEmpty(),
                        modifier = Modifier.testTag(ACTIVITY_EXPORT_TAG)
                    ) { Text(stringResource(R.string.export_button)) }
                }
                if (moreFilters) {
                    FilterChipsRow(DateFilter.entries, { it == state.filter.dates }, { it.label }, actions.onDates)
                    FilterChipsRow(state.actors.keys.toList(), { it == state.filter.actorId }, { state.actors.getValue(it) }, actions.onActor)
                    FilterChipsRow(state.entityTypes, { it == state.filter.entityType }, ::entityLabel, actions.onEntity)
                    FilterChipsRow(EventType.entries, { it in state.filter.types }, { it.label }, actions.onType)
                }
            }
        }
        if (state.events.isEmpty()) item(key = "empty") { EmptyState(stringResource(R.string.no_events)) }
        state.events.groupBy { it.localDateTime().toLocalDate() }.forEach { (day, events) ->
            stickyHeader(key = "day_$day") {
                Surface(Modifier.fillMaxWidth()) {
                    Text(day.format(DAY), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(vertical = 8.dp))
                }
            }
            items(events, key = { it.id }) { EventCard(it, actions, Modifier.animateItem()) }
        }
    }
}

@Composable
private fun EventCard(event: ActivityEvent, actions: ActivityActions, modifier: Modifier) {
    val (icon, color) = when (event.severity) {
        EventSeverity.INFO -> Icons.Filled.Info to MaterialTheme.colorScheme.primary
        EventSeverity.WARNING -> Icons.Filled.Warning to MaterialTheme.colorScheme.tertiary
        EventSeverity.ALERT -> Icons.Filled.Error to MaterialTheme.colorScheme.error
    }
    ElevatedCard(modifier.fillMaxWidth().testTag(activityEventTag(event.id))) {
        Row(
            Modifier.clickable { actions.onOpen(event) }.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = event.severity.label, tint = color)
            Column(Modifier.weight(1f)) {
                Text(event.message, style = MaterialTheme.typography.bodyLarge)
                Text("${event.type.label} · ${event.localDateTime().format(TIME)}", style = MaterialTheme.typography.bodySmall)
                if (event.severity == EventSeverity.ALERT && event.status == EventStatus.RESOLVED) {
                    Text(stringResource(R.string.resolved_label), style = MaterialTheme.typography.labelMedium)
                }
                if (event.isOpenAlert) {
                    TextButton(onClick = { actions.onResolve(event.id) }, modifier = Modifier.testTag(resolveEventTag(event.id))) {
                        Text(stringResource(R.string.resolve_button))
                    }
                }
            }
        }
    }
}
