package cl.duoc.pizzeriaapp.persistence.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import cl.duoc.pizzeriaapp.`data`.model.PizzaSize
import cl.duoc.pizzeriaapp.persistence.entity.CustomerEntity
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
public class CustomerDao_Impl(
  __db: RoomDatabase,
) : CustomerDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfCustomerEntity: EntityInsertAdapter<CustomerEntity>

  private val __deleteAdapterOfCustomerEntity: EntityDeleteOrUpdateAdapter<CustomerEntity>

  private val __updateAdapterOfCustomerEntity: EntityDeleteOrUpdateAdapter<CustomerEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfCustomerEntity = object : EntityInsertAdapter<CustomerEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `customers` (`id`,`name`,`phone`,`email`,`address`,`favoritePizza`,`preferredSize`,`preferenceNotes`,`acceptsPromotions`,`active`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CustomerEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.phone)
        val _tmpEmail: String? = entity.email
        if (_tmpEmail == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpEmail)
        }
        statement.bindText(5, entity.address)
        val _tmpFavoritePizza: String? = entity.favoritePizza
        if (_tmpFavoritePizza == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpFavoritePizza)
        }
        val _tmpPreferredSize: PizzaSize? = entity.preferredSize
        if (_tmpPreferredSize == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, __PizzaSize_enumToString(_tmpPreferredSize))
        }
        val _tmpPreferenceNotes: String? = entity.preferenceNotes
        if (_tmpPreferenceNotes == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpPreferenceNotes)
        }
        val _tmp: Int = if (entity.acceptsPromotions) 1 else 0
        statement.bindLong(9, _tmp.toLong())
        val _tmp_1: Int = if (entity.active) 1 else 0
        statement.bindLong(10, _tmp_1.toLong())
      }
    }
    this.__deleteAdapterOfCustomerEntity = object : EntityDeleteOrUpdateAdapter<CustomerEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `customers` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: CustomerEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfCustomerEntity = object : EntityDeleteOrUpdateAdapter<CustomerEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `customers` SET `id` = ?,`name` = ?,`phone` = ?,`email` = ?,`address` = ?,`favoritePizza` = ?,`preferredSize` = ?,`preferenceNotes` = ?,`acceptsPromotions` = ?,`active` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: CustomerEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.phone)
        val _tmpEmail: String? = entity.email
        if (_tmpEmail == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpEmail)
        }
        statement.bindText(5, entity.address)
        val _tmpFavoritePizza: String? = entity.favoritePizza
        if (_tmpFavoritePizza == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpFavoritePizza)
        }
        val _tmpPreferredSize: PizzaSize? = entity.preferredSize
        if (_tmpPreferredSize == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, __PizzaSize_enumToString(_tmpPreferredSize))
        }
        val _tmpPreferenceNotes: String? = entity.preferenceNotes
        if (_tmpPreferenceNotes == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpPreferenceNotes)
        }
        val _tmp: Int = if (entity.acceptsPromotions) 1 else 0
        statement.bindLong(9, _tmp.toLong())
        val _tmp_1: Int = if (entity.active) 1 else 0
        statement.bindLong(10, _tmp_1.toLong())
        statement.bindLong(11, entity.id)
      }
    }
  }

  public override suspend fun insert(customer: CustomerEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfCustomerEntity.insertAndReturnId(_connection, customer)
    _result
  }

  public override suspend fun delete(customer: CustomerEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfCustomerEntity.handle(_connection, customer)
  }

  public override suspend fun update(customer: CustomerEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfCustomerEntity.handle(_connection, customer)
  }

  public override fun observeAll(): Flow<List<CustomerEntity>> {
    val _sql: String = "SELECT * FROM customers ORDER BY id"
    return createFlow(__db, false, arrayOf("customers")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _columnIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _columnIndexOfAddress: Int = getColumnIndexOrThrow(_stmt, "address")
        val _columnIndexOfFavoritePizza: Int = getColumnIndexOrThrow(_stmt, "favoritePizza")
        val _columnIndexOfPreferredSize: Int = getColumnIndexOrThrow(_stmt, "preferredSize")
        val _columnIndexOfPreferenceNotes: Int = getColumnIndexOrThrow(_stmt, "preferenceNotes")
        val _columnIndexOfAcceptsPromotions: Int = getColumnIndexOrThrow(_stmt, "acceptsPromotions")
        val _columnIndexOfActive: Int = getColumnIndexOrThrow(_stmt, "active")
        val _result: MutableList<CustomerEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CustomerEntity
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
          val _tmpAddress: String
          _tmpAddress = _stmt.getText(_columnIndexOfAddress)
          val _tmpFavoritePizza: String?
          if (_stmt.isNull(_columnIndexOfFavoritePizza)) {
            _tmpFavoritePizza = null
          } else {
            _tmpFavoritePizza = _stmt.getText(_columnIndexOfFavoritePizza)
          }
          val _tmpPreferredSize: PizzaSize?
          if (_stmt.isNull(_columnIndexOfPreferredSize)) {
            _tmpPreferredSize = null
          } else {
            _tmpPreferredSize = __PizzaSize_stringToEnum(_stmt.getText(_columnIndexOfPreferredSize))
          }
          val _tmpPreferenceNotes: String?
          if (_stmt.isNull(_columnIndexOfPreferenceNotes)) {
            _tmpPreferenceNotes = null
          } else {
            _tmpPreferenceNotes = _stmt.getText(_columnIndexOfPreferenceNotes)
          }
          val _tmpAcceptsPromotions: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfAcceptsPromotions).toInt()
          _tmpAcceptsPromotions = _tmp != 0
          val _tmpActive: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfActive).toInt()
          _tmpActive = _tmp_1 != 0
          _item = CustomerEntity(_tmpId,_tmpName,_tmpPhone,_tmpEmail,_tmpAddress,_tmpFavoritePizza,_tmpPreferredSize,_tmpPreferenceNotes,_tmpAcceptsPromotions,_tmpActive)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAll(): List<CustomerEntity> {
    val _sql: String = "SELECT * FROM customers ORDER BY id"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _columnIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _columnIndexOfAddress: Int = getColumnIndexOrThrow(_stmt, "address")
        val _columnIndexOfFavoritePizza: Int = getColumnIndexOrThrow(_stmt, "favoritePizza")
        val _columnIndexOfPreferredSize: Int = getColumnIndexOrThrow(_stmt, "preferredSize")
        val _columnIndexOfPreferenceNotes: Int = getColumnIndexOrThrow(_stmt, "preferenceNotes")
        val _columnIndexOfAcceptsPromotions: Int = getColumnIndexOrThrow(_stmt, "acceptsPromotions")
        val _columnIndexOfActive: Int = getColumnIndexOrThrow(_stmt, "active")
        val _result: MutableList<CustomerEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CustomerEntity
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
          val _tmpAddress: String
          _tmpAddress = _stmt.getText(_columnIndexOfAddress)
          val _tmpFavoritePizza: String?
          if (_stmt.isNull(_columnIndexOfFavoritePizza)) {
            _tmpFavoritePizza = null
          } else {
            _tmpFavoritePizza = _stmt.getText(_columnIndexOfFavoritePizza)
          }
          val _tmpPreferredSize: PizzaSize?
          if (_stmt.isNull(_columnIndexOfPreferredSize)) {
            _tmpPreferredSize = null
          } else {
            _tmpPreferredSize = __PizzaSize_stringToEnum(_stmt.getText(_columnIndexOfPreferredSize))
          }
          val _tmpPreferenceNotes: String?
          if (_stmt.isNull(_columnIndexOfPreferenceNotes)) {
            _tmpPreferenceNotes = null
          } else {
            _tmpPreferenceNotes = _stmt.getText(_columnIndexOfPreferenceNotes)
          }
          val _tmpAcceptsPromotions: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfAcceptsPromotions).toInt()
          _tmpAcceptsPromotions = _tmp != 0
          val _tmpActive: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfActive).toInt()
          _tmpActive = _tmp_1 != 0
          _item = CustomerEntity(_tmpId,_tmpName,_tmpPhone,_tmpEmail,_tmpAddress,_tmpFavoritePizza,_tmpPreferredSize,_tmpPreferenceNotes,_tmpAcceptsPromotions,_tmpActive)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findById(id: Long): CustomerEntity? {
    val _sql: String = "SELECT * FROM customers WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _columnIndexOfEmail: Int = getColumnIndexOrThrow(_stmt, "email")
        val _columnIndexOfAddress: Int = getColumnIndexOrThrow(_stmt, "address")
        val _columnIndexOfFavoritePizza: Int = getColumnIndexOrThrow(_stmt, "favoritePizza")
        val _columnIndexOfPreferredSize: Int = getColumnIndexOrThrow(_stmt, "preferredSize")
        val _columnIndexOfPreferenceNotes: Int = getColumnIndexOrThrow(_stmt, "preferenceNotes")
        val _columnIndexOfAcceptsPromotions: Int = getColumnIndexOrThrow(_stmt, "acceptsPromotions")
        val _columnIndexOfActive: Int = getColumnIndexOrThrow(_stmt, "active")
        val _result: CustomerEntity?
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
          val _tmpAddress: String
          _tmpAddress = _stmt.getText(_columnIndexOfAddress)
          val _tmpFavoritePizza: String?
          if (_stmt.isNull(_columnIndexOfFavoritePizza)) {
            _tmpFavoritePizza = null
          } else {
            _tmpFavoritePizza = _stmt.getText(_columnIndexOfFavoritePizza)
          }
          val _tmpPreferredSize: PizzaSize?
          if (_stmt.isNull(_columnIndexOfPreferredSize)) {
            _tmpPreferredSize = null
          } else {
            _tmpPreferredSize = __PizzaSize_stringToEnum(_stmt.getText(_columnIndexOfPreferredSize))
          }
          val _tmpPreferenceNotes: String?
          if (_stmt.isNull(_columnIndexOfPreferenceNotes)) {
            _tmpPreferenceNotes = null
          } else {
            _tmpPreferenceNotes = _stmt.getText(_columnIndexOfPreferenceNotes)
          }
          val _tmpAcceptsPromotions: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfAcceptsPromotions).toInt()
          _tmpAcceptsPromotions = _tmp != 0
          val _tmpActive: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfActive).toInt()
          _tmpActive = _tmp_1 != 0
          _result = CustomerEntity(_tmpId,_tmpName,_tmpPhone,_tmpEmail,_tmpAddress,_tmpFavoritePizza,_tmpPreferredSize,_tmpPreferenceNotes,_tmpAcceptsPromotions,_tmpActive)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun count(): Int {
    val _sql: String = "SELECT COUNT(*) FROM customers"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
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

  private fun __PizzaSize_enumToString(_value: PizzaSize): String = when (_value) {
    PizzaSize.PERSONAL -> "PERSONAL"
    PizzaSize.MEDIUM -> "MEDIUM"
    PizzaSize.LARGE -> "LARGE"
    PizzaSize.FAMILY -> "FAMILY"
  }

  private fun __PizzaSize_stringToEnum(_value: String): PizzaSize = when (_value) {
    "PERSONAL" -> PizzaSize.PERSONAL
    "MEDIUM" -> PizzaSize.MEDIUM
    "LARGE" -> PizzaSize.LARGE
    "FAMILY" -> PizzaSize.FAMILY
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
