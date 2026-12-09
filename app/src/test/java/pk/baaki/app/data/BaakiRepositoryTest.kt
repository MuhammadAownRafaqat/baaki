package pk.baaki.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pk.baaki.app.util.Dates

/**
 * Runs the real Room database and repository on the JVM with Robolectric.
 * Covers: add customer, add due, record payment, running balance,
 * overdue detection, and this month's recovered total.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BaakiRepositoryTest {

    private lateinit var db: BaakiDatabase
    private lateinit var repository: BaakiRepository

    private val day = 24L * 60 * 60 * 1000

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, BaakiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = BaakiRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun newCustomerStartsSettledAndTotalsFollowDuesAndPayments() = runTest {
        val today = Dates.startOfDay(System.currentTimeMillis())
        val customerId = repository.addCustomer("Ali Raza", "+923001234567", "Shop ke samne")

        val start = repository.observeCustomerBalances(today).first()
        assertEquals(1, start.size)
        assertEquals(0L, start.single().balance)
        assertFalse(start.single().isOverdue)

        repository.addDue(customerId, 5000, today - 3 * day, today - day)
        repository.addDue(customerId, 2000, today, null)

        val afterDues = repository.observeCustomerBalances(today).first().single()
        assertEquals(7000L, afterDues.balance)
        assertTrue(afterDues.isOverdue)

        repository.addPayment(customerId, 1500, today)

        val afterPayment = repository.observeCustomerBalances(today).first().single()
        assertEquals(5500L, afterPayment.balance)
        assertEquals(1500L, repository.observePaymentsSince(Dates.monthStart(today)).first())
        assertEquals(7000L, repository.observeDues(customerId).first().sumOf { it.amount })
        assertEquals(1, repository.observePayments(customerId).first().size)
    }

    @Test
    fun customersAreSortedByAmountOwed() = runTest {
        val today = Dates.startOfDay(System.currentTimeMillis())
        val small = repository.addCustomer("Bilal", "+923001111111", null)
        val big = repository.addCustomer("Sana", "+923002222222", null)
        repository.addDue(small, 800, today, null)
        repository.addDue(big, 9000, today, null)

        val list = repository.observeCustomerBalances(today).first()
        assertEquals(listOf("Sana", "Bilal"), list.map { it.name })
    }

    @Test
    fun paymentClearsOverdueFlag() = runTest {
        val today = Dates.startOfDay(System.currentTimeMillis())
        val customerId = repository.addCustomer("Usman", "+923003333333", null)
        repository.addDue(customerId, 3000, today - 5 * day, today - 2 * day)
        repository.addPayment(customerId, 3000, today)

        val customer = repository.observeCustomerBalances(today).first().single()
        assertEquals(0L, customer.balance)
        assertFalse(customer.isOverdue)
    }
}
