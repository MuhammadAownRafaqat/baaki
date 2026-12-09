package pk.baaki.app.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale
import pk.baaki.app.data.SettingsStore

/**
 * English, Urdu (Arabic script, right to left) and Roman Urdu (Urdu in Latin
 * script, left to right). Roman Urdu uses the "ur-Latn" locale so Android
 * reads its strings from res/values-b+ur+Latn.
 */
object AppLocale {
    const val ENGLISH = "en"
    const val URDU = "ur"
    const val ROMAN_URDU = "ur-Latn"

    val options = listOf(ENGLISH, URDU, ROMAN_URDU)

    fun wrap(base: Context): Context {
        val tag = base.getSharedPreferences(SettingsStore.PREFS_NAME, Context.MODE_PRIVATE)
            .getString(SettingsStore.KEY_LANGUAGE, ENGLISH)
            .orEmpty()
            .ifBlank { ENGLISH }
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }
}
