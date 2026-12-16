package cl.duoc.pizzeriaapp.persistence.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import cl.duoc.pizzeriaapp.`data`.model.ProductCategory
import cl.duoc.pizzeriaapp.persistence.entity.Converters
import cl.duoc.pizzeriaapp.persistence.entity.ProductEntity
import cl.duoc.pizzeriaapp.persistence.entity.ProductKind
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
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ProductDao_Impl(
  __db: RoomDatabase,
) : ProductDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfProductEntity: EntityInsertAdapter<ProductEntity>

  private val __converters: Converters = Converters()

  private val __deleteAdapterOfProductEntity: EntityDeleteOrUpdateAdapter<ProductEntity>

  private val __updateAdapterOfProductEntity: EntityDeleteOrUpdateAdapter<ProductEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfProductEntity = object : EntityInsertAdapter<ProductEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `products` (`id`,`name`,`nameKey`,`price`,`category`,`kind`,`ingredients`,`available`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ProductEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.nameKey)
        statement.bindDouble(4, entity.price)
        statement.bindText(5, __ProductCategory_enumToString(entity.category))
        statement.bindText(6, __ProductKind_enumToString(entity.kind))
        val _tmp: String? = __converters.mapToText(entity.ingredients)
        if (_tmp == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmp)
        }
        val _tmp_1: Int = if (entity.available) 1 else 0
        statement.bindLong(8, _tmp_1.toLong())
      }
    }
    this.__deleteAdapterOfProductEntity = object : EntityDeleteOrUpdateAdapter<ProductEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `products` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ProductEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfProductEntity = object : EntityDeleteOrUpdateAdapter<ProductEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `products` SET `id` = ?,`name` = ?,`nameKey` = ?,`price` = ?,`category` = ?,`kind` = ?,`ingredients` = ?,`available` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ProductEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.nameKey)
        statement.bindDouble(4, entity.price)
        statement.bindText(5, __ProductCategory_enumToString(entity.category))
        statement.bindText(6, __ProductKind_enumToString(entity.kind))
        val _tmp: String? = __converters.mapToText(entity.ingredients)
        if (_tmp == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmp)
        }
        val _tmp_1: Int = if (entity.available) 1 else 0
        statement.bindLong(8, _tmp_1.toLong())
        statement.bindLong(9, entity.id)
      }
    }
  }

  public override suspend fun insert(product: ProductEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfProductEntity.insertAndReturnId(_connection, product)
    _result
  }

  public override suspend fun delete(product: ProductEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfProductEntity.handle(_connection, product)
  }

  public override suspend fun update(product: ProductEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfProductEntity.handle(_connection, product)
  }

  public override fun observeAll(): Flow<List<ProductEntity>> {
    val _sql: String = "SELECT * FROM products ORDER BY id"
    return createFlow(__db, false, arrayOf("products")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfNameKey: Int = getColumnIndexOrThrow(_stmt, "nameKey")
        val _columnIndexOfPrice: Int = getColumnIndexOrThrow(_stmt, "price")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfIngredients: Int = getColumnIndexOrThrow(_stmt, "ingredients")
        val _columnIndexOfAvailable: Int = getColumnIndexOrThrow(_stmt, "available")
        val _result: MutableList<ProductEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ProductEntity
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
          _item = ProductEntity(_tmpId,_tmpName,_tmpNameKey,_tmpPrice,_tmpCategory,_tmpKind,_tmpIngredients,_tmpAvailable)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAll(): List<ProductEntity> {
    val _sql: String = "SELECT * FROM products ORDER BY id"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfNameKey: Int = getColumnIndexOrThrow(_stmt, "nameKey")
        val _columnIndexOfPrice: Int = getColumnIndexOrThrow(_stmt, "price")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfIngredients: Int = getColumnIndexOrThrow(_stmt, "ingredients")
        val _columnIndexOfAvailable: Int = getColumnIndexOrThrow(_stmt, "available")
        val _result: MutableList<ProductEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ProductEntity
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
          _item = ProductEntity(_tmpId,_tmpName,_tmpNameKey,_tmpPrice,_tmpCategory,_tmpKind,_tmpIngredients,_tmpAvailable)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findById(id: Long): ProductEntity? {
    val _sql: String = "SELECT * FROM products WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfNameKey: Int = getColumnIndexOrThrow(_stmt, "nameKey")
        val _columnIndexOfPrice: Int = getColumnIndexOrThrow(_stmt, "price")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfIngredients: Int = getColumnIndexOrThrow(_stmt, "ingredients")
        val _columnIndexOfAvailable: Int = getColumnIndexOrThrow(_stmt, "available")
        val _result: ProductEntity?
        if (_stmt.step()) {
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
          _result = ProductEntity(_tmpId,_tmpName,_tmpNameKey,_tmpPrice,_tmpCategory,_tmpKind,_tmpIngredients,_tmpAvailable)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  private fun __ProductCategory_enumToString(_value: ProductCategory): String = when (_value) {
    ProductCategory.PIZZA -> "PIZZA"
    ProductCategory.BEVERAGE -> "BEVERAGE"
    ProductCategory.EXTRA_INGREDIENT -> "EXTRA_INGREDIENT"
    ProductCategory.COMBO -> "COMBO"
  }

  private fun __ProductKind_enumToString(_value: ProductKind): String = when (_value) {
    ProductKind.PIZZA -> "PIZZA"
    ProductKind.FEATURED_PIZZA -> "FEATURED_PIZZA"
    ProductKind.COMBO -> "COMBO"
    ProductKind.BEVERAGE -> "BEVERAGE"
    ProductKind.EXTRA_INGREDIENT -> "EXTRA_INGREDIENT"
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

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
