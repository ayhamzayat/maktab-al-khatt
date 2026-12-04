package com.maktab.alkhatt.ui.navigation

import com.maktab.alkhatt.ui.main.MainScreen
import com.maktab.alkhatt.ui.welcome.WelcomeScreen
import com.maktab.alkhatt.ui.settings.SettingsScreen
import com.maktab.alkhatt.ui.sale.SaleScreen
import com.maktab.alkhatt.ui.customers.CustomersScreen
import com.maktab.alkhatt.ui.cashbox.CashboxScreen
import com.maktab.alkhatt.ui.reports.ReportsScreen
import com.maktab.alkhatt.ui.backup.BackupScreen
import com.maktab.alkhatt.ui.pin.PinLockScreen
import com.maktab.alkhatt.ui.transactions.TransactionsScreen
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.composable
import androidx.navigation.compose.NavGraphBuilder
import androidx.navigation.compose.rememberNavController

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object PinLock : Screen("pin_lock")
    object Main : Screen("main")
    object Sale : Screen("sale/{company}/{type}")
    object Customers : Screen("customers")
    object Cashbox : Screen("cashbox")
    object Transactions : Screen("transactions")
    object Reports : Screen("reports")
    object Backup : Screen("backup")
    object Settings : Screen("settings")
}

fun NavGraphBuilder.appNavGraph(
    onWelcomeComplete: () -> Unit,
    onPinVerified: () -> Unit
) {
    composable(Screen.Welcome.route) {
        WelcomeScreen(onComplete = onWelcomeComplete)
    }
    composable(Screen.PinLock.route) {
        PinLockScreen(onVerified = onPinVerified)
    }
    composable(Screen.Main.route) {
        MainScreen(
            onNavigateToSale = { company, type ->
                navController.navigate(Screen.Sale.route.replace("{company}", company.name).replace("{type}", type.name))
            },
            onNavigateToCustomers = { navController.navigate(Screen.Customers.route) },
            onNavigateToCashbox = { navController.navigate(Screen.Cashbox.route) },
            onNavigateToTransactions = { navController.navigate(Screen.Transactions.route) },
            onNavigateToReports = { navController.navigate(Screen.Reports.route) },
            onNavigateToBackup = { navController.navigate(Screen.Backup.route) },
            onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
        )
    }
    composable(
        route = Screen.Sale.route,
        arguments = listOf(
            androidx.navigation.navArgument("company") { type = androidx.navigation.NavType.StringType },
            androidx.navigation.navArgument("type") { type = androidx.navigation.NavType.StringType }
        )
    ) { backStackEntry ->
        val company = com.maktab.alkhatt.model.Company.valueOf(backStackEntry.getString()!!)
        val type = com.maktab.alkhatt.model.OperationType.valueOf(backStackEntry.getString()!!)
        SaleScreen(
            company = company,
            type = type,
            onBack = { navController.popBackStack() }
        )
    }
    composable(Screen.Customers.route) {
        CustomersScreen(onBack = { navController.popBackStack() })
    }
    composable(Screen.Cashbox.route) {
        CashboxScreen(onBack = { navController.popBackStack() })
    }
    composable(Screen.Transactions.route) {
        TransactionsScreen(onBack = { navController.popBackStack() })
    }
    composable(Screen.Reports.route) {
        ReportsScreen(onBack = { navController.popBackStack() })
    }
    composable(Screen.Backup.route) {
        BackupScreen(onBack = { navController.popBackStack() })
    }
    composable(Screen.Settings.route) {
        SettingsScreen(onBack = { navController.popBackStack() })
    }
}

@Composable
fun AppNavHost(
    navController: NavController = rememberNavController(),
    startDestination: String = Screen.Welcome.route
) {
    NavHost(navController, startDestination) {
        var welcomeComplete by remember { mutableStateOf(false) }
        var pinVerified by remember { mutableStateOf(false) }

        appNavGraph(
            onWelcomeComplete = { welcomeComplete = true },
            onPinVerified = { pinVerified = true }
        )
    }
}