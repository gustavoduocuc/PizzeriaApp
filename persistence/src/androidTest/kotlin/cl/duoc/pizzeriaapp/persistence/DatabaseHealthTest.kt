package cl.duoc.pizzeriaapp.persistence

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.data.store.SimulatedLatency
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseHealthTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val name = "health-test.db"

    @After
    fun tearDown() {
        context.deleteDatabase(name)
    }

    @Test
    fun aMissingDatabaseIsCreated() {
        DatabaseHealth.open(context, name).getOrThrow().close()

        assertTrue(context.getDatabasePath(name).exists())
    }

    @Test
    fun aCorruptFileIsReportedAndKept() {
        val garbage = corrupt()

        assertTrue(DatabaseHealth.open(context, name).isFailure)
        assertArrayEquals(garbage, context.getDatabasePath(name).readBytes())
    }

    @Test
    fun afterDeletingACorruptFileTheInitialDataIsLoadedAgain() = runBlocking {
        corrupt()
        assertFalse(DatabaseHealth.open(context, name).isSuccess)

        assertTrue(DatabaseHealth.delete(context, name))
        val database = DatabaseHealth.open(context, name).getOrThrow()
        val repositories = RoomRepositories.create(database, SimulatedLatency.NONE, auth = AuthStores(context))
        repositories.initializer.loadInitialData()

        assertTrue(repositories.orders.orders.first().isNotEmpty())
        database.close()
    }

    private fun corrupt(): ByteArray {
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        return ByteArray(8192) { 7 }.also(file::writeBytes)
    }
}
