package cl.duoc.pizzeriaapp.persistence.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.getTotalChangedRows
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import cl.duoc.pizzeriaapp.persistence.entity.Converters
import cl.duoc.pizzeriaapp.persistence.entity.PromotionEntity
import java.time.LocalDate
import javax.`annotation`.processing.Generated
import kotlin.Boolean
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
public class PromotionDao_Impl(
  __db: RoomDatabase,
) : PromotionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPromotionEntity: EntityInsertAdapter<PromotionEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__insertAdapterOfPromotionEntity = object : EntityInsertAdapter<PromotionEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `promotions` (`id`,`title`,`description`,`discountPercent`,`productId`,`validFrom`,`validUntil`,`published`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PromotionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.description)
        statement.bindLong(4, entity.discountPercent.toLong())
        val _tmpProductId: Long? = entity.productId
        if (_tmpProductId == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpProductId)
        }
        val _tmp: Long? = __converters.dateToEpochDay(entity.validFrom)
        if (_tmp == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmp)
        }
        val _tmp_1: Long? = __converters.dateToEpochDay(entity.validUntil)
        if (_tmp_1 == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmp_1)
        }
        val _tmp_2: Int = if (entity.published) 1 else 0
        statement.bindLong(8, _tmp_2.toLong())
      }
    }
  }

  public override suspend fun upsert(promotion: PromotionEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfPromotionEntity.insertAndReturnId(_connection, promotion)
    _result
  }

  public override fun observeAll(): Flow<List<PromotionEntity>> {
    val _sql: String = "SELECT * FROM promotions ORDER BY id"
    return createFlow(__db, false, arrayOf("promotions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfDiscountPercent: Int = getColumnIndexOrThrow(_stmt, "discountPercent")
        val _columnIndexOfProductId: Int = getColumnIndexOrThrow(_stmt, "productId")
        val _columnIndexOfValidFrom: Int = getColumnIndexOrThrow(_stmt, "validFrom")
        val _columnIndexOfValidUntil: Int = getColumnIndexOrThrow(_stmt, "validUntil")
        val _columnIndexOfPublished: Int = getColumnIndexOrThrow(_stmt, "published")
        val _result: MutableList<PromotionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PromotionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpDiscountPercent: Int
          _tmpDiscountPercent = _stmt.getLong(_columnIndexOfDiscountPercent).toInt()
          val _tmpProductId: Long?
          if (_stmt.isNull(_columnIndexOfProductId)) {
            _tmpProductId = null
          } else {
            _tmpProductId = _stmt.getLong(_columnIndexOfProductId)
          }
          val _tmpValidFrom: LocalDate
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfValidFrom)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfValidFrom)
          }
          val _tmp_1: LocalDate? = __converters.epochDayToDate(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpValidFrom = _tmp_1
          }
          val _tmpValidUntil: LocalDate
          val _tmp_2: Long?
          if (_stmt.isNull(_columnIndexOfValidUntil)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getLong(_columnIndexOfValidUntil)
          }
          val _tmp_3: LocalDate? = __converters.epochDayToDate(_tmp_2)
          if (_tmp_3 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpValidUntil = _tmp_3
          }
          val _tmpPublished: Boolean
          val _tmp_4: Int
          _tmp_4 = _stmt.getLong(_columnIndexOfPublished).toInt()
          _tmpPublished = _tmp_4 != 0
          _item = PromotionEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpDiscountPercent,_tmpProductId,_tmpValidFrom,_tmpValidUntil,_tmpPublished)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findById(id: Long): PromotionEntity? {
    val _sql: String = "SELECT * FROM promotions WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfDiscountPercent: Int = getColumnIndexOrThrow(_stmt, "discountPercent")
        val _columnIndexOfProductId: Int = getColumnIndexOrThrow(_stmt, "productId")
        val _columnIndexOfValidFrom: Int = getColumnIndexOrThrow(_stmt, "validFrom")
        val _columnIndexOfValidUntil: Int = getColumnIndexOrThrow(_stmt, "validUntil")
        val _columnIndexOfPublished: Int = getColumnIndexOrThrow(_stmt, "published")
        val _result: PromotionEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpDiscountPercent: Int
          _tmpDiscountPercent = _stmt.getLong(_columnIndexOfDiscountPercent).toInt()
          val _tmpProductId: Long?
          if (_stmt.isNull(_columnIndexOfProductId)) {
            _tmpProductId = null
          } else {
            _tmpProductId = _stmt.getLong(_columnIndexOfProductId)
          }
          val _tmpValidFrom: LocalDate
          val _tmp: Long?
          if (_stmt.isNull(_columnIndexOfValidFrom)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(_columnIndexOfValidFrom)
          }
          val _tmp_1: LocalDate? = __converters.epochDayToDate(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpValidFrom = _tmp_1
          }
          val _tmpValidUntil: LocalDate
          val _tmp_2: Long?
          if (_stmt.isNull(_columnIndexOfValidUntil)) {
            _tmp_2 = null
          } else {
            _tmp_2 = _stmt.getLong(_columnIndexOfValidUntil)
          }
          val _tmp_3: LocalDate? = __converters.epochDayToDate(_tmp_2)
          if (_tmp_3 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpValidUntil = _tmp_3
          }
          val _tmpPublished: Boolean
          val _tmp_4: Int
          _tmp_4 = _stmt.getLong(_columnIndexOfPublished).toInt()
          _tmpPublished = _tmp_4 != 0
          _result = PromotionEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpDiscountPercent,_tmpProductId,_tmpValidFrom,_tmpValidUntil,_tmpPublished)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: Long): Int {
    val _sql: String = "DELETE FROM promotions WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
