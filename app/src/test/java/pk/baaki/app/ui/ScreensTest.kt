package pk.baaki.app.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import pk.baaki.app.data.BaakiDatabase
import pk.baaki.app.data.BaakiRepository
import pk.baaki.app.data.SettingsStore
import pk.baaki.app.ui.customer.AddCustomerScreen
import pk.baaki.app.ui.customer.AddCustomerViewModel
import pk.baaki.app.ui.customer.CustomerDetailScreen
import pk.baaki.app.ui.customer.CustomerDetailViewModel
import pk.baaki.app.ui.home.HomeScreen
import pk.baaki.app.ui.home.HomeViewModel
import pk.baaki.app.util.Dates

/**
 * Drives the real Compose screens on the JVM with Robolectric:
 * saved customers, home totals, and the WhatsApp reminder intent.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-rUS-w411dp-h891dp")
class ScreensTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var db: BaakiDatabase
    private lateinit var repository: BaakiRepository
    private lateinit var settings: SettingsStore
    private val today = Dates.startOfDay(System.currentTimeMillis())

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        db = Room.inMemoryDatabaseBuilder(context, BaakiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = BaakiRepository(db)
        settings = SettingsStore(context)
        settings.setShopName("Ali Medicine Store")
        settings.setLanguage("en")
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun addCustomerFormValidatesAndSaves() {
        val viewModel = AddCustomerViewModel(repository)
        composeRule.setContent {
            BaakiTheme {
                AddCustomerScreen(viewModel = viewModel, onBack = {}, onSaved = {})
            }
        }

        composeRule.onNodeWithText("Save").performClick()
        composeRule.onNodeWithText("Enter the customer name.").assertIsDisplayed()

        composeRule.onNodeWithText("Customer name").performTextInput("Ali Raza")
        composeRule.onNodeWithText("Phone number").performTextInput("03001234567")
        composeRule.onNodeWithText("Save").performClick()

        composeRule.waitUntil(10_000) {
            runBlocking {
                repository.observeCustomerBalances(today).first().isNotEmpty()
            }
        }
        val customer = runBlocking { repository.observeCustomerBalances(today).first().single() }
        assertEquals("Ali Raza", customer.name)
        assertEquals("+923001234567", customer.phone)
        assertEquals(0L, customer.balance)
    }

    @Test
    fun homeEmptyStateShowsOnlyOneAddCustomerAction() {
        val viewModel = HomeViewModel(repository, settings)
        composeRule.setContent {
            BaakiTheme {
                HomeScreen(viewModel = viewModel, onAddCustomer = {}, onOpenCustomer = {}, onOpenSettings = {})
            }
        }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Add customer", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("Add customer", useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun homeShowsTotalOwedAndOverdueCount() {
        runBlocking {
            val overdue = repository.addCustomer("Bilal", "+923001111111", null)
            val normal = repository.addCustomer("Sana", "+923002222222", null)
            repository.addDue(overdue, 4000, today - 10 * DAY, today - 2 * DAY)
            repository.addDue(normal, 1500, today, null)
            repository.addPayment(normal, 500, today)
        }

        val viewModel = HomeViewModel(repository, settings)
        composeRule.setContent {
            BaakiTheme {
                HomeScreen(viewModel = viewModel, onAddCustomer = {}, onOpenCustomer = {}, onOpenSettings = {})
            }
        }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Rs 5,000").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Rs 5,000").assertIsDisplayed()
        composeRule.onNodeWithText("Bilal").assertIsDisplayed()
        composeRule.onNodeWithText("Sana").assertIsDisplayed()
        composeRule.onNodeWithText("Overdue").assertIsDisplayed()
        composeRule.onAllNodesWithText("Rs 500").fetchSemanticsNodes()
    }

    @Test
    fun sendReminderOpensWhatsAppWithShopNameAmountAndPhone() {
        val customerId = runBlocking {
            repository.addCustomer("Ali Raza", "+923001234567", null).also { id ->
                repository.addDue(id, 2500, today, null)
            }
        }
        val viewModel = CustomerDetailViewModel(repository, settings, customerId)

        composeRule.setContent {
            BaakiTheme {
                CustomerDetailScreen(viewModel = viewModel, onBack = {}, onAddDue = {}, onRecordPayment = {})
            }
        }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Rs 2,500").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Send reminder").performClick()

        val intent: Intent? = shadowOf(composeRule.activity).nextStartedActivity
        assertTrue(intent != null)
        assertEquals(Intent.ACTION_VIEW, intent!!.action)
        val url = intent.data.toString()
        assertTrue(url, url.startsWith("https://wa.me/923001234567?text="))
        val message = Uri.decode(url.substringAfter("text="))
        assertTrue(message, message.contains("Ali Medicine Store"))
        assertTrue(message, message.contains("2,500"))
        assertTrue(message, message.contains("Ali Raza"))
    }

    private companion object {
        const val DAY = 24L * 60 * 60 * 1000
    }
}
