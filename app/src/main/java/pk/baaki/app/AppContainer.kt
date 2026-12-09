package pk.baaki.app

import android.content.Context
import pk.baaki.app.data.BaakiDatabase
import pk.baaki.app.data.BaakiRepository
import pk.baaki.app.data.SettingsStore

/** App-wide dependencies, created once in [BaakiApp]. */
class AppContainer(context: Context) {
    private val database = BaakiDatabase.getInstance(context)
    val repository = BaakiRepository(database)
    val settings = SettingsStore(context)
}
