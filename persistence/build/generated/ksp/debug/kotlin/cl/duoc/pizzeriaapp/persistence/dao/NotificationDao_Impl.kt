package cl.duoc.pizzeriaapp.persistence.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import cl.duoc.pizzeriaapp.`data`.model.NotificationChannelType
import cl.duoc.pizzeriaapp.persistence.entity.NotificationEntity
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.IllegalArgumentException
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class NotificationDao_Impl(
  __db: RoomDatabase,
) : NotificationDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfNotificationEntity: EntityInsertAdapter<NotificationEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfNotificationEntity = object : EntityInsertAdapter<NotificationEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `notifications` (`id`,`recipientUserId`,`channel`,`title`,`body`,`createdAt`,`read`,`targetType`,`targetId`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NotificationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.recipientUserId)
        statement.bindText(3, __NotificationChannelType_enumToString(entity.channel))
        statement.bindText(4, entity.title)
        statement.bindText(5, entity.body)
        statement.bindLong(6, entity.createdAt)
        val _tmp: Int = if (entity.read) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        val _tmpTargetType: String? = entity.targetType
        if (_tmpTargetType == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpTargetType)
        }
        val _tmpTargetId: Long? = entity.targetId
        if (_tmpTargetId == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpTargetId)
        }
      }
    }
  }

  public override suspend fun insert(notification: NotificationEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfNotificationEntity.insertAndReturnId(_connection, notification)
    _result
  }

  public override fun observeFor(userId: Long): Flow<List<NotificationEntity>> {
    val _sql: String = "SELECT * FROM notifications WHERE recipientUserId = ? ORDER BY createdAt DESC, id DESC"
    return createFlow(__db, false, arrayOf("notifications")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, userId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRecipientUserId: Int = getColumnIndexOrThrow(_stmt, "recipientUserId")
        val _columnIndexOfChannel: Int = getColumnIndexOrThrow(_stmt, "channel")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfBody: Int = getColumnIndexOrThrow(_stmt, "body")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfRead: Int = getColumnIndexOrThrow(_stmt, "read")
        val _columnIndexOfTargetType: Int = getColumnIndexOrThrow(_stmt, "targetType")
        val _columnIndexOfTargetId: Int = getColumnIndexOrThrow(_stmt, "targetId")
        val _result: MutableList<NotificationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NotificationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRecipientUserId: Long
          _tmpRecipientUserId = _stmt.getLong(_columnIndexOfRecipientUserId)
          val _tmpChannel: NotificationChannelType
          _tmpChannel = __NotificationChannelType_stringToEnum(_stmt.getText(_columnIndexOfChannel))
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpBody: String
          _tmpBody = _stmt.getText(_columnIndexOfBody)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpRead: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfRead).toInt()
          _tmpRead = _tmp != 0
          val _tmpTargetType: String?
          if (_stmt.isNull(_columnIndexOfTargetType)) {
            _tmpTargetType = null
          } else {
            _tmpTargetType = _stmt.getText(_columnIndexOfTargetType)
          }
          val _tmpTargetId: Long?
          if (_stmt.isNull(_columnIndexOfTargetId)) {
            _tmpTargetId = null
          } else {
            _tmpTargetId = _stmt.getLong(_columnIndexOfTargetId)
          }
          _item = NotificationEntity(_tmpId,_tmpRecipientUserId,_tmpChannel,_tmpTitle,_tmpBody,_tmpCreatedAt,_tmpRead,_tmpTargetType,_tmpTargetId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeUnreadCount(userId: Long): Flow<Int> {
    val _sql: String = "SELECT COUNT(*) FROM notifications WHERE recipientUserId = ? AND read = 0"
    return createFlow(__db, false, arrayOf("notifications")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, userId)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findById(id: Long): NotificationEntity? {
    val _sql: String = "SELECT * FROM notifications WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRecipientUserId: Int = getColumnIndexOrThrow(_stmt, "recipientUserId")
        val _columnIndexOfChannel: Int = getColumnIndexOrThrow(_stmt, "channel")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfBody: Int = getColumnIndexOrThrow(_stmt, "body")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfRead: Int = getColumnIndexOrThrow(_stmt, "read")
        val _columnIndexOfTargetType: Int = getColumnIndexOrThrow(_stmt, "targetType")
        val _columnIndexOfTargetId: Int = getColumnIndexOrThrow(_stmt, "targetId")
        val _result: NotificationEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRecipientUserId: Long
          _tmpRecipientUserId = _stmt.getLong(_columnIndexOfRecipientUserId)
          val _tmpChannel: NotificationChannelType
          _tmpChannel = __NotificationChannelType_stringToEnum(_stmt.getText(_columnIndexOfChannel))
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpBody: String
          _tmpBody = _stmt.getText(_columnIndexOfBody)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpRead: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfRead).toInt()
          _tmpRead = _tmp != 0
          val _tmpTargetType: String?
          if (_stmt.isNull(_columnIndexOfTargetType)) {
            _tmpTargetType = null
          } else {
            _tmpTargetType = _stmt.getText(_columnIndexOfTargetType)
          }
          val _tmpTargetId: Long?
          if (_stmt.isNull(_columnIndexOfTargetId)) {
            _tmpTargetId = null
          } else {
            _tmpTargetId = _stmt.getLong(_columnIndexOfTargetId)
          }
          _result = NotificationEntity(_tmpId,_tmpRecipientUserId,_tmpChannel,_tmpTitle,_tmpBody,_tmpCreatedAt,_tmpRead,_tmpTargetType,_tmpTargetId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markRead(id: Long) {
    val _sql: String = "UPDATE notifications SET read = 1 WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markAllRead(userId: Long) {
    val _sql: String = "UPDATE notifications SET read = 1 WHERE recipientUserId = ? AND read = 0"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, userId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  private fun __NotificationChannelType_enumToString(_value: NotificationChannelType): String = when (_value) {
    NotificationChannelType.ORDERS -> "ORDERS"
    NotificationChannelType.ALERTS -> "ALERTS"
    NotificationChannelType.REMINDERS -> "REMINDERS"
    NotificationChannelType.SECURITY -> "SECURITY"
    NotificationChannelType.PROMOTIONS -> "PROMOTIONS"
  }

  private fun __NotificationChannelType_stringToEnum(_value: String): NotificationChannelType = when (_value) {
    "ORDERS" -> NotificationChannelType.ORDERS
    "ALERTS" -> NotificationChannelType.ALERTS
    "REMINDERS" -> NotificationChannelType.REMINDERS
    "SECURITY" -> NotificationChannelType.SECURITY
    "PROMOTIONS" -> NotificationChannelType.PROMOTIONS
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
