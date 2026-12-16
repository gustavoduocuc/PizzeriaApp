package cl.duoc.pizzeriaapp.persistence.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import cl.duoc.pizzeriaapp.persistence.entity.InventoryEntity
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class InventoryDao_Impl(
  __db: RoomDatabase,
) : InventoryDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfInventoryEntity: EntityInsertAdapter<InventoryEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfInventoryEntity = object : EntityInsertAdapter<InventoryEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `inventory` (`ingredient`,`units`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: InventoryEntity) {
        statement.bindText(1, entity.ingredient)
        statement.bindLong(2, entity.units.toLong())
      }
    }
  }

  public override suspend fun upsert(items: List<InventoryEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfInventoryEntity.insert(_connection, items)
  }

  public override suspend fun getAll(): List<InventoryEntity> {
    val _sql: String = "SELECT * FROM inventory"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfIngredient: Int = getColumnIndexOrThrow(_stmt, "ingredient")
        val _columnIndexOfUnits: Int = getColumnIndexOrThrow(_stmt, "units")
        val _result: MutableList<InventoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: InventoryEntity
          val _tmpIngredient: String
          _tmpIngredient = _stmt.getText(_columnIndexOfIngredient)
          val _tmpUnits: Int
          _tmpUnits = _stmt.getLong(_columnIndexOfUnits).toInt()
          _item = InventoryEntity(_tmpIngredient,_tmpUnits)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
