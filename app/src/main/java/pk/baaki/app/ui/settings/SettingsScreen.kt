package pk.baaki.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import pk.baaki.app.R
import pk.baaki.app.ui.BaakiTopBar
import pk.baaki.app.util.AppLocale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onLanguageChanged: () -> Unit
) {
    val shopName by viewModel.shopName.collectAsState()
    val language by viewModel.language.collectAsState()

    Scaffold(
        topBar = {
            BaakiTopBar(title = stringResource(R.string.settings), onBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = shopName,
                onValueChange = viewModel::onShopNameChange,
                label = { Text(stringResource(R.string.shop_name)) },
                supportingText = { Text(stringResource(R.string.shop_name_helper)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.language),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )

            LanguageOption(
                label = stringResource(R.string.english),
                selected = language == AppLocale.ENGLISH,
                onClick = {
                    if (language != AppLocale.ENGLISH) {
                        viewModel.onLanguageChange(AppLocale.ENGLISH)
                        onLanguageChanged()
                    }
                }
            )
            LanguageOption(
                label = stringResource(R.string.urdu),
                selected = language == AppLocale.URDU,
                onClick = {
                    if (language != AppLocale.URDU) {
                        viewModel.onLanguageChange(AppLocale.URDU)
                        onLanguageChanged()
                    }
                }
            )
            LanguageOption(
                label = stringResource(R.string.roman_urdu),
                selected = language == AppLocale.ROMAN_URDU,
                onClick = {
                    if (language != AppLocale.ROMAN_URDU) {
                        viewModel.onLanguageChange(AppLocale.ROMAN_URDU)
                        onLanguageChanged()
                    }
                }
            )
        }
    }
}

@Composable
private fun LanguageOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}
