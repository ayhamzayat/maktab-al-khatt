package com.maktab.alkhatt.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.lazy.gridItems
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maktab.alkhatt.R
import com.maktab.alkhatt.model.Company
import com.maktab.alkhatt.model.OperationType
import com.maktab.alkhatt.ui.navigation.Screen
import com.maktab.alkhatt.ui.theme.MaktabTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigateToSale: (Company, OperationType) -> Unit,
    onNavigateToCustomers: () -> Unit,
    onNavigateToCashbox: () -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToBackup: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val viewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    val cashbox by viewModel.cashboxFlow.observeAsState(initial = null)
    val demoMode by viewModel.demoModeFlow.observeAsState(initial = true)
    val pendingCommission by viewModel.pendingCommissionFlow.observeAsState(initial = 0L)

    val operations = listOf(
        OperationItem("وحدات سيرياتيل", Icons.Default.Dashboard, MaktabTheme.colorScheme.primary) { onNavigateToSale(Company.SYRIATEL, OperationType.UNITS) },
        OperationItem("وحدات MTN", Icons.Default.Dashboard, Color(0xFFFFC107)) { onNavigateToSale(Company.MTN, OperationType.UNITS) },
        OperationItem("كاش سيرياتيل", Icons.Default.AttachMoney, MaktabTheme.colorScheme.primary) { onNavigateToSale(Company.SYRIATEL, OperationType.CASH) },
        OperationItem("كاش MTN", Icons.Default.AttachMoney, Color(0xFFFFC107)) { onNavigateToSale(Company.MTN, OperationType.CASH) },
        OperationItem("فاتورة سيرياتيل", Icons.Default.ReceiptLong, MaktabTheme.colorScheme.primary) { onNavigateToSale(Company.SYRIATEL, OperationType.BILL) },
        OperationItem("فاتورة MTN", Icons.Default.ReceiptLong, Color(0xFFFFC107)) { onNavigateToSale(Company.MTN, OperationType.BILL) },
        OperationItem("إيداع / دفعة للصندوق", Icons.Default.AccountBalanceWallet, MaktabTheme.colorScheme.tertiary) { onNavigateToCashbox() },
        OperationItem("زبائن وديون", Icons.Default.People, MaktabTheme.colorScheme.secondary) { onNavigateToCustomers() },
        OperationItem("سجل العمليات", Icons.Default.ListAlt, MaktabTheme.colorScheme.info.toArgb()) { onNavigateToTransactions() },
        OperationItem("حركة الصندوق", Icons.Default.SwapHoriz, MaktabTheme.colorScheme.tertiary) { onNavigateToCashbox() },
        OperationItem("تقارير", Icons.Default.Storage, MaktabTheme.colorScheme.secondary) { onNavigateToReports() },
        OperationItem("نسخ احتياطي", Icons.Default.Settings, MaktabTheme.colorScheme.tertiary) { onNavigateToBackup() },
        OperationItem("إعدادات", Icons.Default.Settings, MaktabTheme.colorScheme.onSurfaceVariant.toArgb()) { onNavigateToSettings() }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text("مكتب الخط", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaktabTheme.colorScheme.primary,
                    titleContentColor = MaktabTheme.colorScheme.onPrimary
                ),
                actions = {
                    if (demoMode) {
                        androidx.compose.material3.Text(
                            text = "تجريبي",
                            color = MaktabTheme.colorScheme.onPrimary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    InfoCard(
                        title = "رصيد الصندوق",
                        value = "${cashbox?.balance?.let { formatCurrency(it) } ?: "0"} ل.س",
                        icon = Icons.Default.AccountBalanceWallet,
                        color = MaktabTheme.colorScheme.primary
                    )
                    InfoCard(
                        title = "عمولة مستحقة",
                        value = "${formatCurrency(pendingCommission)} ل.س",
                        icon = Icons.Default.AttachMoney,
                        color = MaktabTheme.colorScheme.tertiary
                    )
                }
            }

            spacer(Modifier.size(16.dp))

            Text(
                text = "العمليات",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )

            spacer(Modifier.size(8.dp))

            LazyVerticalGrid(
                cells = GridCells.Fixed(2),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp)
            ) {
                items(operations) { item ->
                    OperationCard(item = item)
                }
            }
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth().weight(1f).height(100.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = "", tint = color, modifier = Modifier.size(28.dp))
            spacer(Modifier.size(8.dp))
            Text(text = title, fontSize = 14.sp, color = color, textAlign = TextAlign.Center)
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun OperationCard(item: OperationItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .fillMaxHeight(0.5f),
        onClick = item.onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = item.color.copy(alpha = 0.08f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = item.icon, contentDescription = "", tint = item.color, modifier = Modifier.size(32.dp))
            spacer(Modifier.size(8.dp))
            Text(
                text = item.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = item.color,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
            )
        }
    }
}

data class OperationItem(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

fun formatCurrency(amount: Long): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(amount)
}