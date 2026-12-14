package cl.duoc.pizzeriaapp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de [shouldExplainNotificationPermission]. */
class NotificationPermissionTest {

    @Test
    fun `se explica en Android 13 o superior sin permiso y sin haber preguntado`() {
        assertTrue(shouldExplainNotificationPermission(sdkInt = 33, granted = false, alreadyAsked = false))
        assertTrue(shouldExplainNotificationPermission(sdkInt = 37, granted = false, alreadyAsked = false))
    }

    @Test
    fun `no se explica antes de Android 13`() {
        assertFalse(shouldExplainNotificationPermission(sdkInt = 32, granted = false, alreadyAsked = false))
    }

    @Test
    fun `no se explica si ya esta concedido o ya se pregunto`() {
        assertFalse(shouldExplainNotificationPermission(sdkInt = 34, granted = true, alreadyAsked = false))
        assertFalse(shouldExplainNotificationPermission(sdkInt = 34, granted = false, alreadyAsked = true))
    }
}
