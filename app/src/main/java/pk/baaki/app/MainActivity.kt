package pk.baaki.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pk.baaki.app.ui.BaakiNavHost
import pk.baaki.app.ui.BaakiTheme
import pk.baaki.app.util.AppLocale

class MainActivity : ComponentActivity() {

    /** Applies the language chosen in Settings before the UI is built. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as BaakiApp).container
        setContent {
            BaakiTheme {
                BaakiNavHost(
                    container = container,
                    onLanguageChanged = { recreate() }
                )
            }
        }
    }
}
