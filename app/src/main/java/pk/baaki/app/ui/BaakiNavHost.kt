package pk.baaki.app.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pk.baaki.app.AppContainer
import pk.baaki.app.ui.customer.AddCustomerScreen
import pk.baaki.app.ui.customer.AddCustomerViewModel
import pk.baaki.app.ui.customer.CustomerDetailScreen
import pk.baaki.app.ui.customer.CustomerDetailViewModel
import pk.baaki.app.ui.due.AddDueScreen
import pk.baaki.app.ui.due.AddDueViewModel
import pk.baaki.app.ui.home.HomeScreen
import pk.baaki.app.ui.home.HomeViewModel
import pk.baaki.app.ui.payment.AddPaymentScreen
import pk.baaki.app.ui.payment.AddPaymentViewModel
import pk.baaki.app.ui.settings.SettingsScreen
import pk.baaki.app.ui.settings.SettingsViewModel

object Routes {
    const val HOME = "home"
    const val ADD_CUSTOMER = "add_customer"
    const val CUSTOMER = "customer/{customerId}"
    const val ADD_DUE = "due/{customerId}"
    const val ADD_PAYMENT = "payment/{customerId}"
    const val SETTINGS = "settings"

    fun customer(customerId: Long) = "customer/$customerId"
    fun addDue(customerId: Long) = "due/$customerId"
    fun addPayment(customerId: Long) = "payment/$customerId"
}

private val customerIdArgument = listOf(
    navArgument("customerId") { type = NavType.LongType }
)

@Composable
fun BaakiNavHost(
    container: AppContainer,
    onLanguageChanged: () -> Unit
) {
    val navController = rememberNavController()
    val back: () -> Unit = { navController.popBackStack() }

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { HomeViewModel(container.repository, container.settings) }
                }
            )
            HomeScreen(
                viewModel = viewModel,
                onAddCustomer = { navController.navigate(Routes.ADD_CUSTOMER) },
                onOpenCustomer = { navController.navigate(Routes.customer(it)) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.ADD_CUSTOMER) {
            val viewModel: AddCustomerViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { AddCustomerViewModel(container.repository) }
                }
            )
            AddCustomerScreen(viewModel = viewModel, onBack = back, onSaved = back)
        }

        composable(Routes.CUSTOMER, arguments = customerIdArgument) { entry ->
            val customerId = entry.arguments?.getLong("customerId") ?: 0L
            val viewModel: CustomerDetailViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        CustomerDetailViewModel(container.repository, container.settings, customerId)
                    }
                }
            )
            CustomerDetailScreen(
                viewModel = viewModel,
                onBack = back,
                onAddDue = { navController.navigate(Routes.addDue(customerId)) },
                onRecordPayment = { navController.navigate(Routes.addPayment(customerId)) }
            )
        }

        composable(Routes.ADD_DUE, arguments = customerIdArgument) { entry ->
            val customerId = entry.arguments?.getLong("customerId") ?: 0L
            val viewModel: AddDueViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { AddDueViewModel(container.repository, customerId) }
                }
            )
            AddDueScreen(viewModel = viewModel, onBack = back, onSaved = back)
        }

        composable(Routes.ADD_PAYMENT, arguments = customerIdArgument) { entry ->
            val customerId = entry.arguments?.getLong("customerId") ?: 0L
            val viewModel: AddPaymentViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { AddPaymentViewModel(container.repository, customerId) }
                }
            )
            AddPaymentScreen(viewModel = viewModel, onBack = back, onSaved = back)
        }

        composable(Routes.SETTINGS) {
            val viewModel: SettingsViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { SettingsViewModel(container.settings) }
                }
            )
            SettingsScreen(
                viewModel = viewModel,
                onBack = back,
                onLanguageChanged = onLanguageChanged
            )
        }
    }
}
