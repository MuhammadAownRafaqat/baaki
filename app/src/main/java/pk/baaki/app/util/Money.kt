package pk.baaki.app.util

import java.text.NumberFormat
import java.util.Locale

/** Amounts are whole rupees held in a Long. */
object Money {

    /** Digits are always Latin (123) so amounts read the same in every language. */
    fun format(amount: Long): String =
        NumberFormat.getIntegerInstance(Locale.US).format(amount)

    /** Returns null when the text is not a whole number greater than zero. */
    fun parseRupees(input: String): Long? {
        val cleaned = input.trim().replace(",", "").replace(" ", "")
        if (cleaned.isEmpty()) return null
        val value = cleaned.toLongOrNull() ?: return null
        return if (value > 0) value else null
    }
}
