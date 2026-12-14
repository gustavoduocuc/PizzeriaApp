package cl.duoc.pizzeriaapp

import android.app.NotificationManager
import android.content.Intent
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.notification.NotificationHelper
import cl.duoc.pizzeriaapp.receiver.WifiSyncReceiver
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de los canales, el aviso de Wi-Fi y la explicación del permiso de notificaciones. */
@RunWith(AndroidJUnit4::class)
class NotificationsAndWifiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = appContext()

    @Before
    fun setUp() {
        grantNotificationPermission()
        clearNotifications()
    }

    @After
    fun tearDown() = clearNotifications()

    @Test
    fun laAppCreaLosDosCanales() {
        val manager = context.getSystemService(NotificationManager::class.java)
        assertEquals("Estado de pedidos", manager.getNotificationChannel(NotificationHelper.CHANNEL_ORDERS)?.name)
        assertEquals("Sincronización", manager.getNotificationChannel(NotificationHelper.CHANNEL_SYNC)?.name)
    }

    @Test
    fun alConectarseAWifiSeAvisaConLaCantidadDePedidos() {
        val receiver = WifiSyncReceiver(orderCount = { 3 }, wifiActive = { true })
        receiver.onReceive(context, Intent())
        assertTrue(waitUntil { "Wi-Fi conectado: pedidos sincronizados (3)" in activeNotificationTexts() })
    }

    @Test
    fun conDatosMovilesNoSeAvisa() {
        WifiSyncReceiver(orderCount = { 3 }, wifiActive = { false }).onReceive(context, Intent())
        Thread.sleep(500)
        assertTrue(activeNotificationTexts().isEmpty())
    }

    @Test
    fun noRepiteElAvisoMientrasSigueEnWifi() {
        val receiver = WifiSyncReceiver(orderCount = { 1 }, wifiActive = { true })
        receiver.onReceive(context, Intent())
        assertTrue(waitUntil { activeNotificationTexts().isNotEmpty() })
        clearNotifications()
        receiver.onReceive(context, Intent())
        Thread.sleep(500)
        assertFalse(activeNotificationTexts().isNotEmpty())
    }

    @Test
    fun laExplicacionDelPermisoOfreceAceptarORechazar() {
        var allowed = 0
        var rejected = 0
        composeRule.setContent { PizzeriaAppTheme { NotificationPermissionDialog(onAllow = { allowed++ }, onNotNow = { rejected++ }) } }
        composeRule.onNodeWithText("Avisos de tus pedidos").assertIsDisplayed()
        composeRule.onNodeWithTag(NOTIFICATION_PERMISSION_ALLOW_TAG).performClick()
        composeRule.onNodeWithTag(NOTIFICATION_PERMISSION_NOT_NOW_TAG).performClick()
        assertEquals(1, allowed)
        assertEquals(1, rejected)
    }

    @Test
    fun elPendingIntentDeUnaNotificacionNoEsNulo() {
        assertNotNull(NotificationHelper.orderDetailPendingIntent(context, 2))
    }
}
