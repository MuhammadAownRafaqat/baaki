package pk.baaki.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import pk.baaki.app.data.BaakiRepository
import pk.baaki.app.data.CustomerBalance
import pk.baaki.app.data.SettingsStore
import pk.baaki.app.util.Dates

data class HomeUiState(
    val totalOutstanding: Long = 0,
    val overdueCount: Int = 0,
    val recoveredThisMonth: Long = 0,
    val customers: List<CustomerBalance> = emptyList(),
    val shopName: String = "",
    val loaded: Boolean = false
)

class HomeViewModel(
    repository: BaakiRepository,
    settings: SettingsStore
) : ViewModel() {

    private val today = Dates.startOfDay(System.currentTimeMillis())

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeCustomerBalances(today),
        repository.observePaymentsSince(Dates.monthStart(today)),
        settings.shopName
    ) { customers, recovered, shopName ->
        HomeUiState(
            totalOutstanding = customers.sumOf { it.balance.coerceAtLeast(0) },
            overdueCount = customers.count { it.isOverdue },
            recoveredThisMonth = recovered,
            customers = customers,
            shopName = shopName,
            loaded = true
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
