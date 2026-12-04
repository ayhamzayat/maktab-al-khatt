package com.maktab.alkhatt.ui.cashbox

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
import com.maktab.alkhatt.model.Movement
import com.maktab.alkhatt.model.MovementType
import com.maktab.alkhatt.model.PartyRole
import com.maktab.alkhatt.ui.theme.MaktabTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashboxScreen(onBack: () -> Unit) {
    val viewModel: CashboxViewModel = org.koin.androidx.compose.koinViewModel()
    val uiScope = rememberCoroutineScope()

    val cashbox by viewModel.cashboxFlow.collectAsState(initial = null)
    val movements by viewModel.movementsFlow.collectAsState(initial = emptyList())
    val selectedDate by viewModel.selectedDate.collectAsState(initial = Instant.now())

    var showingDeposit by remember { mutableStateOf(false) }
    var showingPayment by remember { mutableStateOf(false) }
    var depositType by remember { mutableStateOf(PartyRole.CASHBOX) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("حركة الصندوق", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                androidx.compose.material3.IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
                }
            },
            actions = {
                androidx.compose.material3.IconButton(onClick = { /* show date picker */ }) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "تاريخ")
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaktabTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("رصيد الصندوق الحالي", fontSize = 16.sp, color = MaktabTheme.colorScheme.onPrimaryContainer)
                        Text("${formatCurrency(cashbox?.balance ?: 0)} ل.س", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.onPrimaryContainer)
                    }
                    Text("التاريخ: ${formatDate(selectedDate)}", fontSize = 14.sp, color = MaktabTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { showingDeposit = true; depositType = PartyRole.CASHBOX },
                    modifier = Modifier.fillMaxWidth().weight(1f).height(48.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaktabTheme.colorScheme.primary)
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "", tint = MaktabTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("قبض", fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.onPrimary)
                    }
                }
                Button(
                    onClick = { showingPayment = true; depositType = PartyRole.CASHBOX },
                    modifier = Modifier.fillMaxWidth().weight(1f).height(48.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaktabTheme.colorScheme.error)
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "", tint = MaktabTheme.colorScheme.onError, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("دفع", fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.onError)
                    }
                }
            }

            if (movements.isEmpty()) {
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
                        Icon(Icons.Default.AttachMoney, contentDescription = "", tint = MaktabTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.size(16.dp))
                        Text("لا توجد حركات في هذا اليوم", fontSize = 16.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(movements) { movement ->
                        MovementItem(movement = movement)
                    }
                }
            }
        }
    }

    if (showingDeposit) {
        DepositPaymentDialog(
            title = "إيداع / قبض",
            isDeposit = true,
            partyRole = depositType,
            onDismiss = { showingDeposit = false },
            onSave = { amount, note ->
                uiScope.launch { viewModel.addDeposit(depositType, 0, amount, note, true) }
                showingDeposit = false
            }
        )
    }

    if (showingPayment) {
        DepositPaymentDialog(
            title = "دفع / صرف",
            isDeposit = false,
            partyRole = depositType,
            onDismiss = { showingPayment = false },
            onSave = { amount, note ->
                uiScope.launch { viewModel.addPayment(depositType, 0, amount, note, true) }
                showingPayment = false
            }
        )
    }
}

@Composable
fun MovementItem(movement: Movement) {
    val isIncome = movement.movementType in setOf(MovementType.RECEIPT, MovementType.SALE_CASH)
    val color = if (isIncome) MaktabTheme.colorScheme.primary else MaktabTheme.colorScheme.error
    val icon = if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaktabTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = "", tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(movement.note, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(movement.movementType.name, fontSize = 12.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${if (isIncome) "+" else "-"} ${formatCurrency(movement.amount)} ل.س",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(formatTime(movement.createdAt), fontSize = 10.sp, color = MaktabTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun DepositPaymentDialog(
    title: String,
    isDeposit: Boolean,
    partyRole: PartyRole,
    onDismiss: () -> Unit,
    onSave: (Long, String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TextField(value = amount, onValueChange = { amount = it.filter { it.isDigit() } }, label = { Text("المبلغ *") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                TextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظة") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(amount.toLongOrNull() ?: 0, note) }) { Text(if (isDeposit) "قبض" else "دفع") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

fun formatCurrency(amount: Long): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(amount)
}

fun formatDate(instant: Instant): String {
    val localDate = LocalDate.ofInstant(instant, ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("yyyy/MM/dd").format(localDate)
}

fun formatTime(instant: Instant): String {
    val localDateTime = java.time.LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("HH:mm").format(localDateTime)
}