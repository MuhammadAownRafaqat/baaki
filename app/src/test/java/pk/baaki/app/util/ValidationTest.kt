package pk.baaki.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationTest {

    @Test
    fun normalisesCommonPakistaniFormats() {
        assertEquals("+923001234567", PhoneUtils.normalize("03001234567"))
        assertEquals("+923001234567", PhoneUtils.normalize("+92 300 1234567"))
        assertEquals("+923001234567", PhoneUtils.normalize("3001234567"))
        assertEquals("+923001234567", PhoneUtils.normalize("0092-300-1234567"))
        assertEquals("03001234567", PhoneUtils.toLocal("+923001234567"))
        assertEquals("923001234567", PhoneUtils.toWhatsAppNumber("+923001234567"))
    }

    @Test
    fun rejectsBadNumbers() {
        assertNull(PhoneUtils.normalize(""))
        assertNull(PhoneUtils.normalize("12345"))
        assertNull(PhoneUtils.normalize("02001234567"))
        assertNull(PhoneUtils.normalize("0300123456789"))
    }

    @Test
    fun amountMustBePositiveWholeRupees() {
        assertEquals(1500L, Money.parseRupees("1500"))
        assertEquals(1500L, Money.parseRupees("1,500"))
        assertNull(Money.parseRupees("0"))
        assertNull(Money.parseRupees("-50"))
        assertNull(Money.parseRupees("12.5"))
        assertNull(Money.parseRupees("abc"))
        assertEquals("1,250", Money.format(1250))
    }

    @Test
    fun reminderUrlCarriesNumberAndEncodedMessage() {
        val message = ReminderUtils.buildMessage(
            "Amount Rs %3\$s for %1\$s from %2\$s",
            "Ali",
            "Ali Kiryana",
            1250
        )
        assertEquals("Amount Rs 1,250 for Ali from Ali Kiryana", message)

        val url = ReminderUtils.buildWhatsAppUrl("+923001234567", "Ali & sons\nRs 1,250")
        assertEquals(
            "https://wa.me/923001234567?text=Ali%20%26%20sons%0ARs%201%2C250",
            url
        )
    }
}
