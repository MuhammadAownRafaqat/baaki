package pk.baaki.app.util

/**
 * Pakistani mobile numbers only. Accepted inputs: 03001234567, 3001234567,
 * +923001234567, 00923001234567, with spaces or dashes. The stored form is
 * +923001234567; the shopkeeper sees 03001234567.
 */
object PhoneUtils {

    fun normalize(raw: String): String? {
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        val local = when {
            digits.startsWith("0092") -> digits.removePrefix("0092")
            digits.startsWith("92") && digits.length == 12 -> digits.removePrefix("92")
            digits.startsWith("0") -> digits.removePrefix("0")
            else -> digits
        }
        if (local.length != 10 || !local.startsWith("3")) return null
        return "+92$local"
    }

    fun toLocal(stored: String): String {
        val digits = stored.filter { it.isDigit() }
        return if (digits.startsWith("92")) "0" + digits.removePrefix("92") else digits
    }

    /** 923001234567, the form that wa.me expects. */
    fun toWhatsAppNumber(stored: String): String = stored.filter { it.isDigit() }
}
