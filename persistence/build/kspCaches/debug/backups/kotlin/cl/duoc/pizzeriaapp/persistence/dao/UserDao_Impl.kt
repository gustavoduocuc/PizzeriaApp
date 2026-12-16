package cl.duoc.pizzeriaapp.persistence.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import cl.duoc.pizzeriaapp.`data`.model.Role
import cl.duoc.pizzeriaapp.persistence.entity.UserEntity
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.IllegalArgumentException
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class UserDao_Impl(
  __db: RoomDatabase,
) : UserDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfUserEntity: EntityInsertAdapter<UserEntity>

  private val __updateAdapterOfUserEntity: EntityDeleteOrUpdateAdapter<UserEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfUserEntity = object : EntityInsertAdapter<UserEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `users` (`id`,`email`,`displayName`,`passwordHash`,`role`,`active`,`mustChangePassword`,`failedAttempts`,`lockedUntilMillis`,`customerId`,`deliveryPersonId`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: UserEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.email)
        statement.bindText(3, entity.displayName)
        statement.bindText(4, entity.passwordHash)
        statement.bindText(5, __Role_enumToString(entity.role))
        val _tmp: Int = if (entity.active) 1 else 0
        statement.bindLong(6, _tmp.toLong())
        val _tmp_1: Int = if (entity.mustChangePassword) 1 else 0
        statement.bindLong(7, _tmp_1.toLong())
        statement.bindLong(8, entity.failedAttempts.toLong())
        val _tmpLockedUntilMillis: Long? = entity.lockedUntilMillis
        if (_tmpLockedUntilMillis == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpLockedUntilMillis)
        }
        val _tmpCustomerId: Long? = entity.customerId
        if (_tmpCustomerId == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpCustomerId)
        }
        val _tmpDeliveryPersonId: Long? = entity.deliveryPersonId
        if (_tmpDeliveryPersonId == null) {
          statement.bindNull(11)
        } else {
          statement.bindLong(11, _tmpDeliveryPersonId)
        }
      }
    }
    this.__updateAdapterOfUserEntity = object : EntityDeleteOrUpdateAdapter<UserEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `users` SET `id` = ?,`email` = ?,`displayName` = ?,`passwordHash` = ?,`role` = ?,`active` = ?,`mustChangePassword` = ?,`failedAttempts` = ?,`lockedUntilMillis` = ?,`customerId` = ?,`deliveryPersonId` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: UserEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.email)
        statement.bindText(3, entity.displayName)
        statement.bindText(4, entity.passwordHash)
        statement.bindText(5, __Role_enumToString(entity.role))
        val _tmp: Int = if (entity.active) 1 else 0
        statement.bindLong(6, _tmp.toLong())
        val _tmp_1: Int = if (entity.mustChangePassword) 1 else 0
        statement.bindLong(7, _tmp_1.toLong())
        statement.bindLong(8, entity.failedAttempts.toLong())
        val _tmpLockedUntilMillis: Long? = entity.lockedUntilMillis
        if (_tmpLockedUntilMillis == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpLockedUntilMillis)
        }
        val _tmpCustomerId: Long? = entity.customerId
        if (_tmpCustomerId == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpCustomerId)
        }
        val _tmpDeliveryPersonId: Long? = entity.deliveryPersonId
        if (_tmpDeliveryPersonId == null) {
          statement.bindNull(11)
        } else {
          statement.bindLong(11, _tmpDeliveryPersonId)
        }
        statement.bindLong(12, entity.id)
      }
    }
  }

  public override suspend fun insert(user: UserEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfUserEntity.insertAndReturnId(_connection, user)
    _result
  }

  public override suspend fun update(user: UserEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfUserEntity.handle(_connection, user)
  }

  public override fun observeAll(): Flow<List<UserEntity>> {
    val _sql: String = "SELECT * FROM users ORDER BY id"
    return createFlow(__db, false, arrayOf("users")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _columnIndexOfDisplayName: Int = getColumnIndexOrThrow(_stmt, "displayName")
        val _columnIndexOfPasswordHash: Int = getColumnIndexOrThrow(_stmt, "passwordHash")
        val _columnIndexOfRole: Int = getColumnIndexOrThrow(_stmt, "role")
        val _columnIndexOfActive: Int = getColumnIndexOrThrow(_stmt, "active")
        val _columnIndexOfMustChangePassword: Int = getColumnIndexOrThrow(_stmt, "mustChangePassword")
        val _columnIndexOfFailedAttempts: Int = getColumnIndexOrThrow(_stmt, "failedAttempts")
        val _columnIndexOfLockedUntilMillis: Int = getColumnIndexOrThrow(_stmt, "lockedUntilMillis")
        val _columnIndexOfCustomerId: Int = getColumnIndexOrThrow(_stmt, "customerId")
        val _columnIndexOfDeliveryPersonId: Int = getColumnIndexOrThrow(_stmt, "deliveryPersonId")
        val _result: MutableList<UserEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: UserEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpEmail: String
          _tmpEmail = _stmt.getText(_columnIndexOfEmail)
          val _tmpDisplayName: String
          _tmpDisplayName = _stmt.getText(_columnIndexOfDisplayName)
          val _tmpPasswordHash: String
          _tmpPasswordHash = _stmt.getText(_columnIndexOfPasswordHash)
          val _tmpRole: Role
          _tmpRole = __Role_stringToEnum(_stmt.getText(_columnIndexOfRole))
          val _tmpActive: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfActive).toInt()
          _tmpActive = _tmp != 0
          val _tmpMustChangePassword: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfMustChangePassword).toInt()
          _tmpMustChangePassword = _tmp_1 != 0
          val _tmpFailedAttempts: Int
          _tmpFailedAttempts = _stmt.getLong(_columnIndexOfFailedAttempts).toInt()
          val _tmpLockedUntilMillis: Long?
          if (_stmt.isNull(_columnIndexOfLockedUntilMillis)) {
            _tmpLockedUntilMillis = null
          } else {
            _tmpLockedUntilMillis = _stmt.getLong(_columnIndexOfLockedUntilMillis)
          }
          val _tmpCustomerId: Long?
          if (_stmt.isNull(_columnIndexOfCustomerId)) {
            _tmpCustomerId = null
          } else {
            _tmpCustomerId = _stmt.getLong(_columnIndexOfCustomerId)
          }
          val _tmpDeliveryPersonId: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpDeliveryPersonId = null
          } else {
            _tmpDeliveryPersonId = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          _item = UserEntity(_tmpId,_tmpEmail,_tmpDisplayName,_tmpPasswordHash,_tmpRole,_tmpActive,_tmpMustChangePassword,_tmpFailedAttempts,_tmpLockedUntilMillis,_tmpCustomerId,_tmpDeliveryPersonId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findByEmail(email: String): UserEntity? {
    val _sql: String = "SELECT * FROM users WHERE email = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, email)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _columnIndexOfDisplayName: Int = getColumnIndexOrThrow(_stmt, "displayName")
        val _columnIndexOfPasswordHash: Int = getColumnIndexOrThrow(_stmt, "passwordHash")
        val _columnIndexOfRole: Int = getColumnIndexOrThrow(_stmt, "role")
        val _columnIndexOfActive: Int = getColumnIndexOrThrow(_stmt, "active")
        val _columnIndexOfMustChangePassword: Int = getColumnIndexOrThrow(_stmt, "mustChangePassword")
        val _columnIndexOfFailedAttempts: Int = getColumnIndexOrThrow(_stmt, "failedAttempts")
        val _columnIndexOfLockedUntilMillis: Int = getColumnIndexOrThrow(_stmt, "lockedUntilMillis")
        val _columnIndexOfCustomerId: Int = getColumnIndexOrThrow(_stmt, "customerId")
        val _columnIndexOfDeliveryPersonId: Int = getColumnIndexOrThrow(_stmt, "deliveryPersonId")
        val _result: UserEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpEmail: String
          _tmpEmail = _stmt.getText(_columnIndexOfEmail)
          val _tmpDisplayName: String
          _tmpDisplayName = _stmt.getText(_columnIndexOfDisplayName)
          val _tmpPasswordHash: String
          _tmpPasswordHash = _stmt.getText(_columnIndexOfPasswordHash)
          val _tmpRole: Role
          _tmpRole = __Role_stringToEnum(_stmt.getText(_columnIndexOfRole))
          val _tmpActive: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfActive).toInt()
          _tmpActive = _tmp != 0
          val _tmpMustChangePassword: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfMustChangePassword).toInt()
          _tmpMustChangePassword = _tmp_1 != 0
          val _tmpFailedAttempts: Int
          _tmpFailedAttempts = _stmt.getLong(_columnIndexOfFailedAttempts).toInt()
          val _tmpLockedUntilMillis: Long?
          if (_stmt.isNull(_columnIndexOfLockedUntilMillis)) {
            _tmpLockedUntilMillis = null
          } else {
            _tmpLockedUntilMillis = _stmt.getLong(_columnIndexOfLockedUntilMillis)
          }
          val _tmpCustomerId: Long?
          if (_stmt.isNull(_columnIndexOfCustomerId)) {
            _tmpCustomerId = null
          } else {
            _tmpCustomerId = _stmt.getLong(_columnIndexOfCustomerId)
          }
          val _tmpDeliveryPersonId: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpDeliveryPersonId = null
          } else {
            _tmpDeliveryPersonId = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          _result = UserEntity(_tmpId,_tmpEmail,_tmpDisplayName,_tmpPasswordHash,_tmpRole,_tmpActive,_tmpMustChangePassword,_tmpFailedAttempts,_tmpLockedUntilMillis,_tmpCustomerId,_tmpDeliveryPersonId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findById(id: Long): UserEntity? {
    val _sql: String = "SELECT * FROM users WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _columnIndexOfDisplayName: Int = getColumnIndexOrThrow(_stmt, "displayName")
        val _columnIndexOfPasswordHash: Int = getColumnIndexOrThrow(_stmt, "passwordHash")
        val _columnIndexOfRole: Int = getColumnIndexOrThrow(_stmt, "role")
        val _columnIndexOfActive: Int = getColumnIndexOrThrow(_stmt, "active")
        val _columnIndexOfMustChangePassword: Int = getColumnIndexOrThrow(_stmt, "mustChangePassword")
        val _columnIndexOfFailedAttempts: Int = getColumnIndexOrThrow(_stmt, "failedAttempts")
        val _columnIndexOfLockedUntilMillis: Int = getColumnIndexOrThrow(_stmt, "lockedUntilMillis")
        val _columnIndexOfCustomerId: Int = getColumnIndexOrThrow(_stmt, "customerId")
        val _columnIndexOfDeliveryPersonId: Int = getColumnIndexOrThrow(_stmt, "deliveryPersonId")
        val _result: UserEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpEmail: String
          _tmpEmail = _stmt.getText(_columnIndexOfEmail)
          val _tmpDisplayName: String
          _tmpDisplayName = _stmt.getText(_columnIndexOfDisplayName)
          val _tmpPasswordHash: String
          _tmpPasswordHash = _stmt.getText(_columnIndexOfPasswordHash)
          val _tmpRole: Role
          _tmpRole = __Role_stringToEnum(_stmt.getText(_columnIndexOfRole))
          val _tmpActive: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfActive).toInt()
          _tmpActive = _tmp != 0
          val _tmpMustChangePassword: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfMustChangePassword).toInt()
          _tmpMustChangePassword = _tmp_1 != 0
          val _tmpFailedAttempts: Int
          _tmpFailedAttempts = _stmt.getLong(_columnIndexOfFailedAttempts).toInt()
          val _tmpLockedUntilMillis: Long?
          if (_stmt.isNull(_columnIndexOfLockedUntilMillis)) {
            _tmpLockedUntilMillis = null
          } else {
            _tmpLockedUntilMillis = _stmt.getLong(_columnIndexOfLockedUntilMillis)
          }
          val _tmpCustomerId: Long?
          if (_stmt.isNull(_columnIndexOfCustomerId)) {
            _tmpCustomerId = null
          } else {
            _tmpCustomerId = _stmt.getLong(_columnIndexOfCustomerId)
          }
          val _tmpDeliveryPersonId: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpDeliveryPersonId = null
          } else {
            _tmpDeliveryPersonId = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          _result = UserEntity(_tmpId,_tmpEmail,_tmpDisplayName,_tmpPasswordHash,_tmpRole,_tmpActive,_tmpMustChangePassword,_tmpFailedAttempts,_tmpLockedUntilMillis,_tmpCustomerId,_tmpDeliveryPersonId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  private fun __Role_enumToString(_value: Role): String = when (_value) {
    Role.ADMIN -> "ADMIN"
    Role.DELIVERY -> "DELIVERY"
    Role.CUSTOMER -> "CUSTOMER"
  }

  private fun __Role_stringToEnum(_value: String): Role = when (_value) {
    "ADMIN" -> Role.ADMIN
    "DELIVERY" -> Role.DELIVERY
    "CUSTOMER" -> Role.CUSTOMER
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
