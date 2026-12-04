package com.maktab.alkhatt.ui.pin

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
import com.maktab.alkhatt.R
import com.maktab.alkhatt.ui.theme.MaktabTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinLockScreen(onVerified: () -> Unit) {
    var pinDigits by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val viewModel: PinLockViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    val pinEnabled by viewModel.pinEnabled.observeAsState(initial = false)
    val pinVerified by viewModel.pinVerified.observeAsState(initial = false)
    val vmError by viewModel.error.observeAsState(initial = null)

    androidx.compose.runtime.LaunchedEffect(vmError) {
        if (vmError != null) {
            error = vmError
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.size(32.dp))

        Icon(
            imageVector = androidx.compose.material.icons.filled.Lock.Default,
            contentDescription = "قفل",
            tint = MaktabTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )

        Spacer(Modifier.size(16.dp))

        Text(
            text = "مكتب الخط",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaktabTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.size(8.dp))

        Text(
            text = "أدخل رمز PIN للوصول",
            fontSize = 16.sp,
            color = MaktabTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.size(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            (1..4).forEach { index ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .weight(1f),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = if (pinDigits.length >= index)
                            MaktabTheme.colorScheme.primaryContainer
                            else MaktabTheme.colorScheme.surfaceVariant
                    )
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (pinDigits.length >= index) {
                            Text("●", fontSize = 24.sp, color = MaktabTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.size(24.dp))

        error?.let {
            Text(text = it, fontSize = 14.sp, color = MaktabTheme.colorScheme.error, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.size(24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            (1..9).forEach { num ->
                Button(
                    onClick = {
                        if (pinDigits.length < 4) {
                            pinDigits += num.toString()
                            error = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth().weight(1f).height(64.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaktabTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(text = num.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.size(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Button(
                onClick = {
                    if (pinDigits.isNotEmpty()) {
                        pinDigits = pinDigits.dropLast(1)
                    }
                },
                modifier = Modifier.fillMaxWidth().weight(1f).height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaktabTheme.colorScheme.surfaceVariant
                )
            ) {
                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaktabTheme.colorScheme.onSurfaceVariant)
            }

            Button(
                onClick = {
                    if (pinDigits.length < 4) {
                        pinDigits += "0"
                        error = null
                    }
                },
                modifier = Modifier.fillMaxWidth().weight(1f).height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaktabTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(text = "0", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    if (pinDigits.length == 4) {
                        viewModel.verifyPin(pinDigits)
                        if (!vmError?.contains("غير صحيح") == true) {
                            pinDigits = ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().weight(1f).height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaktabTheme.colorScheme.primary,
                    contentColor = MaktabTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = "دخول", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.size(24.dp))

        Text(
            text = "نسيت الرمز؟ امسح بيانات التطبيق من إعدادات النظام",
            fontSize = 12.sp,
            color = MaktabTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(24.dp)
        )
    }

    androidx.compose.runtime.LaunchedEffect(pinVerified) {
        if (pinVerified) {
            onVerified()
        }
    }
}