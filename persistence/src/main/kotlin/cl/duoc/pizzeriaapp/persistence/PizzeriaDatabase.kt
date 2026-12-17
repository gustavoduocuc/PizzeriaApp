package cl.duoc.pizzeriaapp.persistence

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import cl.duoc.pizzeriaapp.persistence.dao.CustomerDao
import cl.duoc.pizzeriaapp.persistence.dao.DeliveryPersonDao
import cl.duoc.pizzeriaapp.persistence.dao.EventDao
import cl.duoc.pizzeriaapp.persistence.dao.InventoryDao
import cl.duoc.pizzeriaapp.persistence.dao.MetaDao
import cl.duoc.pizzeriaapp.persistence.dao.NotificationDao
import cl.duoc.pizzeriaapp.persistence.dao.OrderDao
import cl.duoc.pizzeriaapp.persistence.dao.ProductDao
import cl.duoc.pizzeriaapp.persistence.dao.PromotionDao
import cl.duoc.pizzeriaapp.persistence.dao.UserDao
import cl.duoc.pizzeriaapp.persistence.entity.Converters
import cl.duoc.pizzeriaapp.persistence.entity.CustomerEntity
import cl.duoc.pizzeriaapp.persistence.entity.DeliveryPersonEntity
import cl.duoc.pizzeriaapp.persistence.entity.EventEntity
import cl.duoc.pizzeriaapp.persistence.entity.InventoryEntity
import cl.duoc.pizzeriaapp.persistence.entity.MetaEntity
import cl.duoc.pizzeriaapp.persistence.entity.NotificationEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderEntity
import cl.duoc.pizzeriaapp.persistence.entity.OrderItemEntity
import cl.duoc.pizzeriaapp.persistence.entity.ProductEntity
import cl.duoc.pizzeriaapp.persistence.entity.PromotionEntity
import cl.duoc.pizzeriaapp.persistence.entity.UserEntity

/**
 * Base de datos local de la pizzería. El esquema de cada versión se exporta a `persistence/schemas`; si una
 * etapa lo cambia, se sube la versión con una `AutoMigration` y una prueba de migración.
 */
@Database(
    entities = [
        CustomerEntity::class, ProductEntity::class, InventoryEntity::class, DeliveryPersonEntity::class,
        UserEntity::class, OrderEntity::class, OrderItemEntity::class, EventEntity::class,
        NotificationEntity::class, PromotionEntity::class, MetaEntity::class
    ],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
    exportSchema = true
/** Base de datos Room de la app. */
)
@TypeConverters(Converters::class)
abstract class PizzeriaDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun productDao(): ProductDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun deliveryPersonDao(): DeliveryPersonDao
    abstract fun userDao(): UserDao
    abstract fun orderDao(): OrderDao
    abstract fun eventDao(): EventDao
    abstract fun notificationDao(): NotificationDao
    abstract fun promotionDao(): PromotionDao
    abstract fun metaDao(): MetaDao

    /**
     * Borra todos los datos y reinicia los contadores de ids, como una instalación nueva. Bloquea el hilo que la
     * llama: úsala fuera del hilo principal (por ejemplo, en pruebas).
     */
    fun wipe() {
        clearAllTables()
        openHelper.writableDatabase.execSQL("DELETE FROM sqlite_sequence")
    }

    companion object {
        const val FILE_NAME: String = "pizzeria.db"

        /** Base en disco, que sobrevive a cerrar la app. [fileName] solo cambia en pruebas. */
        fun create(context: Context, fileName: String = FILE_NAME): PizzeriaDatabase =
            Room.databaseBuilder(context.applicationContext, PizzeriaDatabase::class.java, fileName).build()

        /** Base en memoria, para pruebas. */
        fun createInMemory(context: Context): PizzeriaDatabase =
            Room.inMemoryDatabaseBuilder(context.applicationContext, PizzeriaDatabase::class.java).build()
    }
}
