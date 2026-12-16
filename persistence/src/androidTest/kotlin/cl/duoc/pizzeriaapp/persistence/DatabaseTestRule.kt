package cl.duoc.pizzeriaapp.persistence

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.rules.ExternalResource

/** Crea una base en memoria nueva para cada prueba y la cierra al terminar. */
class DatabaseTestRule : ExternalResource() {
    lateinit var db: PizzeriaDatabase
        private set

    override fun before() {
        db = PizzeriaDatabase.createInMemory(ApplicationProvider.getApplicationContext<Context>())
    }

    override fun after() {
        db.close()
    }
}
