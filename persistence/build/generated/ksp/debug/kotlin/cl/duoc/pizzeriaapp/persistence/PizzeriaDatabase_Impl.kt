package cl.duoc.pizzeriaapp.persistence

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import cl.duoc.pizzeriaapp.persistence.dao.CustomerDao
import cl.duoc.pizzeriaapp.persistence.dao.CustomerDao_Impl
import cl.duoc.pizzeriaapp.persistence.dao.DeliveryPersonDao
import cl.duoc.pizzeriaapp.persistence.dao.DeliveryPersonDao_Impl
import cl.duoc.pizzeriaapp.persistence.dao.EventDao
import cl.duoc.pizzeriaapp.persistence.dao.EventDao_Impl
import cl.duoc.pizzeriaapp.persistence.dao.InventoryDao
import cl.duoc.pizzeriaapp.persistence.dao.InventoryDao_Impl
import cl.duoc.pizzeriaapp.persistence.dao.MetaDao
import cl.duoc.pizzeriaapp.persistence.dao.MetaDao_Impl
import cl.duoc.pizzeriaapp.persistence.dao.NotificationDao
import cl.duoc.pizzeriaapp.persistence.dao.NotificationDao_Impl
import cl.duoc.pizzeriaapp.persistence.dao.OrderDao
import cl.duoc.pizzeriaapp.persistence.dao.OrderDao_Impl
import cl.duoc.pizzeriaapp.persistence.dao.ProductDao
import cl.duoc.pizzeriaapp.persistence.dao.ProductDao_Impl
import cl.duoc.pizzeriaapp.persistence.dao.PromotionDao
import cl.duoc.pizzeriaapp.persistence.dao.PromotionDao_Impl
import cl.duoc.pizzeriaapp.persistence.dao.UserDao
import cl.duoc.pizzeriaapp.persistence.dao.UserDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class PizzeriaDatabase_Impl : PizzeriaDatabase() {
  private val _customerDao: Lazy<CustomerDao> = lazy {
    CustomerDao_Impl(this)
  }

  private val _productDao: Lazy<ProductDao> = lazy {
    ProductDao_Impl(this)
  }

  private val _inventoryDao: Lazy<InventoryDao> = lazy {
    InventoryDao_Impl(this)
  }

  private val _deliveryPersonDao: Lazy<DeliveryPersonDao> = lazy {
    DeliveryPersonDao_Impl(this)
  }

  private val _userDao: Lazy<UserDao> = lazy {
    UserDao_Impl(this)
  }

  private val _orderDao: Lazy<OrderDao> = lazy {
    OrderDao_Impl(this)
  }

  private val _eventDao: Lazy<EventDao> = lazy {
    EventDao_Impl(this)
  }

  private val _notificationDao: Lazy<NotificationDao> = lazy {
    NotificationDao_Impl(this)
  }

  private val _promotionDao: Lazy<PromotionDao> = lazy {
    PromotionDao_Impl(this)
  }

  private val _metaDao: Lazy<MetaDao> = lazy {
    MetaDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "4adbea97822fe6a445ef9cbb9e30a3e1", "df97ac0faf98538c3c6bfddeb668548a") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `customers` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `phone` TEXT NOT NULL, `email` TEXT COLLATE NOCASE, `address` TEXT NOT NULL, `favoritePizza` TEXT, `preferredSize` TEXT, `preferenceNotes` TEXT, `acceptsPromotions` INTEGER NOT NULL, `active` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_customers_phone` ON `customers` (`phone`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_customers_email` ON `customers` (`email`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `products` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `nameKey` TEXT NOT NULL, `price` REAL NOT NULL, `category` TEXT NOT NULL, `kind` TEXT NOT NULL, `ingredients` TEXT NOT NULL, `available` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_products_nameKey_category` ON `products` (`nameKey`, `category`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `inventory` (`ingredient` TEXT NOT NULL, `units` INTEGER NOT NULL, PRIMARY KEY(`ingredient`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `delivery_people` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `phone` TEXT NOT NULL, `email` TEXT, `distanceKm` REAL NOT NULL, `available` INTEGER NOT NULL, `vehicle` TEXT, `active` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_delivery_people_phone` ON `delivery_people` (`phone`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `users` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `email` TEXT NOT NULL COLLATE NOCASE, `displayName` TEXT NOT NULL, `passwordHash` TEXT NOT NULL, `role` TEXT NOT NULL, `active` INTEGER NOT NULL, `mustChangePassword` INTEGER NOT NULL, `failedAttempts` INTEGER NOT NULL, `lockedUntilMillis` INTEGER, `customerId` INTEGER, `deliveryPersonId` INTEGER, FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL , FOREIGN KEY(`deliveryPersonId`) REFERENCES `delivery_people`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` ON `users` (`email`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_users_customerId` ON `users` (`customerId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_users_deliveryPersonId` ON `users` (`deliveryPersonId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `orders` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `customerId` INTEGER NOT NULL, `deliveryPersonId` INTEGER, `notes` TEXT, `date` INTEGER NOT NULL, `status` TEXT NOT NULL, `deliveryType` TEXT NOT NULL, `deliveryAddress` TEXT, `deliveryInstructions` TEXT, `preferredTime` INTEGER, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT , FOREIGN KEY(`deliveryPersonId`) REFERENCES `delivery_people`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_orders_status` ON `orders` (`status`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_orders_customerId` ON `orders` (`customerId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_orders_createdAt` ON `orders` (`createdAt`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_orders_deliveryPersonId` ON `orders` (`deliveryPersonId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `order_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `orderId` INTEGER NOT NULL, `productId` INTEGER NOT NULL, `size` TEXT NOT NULL, `extraIds` TEXT NOT NULL, `quantity` INTEGER NOT NULL, `unitPrice` REAL NOT NULL, FOREIGN KEY(`orderId`) REFERENCES `orders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_orderId` ON `order_items` (`orderId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_productId` ON `order_items` (`productId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `timestamp` INTEGER NOT NULL, `type` TEXT NOT NULL, `severity` TEXT NOT NULL, `actorUserId` INTEGER, `entityType` TEXT, `entityId` INTEGER, `message` TEXT NOT NULL, `status` TEXT NOT NULL, FOREIGN KEY(`actorUserId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_events_timestamp` ON `events` (`timestamp`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_events_type` ON `events` (`type`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_events_actorUserId` ON `events` (`actorUserId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `notifications` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `recipientUserId` INTEGER NOT NULL, `channel` TEXT NOT NULL, `title` TEXT NOT NULL, `body` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `read` INTEGER NOT NULL, `targetType` TEXT, `targetId` INTEGER, FOREIGN KEY(`recipientUserId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_notifications_recipientUserId_read` ON `notifications` (`recipientUserId`, `read`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `promotions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `discountPercent` INTEGER NOT NULL, `productId` INTEGER, `validFrom` INTEGER NOT NULL, `validUntil` INTEGER NOT NULL, `published` INTEGER NOT NULL, FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_promotions_productId` ON `promotions` (`productId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `meta` (`key` TEXT NOT NULL, `value` TEXT NOT NULL, PRIMARY KEY(`key`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '4adbea97822fe6a445ef9cbb9e30a3e1')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `customers`")
        connection.execSQL("DROP TABLE IF EXISTS `products`")
        connection.execSQL("DROP TABLE IF EXISTS `inventory`")
        connection.execSQL("DROP TABLE IF EXISTS `delivery_people`")
        connection.execSQL("DROP TABLE IF EXISTS `users`")
        connection.execSQL("DROP TABLE IF EXISTS `orders`")
        connection.execSQL("DROP TABLE IF EXISTS `order_items`")
        connection.execSQL("DROP TABLE IF EXISTS `events`")
        connection.execSQL("DROP TABLE IF EXISTS `notifications`")
        connection.execSQL("DROP TABLE IF EXISTS `promotions`")
        connection.execSQL("DROP TABLE IF EXISTS `meta`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsCustomers: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCustomers.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCustomers.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCustomers.put("phone", TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCustomers.put("email", TableInfo.Column("email", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCustomers.put("address", TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCustomers.put("favoritePizza", TableInfo.Column("favoritePizza", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCustomers.put("preferredSize", TableInfo.Column("preferredSize", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCustomers.put("preferenceNotes", TableInfo.Column("preferenceNotes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCustomers.put("acceptsPromotions", TableInfo.Column("acceptsPromotions", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCustomers.put("active", TableInfo.Column("active", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCustomers: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCustomers: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCustomers.add(TableInfo.Index("index_customers_phone", true, listOf("phone"), listOf("ASC")))
        _indicesCustomers.add(TableInfo.Index("index_customers_email", true, listOf("email"), listOf("ASC")))
        val _infoCustomers: TableInfo = TableInfo("customers", _columnsCustomers, _foreignKeysCustomers, _indicesCustomers)
        val _existingCustomers: TableInfo = read(connection, "customers")
        if (!_infoCustomers.equals(_existingCustomers)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |customers(cl.duoc.pizzeriaapp.persistence.entity.CustomerEntity).
              | Expected:
              |""".trimMargin() + _infoCustomers + """
              |
              | Found:
              |""".trimMargin() + _existingCustomers)
        }
        val _columnsProducts: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsProducts.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProducts.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProducts.put("nameKey", TableInfo.Column("nameKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProducts.put("price", TableInfo.Column("price", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProducts.put("category", TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProducts.put("kind", TableInfo.Column("kind", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProducts.put("ingredients", TableInfo.Column("ingredients", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProducts.put("available", TableInfo.Column("available", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysProducts: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesProducts: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesProducts.add(TableInfo.Index("index_products_nameKey_category", true, listOf("nameKey", "category"), listOf("ASC", "ASC")))
        val _infoProducts: TableInfo = TableInfo("products", _columnsProducts, _foreignKeysProducts, _indicesProducts)
        val _existingProducts: TableInfo = read(connection, "products")
        if (!_infoProducts.equals(_existingProducts)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |products(cl.duoc.pizzeriaapp.persistence.entity.ProductEntity).
              | Expected:
              |""".trimMargin() + _infoProducts + """
              |
              | Found:
              |""".trimMargin() + _existingProducts)
        }
        val _columnsInventory: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsInventory.put("ingredient", TableInfo.Column("ingredient", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsInventory.put("units", TableInfo.Column("units", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysInventory: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesInventory: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoInventory: TableInfo = TableInfo("inventory", _columnsInventory, _foreignKeysInventory, _indicesInventory)
        val _existingInventory: TableInfo = read(connection, "inventory")
        if (!_infoInventory.equals(_existingInventory)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |inventory(cl.duoc.pizzeriaapp.persistence.entity.InventoryEntity).
              | Expected:
              |""".trimMargin() + _infoInventory + """
              |
              | Found:
              |""".trimMargin() + _existingInventory)
        }
        val _columnsDeliveryPeople: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsDeliveryPeople.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDeliveryPeople.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDeliveryPeople.put("phone", TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDeliveryPeople.put("email", TableInfo.Column("email", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDeliveryPeople.put("distanceKm", TableInfo.Column("distanceKm", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDeliveryPeople.put("available", TableInfo.Column("available", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDeliveryPeople.put("vehicle", TableInfo.Column("vehicle", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDeliveryPeople.put("active", TableInfo.Column("active", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysDeliveryPeople: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesDeliveryPeople: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesDeliveryPeople.add(TableInfo.Index("index_delivery_people_phone", true, listOf("phone"), listOf("ASC")))
        val _infoDeliveryPeople: TableInfo = TableInfo("delivery_people", _columnsDeliveryPeople, _foreignKeysDeliveryPeople, _indicesDeliveryPeople)
        val _existingDeliveryPeople: TableInfo = read(connection, "delivery_people")
        if (!_infoDeliveryPeople.equals(_existingDeliveryPeople)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |delivery_people(cl.duoc.pizzeriaapp.persistence.entity.DeliveryPersonEntity).
              | Expected:
              |""".trimMargin() + _infoDeliveryPeople + """
              |
              | Found:
              |""".trimMargin() + _existingDeliveryPeople)
        }
        val _columnsUsers: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUsers.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsers.put("email", TableInfo.Column("email", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsers.put("displayName", TableInfo.Column("displayName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsers.put("passwordHash", TableInfo.Column("passwordHash", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsers.put("role", TableInfo.Column("role", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsers.put("active", TableInfo.Column("active", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsers.put("mustChangePassword", TableInfo.Column("mustChangePassword", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsers.put("failedAttempts", TableInfo.Column("failedAttempts", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsers.put("lockedUntilMillis", TableInfo.Column("lockedUntilMillis", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsers.put("customerId", TableInfo.Column("customerId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUsers.put("deliveryPersonId", TableInfo.Column("deliveryPersonId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUsers: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysUsers.add(TableInfo.ForeignKey("customers", "SET NULL", "NO ACTION", listOf("customerId"), listOf("id")))
        _foreignKeysUsers.add(TableInfo.ForeignKey("delivery_people", "SET NULL", "NO ACTION", listOf("deliveryPersonId"), listOf("id")))
        val _indicesUsers: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesUsers.add(TableInfo.Index("index_users_email", true, listOf("email"), listOf("ASC")))
        _indicesUsers.add(TableInfo.Index("index_users_customerId", false, listOf("customerId"), listOf("ASC")))
        _indicesUsers.add(TableInfo.Index("index_users_deliveryPersonId", false, listOf("deliveryPersonId"), listOf("ASC")))
        val _infoUsers: TableInfo = TableInfo("users", _columnsUsers, _foreignKeysUsers, _indicesUsers)
        val _existingUsers: TableInfo = read(connection, "users")
        if (!_infoUsers.equals(_existingUsers)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |users(cl.duoc.pizzeriaapp.persistence.entity.UserEntity).
              | Expected:
              |""".trimMargin() + _infoUsers + """
              |
              | Found:
              |""".trimMargin() + _existingUsers)
        }
        val _columnsOrders: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOrders.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("customerId", TableInfo.Column("customerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("deliveryPersonId", TableInfo.Column("deliveryPersonId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("notes", TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("date", TableInfo.Column("date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("status", TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("deliveryType", TableInfo.Column("deliveryType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("deliveryAddress", TableInfo.Column("deliveryAddress", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("deliveryInstructions", TableInfo.Column("deliveryInstructions", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("preferredTime", TableInfo.Column("preferredTime", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrders.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOrders: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysOrders.add(TableInfo.ForeignKey("customers", "RESTRICT", "NO ACTION", listOf("customerId"), listOf("id")))
        _foreignKeysOrders.add(TableInfo.ForeignKey("delivery_people", "SET NULL", "NO ACTION", listOf("deliveryPersonId"), listOf("id")))
        val _indicesOrders: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesOrders.add(TableInfo.Index("index_orders_status", false, listOf("status"), listOf("ASC")))
        _indicesOrders.add(TableInfo.Index("index_orders_customerId", false, listOf("customerId"), listOf("ASC")))
        _indicesOrders.add(TableInfo.Index("index_orders_createdAt", false, listOf("createdAt"), listOf("ASC")))
        _indicesOrders.add(TableInfo.Index("index_orders_deliveryPersonId", false, listOf("deliveryPersonId"), listOf("ASC")))
        val _infoOrders: TableInfo = TableInfo("orders", _columnsOrders, _foreignKeysOrders, _indicesOrders)
        val _existingOrders: TableInfo = read(connection, "orders")
        if (!_infoOrders.equals(_existingOrders)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |orders(cl.duoc.pizzeriaapp.persistence.entity.OrderEntity).
              | Expected:
              |""".trimMargin() + _infoOrders + """
              |
              | Found:
              |""".trimMargin() + _existingOrders)
        }
        val _columnsOrderItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsOrderItems.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderItems.put("orderId", TableInfo.Column("orderId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderItems.put("productId", TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderItems.put("size", TableInfo.Column("size", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderItems.put("extraIds", TableInfo.Column("extraIds", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderItems.put("quantity", TableInfo.Column("quantity", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOrderItems.put("unitPrice", TableInfo.Column("unitPrice", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOrderItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysOrderItems.add(TableInfo.ForeignKey("orders", "CASCADE", "NO ACTION", listOf("orderId"), listOf("id")))
        _foreignKeysOrderItems.add(TableInfo.ForeignKey("products", "RESTRICT", "NO ACTION", listOf("productId"), listOf("id")))
        val _indicesOrderItems: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesOrderItems.add(TableInfo.Index("index_order_items_orderId", false, listOf("orderId"), listOf("ASC")))
        _indicesOrderItems.add(TableInfo.Index("index_order_items_productId", false, listOf("productId"), listOf("ASC")))
        val _infoOrderItems: TableInfo = TableInfo("order_items", _columnsOrderItems, _foreignKeysOrderItems, _indicesOrderItems)
        val _existingOrderItems: TableInfo = read(connection, "order_items")
        if (!_infoOrderItems.equals(_existingOrderItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |order_items(cl.duoc.pizzeriaapp.persistence.entity.OrderItemEntity).
              | Expected:
              |""".trimMargin() + _infoOrderItems + """
              |
              | Found:
              |""".trimMargin() + _existingOrderItems)
        }
        val _columnsEvents: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsEvents.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("type", TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("severity", TableInfo.Column("severity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("actorUserId", TableInfo.Column("actorUserId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("entityType", TableInfo.Column("entityType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("entityId", TableInfo.Column("entityId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("message", TableInfo.Column("message", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("status", TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysEvents: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysEvents.add(TableInfo.ForeignKey("users", "SET NULL", "NO ACTION", listOf("actorUserId"), listOf("id")))
        val _indicesEvents: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesEvents.add(TableInfo.Index("index_events_timestamp", false, listOf("timestamp"), listOf("ASC")))
        _indicesEvents.add(TableInfo.Index("index_events_type", false, listOf("type"), listOf("ASC")))
        _indicesEvents.add(TableInfo.Index("index_events_actorUserId", false, listOf("actorUserId"), listOf("ASC")))
        val _infoEvents: TableInfo = TableInfo("events", _columnsEvents, _foreignKeysEvents, _indicesEvents)
        val _existingEvents: TableInfo = read(connection, "events")
        if (!_infoEvents.equals(_existingEvents)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |events(cl.duoc.pizzeriaapp.persistence.entity.EventEntity).
              | Expected:
              |""".trimMargin() + _infoEvents + """
              |
              | Found:
              |""".trimMargin() + _existingEvents)
        }
        val _columnsNotifications: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNotifications.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotifications.put("recipientUserId", TableInfo.Column("recipientUserId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotifications.put("channel", TableInfo.Column("channel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotifications.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotifications.put("body", TableInfo.Column("body", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotifications.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotifications.put("read", TableInfo.Column("read", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotifications.put("targetType", TableInfo.Column("targetType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotifications.put("targetId", TableInfo.Column("targetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNotifications: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysNotifications.add(TableInfo.ForeignKey("users", "CASCADE", "NO ACTION", listOf("recipientUserId"), listOf("id")))
        val _indicesNotifications: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesNotifications.add(TableInfo.Index("index_notifications_recipientUserId_read", false, listOf("recipientUserId", "read"), listOf("ASC", "ASC")))
        val _infoNotifications: TableInfo = TableInfo("notifications", _columnsNotifications, _foreignKeysNotifications, _indicesNotifications)
        val _existingNotifications: TableInfo = read(connection, "notifications")
        if (!_infoNotifications.equals(_existingNotifications)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |notifications(cl.duoc.pizzeriaapp.persistence.entity.NotificationEntity).
              | Expected:
              |""".trimMargin() + _infoNotifications + """
              |
              | Found:
              |""".trimMargin() + _existingNotifications)
        }
        val _columnsPromotions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPromotions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPromotions.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPromotions.put("description", TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPromotions.put("discountPercent", TableInfo.Column("discountPercent", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPromotions.put("productId", TableInfo.Column("productId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPromotions.put("validFrom", TableInfo.Column("validFrom", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPromotions.put("validUntil", TableInfo.Column("validUntil", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPromotions.put("published", TableInfo.Column("published", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPromotions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysPromotions.add(TableInfo.ForeignKey("products", "SET NULL", "NO ACTION", listOf("productId"), listOf("id")))
        val _indicesPromotions: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesPromotions.add(TableInfo.Index("index_promotions_productId", false, listOf("productId"), listOf("ASC")))
        val _infoPromotions: TableInfo = TableInfo("promotions", _columnsPromotions, _foreignKeysPromotions, _indicesPromotions)
        val _existingPromotions: TableInfo = read(connection, "promotions")
        if (!_infoPromotions.equals(_existingPromotions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |promotions(cl.duoc.pizzeriaapp.persistence.entity.PromotionEntity).
              | Expected:
              |""".trimMargin() + _infoPromotions + """
              |
              | Found:
              |""".trimMargin() + _existingPromotions)
        }
        val _columnsMeta: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMeta.put("key", TableInfo.Column("key", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMeta.put("value", TableInfo.Column("value", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMeta: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesMeta: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoMeta: TableInfo = TableInfo("meta", _columnsMeta, _foreignKeysMeta, _indicesMeta)
        val _existingMeta: TableInfo = read(connection, "meta")
        if (!_infoMeta.equals(_existingMeta)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |meta(cl.duoc.pizzeriaapp.persistence.entity.MetaEntity).
              | Expected:
              |""".trimMargin() + _infoMeta + """
              |
              | Found:
              |""".trimMargin() + _existingMeta)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "customers", "products", "inventory", "delivery_people", "users", "orders", "order_items", "events", "notifications", "promotions", "meta")
  }

  public override fun clearAllTables() {
    super.performClear(true, "customers", "products", "inventory", "delivery_people", "users", "orders", "order_items", "events", "notifications", "promotions", "meta")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(CustomerDao::class, CustomerDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ProductDao::class, ProductDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(InventoryDao::class, InventoryDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(DeliveryPersonDao::class, DeliveryPersonDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(UserDao::class, UserDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(OrderDao::class, OrderDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(EventDao::class, EventDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(NotificationDao::class, NotificationDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(PromotionDao::class, PromotionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(MetaDao::class, MetaDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun customerDao(): CustomerDao = _customerDao.value

  public override fun productDao(): ProductDao = _productDao.value

  public override fun inventoryDao(): InventoryDao = _inventoryDao.value

  public override fun deliveryPersonDao(): DeliveryPersonDao = _deliveryPersonDao.value

  public override fun userDao(): UserDao = _userDao.value

  public override fun orderDao(): OrderDao = _orderDao.value

  public override fun eventDao(): EventDao = _eventDao.value

  public override fun notificationDao(): NotificationDao = _notificationDao.value

  public override fun promotionDao(): PromotionDao = _promotionDao.value

  public override fun metaDao(): MetaDao = _metaDao.value
}
