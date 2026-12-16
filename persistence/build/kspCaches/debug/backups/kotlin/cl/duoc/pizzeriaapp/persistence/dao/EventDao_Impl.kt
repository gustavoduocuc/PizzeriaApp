package cl.duoc.pizzeriaapp.persistence.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import cl.duoc.pizzeriaapp.`data`.model.EventSeverity
import cl.duoc.pizzeriaapp.`data`.model.EventStatus
import cl.duoc.pizzeriaapp.`data`.model.EventType
import cl.duoc.pizzeriaapp.persistence.entity.EventEntity
import javax.`annotation`.processing.Generated
import kotlin.IllegalArgumentException
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class EventDao_Impl(
  __db: RoomDatabase,
) : EventDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfEventEntity: EntityInsertAdapter<EventEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfEventEntity = object : EntityInsertAdapter<EventEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `events` (`id`,`timestamp`,`type`,`severity`,`actorUserId`,`entityType`,`entityId`,`message`,`status`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: EventEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.timestamp)
        statement.bindText(3, __EventType_enumToString(entity.type))
        statement.bindText(4, __EventSeverity_enumToString(entity.severity))
        val _tmpActorUserId: Long? = entity.actorUserId
        if (_tmpActorUserId == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpActorUserId)
        }
        val _tmpEntityType: String? = entity.entityType
        if (_tmpEntityType == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpEntityType)
        }
        val _tmpEntityId: Long? = entity.entityId
        if (_tmpEntityId == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpEntityId)
        }
        statement.bindText(8, entity.message)
        statement.bindText(9, __EventStatus_enumToString(entity.status))
      }
    }
  }

  public override suspend fun insert(event: EventEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfEventEntity.insertAndReturnId(_connection, event)
    _result
  }

  public override fun observeAll(): Flow<List<EventEntity>> {
    val _sql: String = "SELECT * FROM events ORDER BY timestamp DESC, id DESC"
    return createFlow(__db, false, arrayOf("events")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfSeverity: Int = getColumnIndexOrThrow(_stmt, "severity")
        val _columnIndexOfActorUserId: Int = getColumnIndexOrThrow(_stmt, "actorUserId")
        val _columnIndexOfEntityType: Int = getColumnIndexOrThrow(_stmt, "entityType")
        val _columnIndexOfEntityId: Int = getColumnIndexOrThrow(_stmt, "entityId")
        val _columnIndexOfMessage: Int = getColumnIndexOrThrow(_stmt, "message")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: MutableList<EventEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: EventEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpType: EventType
          _tmpType = __EventType_stringToEnum(_stmt.getText(_columnIndexOfType))
          val _tmpSeverity: EventSeverity
          _tmpSeverity = __EventSeverity_stringToEnum(_stmt.getText(_columnIndexOfSeverity))
          val _tmpActorUserId: Long?
          if (_stmt.isNull(_columnIndexOfActorUserId)) {
            _tmpActorUserId = null
          } else {
            _tmpActorUserId = _stmt.getLong(_columnIndexOfActorUserId)
          }
          val _tmpEntityType: String?
          if (_stmt.isNull(_columnIndexOfEntityType)) {
            _tmpEntityType = null
          } else {
            _tmpEntityType = _stmt.getText(_columnIndexOfEntityType)
          }
          val _tmpEntityId: Long?
          if (_stmt.isNull(_columnIndexOfEntityId)) {
            _tmpEntityId = null
          } else {
            _tmpEntityId = _stmt.getLong(_columnIndexOfEntityId)
          }
          val _tmpMessage: String
          _tmpMessage = _stmt.getText(_columnIndexOfMessage)
          val _tmpStatus: EventStatus
          _tmpStatus = __EventStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          _item = EventEntity(_tmpId,_tmpTimestamp,_tmpType,_tmpSeverity,_tmpActorUserId,_tmpEntityType,_tmpEntityId,_tmpMessage,_tmpStatus)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findByTypes(types: List<EventType>): List<EventEntity> {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT * FROM events WHERE type IN (")
    val _inputSize: Int = types.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(") ORDER BY timestamp DESC, id DESC")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: EventType in types) {
          _stmt.bindText(_argIndex, __EventType_enumToString(_item))
          _argIndex++
        }
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfSeverity: Int = getColumnIndexOrThrow(_stmt, "severity")
        val _columnIndexOfActorUserId: Int = getColumnIndexOrThrow(_stmt, "actorUserId")
        val _columnIndexOfEntityType: Int = getColumnIndexOrThrow(_stmt, "entityType")
        val _columnIndexOfEntityId: Int = getColumnIndexOrThrow(_stmt, "entityId")
        val _columnIndexOfMessage: Int = getColumnIndexOrThrow(_stmt, "message")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: MutableList<EventEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item_1: EventEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpType: EventType
          _tmpType = __EventType_stringToEnum(_stmt.getText(_columnIndexOfType))
          val _tmpSeverity: EventSeverity
          _tmpSeverity = __EventSeverity_stringToEnum(_stmt.getText(_columnIndexOfSeverity))
          val _tmpActorUserId: Long?
          if (_stmt.isNull(_columnIndexOfActorUserId)) {
            _tmpActorUserId = null
          } else {
            _tmpActorUserId = _stmt.getLong(_columnIndexOfActorUserId)
          }
          val _tmpEntityType: String?
          if (_stmt.isNull(_columnIndexOfEntityType)) {
            _tmpEntityType = null
          } else {
            _tmpEntityType = _stmt.getText(_columnIndexOfEntityType)
          }
          val _tmpEntityId: Long?
          if (_stmt.isNull(_columnIndexOfEntityId)) {
            _tmpEntityId = null
          } else {
            _tmpEntityId = _stmt.getLong(_columnIndexOfEntityId)
          }
          val _tmpMessage: String
          _tmpMessage = _stmt.getText(_columnIndexOfMessage)
          val _tmpStatus: EventStatus
          _tmpStatus = __EventStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          _item_1 = EventEntity(_tmpId,_tmpTimestamp,_tmpType,_tmpSeverity,_tmpActorUserId,_tmpEntityType,_tmpEntityId,_tmpMessage,_tmpStatus)
          _result.add(_item_1)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findById(id: Long): EventEntity? {
    val _sql: String = "SELECT * FROM events WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfSeverity: Int = getColumnIndexOrThrow(_stmt, "severity")
        val _columnIndexOfActorUserId: Int = getColumnIndexOrThrow(_stmt, "actorUserId")
        val _columnIndexOfEntityType: Int = getColumnIndexOrThrow(_stmt, "entityType")
        val _columnIndexOfEntityId: Int = getColumnIndexOrThrow(_stmt, "entityId")
        val _columnIndexOfMessage: Int = getColumnIndexOrThrow(_stmt, "message")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: EventEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpType: EventType
          _tmpType = __EventType_stringToEnum(_stmt.getText(_columnIndexOfType))
          val _tmpSeverity: EventSeverity
          _tmpSeverity = __EventSeverity_stringToEnum(_stmt.getText(_columnIndexOfSeverity))
          val _tmpActorUserId: Long?
          if (_stmt.isNull(_columnIndexOfActorUserId)) {
            _tmpActorUserId = null
          } else {
            _tmpActorUserId = _stmt.getLong(_columnIndexOfActorUserId)
          }
          val _tmpEntityType: String?
          if (_stmt.isNull(_columnIndexOfEntityType)) {
            _tmpEntityType = null
          } else {
            _tmpEntityType = _stmt.getText(_columnIndexOfEntityType)
          }
          val _tmpEntityId: Long?
          if (_stmt.isNull(_columnIndexOfEntityId)) {
            _tmpEntityId = null
          } else {
            _tmpEntityId = _stmt.getLong(_columnIndexOfEntityId)
          }
          val _tmpMessage: String
          _tmpMessage = _stmt.getText(_columnIndexOfMessage)
          val _tmpStatus: EventStatus
          _tmpStatus = __EventStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          _result = EventEntity(_tmpId,_tmpTimestamp,_tmpType,_tmpSeverity,_tmpActorUserId,_tmpEntityType,_tmpEntityId,_tmpMessage,_tmpStatus)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setStatus(id: Long, status: EventStatus) {
    val _sql: String = "UPDATE events SET status = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, __EventStatus_enumToString(status))
        _argIndex = 2
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  private fun __EventType_enumToString(_value: EventType): String = when (_value) {
    EventType.LOGIN_SUCCESS -> "LOGIN_SUCCESS"
    EventType.LOGIN_FAILED -> "LOGIN_FAILED"
    EventType.ACCOUNT_LOCKED -> "ACCOUNT_LOCKED"
    EventType.PASSWORD_RESET_REQUESTED -> "PASSWORD_RESET_REQUESTED"
    EventType.PASSWORD_RESET_COMPLETED -> "PASSWORD_RESET_COMPLETED"
    EventType.PASSWORD_CHANGED -> "PASSWORD_CHANGED"
    EventType.ORDER_CREATED -> "ORDER_CREATED"
    EventType.ORDER_UPDATED -> "ORDER_UPDATED"
    EventType.ORDER_STATUS_CHANGED -> "ORDER_STATUS_CHANGED"
    EventType.ORDER_CANCELLED -> "ORDER_CANCELLED"
    EventType.ORDER_DELIVERED -> "ORDER_DELIVERED"
    EventType.ORDER_DELETED -> "ORDER_DELETED"
    EventType.CUSTOMER_CREATED -> "CUSTOMER_CREATED"
    EventType.CUSTOMER_UPDATED -> "CUSTOMER_UPDATED"
    EventType.CUSTOMER_DELETED -> "CUSTOMER_DELETED"
    EventType.PRODUCT_CREATED -> "PRODUCT_CREATED"
    EventType.PRODUCT_UPDATED -> "PRODUCT_UPDATED"
    EventType.PRODUCT_DELETED -> "PRODUCT_DELETED"
    EventType.DELIVERY_PERSON_CREATED -> "DELIVERY_PERSON_CREATED"
    EventType.DELIVERY_PERSON_UPDATED -> "DELIVERY_PERSON_UPDATED"
    EventType.USER_CREATED -> "USER_CREATED"
    EventType.USER_UPDATED -> "USER_UPDATED"
    EventType.SYSTEM_ERROR -> "SYSTEM_ERROR"
  }

  private fun __EventSeverity_enumToString(_value: EventSeverity): String = when (_value) {
    EventSeverity.INFO -> "INFO"
    EventSeverity.WARNING -> "WARNING"
    EventSeverity.ALERT -> "ALERT"
  }

  private fun __EventStatus_enumToString(_value: EventStatus): String = when (_value) {
    EventStatus.OPEN -> "OPEN"
    EventStatus.RESOLVED -> "RESOLVED"
  }

  private fun __EventType_stringToEnum(_value: String): EventType = when (_value) {
    "LOGIN_SUCCESS" -> EventType.LOGIN_SUCCESS
    "LOGIN_FAILED" -> EventType.LOGIN_FAILED
    "ACCOUNT_LOCKED" -> EventType.ACCOUNT_LOCKED
    "PASSWORD_RESET_REQUESTED" -> EventType.PASSWORD_RESET_REQUESTED
    "PASSWORD_RESET_COMPLETED" -> EventType.PASSWORD_RESET_COMPLETED
    "PASSWORD_CHANGED" -> EventType.PASSWORD_CHANGED
    "ORDER_CREATED" -> EventType.ORDER_CREATED
    "ORDER_UPDATED" -> EventType.ORDER_UPDATED
    "ORDER_STATUS_CHANGED" -> EventType.ORDER_STATUS_CHANGED
    "ORDER_CANCELLED" -> EventType.ORDER_CANCELLED
    "ORDER_DELIVERED" -> EventType.ORDER_DELIVERED
    "ORDER_DELETED" -> EventType.ORDER_DELETED
    "CUSTOMER_CREATED" -> EventType.CUSTOMER_CREATED
    "CUSTOMER_UPDATED" -> EventType.CUSTOMER_UPDATED
    "CUSTOMER_DELETED" -> EventType.CUSTOMER_DELETED
    "PRODUCT_CREATED" -> EventType.PRODUCT_CREATED
    "PRODUCT_UPDATED" -> EventType.PRODUCT_UPDATED
    "PRODUCT_DELETED" -> EventType.PRODUCT_DELETED
    "DELIVERY_PERSON_CREATED" -> EventType.DELIVERY_PERSON_CREATED
    "DELIVERY_PERSON_UPDATED" -> EventType.DELIVERY_PERSON_UPDATED
    "USER_CREATED" -> EventType.USER_CREATED
    "USER_UPDATED" -> EventType.USER_UPDATED
    "SYSTEM_ERROR" -> EventType.SYSTEM_ERROR
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  private fun __EventSeverity_stringToEnum(_value: String): EventSeverity = when (_value) {
    "INFO" -> EventSeverity.INFO
    "WARNING" -> EventSeverity.WARNING
    "ALERT" -> EventSeverity.ALERT
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  private fun __EventStatus_stringToEnum(_value: String): EventStatus = when (_value) {
    "OPEN" -> EventStatus.OPEN
    "RESOLVED" -> EventStatus.RESOLVED
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
