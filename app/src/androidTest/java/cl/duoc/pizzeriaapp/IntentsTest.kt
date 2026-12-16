package cl.duoc.pizzeriaapp

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.intent.matcher.IntentMatchers.hasData
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtraWithKey
import androidx.test.espresso.intent.matcher.IntentMatchers.hasType
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.pizzeriaapp.ui.navigation.AppDestination
import cl.duoc.pizzeriaapp.ui.view.home.HOME_BUTTON_TAG_PREFIX
import cl.duoc.pizzeriaapp.ui.view.orderdetail.ORDER_DETAIL_EMAIL_TAG
import cl.duoc.pizzeriaapp.ui.view.orderdetail.ORDER_DETAIL_SHARE_TAG
import cl.duoc.pizzeriaapp.ui.view.orders.orderShareTag
import cl.duoc.pizzeriaapp.ui.view.orders.orderCardTag
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.containsString
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/**
 * Intents que lanzan las Activities, verificados con Espresso-Intents: los explícitos entre pantallas y los
 * implícitos (compartir y correo). Los Intents lanzados se interceptan con `intending`, así que no se abren
 * otras pantallas ni apps reales.
 */
@RunWith(AndroidJUnit4::class)
class IntentsTest {

    private val composeRule = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(FreshStateRule()).around(composeRule)

    private val cancelled = Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null)
    private val ok = Instrumentation.ActivityResult(Activity.RESULT_OK, null)

    @Before
    fun setUp() = Intents.init()

    @After
    fun tearDown() = Intents.release()

    private fun waitForTag(tag: String) = composeRule.waitUntil(timeoutMillis = 15_000) {
        composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun destinationIntentsOf(destination: AppDestination, activity: Class<*>) {
        intending(hasComponent(activity.name)).respondWith(cancelled)
        launchScreen<MainActivity>()
        composeRule.onNodeWithTag("$HOME_BUTTON_TAG_PREFIX${destination.name.lowercase()}").performClick()
        intended(hasComponent(activity.name))
    }

    @Test
    fun elBotonPedidosDeInicioAbreOrdersActivity() = destinationIntentsOf(AppDestination.ORDERS, OrdersActivity::class.java)

    @Test
    fun elBotonClientesDeInicioAbreCustomersActivity() = destinationIntentsOf(AppDestination.CUSTOMERS, CustomersActivity::class.java)

    @Test
    fun elBotonProductosDeInicioAbreProductsActivity() = destinationIntentsOf(AppDestination.PRODUCTS, ProductsActivity::class.java)

    @Test
    fun elBotonRepartidoresDeInicioAbreDeliveryActivity() = destinationIntentsOf(AppDestination.DELIVERY, DeliveryActivity::class.java)

    @Test
    fun tocarUnPedidoAbreElDetalleConSuId() {
        val id = preloadedOrderId("Marta Silva")
        intending(hasComponent(OrderDetailActivity::class.java.name)).respondWith(cancelled)
        launchScreen<OrdersActivity>()
        composeRule.scrollListTo(orderCardTag(id))
        composeRule.onNodeWithTag(orderCardTag(id)).performClick()
        intended(allOf(hasComponent(OrderDetailActivity::class.java.name), hasExtra(AppIntents.EXTRA_ORDER_ID, id)))
    }

    @Test
    fun compartirDesdeElListadoLanzaElSelectorConElTextoDelPedido() {
        val id = preloadedOrderId("Pedro Soto") // el más reciente: su tarjeta es la primera de la lista
        intending(hasAction(Intent.ACTION_CHOOSER)).respondWith(ok)
        launchScreen<OrdersActivity>()
        waitForTag(orderShareTag(id))
        composeRule.onNodeWithTag(orderShareTag(id)).performClick()
        intended(allOf(hasAction(Intent.ACTION_CHOOSER), hasExtra(Intent.EXTRA_INTENT, allOf(hasAction(Intent.ACTION_SEND), hasType("text/plain")))))
    }

    @Test
    fun compartirDesdeElDetalleLanzaElSelector() {
        val id = preloadedOrderId("Luis Rojas")
        intending(hasAction(Intent.ACTION_CHOOSER)).respondWith(ok)
        launchScreen<OrderDetailActivity>(AppIntents.orderDetail(appContext(), id))
        waitForTag(ORDER_DETAIL_SHARE_TAG)
        composeRule.onNodeWithTag(ORDER_DETAIL_SHARE_TAG).performClick()
        intended(hasAction(Intent.ACTION_CHOOSER))
    }

    @Test
    fun enviarPorCorreoLanzaSendtoMailtoConAsuntoYCuerpo() {
        val id = preloadedOrderId("Luis Rojas")
        intending(hasAction(Intent.ACTION_SENDTO)).respondWith(ok)
        launchScreen<OrderDetailActivity>(AppIntents.orderDetail(appContext(), id))
        waitForTag(ORDER_DETAIL_EMAIL_TAG)
        composeRule.onNodeWithTag(ORDER_DETAIL_EMAIL_TAG).performClick()
        intended(
            allOf(
                hasAction(Intent.ACTION_SENDTO),
                hasData("mailto:"),
                hasExtraWithKey(Intent.EXTRA_SUBJECT),
                hasExtra(Intent.EXTRA_TEXT, containsString("Pedido #$id"))
            )
        )
    }
}
