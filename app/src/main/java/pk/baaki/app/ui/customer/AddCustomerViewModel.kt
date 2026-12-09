package pk.baaki.app.ui.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pk.baaki.app.data.BaakiRepository
import pk.baaki.app.util.PhoneUtils

enum class CustomerFormError { NAME, PHONE }

data class AddCustomerUiState(
    val name: String = "",
    val phone: String = "",
    val note: String = "",
    val error: CustomerFormError? = null,
    val saved: Boolean = false
)

class AddCustomerViewModel(private val repository: BaakiRepository) : ViewModel() {

    private val _state = MutableStateFlow(AddCustomerUiState())
    val state: StateFlow<AddCustomerUiState> = _state.asStateFlow()

    fun onNameChange(value: String) = _state.update { it.copy(name = value, error = null) }

    fun onPhoneChange(value: String) = _state.update {
        it.copy(phone = value.filter { ch -> ch.isDigit() || ch == '+' }, error = null)
    }

    fun onNoteChange(value: String) = _state.update { it.copy(note = value) }

    fun save() {
        val current = _state.value
        val name = current.name.trim()
        if (name.isEmpty()) {
            _state.update { it.copy(error = CustomerFormError.NAME) }
            return
        }
        val phone = PhoneUtils.normalize(current.phone)
        if (phone == null) {
            _state.update { it.copy(error = CustomerFormError.PHONE) }
            return
        }
        viewModelScope.launch {
            repository.addCustomer(name, phone, current.note.trim().ifBlank { null })
            _state.update { it.copy(saved = true) }
        }
    }
}
