package pk.baaki.app.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import pk.baaki.app.util.ReminderUtils

/**
 * Opens WhatsApp with the message written. Falls back to any text-sharing app
 * when WhatsApp is not installed. Returns false when nothing can open.
 */
fun openWhatsApp(context: Context, phoneStored: String, message: String): Boolean {
    val url = ReminderUtils.buildWhatsAppUrl(phoneStored, message)
    return try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        true
    } catch (notFound: ActivityNotFoundException) {
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, ReminderUtils.buildShareText(message))
        }
        try {
            context.startActivity(Intent.createChooser(share, null))
            true
        } catch (notFoundAgain: ActivityNotFoundException) {
            false
        }
    }
}
