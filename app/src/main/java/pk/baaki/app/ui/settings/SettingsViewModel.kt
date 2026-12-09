package pk.baaki.app.ui.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import pk.baaki.app.data.SettingsStore

class SettingsViewModel(private val settings: SettingsStore) : ViewModel() {

    val shopName: StateFlow<String> = settings.shopName
    val language: StateFlow<String> = settings.language

    fun onShopNameChange(value: String) = settings.setShopName(value)

    fun onLanguageChange(tag: String) = settings.setLanguage(tag)
}
