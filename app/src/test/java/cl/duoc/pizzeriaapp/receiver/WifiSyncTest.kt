package cl.duoc.pizzeriaapp.receiver

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de [shouldNotifyWifiSync]. */
class WifiSyncTest {

    @Test
    fun `avisa al pasar a Wi-Fi`() = assertTrue(shouldNotifyWifiSync(isWifi = true, wasWifi = false))

    @Test
    fun `no repite el aviso mientras sigue en Wi-Fi`() = assertFalse(shouldNotifyWifiSync(isWifi = true, wasWifi = true))

    @Test
    fun `no avisa con datos moviles o sin red`() {
        assertFalse(shouldNotifyWifiSync(isWifi = false, wasWifi = false))
        assertFalse(shouldNotifyWifiSync(isWifi = false, wasWifi = true))
    }
}
