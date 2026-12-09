package pk.baaki.app.ui.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pk.baaki.app.data.BaakiRepository
import pk.baaki.app.util.Dates
import pk.baaki.app.util.Money

data class AddPaymentUiState(
    val amount: String = "",
    val paidOn: Long = Dates.startOfDay(System.currentTimeMillis()),
    val amountError: Boolean = false,
    val saved: Boolean = false
)

class AddPaymentViewModel(
    private val repository: BaakiRepository,
    private val customerId: Long
) : ViewModel() {

    private val _state = MutableStateFlow(AddPaymentUiState())
    val state: StateFlow<AddPaymentUiState> = _state.asStateFlow()

    fun onAmountChange(value: String) = _state.update {
        it.copy(amount = value.filter { ch -> ch.isDigit() }, amountError = false)
    }

    fun onDateChange(millis: Long) = _state.update { it.copy(paidOn = millis) }

    fun save() {
        val amount = Money.parseRupees(_state.value.amount)
        if (amount == null) {
            _state.update { it.copy(amountError = true) }
            return
        }
        viewModelScope.launch {
            repository.addPayment(customerId, amount, _state.value.paidOn)
            _state.update { it.copy(saved = true) }
        }
    }
}
