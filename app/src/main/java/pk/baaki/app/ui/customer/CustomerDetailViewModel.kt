package pk.baaki.app.ui.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import pk.baaki.app.data.BaakiRepository
import pk.baaki.app.data.Customer
import pk.baaki.app.data.Due
import pk.baaki.app.data.Payment
import pk.baaki.app.data.SettingsStore
import pk.baaki.app.util.Dates

data class CustomerDetailUiState(
    val customer: Customer? = null,
    val dues: List<Due> = emptyList(),
    val payments: List<Payment> = emptyList(),
    val shopName: String = "",
    val loaded: Boolean = false
) {
    val balance: Long get() = dues.sumOf { it.amount } - payments.sumOf { it.amount }

    val isOverdue: Boolean
        get() = balance > 0 && dues.any { it.dueOn != null && it.dueOn < Dates.startOfDay(System.currentTimeMillis()) }
}

class CustomerDetailViewModel(
    repository: BaakiRepository,
    settings: SettingsStore,
    private val customerId: Long
) : ViewModel() {

    val uiState: StateFlow<CustomerDetailUiState> = combine(
        repository.observeCustomer(customerId),
        repository.observeDues(customerId),
        repository.observePayments(customerId),
        settings.shopName
    ) { customer, dues, payments, shopName ->
        CustomerDetailUiState(
            customer = customer,
            dues = dues,
            payments = payments,
            shopName = shopName,
            loaded = true
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CustomerDetailUiState())
}
