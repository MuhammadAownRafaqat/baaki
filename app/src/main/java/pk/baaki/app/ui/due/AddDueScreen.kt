package pk.baaki.app.ui.due

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pk.baaki.app.R
import pk.baaki.app.ui.BaakiDatePickerDialog
import pk.baaki.app.ui.BaakiTopBar
import pk.baaki.app.util.Dates

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDueScreen(
    viewModel: AddDueViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var showGivenPicker by remember { mutableStateOf(false) }
    var showDuePicker by remember { mutableStateOf(false) }

    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    Scaffold(
        topBar = {
            BaakiTopBar(title = stringResource(R.string.new_due), onBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.amount,
                onValueChange = viewModel::onAmountChange,
                label = { Text(stringResource(R.string.amount)) },
                isError = state.error == DueFormError.AMOUNT,
                supportingText = {
                    Text(
                        stringResource(
                            if (state.error == DueFormError.AMOUNT) R.string.error_amount_invalid
                            else R.string.amount_helper
                        )
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            DateField(
                label = stringResource(R.string.date_given),
                value = Dates.format(state.givenOn),
                onChange = { showGivenPicker = true }
            )

            DateField(
                label = stringResource(R.string.due_date_optional),
                value = state.dueOn?.let { Dates.format(it) } ?: stringResource(R.string.no_due_date),
                onChange = { showDuePicker = true },
                onClear = if (state.dueOn != null) viewModel::clearDueDate else null
            )

            if (state.error == DueFormError.DUE_BEFORE_GIVEN) {
                Text(
                    text = stringResource(R.string.error_due_before_given),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = viewModel::save,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.save))
            }
        }
    }

    if (showGivenPicker) {
        BaakiDatePickerDialog(
            initialMillis = state.givenOn,
            onDismiss = { showGivenPicker = false },
            onDateSelected = viewModel::onGivenDateChange
        )
    }

    if (showDuePicker) {
        BaakiDatePickerDialog(
            initialMillis = state.dueOn ?: state.givenOn,
            onDismiss = { showDuePicker = false },
            onDateSelected = viewModel::onDueDateChange
        )
    }
}

@Composable
private fun DateField(
    label: String,
    value: String,
    onChange: () -> Unit,
    onClear: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = value, style = MaterialTheme.typography.bodyLarge)
            if (onClear != null) {
                TextButton(onClick = onClear, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    Text(stringResource(R.string.remove_due_date))
                }
            }
        }
        OutlinedButton(onClick = onChange) {
            Text(stringResource(R.string.change_date))
        }
    }
}
