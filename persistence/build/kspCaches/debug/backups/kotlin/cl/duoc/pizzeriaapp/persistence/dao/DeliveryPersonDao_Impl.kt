package cl.duoc.pizzeriaapp.persistence.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import cl.duoc.pizzeriaapp.persistence.entity.DeliveryPersonEntity
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Double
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
public class DeliveryPersonDao_Impl(
  __db: RoomDatabase,
) : DeliveryPersonDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfDeliveryPersonEntity: EntityInsertAdapter<DeliveryPersonEntity>

  private val __updateAdapterOfDeliveryPersonEntity:
      EntityDeleteOrUpdateAdapter<DeliveryPersonEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfDeliveryPersonEntity = object : EntityInsertAdapter<DeliveryPersonEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `delivery_people` (`id`,`name`,`phone`,`email`,`distanceKm`,`available`,`vehicle`,`active`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: DeliveryPersonEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.phone)
        val _tmpEmail: String? = entity.email
        if (_tmpEmail == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpEmail)
        }
        statement.bindDouble(5, entity.distanceKm)
        val _tmp: Int = if (entity.available) 1 else 0
        statement.bindLong(6, _tmp.toLong())
        val _tmpVehicle: String? = entity.vehicle
        if (_tmpVehicle == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpVehicle)
        }
        val _tmp_1: Int = if (entity.active) 1 else 0
        statement.bindLong(8, _tmp_1.toLong())
      }
    }
    this.__updateAdapterOfDeliveryPersonEntity = object : EntityDeleteOrUpdateAdapter<DeliveryPersonEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `delivery_people` SET `id` = ?,`name` = ?,`phone` = ?,`email` = ?,`distanceKm` = ?,`available` = ?,`vehicle` = ?,`active` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: DeliveryPersonEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.phone)
        val _tmpEmail: String? = entity.email
        if (_tmpEmail == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpEmail)
        }
        statement.bindDouble(5, entity.distanceKm)
        val _tmp: Int = if (entity.available) 1 else 0
        statement.bindLong(6, _tmp.toLong())
        val _tmpVehicle: String? = entity.vehicle
        if (_tmpVehicle == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpVehicle)
        }
        val _tmp_1: Int = if (entity.active) 1 else 0
        statement.bindLong(8, _tmp_1.toLong())
        statement.bindLong(9, entity.id)
      }
    }
  }

  public override suspend fun insert(person: DeliveryPersonEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfDeliveryPersonEntity.insertAndReturnId(_connection, person)
    _result
  }

  public override suspend fun update(person: DeliveryPersonEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfDeliveryPersonEntity.handle(_connection, person)
  }

  public override fun observeAll(): Flow<List<DeliveryPersonEntity>> {
    val _sql: String = "SELECT * FROM delivery_people ORDER BY id"
    return createFlow(__db, false, arrayOf("delivery_people")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _columnIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _columnIndexOfDistanceKm: Int = getColumnIndexOrThrow(_stmt, "distanceKm")
        val _columnIndexOfAvailable: Int = getColumnIndexOrThrow(_stmt, "available")
        val _columnIndexOfVehicle: Int = getColumnIndexOrThrow(_stmt, "vehicle")
        val _columnIndexOfActive: Int = getColumnIndexOrThrow(_stmt, "active")
        val _result: MutableList<DeliveryPersonEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: DeliveryPersonEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpPhone: String
          _tmpPhone = _stmt.getText(_columnIndexOfPhone)
          val _tmpEmail: String?
          if (_stmt.isNull(_columnIndexOfEmail)) {
            _tmpEmail = null
          } else {
            _tmpEmail = _stmt.getText(_columnIndexOfEmail)
          }
          val _tmpDistanceKm: Double
          _tmpDistanceKm = _stmt.getDouble(_columnIndexOfDistanceKm)
          val _tmpAvailable: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfAvailable).toInt()
          _tmpAvailable = _tmp != 0
          val _tmpVehicle: String?
          if (_stmt.isNull(_columnIndexOfVehicle)) {
            _tmpVehicle = null
          } else {
            _tmpVehicle = _stmt.getText(_columnIndexOfVehicle)
          }
          val _tmpActive: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfActive).toInt()
          _tmpActive = _tmp_1 != 0
          _item = DeliveryPersonEntity(_tmpId,_tmpName,_tmpPhone,_tmpEmail,_tmpDistanceKm,_tmpAvailable,_tmpVehicle,_tmpActive)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAll(): List<DeliveryPersonEntity> {
    val _sql: String = "SELECT * FROM delivery_people ORDER BY id"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _columnIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _columnIndexOfDistanceKm: Int = getColumnIndexOrThrow(_stmt, "distanceKm")
        val _columnIndexOfAvailable: Int = getColumnIndexOrThrow(_stmt, "available")
        val _columnIndexOfVehicle: Int = getColumnIndexOrThrow(_stmt, "vehicle")
        val _columnIndexOfActive: Int = getColumnIndexOrThrow(_stmt, "active")
        val _result: MutableList<DeliveryPersonEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: DeliveryPersonEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpPhone: String
          _tmpPhone = _stmt.getText(_columnIndexOfPhone)
          val _tmpEmail: String?
          if (_stmt.isNull(_columnIndexOfEmail)) {
            _tmpEmail = null
          } else {
            _tmpEmail = _stmt.getText(_columnIndexOfEmail)
          }
          val _tmpDistanceKm: Double
          _tmpDistanceKm = _stmt.getDouble(_columnIndexOfDistanceKm)
          val _tmpAvailable: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfAvailable).toInt()
          _tmpAvailable = _tmp != 0
          val _tmpVehicle: String?
          if (_stmt.isNull(_columnIndexOfVehicle)) {
            _tmpVehicle = null
          } else {
            _tmpVehicle = _stmt.getText(_columnIndexOfVehicle)
          }
          val _tmpActive: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfActive).toInt()
          _tmpActive = _tmp_1 != 0
          _item = DeliveryPersonEntity(_tmpId,_tmpName,_tmpPhone,_tmpEmail,_tmpDistanceKm,_tmpAvailable,_tmpVehicle,_tmpActive)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findById(id: Long): DeliveryPersonEntity? {
    val _sql: String = "SELECT * FROM delivery_people WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _columnIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _columnIndexOfDistanceKm: Int = getColumnIndexOrThrow(_stmt, "distanceKm")
        val _columnIndexOfAvailable: Int = getColumnIndexOrThrow(_stmt, "available")
        val _columnIndexOfVehicle: Int = getColumnIndexOrThrow(_stmt, "vehicle")
        val _columnIndexOfActive: Int = getColumnIndexOrThrow(_stmt, "active")
        val _result: DeliveryPersonEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpPhone: String
          _tmpPhone = _stmt.getText(_columnIndexOfPhone)
          val _tmpEmail: String?
          if (_stmt.isNull(_columnIndexOfEmail)) {
            _tmpEmail = null
          } else {
            _tmpEmail = _stmt.getText(_columnIndexOfEmail)
          }
          val _tmpDistanceKm: Double
          _tmpDistanceKm = _stmt.getDouble(_columnIndexOfDistanceKm)
          val _tmpAvailable: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfAvailable).toInt()
          _tmpAvailable = _tmp != 0
          val _tmpVehicle: String?
          if (_stmt.isNull(_columnIndexOfVehicle)) {
            _tmpVehicle = null
          } else {
            _tmpVehicle = _stmt.getText(_columnIndexOfVehicle)
          }
          val _tmpActive: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfActive).toInt()
          _tmpActive = _tmp_1 != 0
          _result = DeliveryPersonEntity(_tmpId,_tmpName,_tmpPhone,_tmpEmail,_tmpDistanceKm,_tmpAvailable,_tmpVehicle,_tmpActive)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setAvailable(id: Long, available: Boolean) {
    val _sql: String = "UPDATE delivery_people SET available = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (available) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
