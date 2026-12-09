package pk.baaki.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Small key-value store for the shop name and the selected language.
 * SharedPreferences is used because the language must be known before the
 * activity is created (see pk.baaki.app.util.AppLocale).
 */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _shopName = MutableStateFlow(prefs.getString(KEY_SHOP_NAME, "").orEmpty())
    val shopName: StateFlow<String> = _shopName.asStateFlow()

    private val _language = MutableStateFlow(prefs.getString(KEY_LANGUAGE, LANGUAGE_ENGLISH) ?: LANGUAGE_ENGLISH)
    val language: StateFlow<String> = _language.asStateFlow()

    fun setShopName(name: String) {
        _shopName.value = name
        prefs.edit().putString(KEY_SHOP_NAME, name).apply()
    }

    fun setLanguage(tag: String) {
        _language.value = tag
        prefs.edit().putString(KEY_LANGUAGE, tag).apply()
    }

    companion object {
        const val PREFS_NAME = "baaki_settings"
        const val KEY_SHOP_NAME = "shop_name"
        const val KEY_LANGUAGE = "language"
        const val LANGUAGE_ENGLISH = "en"
    }
}
