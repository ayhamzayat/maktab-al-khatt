package com.maktab.alkhatt.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.maktab.alkhatt.ui.theme.MaktabTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val viewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    val demoMode by viewModel.demoMode.observeAsState(initial = true)
    val commissionRate by viewModel.commissionRate.observeAsState(initial = 2.0)
    val commissionNumber by viewModel.commissionNumber.observeAsState(initial = "")
    val syriatelSimSlot by viewModel.syriatelSimSlot.observeAsState(initial = 0)
    val mtnSimSlot by viewModel.mtnSimSlot.observeAsState(initial = 1)
    val executionMode by viewModel.executionMode.observeAsState(initial = "direct")
    val pinEnabled by viewModel.pinEnabled.observeAsState(initial = false)
    val defaultDebtLimit by viewModel.defaultDebtLimit.observeAsState(initial = 0L)
    val usdRate by viewModel.usdRate.observeAsState(initial = 0.0)
    val tryRate by viewModel.tryRate.observeAsState(initial = 0.0)

    var commissionRateText by remember { mutableStateOf(commissionRate.toString()) }
    var commissionNumberText by remember { mutableStateOf(commissionNumber) }
    var defaultDebtLimitText by remember { mutableStateOf(defaultDebtLimit.toString()) }
    var usdRateText by remember { mutableStateOf(usdRate.toString()) }
    var tryRateText by remember { mutableStateOf(tryRate.toString()) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.loadUssdTemplates()
        viewModel.loadDenominations()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("الإعدادات", fontWeight = FontWeight.Bold) },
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

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSection(title = "الوضع العام") {
                    SettingRow(
                        title = "الوضع التجريبي",
                        subtitle = "عرض أكواد العمليات دون تنفيذها",
                        trailing = {
                            Switch(
                                checked = demoMode,
                                onCheckedChange = { viewModel.setDemoMode(it) },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    checkedThumbColor = MaktabTheme.colorScheme.primary,
                                    checkedTrackColor = MaktabTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    )
                }
            }

            item {
                SettingsSection(title = "العمولة") {
                    SettingRow(
                        title = "نسبة العمولة (%)",
                        subtitle = "نسبة العمولة من كل عملية ناجحة",
                        trailing = {
                            TextField(
                                value = commissionRateText,
                                onValueChange = { commissionRateText = it.filter { it.isDigit() || it == '.' }.take(5) },
                                modifier = Modifier.width(100.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                            )
                        },
                        onClick = { viewModel.setCommissionRate(commissionRateText.toDoubleOrNull() ?: 2.0) }
                    )
                    SettingRow(
                        title = "رقم استلام العمولة",
                        subtitle = "رقم الهاتف لاستلام العمولة (09XXXXXXXX)",
                        trailing = {
                            TextField(
                                value = commissionNumberText,
                                onValueChange = { commissionNumberText = it.filter { it.isDigit() }.take(10) },
                                modifier = Modifier.width(200.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone)
                            )
                        },
                        onClick = { viewModel.setCommissionNumber(commissionNumberText) }
                    )
                }
            }

            item {
                SettingsSection(title = "الشرائح وطريقة التنفيذ") {
                    SettingRow(
                        title = "شريحة سيرياتيل",
                        subtitle = "فتحة الشريحة: ${syriatelSimSlot + 1}",
                        trailing = {
                            SimSlotSelector(
                                selectedSlot = syriatelSimSlot,
                                onSlotChange = { viewModel.setSyriatelSimSlot(it) }
                            )
                        }
                    )
                    SettingRow(
                        title = "شريحة MTN",
                        subtitle = "فتحة الشريحة: ${mtnSimSlot + 1}",
                        trailing = {
                            SimSlotSelector(
                                selectedSlot = mtnSimSlot,
                                onSlotChange = { viewModel.setMtnSimSlot(it) }
                            )
                        }
                    )
                    SettingRow(
                        title = "طريقة التنفيذ",
                        subtitle = if (executionMode == "direct") "تنفيذ مباشر (USSD)" else "فتح قائمة الاتصال",
                        trailing = {
                            androidx.compose.material3.MenuAnchor { anchor ->
                                androidx.compose.material3.Text(
                                    text = if (executionMode == "direct") "تنفيذ مباشر" else "فتح قائمة الاتصال",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                        .height(48.dp)
                                        .background(MaktabTheme.colorScheme.surface)
                                        .clickable { /* show menu */ }
                                        .wrapContentSize(Alignment.CenterStart)
                                )
                            }
                        }
                    )
                }
            }

            item {
                SettingsSection(title = "قوالب أكواد USSD") {
                    UssdTemplatesSection(viewModel = viewModel)
                }
            }

            item {
                SettingsSection(title = "الفئات والأسعار") {
                    DenominationsSection(viewModel = viewModel)
                }
            }

            item {
                SettingsSection(title = "أسعار الصرف (للحساب والعرض فقط)") {
                    SettingRow(
                        title = "دولار أمريكي / ليرة سورية",
                        trailing = {
                            TextField(
                                value = usdRateText,
                                onValueChange = { usdRateText = it.filter { it.isDigit() || it == '.' }.take(10) },
                                modifier = Modifier.width(150.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                            )
                        },
                        onClick = { viewModel.setUsdRate(usdRateText.toDoubleOrNull() ?: 0.0) }
                    )
                    SettingRow(
                        title = "ليرة تركية / ليرة سورية",
                        trailing = {
                            TextField(
                                value = tryRateText,
                                onValueChange = { tryRateText = it.filter { it.isDigit() || it == '.' }.take(10) },
                                modifier = Modifier.width(150.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                            )
                        },
                        onClick = { viewModel.setTryRate(tryRateText.toDoubleOrNull() ?: 0.0) }
                    )
                }
            }

            item {
                SettingsSection(title = "الديون") {
                    SettingRow(
                        title = "حد الدين الافتراضي",
                        subtitle = "الحد الأقصى للديون للزبائن الجدد",
                        trailing = {
                            TextField(
                                value = defaultDebtLimitText,
                                onValueChange = { defaultDebtLimitText = it.filter { it.isDigit() }.take(10) },
                                modifier = Modifier.width(150.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                            )
                        },
                        onClick = { viewModel.setDefaultDebtLimit(defaultDebtLimitText.toLongOrNull() ?: 0) }
                    )
                }
            }

            item {
                SettingsSection(title = "قفل التطبيق") {
                    SettingRow(
                        title = "تفعيل قفل PIN",
                        subtitle = "حماية التطبيق برمز 4 خانات",
                        trailing = {
                            Switch(
                                checked = pinEnabled,
                                onCheckedChange = { viewModel.setPinEnabled(it) },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    checkedThumbColor = MaktabTheme.colorScheme.primary,
                                    checkedTrackColor = MaktabTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    )
                    if (pinEnabled) {
                        SettingRow(
                            title = "تغيير رمز PIN",
                            subtitle = "تعديل رمز القفل الحالي",
                            trailing = { Icon(Icons.Default.Edit, contentDescription = "") },
                            onClick = { /* show change pin dialog */ }
                        )
                        SettingRow(
                            title = "إزالة القفل",
                            subtitle = "إيقاف حماية PIN",
                            trailing = { Icon(Icons.Default.Delete, contentDescription = "", tint = MaktabTheme.colorScheme.error) },
                            onClick = { viewModel.setPinEnabled(false) }
                        )
                    }
                }
            }

            item {
                SettingsSection(title = "عن التطبيق") {
                    SettingRow(
                        title = "الإصدار",
                        subtitle = "1.0.0",
                        trailing = { Icon(Icons.Default.Info, contentDescription = "") }
                    )
                    SettingRow(
                        title = "شروط الاستخدام",
                        subtitle = "عرض شروط استخدام التطبيق",
                        trailing = { Icon(Icons.Default.Info, contentDescription = "") },
                        onClick = { /* show terms */ }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaktabTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.primary)
            spacer(Modifier.size(12.dp))
            content()
        }
    }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String = "",
    trailing: @Composable () -> Unit = {},
    onClick: (() -> Unit)? = null
) {
    val modifier = if (onClick != null) Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)
        .clickable { onClick() }
        .background(MaktabTheme.colorScheme.surface)
    else Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontSize = 16.sp)
            if (subtitle.isNotBlank()) {
                Text(subtitle, fontSize = 12.sp, color = MaktabTheme.colorScheme.onSurfaceVariant)
            }
        }
        trailing()
    }
}

@Composable
fun SimSlotSelector(selectedSlot: Int, onSlotChange: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        (0..3).forEach { slot ->
            Button(
                onClick = { onSlotChange(slot) },
                modifier = Modifier.width(40.dp).height(32.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (selectedSlot == slot) MaktabTheme.colorScheme.primary else MaktabTheme.colorScheme.surface,
                    contentColor = if (selectedSlot == slot) MaktabTheme.colorScheme.onPrimary else MaktabTheme.colorScheme.onSurface
                )
            ) {
                Text("${slot + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun UssdTemplatesSection(viewModel: SettingsViewModel) {
    val templates by viewModel.ussdTemplates.observeAsState(initial = emptyMap())

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        templates.entries.forEach { entry ->
            val parts = entry.key.split("_")
            if (parts.size == 2) {
                val company = parts[0]
                val type = parts[1]
                UssdTemplateRow(
                    label = "$company - $type",
                    template = entry.value,
                    onSave = { newTemplate ->
                        val c = Company.valueOf(company)
                        val t = OperationType.valueOf(type)
                        viewModel.setUssdTemplate(c, t, newTemplate)
                    }
                )
            }
        }
    }
}

@Composable
fun UssdTemplateRow(label: String, template: String, onSave: (String) -> Unit) {
    var editTemplate by remember { mutableStateOf(template) }
    var editing by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaktabTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (!editing) {
                    Button(onClick = { editing = true }, modifier = Modifier.width(80.dp)) { Text("تعديل") }
                }
            }
            if (editing) {
                TextField(
                    value = editTemplate,
                    onValueChange = { editTemplate = it },
                    label = { Text("قالب USSD (استخدم %NUMBER و %AMOUNT)") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    singleLine = true
                )
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    OutlinedButton(onClick = { editing = false }) { Text("إلغاء") }
                    Button(onClick = { onSave(editTemplate); editing = false }) { Text("حفظ") }
                }
            } else {
                Text(template, fontSize = 12.sp, color = MaktabTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun DenominationsSection(viewModel: SettingsViewModel) {
    val denominations by viewModel.denominations.observeAsState(initial = emptyMap())

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        denominations.entries.forEach { entry ->
            val parts = entry.key.split("_")
            if (parts.size == 2) {
                val company = parts[0]
                val type = parts[1]
                DenominationGroup(
                    label = "$company - $type",
                    denominations = entry.value,
                    onSave = { value, salePrice, cost, active ->
                        val c = Company.valueOf(company)
                        val t = OperationType.valueOf(type)
                        viewModel.setDenomination(c, t, value, salePrice, cost, active)
                    },
                    onDelete = { value ->
                        val c = Company.valueOf(company)
                        val t = OperationType.valueOf(type)
                        viewModel.removeDenomination(c, t, value)
                    }
                )
            }
        }
        Button(onClick = { /* add new denomination */ }) {
            Text("إضافة فئة جديدة", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DenominationGroup(
    label: String,
    denominations: Map<Long, androidx.compose.runtime.Triple<Long, Long, Boolean>>,
    onSave: (Long, Long, Long, Boolean) -> Unit,
    onDelete: (Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaktabTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            spacer(Modifier.size(8.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Text("القيمة", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("سعر البيع", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("الكلفة", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("مفعّل", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(60.dp))
            }
            denominations.entries.forEach { (value, triple) ->
                DenominationRow(
                    value = value,
                    salePrice = triple.first,
                    cost = triple.second,
                    active = triple.third,
                    onSave = { newSalePrice, newCost, newActive ->
                        onSave(value, newSalePrice, newCost, newActive)
                    },
                    onDelete = { onDelete(value) }
                )
            }
        }
    }
}

@Composable
fun DenominationRow(
    value: Long,
    salePrice: Long,
    cost: Long,
    active: Boolean,
    onSave: (Long, Long, Boolean) -> Unit,
    onDelete: () -> Unit
) {
    var editSalePrice by remember { mutableStateOf(salePrice.toString()) }
    var editCost by remember { mutableStateOf(cost.toString()) }
    var editActive by remember { mutableStateOf(active) }
    var editing by remember { mutableStateOf(false) }

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (editing) {
            TextField(value = editSalePrice, onValueChange = { editSalePrice = it.filter { it.isDigit() } }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
            TextField(value = editCost, onValueChange = { editCost = it.filter { it.isDigit() } }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
            Checkbox(checked = editActive, onCheckedChange = { editActive = it }, modifier = Modifier.width(60.dp).wrapContentSize(Alignment.Center))
            Button(onClick = { onSave(editSalePrice.toLongOrNull() ?: 0, editCost.toLongOrNull() ?: 0, editActive); editing = false }, modifier = Modifier.width(60.dp)) { Text("حفظ") }
            Button(onClick = { editing = false }, modifier = Modifier.width(60.dp)) { Text("إلغاء") }
        } else {
            Text(formatCurrency(value), fontSize = 14.sp, modifier = Modifier.weight(1f))
            Text(formatCurrency(salePrice), fontSize = 14.sp, modifier = Modifier.weight(1f))
            Text(formatCurrency(cost), fontSize = 14.sp, modifier = Modifier.weight(1f))
            Checkbox(checked = active, onCheckedChange = { }, modifier = Modifier.width(60.dp).wrapContentSize(Alignment.Center))
            Button(onClick = { editing = true }, modifier = Modifier.width(60.dp)) { Text("تعديل") }
            Button(onClick = onDelete, modifier = Modifier.width(60.dp), colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaktabTheme.colorScheme.error.copy(alpha = 0.1f), contentColor = MaktabTheme.colorScheme.error)) { Text("حذف") }
        }
    }
}

fun formatCurrency(amount: Long): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(amount)
}