package com.maktab.alkhatt.ui.customers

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
import com.maktab.alkhatt.model.Account
import com.maktab.alkhatt.model.PartyRole
import com.maktab.alkhatt.ui.theme.MaktabTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen(onBack: () -> Unit) {
    val viewModel: CustomersViewModel = org.koin.androidx.compose.koinViewModel()
    val uiScope = rememberCoroutineScope()

    val customers by viewModel.customersFlow.collectAsState(initial = emptyList())
    val generalCustomer by viewModel.generalCustomerFlow.collectAsState(initial = null)

    var searchQuery by remember { mutableStateOf("") }
    var showingAddCustomer by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<Account?>(null) }
    var receivingFrom by remember { mutableStateOf<Account?>(null) }
    var payingTo by remember { mutableStateOf<Account?>(null) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("الزبائن والديون", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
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
                    containerColor = MaktabTheme.colorScheme.surfaceVariant
                )
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it; viewModel.setSearchQuery(it) },
                    label = { Text("بحث بالاسم أو الهاتف...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    singleLine = true
                )
            }

            if (customers.isEmpty() && searchQuery.isBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaktabTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "", tint = MaktabTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.size(16.dp))
                        Text("لا يوجد زبائن", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.onSurfaceVariant)
                        Text("اضغط \"+\" لإضافة زبون جديد", fontSize = 14.sp, color = MaktabTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    generalCustomer?.let { generalCustomer ->
                        item {
                            CustomerItem(
                                account = generalCustomer,
                                isGeneral = true,
                                onClick = { editingCustomer = generalCustomer },
                                onReceivePayment = { },
                                onPay = { }
                            )
                        }
                    }
                    items(customers) { customer ->
                        CustomerItem(
                            account = customer,
                            isGeneral = false,
                            onClick = { editingCustomer = customer },
                            onReceivePayment = { receivingFrom = customer },
                            onPay = { payingTo = customer }
                        )
                    }
                }
            }
        }
    }

    FloatingActionButton(
        onClick = { showingAddCustomer = true },
        modifier = Modifier.padding(16.dp),
        containerColor = MaktabTheme.colorScheme.primary
    ) {
        Icon(Icons.Default.Add, contentDescription = "إضافة", tint = MaktabTheme.colorScheme.onPrimary)
    }

    receivingFrom?.let { customer ->
        com.maktab.alkhatt.ui.cashbox.DepositPaymentDialog(
            title = "قبض من ${customer.name}",
            isDeposit = true,
            partyRole = customer.partyRole,
            onDismiss = { receivingFrom = null },
            onSave = { amount, note ->
                uiScope.launch { viewModel.receivePayment(customer.id, amount, note) }
                receivingFrom = null
            }
        )
    }

    payingTo?.let { customer ->
        com.maktab.alkhatt.ui.cashbox.DepositPaymentDialog(
            title = "دفع لـ ${customer.name}",
            isDeposit = false,
            partyRole = customer.partyRole,
            onDismiss = { payingTo = null },
            onSave = { amount, note ->
                uiScope.launch { viewModel.payCustomer(customer.id, amount, note) }
                payingTo = null
            }
        )
    }

    if (showingAddCustomer) {
        AddCustomerDialog(
            onDismiss = { showingAddCustomer = false },
            onSave = { name, phone, whatsapp, note, openingBalance, debtLimit ->
                uiScope.launch { viewModel.addCustomer(name, phone, whatsapp, note, openingBalance, debtLimit) }
                showingAddCustomer = false
            }
        )
    }

    editingCustomer?.let { customer ->
        EditCustomerDialog(
            customer = customer,
            onDismiss = { editingCustomer = null },
            onSave = { updated ->
                uiScope.launch { viewModel.updateCustomer(updated) }
                editingCustomer = null
            },
            onDelete = {
                uiScope.launch { viewModel.deleteCustomer(customer.id) }
                editingCustomer = null
            }
        )
    }
}

@Composable
fun CustomerItem(
    account: Account,
    isGeneral: Boolean,
    onClick: () -> Unit,
    onReceivePayment: () -> Unit,
    onPay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp)
            .height(80.dp),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isGeneral) MaktabTheme.colorScheme.primaryContainer else MaktabTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = account.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGeneral) MaktabTheme.colorScheme.onPrimaryContainer else MaktabTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${formatCurrency(account.currentBalance)} ل.س",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (account.currentBalance >= 0) MaktabTheme.colorScheme.primary else MaktabTheme.colorScheme.error
                    )
                }
                Text(
                    text = "الهاتف: ${account.phone.ifBlank { "غير محدد" }} | حد الدين: ${formatCurrency(account.debtLimit)}",
                    fontSize = 12.sp,
                    color = if (isGeneral) MaktabTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f) else MaktabTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!isGeneral) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(onClick = onReceivePayment, modifier = Modifier.width(80.dp).height(32.dp)) {
                        Text("قبض", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onPay, modifier = Modifier.width(80.dp).height(32.dp)) {
                        Text("دفع", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AddCustomerDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Long, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var openingBalance by remember { mutableStateOf("") }
    var debtLimit by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة زبون جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TextField(value = name, onValueChange = { name = it }, label = { Text("الاسم *") }, singleLine = true)
                TextField(value = phone, onValueChange = { phone = it.filter { it.isDigit() }.take(10) }, label = { Text("الهاتف") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone))
                TextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("واتساب") }, singleLine = true)
                TextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظة") }, singleLine = true)
                TextField(value = openingBalance, onValueChange = { openingBalance = it.filter { it.isDigit() } }, label = { Text("رصيد افتتاحي") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                TextField(value = debtLimit, onValueChange = { debtLimit = it.filter { it.isDigit() } }, label = { Text("حد الدين") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, phone, whatsapp, note, openingBalance.toLongOrNull() ?: 0, debtLimit.toLongOrNull() ?: 0) }) { Text("حفظ") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun EditCustomerDialog(
    customer: Account,
    onDismiss: () -> Unit,
    onSave: (Account) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember { mutableStateOf(customer.name) }
    var phone by remember { mutableStateOf(customer.phone) }
    var whatsapp by remember { mutableStateOf(customer.whatsapp) }
    var note by remember { mutableStateOf(customer.note) }
    var openingBalance by remember { mutableStateOf(customer.openingBalance.toString()) }
    var debtLimit by remember { mutableStateOf(customer.debtLimit.toString()) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل الزبون", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TextField(value = name, onValueChange = { name = it }, label = { Text("الاسم *") }, singleLine = true)
                TextField(value = phone, onValueChange = { phone = it.filter { it.isDigit() }.take(10) }, label = { Text("الهاتف") }, singleLine = true)
                TextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("واتساب") }, singleLine = true)
                TextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظة") }, singleLine = true)
                TextField(value = openingBalance, onValueChange = { openingBalance = it.filter { it.isDigit() } }, label = { Text("رصيد افتتاحي") }, singleLine = true)
                TextField(value = debtLimit, onValueChange = { debtLimit = it.filter { it.isDigit() } }, label = { Text("حد الدين") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(customer.copy(name = name, phone = phone, whatsapp = whatsapp, note = note, openingBalance = openingBalance.toLongOrNull() ?: 0, debtLimit = debtLimit.toLongOrNull() ?: 0)) }) { Text("حفظ") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun ReceivePaymentDialog(
    customer: Account,
    onDismiss: () -> Unit,
    onSave: (Long, String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("قبض من ${customer.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("الرصيد الحالي: ${formatCurrency(customer.currentBalance)} ل.س", fontSize = 14.sp)
                TextField(value = amount, onValueChange = { amount = it.filter { it.isDigit() } }, label = { Text("المبلغ *") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                TextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظة") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(amount.toLongOrNull() ?: 0, note) }) { Text("قبض") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun PayDialog(
    customer: Account,
    onDismiss: () -> Unit,
    onSave: (Long, String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("دفع لـ ${customer.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.padding(16.dp).width(300.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("الرصيد الحالي: ${formatCurrency(customer.currentBalance)} ل.س", fontSize = 14.sp)
                TextField(value = amount, onValueChange = { amount = it.filter { it.isDigit() } }, label = { Text("المبلغ *") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                TextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظة") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(amount.toLongOrNull() ?: 0, note) }, colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.error)) { Text("دفع") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

fun formatCurrency(amount: Long): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(amount)
}

private fun String.ifBlank(default: String): String = if (isBlank()) default else this