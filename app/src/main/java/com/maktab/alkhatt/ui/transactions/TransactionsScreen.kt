package com.maktab.alkhatt.ui.transactions

import com.maktab.alkhatt.ui.theme.info
import com.maktab.alkhatt.ui.theme.success
import com.maktab.alkhatt.ui.theme.warning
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
import com.maktab.alkhatt.R
import com.maktab.alkhatt.model.Transaction
import com.maktab.alkhatt.model.TransactionStatus
import com.maktab.alkhatt.ui.theme.MaktabTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(onBack: () -> Unit) {
    val viewModel: TransactionsViewModel = org.koin.androidx.compose.koinViewModel()
    val uiScope = rememberCoroutineScope()

    val transactions by viewModel.transactionsFlow.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("سجل العمليات", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
                }
            },
            actions = {
                IconButton(onClick = { /* show filter */ }) {
                    Icon(Icons.Default.FilterList, contentDescription = "تصفية")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaktabTheme.colorScheme.primary,
                titleContentColor = MaktabTheme.colorScheme.onPrimary
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (transactions.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(1f),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaktabTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "", tint = MaktabTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.size(16.dp))
                        Text("لا توجد عمليات مسجلة", fontSize = 18.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(transactions) { transaction ->
                        TransactionItem(transaction = transaction)
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionItem(transaction: Transaction) {
    val statusColor = when (transaction.status) {
        TransactionStatus.SUCCESS -> MaktabTheme.colorScheme.primary
        TransactionStatus.FAILED -> MaktabTheme.colorScheme.error
        TransactionStatus.UNKNOWN -> MaktabTheme.colorScheme.warning
        TransactionStatus.DEMO -> MaktabTheme.colorScheme.tertiary
    }
    val statusIcon = when (transaction.status) {
        TransactionStatus.SUCCESS -> Icons.Default.CheckCircle
        TransactionStatus.FAILED -> Icons.Default.Close
        TransactionStatus.UNKNOWN -> Icons.Default.Help
        TransactionStatus.DEMO -> Icons.Default.Help
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaktabTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(statusIcon, contentDescription = "", tint = statusColor, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(transaction.status.displayName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = statusColor)
                }
                Text(formatDateTime(transaction.createdAt), fontSize = 12.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.size(8.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("${transaction.company.displayName} - ${transaction.operationType.displayName}", fontSize = 14.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
                Text("${formatCurrency(transaction.amount)} ل.س", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.size(4.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("الرقم: ${transaction.phoneNumber}", fontSize = 12.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
                Text("عمولة: ${formatCurrency(transaction.commissionAmount)}", fontSize = 12.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
            }
            if (transaction.isDemo) {
                Text("عملية تجريبية", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 4.dp))
            }
            if (transaction.ussdCode.isNotBlank()) {
                Text("الكود: ${transaction.ussdCode}", fontSize = 11.sp, color = MaktabTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.padding(top = 4.dp).fillMaxWidth())
            }
        }
    }
}

fun formatCurrency(amount: Long): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(amount)
}

fun formatDateTime(instant: Instant): String {
    val localDateTime = java.time.LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm").format(localDateTime)
}