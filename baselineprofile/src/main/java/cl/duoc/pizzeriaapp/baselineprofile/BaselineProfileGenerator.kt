package cl.duoc.pizzeriaapp.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Recorre lo más usado (arranque, ingreso, Pedidos y Actividad) para que ART lo compile al instalar. */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() = rule.collect(packageName = "cl.duoc.pizzeriaapp", includeInStartupProfile = true) {
        device.executeShellCommand("settings put secure autofill_service null")
        pressHome()
        startActivityAndWait()
        signInIfNeeded()

        tapScrolling("Pedidos")
        waitFor("Nuevo pedido")
        repeat(3) { swipe(Direction.UP) }
        device.pressBack()

        tap("Abrir menú")
        tap("Actividad")
        waitFor("Exportar")
        repeat(2) { swipe(Direction.UP) }
    }

    private fun MacrobenchmarkScope.signInIfNeeded() {
        if (device.wait(Until.hasObject(By.text("Ingresar")), 3_000)) {
            val fields = device.findObjects(By.clazz("android.widget.EditText"))
            fields[0].text = "admin@pizzeria.cl"
            fields[1].text = "Admin#2026"
            device.waitForIdle()
            tap("Ingresar")
            device.wait(Until.findObject(By.text("Ahora no")), 3_000)?.click()
        }
        waitFor("Bienvenidos")
    }

    private fun MacrobenchmarkScope.waitFor(text: String) =
        checkNotNull(device.wait(Until.findObject(By.textContains(text)), 10_000)) { "No apareció: $text" }

    private fun MacrobenchmarkScope.tap(label: String) {
        val found = device.wait(Until.findObject(By.text(label)), 5_000)
            ?: device.wait(Until.findObject(By.desc(label)), 5_000)
        checkNotNull(found) { "No apareció: $label" }.click()
        device.waitForIdle()
    }

    private fun MacrobenchmarkScope.tapScrolling(label: String) {
        repeat(8) {
            if (device.hasObject(By.text(label))) return tap(label)
            swipe(Direction.UP)
        }
        tap(label)
    }

    private fun MacrobenchmarkScope.swipe(direction: Direction) {
        val x = device.displayWidth / 2
        val (from, to) = if (direction == Direction.UP) 70 to 30 else 30 to 70
        device.swipe(x, device.displayHeight * from / 100, x, device.displayHeight * to / 100, 30)
        device.waitForIdle()
    }
}
