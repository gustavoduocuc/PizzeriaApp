package cl.duoc.pizzeriaapp.persistence

import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Migración 1 → 2: los pedidos existentes quedan con descuento de promoción en 0 y conservan sus datos. */
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), PizzeriaDatabase::class.java)

    @Test
    fun losPedidosExistentesConservanSusDatosYQuedanSinDescuentoDePromocion() {
        helper.createDatabase(NAME, 1).apply {
            execSQL("INSERT INTO customers (id, name, phone, email, address, favoritePizza, preferredSize, preferenceNotes, acceptsPromotions, active) VALUES (1, 'Luis', '+56 (944) 444-4444', NULL, 'Calle 1', NULL, 'MEDIUM', NULL, 0, 1)")
            execSQL("INSERT INTO orders (id, customerId, date, status, deliveryType, createdAt) VALUES (7, 1, '2026-11-20', 'READY', 'DELIVERY', 1000)")
            close()
        }
        val db = helper.runMigrationsAndValidate(NAME, 2, true)
        db.query("SELECT id, status, promotionDiscount FROM orders").use { cursor ->
            cursor.moveToFirst()
            assertEquals(7, cursor.getInt(0))
            assertEquals("READY", cursor.getString(1))
            assertEquals(0.0, cursor.getDouble(2), 0.0)
        }
    }

    private companion object {
        const val NAME = "migration-test.db"
    }
}
