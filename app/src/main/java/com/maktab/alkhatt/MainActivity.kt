package com.maktab.alkhatt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.maktab.alkhatt.ui.main.MainViewModel
import com.maktab.alkhatt.ui.navigation.AppNavHost
import com.maktab.alkhatt.ui.navigation.Screen
import com.maktab.alkhatt.ui.pin.PinLockViewModel
import com.maktab.alkhatt.utils.PinSecurity
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModel()
    private val pinLockViewModel: PinLockViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaktabTheme {
                val navController = rememberNavController()
                val welcomeComplete by mainViewModel.welcomeCompleted.observeAsState(initial = false)
                val demoMode by mainViewModel.demoModeFlow.observeAsState(initial = true)
                val pinEnabled by pinLockViewModel.pinEnabled.observeAsState(initial = false)
                val pinVerified by pinLockViewModel.pinVerified.observeAsState(initial = false)
                val requiresPinEntry by pinLockViewModel.requiresPinEntry.observeAsState(initial = false)

                AppNavHost(
                    navController = navController,
                    startDestination = if (!welcomeComplete) Screen.Welcome.route
                    else if (pinEnabled && !pinVerified && requiresPinEntry) Screen.PinLock.route
                    else Screen.Main.route
                )
            }
        }

        lifecycleScope.launch {
            pinLockViewModel.onAppResume()
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            pinLockViewModel.onAppResume()
        }
    }
}