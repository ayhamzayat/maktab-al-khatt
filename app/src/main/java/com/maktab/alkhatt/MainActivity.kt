package com.maktab.alkhatt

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
import android.os.Bundle
import androidx.navigation.compose.rememberNavController
import com.maktab.alkhatt.ui.theme.MaktabTheme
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
                val welcomeComplete by mainViewModel.welcomeCompletedFlow.collectAsState(initial = false)
                val demoMode by mainViewModel.demoModeFlow.collectAsState(initial = true)
                val pinEnabled by pinLockViewModel.pinEnabled.collectAsState(initial = false)
                val pinVerified by pinLockViewModel.pinVerified.collectAsState(initial = false)
                val requiresPinEntry by pinLockViewModel.requiresPinEntry.collectAsState(initial = false)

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