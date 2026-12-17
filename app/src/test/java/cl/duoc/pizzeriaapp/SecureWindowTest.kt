package cl.duoc.pizzeriaapp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecureWindowTest {

    @Test
    fun releaseBuildsIgnoreTheSetting() {
        assertFalse(screenshotsAllowed(debuggable = false, setting = 1))
    }

    @Test
    fun debugBuildsAllowScreenshotsOnlyWithTheSetting() {
        assertTrue(screenshotsAllowed(debuggable = true, setting = 1))
        assertFalse(screenshotsAllowed(debuggable = true, setting = 0))
    }
}
