package pk.baaki.app.util

import java.net.URLEncoder

/**
 * Builds the WhatsApp click-to-chat link and the reminder text.
 * No WhatsApp Business API and no backend: the link opens the WhatsApp app
 * (or whatsapp.com in a browser) and the owner taps send himself.
 */
object ReminderUtils {

    fun buildMessage(template: String, customerName: String, shopName: String, amount: Long): String =
        String.format(template, customerName, shopName, Money.format(amount))

    fun buildWhatsAppUrl(phoneStored: String, message: String): String {
        val number = PhoneUtils.toWhatsAppNumber(phoneStored)
        val encoded = URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        return "https://wa.me/$number?text=$encoded"
    }

    /** Used when no WhatsApp app is available: any messenger or SMS app. */
    fun buildShareText(message: String): String = message
}
