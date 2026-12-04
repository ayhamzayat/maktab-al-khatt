
package com.maktab.alkhatt.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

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

fun androidx.navigation.NavGraphBuilder.appNavGraph(
    navController: NavController,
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
                navController.navigate(
                    Screen.Sale.route
                        .replace("{company}", company.name)
                        .replace("{type}", type.name)
                )
            },
            onNavigateToCustomers = {
                navController.navigate(Screen.Customers.route)
            },
            onNavigateToCashbox = {
                navController.navigate(Screen.Cashbox.route)
            },
            onNavigateToTransactions = {
                navController.navigate(Screen.Transactions.route)
            },
            onNavigateToReports = {
                navController.navigate(Screen.Reports.route)
            },
            onNavigateToBackup = {
                navController.navigate(Screen.Backup.route)
            },
            onNavigateToSettings = {
                navController.navigate(Screen.Settings.route)
            }
        )
    }

    composable(
        route = Screen.Sale.route,
        arguments = listOf(
            navArgument("company") {
                type = NavType.StringType
            },
            navArgument("type") {
                type = NavType.StringType
            }
        )
    ) { backStackEntry ->

        val companyName =
            backStackEntry.arguments?.getString("company")
                ?: return@composable

        val operationType =
            backStackEntry.arguments?.getString("type")
                ?: return@composable

        val company = com.maktab.alkhatt.model.Company.valueOf(companyName)
        val type = com.maktab.alkhatt.model.OperationType.valueOf(operationType)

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
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        appNavGraph(
            navController = navController,
            onWelcomeComplete = {
                navController.navigate(Screen.PinLock.route) {
                    popUpTo(Screen.Welcome.route) {
                        inclusive = true
                    }
                }
            },
            onPinVerified = {
                navController.navigate(Screen.Main.route) {
                    popUpTo(Screen.PinLock.route) {
                        inclusive = true
                    }
                }
            }
        )
    }
}
