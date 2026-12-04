package com.maktab.alkhatt.ui.sale

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maktab.alkhatt.R
import com.maktab.alkhatt.model.Company
import com.maktab.alkhatt.model.OperationType
import com.maktab.alkhatt.model.PaymentMethod
import com.maktab.alkhatt.ui.theme.MaktabTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleScreen(
    company: Company,
    type: OperationType,
    onBack: () -> Unit
) {
    val viewModel: SaleViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    val denominations by viewModel.denominations.observeAsState(initial = emptyList())
    val accounts by viewModel.accounts.observeAsState(initial = emptyList())
    val validationError by viewModel.validationError.observeAsState(initial = null)
    val isProcessing by viewModel.isProcessing.observeAsState(initial = false)
    val result by viewModel.result.observeAsState(initial = null)

    var phoneNumber by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedDenominationId by remember { mutableStateOf(0L) }
    var selectedAccountId by remember { mutableStateOf(0L) }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.loadInitialData()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        androidx.compose.material3.TopAppBar(
            title = { Text("${company.name} - ${type.name}", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
                }
            },
            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                containerColor = when (company) {
                    Company.SYRIATEL -> MaktabTheme.colorScheme.primary
                    Company.MTN -> Color(0xFFFFC107)
                },
                titleContentColor = when (company) {
                    Company.SYRIATEL -> MaktabTheme.colorScheme.onPrimary
                    Company.MTN -> Color.Black
                }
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
                    containerColor = MaktabTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("رقم الهاتف", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    spacer(Modifier.size(8.dp))
                    TextField(
                        value = phoneNumber,
                        onValueChange = { newValue ->
                            val filtered = newValue.filter { it.isDigit() }.take(10)
                            phoneNumber = filtered
                            viewModel.setPhoneNumber(filtered)
                        },
                        label = { Text("09XXXXXXXX") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "") },
                        isError = validationError != null,
                        supportingText = { if (validationError != null) Text(validationError!!) }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaktabTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("المبلغ / الفئة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        if (denominations.isNotEmpty()) {
                            Text("اختر فئة", fontSize = 14.sp, color = MaktabTheme.colorScheme.primary)
                        }
                    }
                    spacer(Modifier.size(8.dp))
                    TextField(
                        value = amount,
                        onValueChange = { newValue ->
                            val filtered = newValue.filter { it.isDigit() }
                            amount = filtered
                            viewModel.setAmount(filtered.toLongOrNull() ?: 0L)
                        },
                        label = { Text("مبلغ بالرقم أو اختر فئة بالأسفل") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (denominations.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaktabTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("الفئات المتاحة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        spacer(Modifier.size(8.dp))
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) {
                            items(denominations) { denom ->
                                DenominationChip(
                                    denomination = denom,
                                    selected = selectedDenominationId == denom.id,
                                    onClick = {
                                        selectedDenominationId = denom.id
                                        viewModel.setDenomination(denom)
                                        amount = denom.salePrice.toString()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaktabTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("الزبون", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    spacer(Modifier.size(8.dp))
                    androidx.compose.material3.DropdownMenu(
                        expanded = selectedAccountId > 0,
                        onDismissRequest = { },
                        // Simplified - would use a proper dropdown in real implementation
                    ) {
                        // Dropdown items would go here
                    }
                    androidx.compose.material3.MenuAnchor { anchor ->
                        androidx.compose.material3.Text(
                            text = accounts.firstOrNull { it.id == selectedAccountId }?.name ?: "اختر الزبون",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .height(56.dp)
                                .background(MaktabTheme.colorScheme.surface)
                                .clickable {
                                    // Show dropdown
                                }
                                .wrapContentSize(Alignment.CenterStart),
                            style = androidx.compose.material3.Typography.bodyLarge
                        )
                    }
                    // Simplified account selection
                    androidx.compose.foundation.lazy.LazyColumn {
                        items(accounts) { account ->
                            androidx.compose.material3.ListItem(
                                headlineContent = { Text(account.name) },
                                supportingContent = { Text(account.phone) },
                                leadingContent = { Icon(Icons.Default.Person, contentDescription = "") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (selectedAccountId == account.id) MaktabTheme.colorScheme.primaryContainer else MaktabTheme.colorScheme.surface)
                                    .fillMaxWidth(),
                                onClick = {
                                    selectedAccountId = account.id
                                    viewModel.setAccount(account.id)
                                }
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaktabTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("طريقة الدفع", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    spacer(Modifier.size(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PaymentMethodChip(
                            method = PaymentMethod.CASH,
                            selected = paymentMethod == PaymentMethod.CASH,
                            onClick = { paymentMethod = PaymentMethod.CASH; viewModel.setPaymentMethod(PaymentMethod.CASH) }
                        )
                        PaymentMethodChip(
                            method = PaymentMethod.DEBT,
                            selected = paymentMethod == PaymentMethod.DEBT,
                            onClick = { paymentMethod = PaymentMethod.DEBT; viewModel.setPaymentMethod(PaymentMethod.DEBT) }
                        )
                    }
                }
            }

            if (viewModel.canProceed()) {
                Button(
                    onClick = { viewModel.executeSale() },
                    enabled = !isProcessing,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (company) {
                            Company.SYRIATEL -> MaktabTheme.colorScheme.primary
                            Company.MTN -> Color(0xFFFFC107)
                        },
                        contentColor = when (company) {
                            Company.SYRIATEL -> MaktabTheme.colorScheme.onPrimary
                            Company.MTN -> Color.Black
                        }
                    )
                ) {
                    if (isProcessing) {
                        androidx.compose.material.icons.filled.ProgressIndicator.Default
                    } else {
                        Text("تأكيد وتنفيذ", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Button(
                    onClick = { },
                    enabled = false,
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("أكمل البيانات المطلوبة", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            result?.let { res ->
                when (res) {
                    is SaleViewModel.SaleResult.Success -> {
                        ConfirmationDialog(
                            transaction = res.transaction,
                            onDismiss = { viewModel.reset() },
                            onExecuteUssd = { viewModel.executeUssd(res.transaction.id) },
                            onUpdateStatus = { status, response -> viewModel.updateTransactionStatus(res.transaction.id, status, response) }
                        )
                    }
                    is SaleViewModel.SaleResult.Error -> {
                        ErrorDialog(message = res.message, onDismiss = { viewModel.reset() })
                    }
                }
            }
        }
    }
}

@Composable
fun DenominationChip(
    denomination: com.maktab.alkhatt.model.Denomination,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.width(100.dp).height(80.dp),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (selected) MaktabTheme.colorScheme.primaryContainer else MaktabTheme.colorScheme.surface
        ),
        border = if (selected) androidx.compose.ui.graphics.Stroke(2.dp, MaktabTheme.colorScheme.primary) else null
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${formatCurrency(denomination.value)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaktabTheme.colorScheme.primary else MaktabTheme.colorScheme.onSurface
            )
            Text(
                text = "${formatCurrency(denomination.salePrice)} ل.س",
                fontSize = 12.sp,
                color = if (selected) MaktabTheme.colorScheme.onPrimaryContainer else MaktabTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PaymentMethodChip(
    method: PaymentMethod,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().weight(1f).height(56.dp),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (selected) MaktabTheme.colorScheme.primaryContainer else MaktabTheme.colorScheme.surface
        ),
        border = if (selected) androidx.compose.ui.graphics.Stroke(2.dp, MaktabTheme.colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(method.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (selected) MaktabTheme.colorScheme.primary else MaktabTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun ConfirmationDialog(
    transaction: com.maktab.alkhatt.model.Transaction,
    onDismiss: () -> Unit,
    onExecuteUssd: () -> Unit,
    onUpdateStatus: (com.maktab.alkhatt.model.TransactionStatus, String) -> Unit
) {
    val commissionRate = 2.0 // Would come from settings

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تأكيد العملية", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ConfirmationRow("الرقم", transaction.phoneNumber)
                ConfirmationRow("الشركة", transaction.company.name)
                ConfirmationRow("النوع", transaction.operationType.name)
                ConfirmationRow("المبلغ", "${formatCurrency(transaction.amount)} ل.س")
                ConfirmationRow("العمولة", "${formatCurrency(transaction.commissionAmount)} ل.س (${commissionRate}%)")
                ConfirmationRow("الزبون", "زبون") // Would get from account
                ConfirmationRow("الدفع", transaction.paymentMethod.name)
            }
        },
        confirmButton = {
            Button(
                onClick = { onExecuteUssd() },
                colors = ButtonDefaults.buttonColors(containerColor = MaktabTheme.colorScheme.primary)
            ) {
                Text("تنفيذ", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun ConfirmationRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ErrorDialog(message: String, onDismiss: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("خطأ", fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.error) },
        text = { Text(message, modifier = Modifier.padding(16.dp).width(300.dp)) },
        confirmButton = {
            Button(onClick = onDismiss) { Text("موافق") }
        }
    )
}

@Composable
fun UssdExecutionDialog(
    ussdCode: String,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    onFailed: () -> Unit,
    onUnknown: () -> Unit
) {
    var status by remember { mutableStateOf<String>("جاري التنفيذ...") }
    var showButtons by remember { mutableStateOf(false) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تنفيذ USSD", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("كود العملية:", fontSize = 14.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
                androidx.compose.material3.Text(
                    text = ussdCode,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .background(MaktabTheme.colorScheme.surfaceVariant)
                )
                Text(status, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.primary)
                if (showButtons) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(onClick = { onSuccess(); showButtons = false }, modifier = Modifier.weight(1f)) { Text("ناجحة") }
                        Button(onClick = { onFailed(); showButtons = false }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaktabTheme.colorScheme.error)) { Text("فاشلة") }
                        Button(onClick = { onUnknown(); showButtons = false }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaktabTheme.colorScheme.warning)) { Text("غير معروفة") }
                    }
                }
            }
        },
        confirmButton = {
            if (!showButtons) {
                Button(onClick = { showButtons = true }) { Text("عرض خيارات النتيجة") }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}

fun formatCurrency(amount: Long): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(amount)
}