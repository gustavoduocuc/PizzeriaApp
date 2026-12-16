package cl.duoc.pizzeriaapp.persistence.dao

import androidx.collection.LongSparseArray
import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndex
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.room.util.recursiveFetchLongSparseArray
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import cl.duoc.pizzeriaapp.`data`.model.DeliveryType
import cl.duoc.pizzeriaapp.`data`.model.OrderStatus
import cl.duoc.pizzeriaapp.`data`.model.PizzaSize
import cl.duoc.pizzeriaapp.`data`.model.ProductCategory
import cl.duoc.pizzeriaapp.persistence.entity.Converters
import cl.duoc.pizzeriaapp.persistence.entity.CustomerEntity
import cl.duoc.pizzeriaapp.persistence.entity.DeliveryPersonEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderItemEntity
import cl.duoc.pizzeriaapp.persistence.entity.ProductEntity
import cl.duoc.pizzeriaapp.persistence.entity.ProductKind
import java.time.LocalDate
import java.time.LocalTime
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Double
import kotlin.IllegalArgumentException
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class OrderDao_Impl(
  __db: RoomDatabase,
) : OrderDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfOrderEntity: EntityInsertAdapter<OrderEntity>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfOrderItemEntity: EntityInsertAdapter<OrderItemEntity>

  private val __updateAdapterOfOrderEntity: EntityDeleteOrUpdateAdapter<OrderEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfOrderEntity = object : EntityInsertAdapter<OrderEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `orders` (`id`,`customerId`,`deliveryPersonId`,`notes`,`date`,`status`,`deliveryType`,`deliveryAddress`,`deliveryInstructions`,`preferredTime`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: OrderEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.customerId)
        val _tmpDeliveryPersonId: Long? = entity.deliveryPersonId
        if (_tmpDeliveryPersonId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpDeliveryPersonId)
        }
        val _tmpNotes: String? = entity.notes
        if (_tmpNotes == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpNotes)
        }
        val _tmp: Long? = __converters.dateToEpochDay(entity.date)
        if (_tmp == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmp)
        }
        statement.bindText(6, __OrderStatus_enumToString(entity.status))
        statement.bindText(7, __DeliveryType_enumToString(entity.deliveryType))
        val _tmpDeliveryAddress: String? = entity.deliveryAddress
        if (_tmpDeliveryAddress == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpDeliveryAddress)
        }
        val _tmpDeliveryInstructions: String? = entity.deliveryInstructions
        if (_tmpDeliveryInstructions == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpDeliveryInstructions)
        }
        val _tmpPreferredTime: LocalTime? = entity.preferredTime
        val _tmp_1: Int? = __converters.timeToSecondOfDay(_tmpPreferredTime)
        if (_tmp_1 == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmp_1.toLong())
        }
        statement.bindLong(11, entity.createdAt)
      }
    }
    this.__insertAdapterOfOrderItemEntity = object : EntityInsertAdapter<OrderItemEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `order_items` (`id`,`orderId`,`productId`,`size`,`extraIds`,`quantity`,`unitPrice`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: OrderItemEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.orderId)
        statement.bindLong(3, entity.productId)
        statement.bindText(4, __PizzaSize_enumToString(entity.size))
        val _tmp: String? = __converters.idsToText(entity.extraIds)
        if (_tmp == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmp)
        }
        statement.bindLong(6, entity.quantity.toLong())
        statement.bindDouble(7, entity.unitPrice)
      }
    }
    this.__updateAdapterOfOrderEntity = object : EntityDeleteOrUpdateAdapter<OrderEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `orders` SET `id` = ?,`customerId` = ?,`deliveryPersonId` = ?,`notes` = ?,`date` = ?,`status` = ?,`deliveryType` = ?,`deliveryAddress` = ?,`deliveryInstructions` = ?,`preferredTime` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: OrderEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.customerId)
        val _tmpDeliveryPersonId: Long? = entity.deliveryPersonId
        if (_tmpDeliveryPersonId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpDeliveryPersonId)
        }
        val _tmpNotes: String? = entity.notes
        if (_tmpNotes == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpNotes)
        }
        val _tmp: Long? = __converters.dateToEpochDay(entity.date)
        if (_tmp == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmp)
        }
        statement.bindText(6, __OrderStatus_enumToString(entity.status))
        statement.bindText(7, __DeliveryType_enumToString(entity.deliveryType))
        val _tmpDeliveryAddress: String? = entity.deliveryAddress
        if (_tmpDeliveryAddress == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpDeliveryAddress)
        }
        val _tmpDeliveryInstructions: String? = entity.deliveryInstructions
        if (_tmpDeliveryInstructions == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpDeliveryInstructions)
        }
        val _tmpPreferredTime: LocalTime? = entity.preferredTime
        val _tmp_1: Int? = __converters.timeToSecondOfDay(_tmpPreferredTime)
        if (_tmp_1 == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmp_1.toLong())
        }
        statement.bindLong(11, entity.createdAt)
        statement.bindLong(12, entity.id)
      }
    }
  }

  public override suspend fun insert(order: OrderEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfOrderEntity.insertAndReturnId(_connection, order)
    _result
  }

  public override suspend fun insertItems(items: List<OrderItemEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfOrderItemEntity.insert(_connection, items)
  }

  public override suspend fun update(order: OrderEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfOrderEntity.handle(_connection, order)
  }

  public override fun observeWithDetails(): Flow<List<OrderWithDetails>> {
    val _sql: String = "SELECT * FROM orders ORDER BY id"
    return createFlow(__db, true, arrayOf("customers", "delivery_people", "products", "order_items", "orders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCustomerId: Int = getColumnIndexOrThrow(_stmt, "customerId")
        val _columnIndexOfDeliveryPersonId: Int = getColumnIndexOrThrow(_stmt, "deliveryPersonId")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfDeliveryType: Int = getColumnIndexOrThrow(_stmt, "deliveryType")
        val _columnIndexOfDeliveryAddress: Int = getColumnIndexOrThrow(_stmt, "deliveryAddress")
        val _columnIndexOfDeliveryInstructions: Int = getColumnIndexOrThrow(_stmt, "deliveryInstructions")
        val _columnIndexOfPreferredTime: Int = getColumnIndexOrThrow(_stmt, "preferredTime")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _collectionCustomer: LongSparseArray<CustomerEntity?> = LongSparseArray<CustomerEntity?>()
        val _collectionDeliveryPerson: LongSparseArray<DeliveryPersonEntity?> = LongSparseArray<DeliveryPersonEntity?>()
        val _collectionItems: LongSparseArray<MutableList<OrderItemWithProduct>> = LongSparseArray<MutableList<OrderItemWithProduct>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfCustomerId)
          _collectionCustomer.put(_tmpKey, null)
          val _tmpKey_1: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpKey_1 = null
          } else {
            _tmpKey_1 = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          if (_tmpKey_1 != null) {
            _collectionDeliveryPerson.put(_tmpKey_1, null)
          }
          val _tmpKey_2: Long
          _tmpKey_2 = _stmt.getLong(_columnIndexOfId)
          if (!_collectionItems.containsKey(_tmpKey_2)) {
            _collectionItems.put(_tmpKey_2, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipcustomersAsclDuocPizzeriaappPersistenceEntityCustomerEntity(_connection, _collectionCustomer)
        __fetchRelationshipdeliveryPeopleAsclDuocPizzeriaappPersistenceEntityDeliveryPersonEntity(_connection, _collectionDeliveryPerson)
        __fetchRelationshiporderItemsAsclDuocPizzeriaappPersistenceDaoOrderItemWithProduct(_connection, _collectionItems)
        val _result: MutableList<OrderWithDetails> = mutableListOf()
        while (_stmt.step()) {
          val _item: OrderWithDetails
          val _tmpOrder: OrderEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCustomerId: Long
          _tmpCustomerId = _stmt.getLong(_columnIndexOfCustomerId)
          val _tmpDeliveryPersonId: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpDeliveryPersonId = null
          } else {
            _tmpDeliveryPersonId = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          val _tmpNotes: String?
          if (_stmt.isNull(_columnIndexOfNotes)) {
            _tmpNotes = null
          } else {
            _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          }
          val _tmpDate: LocalDate
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfDate)
          }
          val _tmp_1: LocalDate? = __converters.epochDayToDate(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpDate = _tmp_1
          }
          val _tmpStatus: OrderStatus
          _tmpStatus = __OrderStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          val _tmpDeliveryType: DeliveryType
          _tmpDeliveryType = __DeliveryType_stringToEnum(_stmt.getText(_columnIndexOfDeliveryType))
          val _tmpDeliveryAddress: String?
          if (_stmt.isNull(_columnIndexOfDeliveryAddress)) {
            _tmpDeliveryAddress = null
          } else {
            _tmpDeliveryAddress = _stmt.getText(_columnIndexOfDeliveryAddress)
          }
          val _tmpDeliveryInstructions: String?
          if (_stmt.isNull(_columnIndexOfDeliveryInstructions)) {
            _tmpDeliveryInstructions = null
          } else {
            _tmpDeliveryInstructions = _stmt.getText(_columnIndexOfDeliveryInstructions)
          }
          val _tmpPreferredTime: LocalTime?
          val _tmp_2: Int?
          if (_stmt.isNull(_columnIndexOfPreferredTime)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getLong(_columnIndexOfPreferredTime).toInt()
          }
          _tmpPreferredTime = __converters.secondOfDayToTime(_tmp_2)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _tmpOrder = OrderEntity(_tmpId,_tmpCustomerId,_tmpDeliveryPersonId,_tmpNotes,_tmpDate,_tmpStatus,_tmpDeliveryType,_tmpDeliveryAddress,_tmpDeliveryInstructions,_tmpPreferredTime,_tmpCreatedAt)
          val _tmpCustomer: CustomerEntity?
          val _tmpKey_3: Long
          _tmpKey_3 = _stmt.getLong(_columnIndexOfCustomerId)
          _tmpCustomer = _collectionCustomer.get(_tmpKey_3)
          if (_tmpCustomer == null) {
            error("Relationship item 'customer' was expected to be NON-NULL but is NULL in @Relation involving a parent column named 'customerId' and entityColumn named 'id'.")
          }
          val _tmpDeliveryPerson: DeliveryPersonEntity?
          val _tmpKey_4: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpKey_4 = null
          } else {
            _tmpKey_4 = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          if (_tmpKey_4 != null) {
            _tmpDeliveryPerson = _collectionDeliveryPerson.get(_tmpKey_4)
          } else {
            _tmpDeliveryPerson = null
          }
          val _tmpItemsCollection: MutableList<OrderItemWithProduct>
          val _tmpKey_5: Long
          _tmpKey_5 = _stmt.getLong(_columnIndexOfId)
          _tmpItemsCollection = checkNotNull(_collectionItems.get(_tmpKey_5))
          _item = OrderWithDetails(_tmpOrder,_tmpCustomer,_tmpDeliveryPerson,_tmpItemsCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findWithDetails(id: Long): OrderWithDetails? {
    val _sql: String = "SELECT * FROM orders WHERE id = ?"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCustomerId: Int = getColumnIndexOrThrow(_stmt, "customerId")
        val _columnIndexOfDeliveryPersonId: Int = getColumnIndexOrThrow(_stmt, "deliveryPersonId")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfDeliveryType: Int = getColumnIndexOrThrow(_stmt, "deliveryType")
        val _columnIndexOfDeliveryAddress: Int = getColumnIndexOrThrow(_stmt, "deliveryAddress")
        val _columnIndexOfDeliveryInstructions: Int = getColumnIndexOrThrow(_stmt, "deliveryInstructions")
        val _columnIndexOfPreferredTime: Int = getColumnIndexOrThrow(_stmt, "preferredTime")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _collectionCustomer: LongSparseArray<CustomerEntity?> = LongSparseArray<CustomerEntity?>()
        val _collectionDeliveryPerson: LongSparseArray<DeliveryPersonEntity?> = LongSparseArray<DeliveryPersonEntity?>()
        val _collectionItems: LongSparseArray<MutableList<OrderItemWithProduct>> = LongSparseArray<MutableList<OrderItemWithProduct>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfCustomerId)
          _collectionCustomer.put(_tmpKey, null)
          val _tmpKey_1: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpKey_1 = null
          } else {
            _tmpKey_1 = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          if (_tmpKey_1 != null) {
            _collectionDeliveryPerson.put(_tmpKey_1, null)
          }
          val _tmpKey_2: Long
          _tmpKey_2 = _stmt.getLong(_columnIndexOfId)
          if (!_collectionItems.containsKey(_tmpKey_2)) {
            _collectionItems.put(_tmpKey_2, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipcustomersAsclDuocPizzeriaappPersistenceEntityCustomerEntity(_connection, _collectionCustomer)
        __fetchRelationshipdeliveryPeopleAsclDuocPizzeriaappPersistenceEntityDeliveryPersonEntity(_connection, _collectionDeliveryPerson)
        __fetchRelationshiporderItemsAsclDuocPizzeriaappPersistenceDaoOrderItemWithProduct(_connection, _collectionItems)
        val _result: OrderWithDetails?
        if (_stmt.step()) {
          val _tmpOrder: OrderEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCustomerId: Long
          _tmpCustomerId = _stmt.getLong(_columnIndexOfCustomerId)
          val _tmpDeliveryPersonId: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpDeliveryPersonId = null
          } else {
            _tmpDeliveryPersonId = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          val _tmpNotes: String?
          if (_stmt.isNull(_columnIndexOfNotes)) {
            _tmpNotes = null
          } else {
            _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          }
          val _tmpDate: LocalDate
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfDate)
          }
          val _tmp_1: LocalDate? = __converters.epochDayToDate(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpDate = _tmp_1
          }
          val _tmpStatus: OrderStatus
          _tmpStatus = __OrderStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          val _tmpDeliveryType: DeliveryType
          _tmpDeliveryType = __DeliveryType_stringToEnum(_stmt.getText(_columnIndexOfDeliveryType))
          val _tmpDeliveryAddress: String?
          if (_stmt.isNull(_columnIndexOfDeliveryAddress)) {
            _tmpDeliveryAddress = null
          } else {
            _tmpDeliveryAddress = _stmt.getText(_columnIndexOfDeliveryAddress)
          }
          val _tmpDeliveryInstructions: String?
          if (_stmt.isNull(_columnIndexOfDeliveryInstructions)) {
            _tmpDeliveryInstructions = null
          } else {
            _tmpDeliveryInstructions = _stmt.getText(_columnIndexOfDeliveryInstructions)
          }
          val _tmpPreferredTime: LocalTime?
          val _tmp_2: Int?
          if (_stmt.isNull(_columnIndexOfPreferredTime)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getLong(_columnIndexOfPreferredTime).toInt()
          }
          _tmpPreferredTime = __converters.secondOfDayToTime(_tmp_2)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _tmpOrder = OrderEntity(_tmpId,_tmpCustomerId,_tmpDeliveryPersonId,_tmpNotes,_tmpDate,_tmpStatus,_tmpDeliveryType,_tmpDeliveryAddress,_tmpDeliveryInstructions,_tmpPreferredTime,_tmpCreatedAt)
          val _tmpCustomer: CustomerEntity?
          val _tmpKey_3: Long
          _tmpKey_3 = _stmt.getLong(_columnIndexOfCustomerId)
          _tmpCustomer = _collectionCustomer.get(_tmpKey_3)
          if (_tmpCustomer == null) {
            error("Relationship item 'customer' was expected to be NON-NULL but is NULL in @Relation involving a parent column named 'customerId' and entityColumn named 'id'.")
          }
          val _tmpDeliveryPerson: DeliveryPersonEntity?
          val _tmpKey_4: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpKey_4 = null
          } else {
            _tmpKey_4 = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          if (_tmpKey_4 != null) {
            _tmpDeliveryPerson = _collectionDeliveryPerson.get(_tmpKey_4)
          } else {
            _tmpDeliveryPerson = null
          }
          val _tmpItemsCollection: MutableList<OrderItemWithProduct>
          val _tmpKey_5: Long
          _tmpKey_5 = _stmt.getLong(_columnIndexOfId)
          _tmpItemsCollection = checkNotNull(_collectionItems.get(_tmpKey_5))
          _result = OrderWithDetails(_tmpOrder,_tmpCustomer,_tmpDeliveryPerson,_tmpItemsCollection)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findById(id: Long): OrderEntity? {
    val _sql: String = "SELECT * FROM orders WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCustomerId: Int = getColumnIndexOrThrow(_stmt, "customerId")
        val _columnIndexOfDeliveryPersonId: Int = getColumnIndexOrThrow(_stmt, "deliveryPersonId")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfDeliveryType: Int = getColumnIndexOrThrow(_stmt, "deliveryType")
        val _columnIndexOfDeliveryAddress: Int = getColumnIndexOrThrow(_stmt, "deliveryAddress")
        val _columnIndexOfDeliveryInstructions: Int = getColumnIndexOrThrow(_stmt, "deliveryInstructions")
        val _columnIndexOfPreferredTime: Int = getColumnIndexOrThrow(_stmt, "preferredTime")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: OrderEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCustomerId: Long
          _tmpCustomerId = _stmt.getLong(_columnIndexOfCustomerId)
          val _tmpDeliveryPersonId: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpDeliveryPersonId = null
          } else {
            _tmpDeliveryPersonId = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          val _tmpNotes: String?
          if (_stmt.isNull(_columnIndexOfNotes)) {
            _tmpNotes = null
          } else {
            _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          }
          val _tmpDate: LocalDate
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfDate)
          }
          val _tmp_1: LocalDate? = __converters.epochDayToDate(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpDate = _tmp_1
          }
          val _tmpStatus: OrderStatus
          _tmpStatus = __OrderStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          val _tmpDeliveryType: DeliveryType
          _tmpDeliveryType = __DeliveryType_stringToEnum(_stmt.getText(_columnIndexOfDeliveryType))
          val _tmpDeliveryAddress: String?
          if (_stmt.isNull(_columnIndexOfDeliveryAddress)) {
            _tmpDeliveryAddress = null
          } else {
            _tmpDeliveryAddress = _stmt.getText(_columnIndexOfDeliveryAddress)
          }
          val _tmpDeliveryInstructions: String?
          if (_stmt.isNull(_columnIndexOfDeliveryInstructions)) {
            _tmpDeliveryInstructions = null
          } else {
            _tmpDeliveryInstructions = _stmt.getText(_columnIndexOfDeliveryInstructions)
          }
          val _tmpPreferredTime: LocalTime?
          val _tmp_2: Int?
          if (_stmt.isNull(_columnIndexOfPreferredTime)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getLong(_columnIndexOfPreferredTime).toInt()
          }
          _tmpPreferredTime = __converters.secondOfDayToTime(_tmp_2)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result = OrderEntity(_tmpId,_tmpCustomerId,_tmpDeliveryPersonId,_tmpNotes,_tmpDate,_tmpStatus,_tmpDeliveryType,_tmpDeliveryAddress,_tmpDeliveryInstructions,_tmpPreferredTime,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findByStatus(statuses: List<OrderStatus>): List<OrderEntity> {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT * FROM orders WHERE status IN (")
    val _inputSize: Int = statuses.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(") ORDER BY createdAt DESC")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: OrderStatus in statuses) {
          _stmt.bindText(_argIndex, __OrderStatus_enumToString(_item))
          _argIndex++
        }
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCustomerId: Int = getColumnIndexOrThrow(_stmt, "customerId")
        val _columnIndexOfDeliveryPersonId: Int = getColumnIndexOrThrow(_stmt, "deliveryPersonId")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfDeliveryType: Int = getColumnIndexOrThrow(_stmt, "deliveryType")
        val _columnIndexOfDeliveryAddress: Int = getColumnIndexOrThrow(_stmt, "deliveryAddress")
        val _columnIndexOfDeliveryInstructions: Int = getColumnIndexOrThrow(_stmt, "deliveryInstructions")
        val _columnIndexOfPreferredTime: Int = getColumnIndexOrThrow(_stmt, "preferredTime")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<OrderEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item_1: OrderEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCustomerId: Long
          _tmpCustomerId = _stmt.getLong(_columnIndexOfCustomerId)
          val _tmpDeliveryPersonId: Long?
          if (_stmt.isNull(_columnIndexOfDeliveryPersonId)) {
            _tmpDeliveryPersonId = null
          } else {
            _tmpDeliveryPersonId = _stmt.getLong(_columnIndexOfDeliveryPersonId)
          }
          val _tmpNotes: String?
          if (_stmt.isNull(_columnIndexOfNotes)) {
            _tmpNotes = null
          } else {
            _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          }
          val _tmpDate: LocalDate
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfDate)
          }
          val _tmp_1: LocalDate? = __converters.epochDayToDate(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpDate = _tmp_1
          }
          val _tmpStatus: OrderStatus
          _tmpStatus = __OrderStatus_stringToEnum(_stmt.getText(_columnIndexOfStatus))
          val _tmpDeliveryType: DeliveryType
          _tmpDeliveryType = __DeliveryType_stringToEnum(_stmt.getText(_columnIndexOfDeliveryType))
          val _tmpDeliveryAddress: String?
          if (_stmt.isNull(_columnIndexOfDeliveryAddress)) {
            _tmpDeliveryAddress = null
          } else {
            _tmpDeliveryAddress = _stmt.getText(_columnIndexOfDeliveryAddress)
          }
          val _tmpDeliveryInstructions: String?
          if (_stmt.isNull(_columnIndexOfDeliveryInstructions)) {
            _tmpDeliveryInstructions = null
          } else {
            _tmpDeliveryInstructions = _stmt.getText(_columnIndexOfDeliveryInstructions)
          }
          val _tmpPreferredTime: LocalTime?
          val _tmp_2: Int?
          if (_stmt.isNull(_columnIndexOfPreferredTime)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getLong(_columnIndexOfPreferredTime).toInt()
          }
          _tmpPreferredTime = __converters.secondOfDayToTime(_tmp_2)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item_1 = OrderEntity(_tmpId,_tmpCustomerId,_tmpDeliveryPersonId,_tmpNotes,_tmpDate,_tmpStatus,_tmpDeliveryType,_tmpDeliveryAddress,_tmpDeliveryInstructions,_tmpPreferredTime,_tmpCreatedAt)
          _result.add(_item_1)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countByCustomer(customerId: Long): Int {
    val _sql: String = "SELECT COUNT(*) FROM orders WHERE customerId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, customerId)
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

  public override suspend fun deleteById(id: Long) {
    val _sql: String = "DELETE FROM orders WHERE id = ?"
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

  private fun __OrderStatus_enumToString(_value: OrderStatus): String = when (_value) {
    OrderStatus.IN_PREPARATION -> "IN_PREPARATION"
    OrderStatus.READY -> "READY"
    OrderStatus.ON_THE_WAY -> "ON_THE_WAY"
    OrderStatus.DELIVERED -> "DELIVERED"
    OrderStatus.CANCELLED -> "CANCELLED"
  }

  private fun __DeliveryType_enumToString(_value: DeliveryType): String = when (_value) {
    DeliveryType.DELIVERY -> "DELIVERY"
    DeliveryType.PICKUP -> "PICKUP"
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

  private fun __fetchRelationshipcustomersAsclDuocPizzeriaappPersistenceEntityCustomerEntity(_connection: SQLiteConnection, _map: LongSparseArray<CustomerEntity?>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, false) { _tmpMap ->
        __fetchRelationshipcustomersAsclDuocPizzeriaappPersistenceEntityCustomerEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`name`,`phone`,`email`,`address`,`favoritePizza`,`preferredSize`,`preferenceNotes`,`acceptsPromotions`,`active` FROM `customers` WHERE `id` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "id")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfName: Int = 1
      val _columnIndexOfPhone: Int = 2
      val _columnIndexOfEmail: Int = 3
      val _columnIndexOfAddress: Int = 4
      val _columnIndexOfFavoritePizza: Int = 5
      val _columnIndexOfPreferredSize: Int = 6
      val _columnIndexOfPreferenceNotes: Int = 7
      val _columnIndexOfAcceptsPromotions: Int = 8
      val _columnIndexOfActive: Int = 9
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        if (_map.containsKey(_tmpKey)) {
          val _item_1: CustomerEntity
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
          _item_1 = CustomerEntity(_tmpId,_tmpName,_tmpPhone,_tmpEmail,_tmpAddress,_tmpFavoritePizza,_tmpPreferredSize,_tmpPreferenceNotes,_tmpAcceptsPromotions,_tmpActive)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __fetchRelationshipdeliveryPeopleAsclDuocPizzeriaappPersistenceEntityDeliveryPersonEntity(_connection: SQLiteConnection, _map: LongSparseArray<DeliveryPersonEntity?>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, false) { _tmpMap ->
        __fetchRelationshipdeliveryPeopleAsclDuocPizzeriaappPersistenceEntityDeliveryPersonEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`name`,`phone`,`email`,`distanceKm`,`available`,`vehicle`,`active` FROM `delivery_people` WHERE `id` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "id")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfName: Int = 1
      val _columnIndexOfPhone: Int = 2
      val _columnIndexOfEmail: Int = 3
      val _columnIndexOfDistanceKm: Int = 4
      val _columnIndexOfAvailable: Int = 5
      val _columnIndexOfVehicle: Int = 6
      val _columnIndexOfActive: Int = 7
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        if (_map.containsKey(_tmpKey)) {
          val _item_1: DeliveryPersonEntity?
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
          _item_1 = DeliveryPersonEntity(_tmpId,_tmpName,_tmpPhone,_tmpEmail,_tmpDistanceKm,_tmpAvailable,_tmpVehicle,_tmpActive)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __ProductCategory_stringToEnum(_value: String): ProductCategory = when (_value) {
    "PIZZA" -> ProductCategory.PIZZA
    "BEVERAGE" -> ProductCategory.BEVERAGE
    "EXTRA_INGREDIENT" -> ProductCategory.EXTRA_INGREDIENT
    "COMBO" -> ProductCategory.COMBO
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  private fun __ProductKind_stringToEnum(_value: String): ProductKind = when (_value) {
    "PIZZA" -> ProductKind.PIZZA
    "FEATURED_PIZZA" -> ProductKind.FEATURED_PIZZA
    "COMBO" -> ProductKind.COMBO
    "BEVERAGE" -> ProductKind.BEVERAGE
    "EXTRA_INGREDIENT" -> ProductKind.EXTRA_INGREDIENT
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  private fun __fetchRelationshipproductsAsclDuocPizzeriaappPersistenceEntityProductEntity(_connection: SQLiteConnection, _map: LongSparseArray<ProductEntity?>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, false) { _tmpMap ->
        __fetchRelationshipproductsAsclDuocPizzeriaappPersistenceEntityProductEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`name`,`nameKey`,`price`,`category`,`kind`,`ingredients`,`available` FROM `products` WHERE `id` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "id")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfName: Int = 1
      val _columnIndexOfNameKey: Int = 2
      val _columnIndexOfPrice: Int = 3
      val _columnIndexOfCategory: Int = 4
      val _columnIndexOfKind: Int = 5
      val _columnIndexOfIngredients: Int = 6
      val _columnIndexOfAvailable: Int = 7
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        if (_map.containsKey(_tmpKey)) {
          val _item_1: ProductEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpNameKey: String
          _tmpNameKey = _stmt.getText(_columnIndexOfNameKey)
          val _tmpPrice: Double
          _tmpPrice = _stmt.getDouble(_columnIndexOfPrice)
          val _tmpCategory: ProductCategory
          _tmpCategory = __ProductCategory_stringToEnum(_stmt.getText(_columnIndexOfCategory))
          val _tmpKind: ProductKind
          _tmpKind = __ProductKind_stringToEnum(_stmt.getText(_columnIndexOfKind))
          val _tmpIngredients: Map<String, Int>
          val _tmp: String?
          if (_stmt.isNull(_columnIndexOfIngredients)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_columnIndexOfIngredients)
          }
          val _tmp_1: Map<String, Int>? = __converters.textToMap(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'kotlin.collections.Map<kotlin.String, kotlin.Int>', but it was NULL.")
          } else {
            _tmpIngredients = _tmp_1
          }
          val _tmpAvailable: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfAvailable).toInt()
          _tmpAvailable = _tmp_2 != 0
          _item_1 = ProductEntity(_tmpId,_tmpName,_tmpNameKey,_tmpPrice,_tmpCategory,_tmpKind,_tmpIngredients,_tmpAvailable)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __fetchRelationshiporderItemsAsclDuocPizzeriaappPersistenceDaoOrderItemWithProduct(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<OrderItemWithProduct>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshiporderItemsAsclDuocPizzeriaappPersistenceDaoOrderItemWithProduct(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`orderId`,`productId`,`size`,`extraIds`,`quantity`,`unitPrice` FROM `order_items` WHERE `orderId` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "orderId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfOrderId: Int = 1
      val _columnIndexOfProductId: Int = 2
      val _columnIndexOfSize: Int = 3
      val _columnIndexOfExtraIds: Int = 4
      val _columnIndexOfQuantity: Int = 5
      val _columnIndexOfUnitPrice: Int = 6
      val _collectionProduct: LongSparseArray<ProductEntity?> = LongSparseArray<ProductEntity?>()
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_columnIndexOfProductId)
        _collectionProduct.put(_tmpKey, null)
      }
      _stmt.reset()
      __fetchRelationshipproductsAsclDuocPizzeriaappPersistenceEntityProductEntity(_connection, _collectionProduct)
      while (_stmt.step()) {
        val _tmpKey_1: Long
        _tmpKey_1 = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<OrderItemWithProduct>? = _map.get(_tmpKey_1)
        if (_tmpRelation != null) {
          val _item_1: OrderItemWithProduct
          val _tmpItem: OrderItemEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOrderId: Long
          _tmpOrderId = _stmt.getLong(_columnIndexOfOrderId)
          val _tmpProductId: Long
          _tmpProductId = _stmt.getLong(_columnIndexOfProductId)
          val _tmpSize: PizzaSize
          _tmpSize = __PizzaSize_stringToEnum(_stmt.getText(_columnIndexOfSize))
          val _tmpExtraIds: List<Long>
          val _tmp: String?
          if (_stmt.isNull(_columnIndexOfExtraIds)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_columnIndexOfExtraIds)
          }
          val _tmp_1: List<Long>? = __converters.textToIds(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'kotlin.collections.List<kotlin.Long>', but it was NULL.")
          } else {
            _tmpExtraIds = _tmp_1
          }
          val _tmpQuantity: Int
          _tmpQuantity = _stmt.getLong(_columnIndexOfQuantity).toInt()
          val _tmpUnitPrice: Double
          _tmpUnitPrice = _stmt.getDouble(_columnIndexOfUnitPrice)
          _tmpItem = OrderItemEntity(_tmpId,_tmpOrderId,_tmpProductId,_tmpSize,_tmpExtraIds,_tmpQuantity,_tmpUnitPrice)
          val _tmpProduct: ProductEntity?
          val _tmpKey_2: Long
          _tmpKey_2 = _stmt.getLong(_columnIndexOfProductId)
          _tmpProduct = _collectionProduct.get(_tmpKey_2)
          if (_tmpProduct == null) {
            error("Relationship item 'product' was expected to be NON-NULL but is NULL in @Relation involving a parent column named 'productId' and entityColumn named 'id'.")
          }
          _item_1 = OrderItemWithProduct(_tmpItem,_tmpProduct)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __OrderStatus_stringToEnum(_value: String): OrderStatus = when (_value) {
    "IN_PREPARATION" -> OrderStatus.IN_PREPARATION
    "READY" -> OrderStatus.READY
    "ON_THE_WAY" -> OrderStatus.ON_THE_WAY
    "DELIVERED" -> OrderStatus.DELIVERED
    "CANCELLED" -> OrderStatus.CANCELLED
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  private fun __DeliveryType_stringToEnum(_value: String): DeliveryType = when (_value) {
    "DELIVERY" -> DeliveryType.DELIVERY
    "PICKUP" -> DeliveryType.PICKUP
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
