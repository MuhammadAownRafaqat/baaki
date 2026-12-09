package pk.baaki.app.ui.due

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

enum class DueFormError { AMOUNT, DUE_BEFORE_GIVEN }

data class AddDueUiState(
    val amount: String = "",
    val givenOn: Long = Dates.startOfDay(System.currentTimeMillis()),
    val hasDueDate: Boolean = false,
    val dueOn: Long? = null,
    val error: DueFormError? = null,
    val saved: Boolean = false
)

class AddDueViewModel(
    private val repository: BaakiRepository,
    private val customerId: Long
) : ViewModel() {

    private val _state = MutableStateFlow(AddDueUiState())
    val state: StateFlow<AddDueUiState> = _state.asStateFlow()

    fun onAmountChange(value: String) = _state.update {
        it.copy(amount = value.filter { ch -> ch.isDigit() }, error = null)
    }

    fun onGivenDateChange(millis: Long) = _state.update { it.copy(givenOn = millis, error = null) }

    fun onDueDateChange(millis: Long) = _state.update { it.copy(dueOn = millis, hasDueDate = true, error = null) }

    fun clearDueDate() = _state.update { it.copy(dueOn = null, hasDueDate = false, error = null) }

    fun save() {
        val current = _state.value
        val amount = Money.parseRupees(current.amount)
        if (amount == null) {
            _state.update { it.copy(error = DueFormError.AMOUNT) }
            return
        }
        val dueOn = current.dueOn
        if (dueOn != null && dueOn < current.givenOn) {
            _state.update { it.copy(error = DueFormError.DUE_BEFORE_GIVEN) }
            return
        }
        viewModelScope.launch {
            repository.addDue(customerId, amount, current.givenOn, dueOn)
            _state.update { it.copy(saved = true) }
        }
    }
}
