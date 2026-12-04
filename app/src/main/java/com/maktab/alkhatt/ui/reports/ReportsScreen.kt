package com.maktab.alkhatt.ui.reports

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
import com.maktab.alkhatt.repository.TransactionRepository
import com.maktab.alkhatt.ui.theme.MaktabTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(onBack: () -> Unit) {
    val viewModel: ReportsViewModel = org.koin.androidx.compose.koinViewModel()
    val uiScope = rememberCoroutineScope()

    val dailyReport by viewModel.dailyReportFlow.collectAsState(initial = null)
    val monthlyReport by viewModel.monthlyReportFlow.collectAsState(initial = null)
    val periodStats by viewModel.periodStatsFlow.collectAsState(initial = null)
    val startDate by viewModel.startDate.collectAsState(initial = Instant.now())
    val endDate by viewModel.endDate.collectAsState(initial = Instant.now())

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("التقارير", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
                }
            },
            actions = {
                IconButton(onClick = { viewModel.setToday() }) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "اليوم")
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(onClick = { viewModel.setToday() }, modifier = Modifier.weight(1f)) {
                    Text("يومي")
                }
                Button(onClick = { viewModel.setThisMonth() }, modifier = Modifier.weight(1f)) {
                    Text("شهري")
                }
                Button(onClick = { /* show custom range */ }, modifier = Modifier.weight(1f)) {
                    Text("فترة مخصصة")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaktabTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("التقرير اليومي: ${formatDate(startDate)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.size(16.dp))
                    dailyReport?.let { report ->
                        ReportStatsCard(report = report)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaktabTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("التقرير الشهري: ${formatMonth(startDate)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.onSecondaryContainer)
                    Spacer(Modifier.size(16.dp))
                    monthlyReport?.let { report ->
                        ReportStatsCard(report = report)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaktabTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("إحصائيات الفترة", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaktabTheme.colorScheme.onTertiaryContainer)
                    Spacer(Modifier.size(16.dp))
                    periodStats?.let { stats ->
                        PeriodStatsCard(stats = stats)
                    }
                }
            }
        }
    }
}

@Composable
fun ReportStatsCard(report: TransactionRepository.ReportData) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            StatItem("إجمالي المبيعات", "${formatCurrency(report.totalSales)} ل.س", Icons.Default.AttachMoney, MaktabTheme.colorScheme.primary)
            StatItem("المبيعات الآجلة", "${formatCurrency(report.totalCreditSales)} ل.س", Icons.Default.TrendingUp, MaktabTheme.colorScheme.secondary)
        }
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            StatItem("التكاليف", "${formatCurrency(report.totalCosts)} ل.س", Icons.Default.Assessment, MaktabTheme.colorScheme.error)
            StatItem("صافي الربح", "${formatCurrency(report.netProfit)} ل.س", Icons.Default.TrendingUp, MaktabTheme.colorScheme.tertiary)
        }
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            StatItem("العمولة", "${formatCurrency(report.totalCommission)} ل.س", Icons.Default.AttachMoney, MaktabTheme.colorScheme.warning)
            StatItem("عدد العمليات", "${report.transactionsCount}", Icons.Default.Assessment, MaktabTheme.colorScheme.info)
        }
    }
}

@Composable
fun PeriodStatsCard(stats: TransactionRepository.PeriodStats) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("حسب الشركة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        stats.byCompany.forEach { (company, stat) ->
            CompanyStatRow(company = company, stat = stat)
        }

        Spacer(Modifier.size(16.dp))

        Text("حسب النوع", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        stats.byType.forEach { (type, stat) ->
            TypeStatRow(type = type, stat = stat)
        }
    }
}

@Composable
fun CompanyStatRow(company: com.maktab.alkhatt.model.Company, stat: TransactionRepository.CompanyStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaktabTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(company.displayName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = when (company) {
                com.maktab.alkhatt.model.Company.SYRIATEL -> MaktabTheme.colorScheme.primary
                com.maktab.alkhatt.model.Company.MTN -> Color(0xFFFFC107)
            })
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                StatItem("العمليات", stat.count.toString())
                StatItem("نقدي", "${formatCurrency(stat.cashSales)}")
                StatItem("آجل", "${formatCurrency(stat.creditSales)}")
                StatItem("تكاليف", "${formatCurrency(stat.costs)}")
                StatItem("عمولة", "${formatCurrency(stat.commission)}")
            }
        }
    }
}

@Composable
fun TypeStatRow(type: com.maktab.alkhatt.model.OperationType, stat: TransactionRepository.TypeStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaktabTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(type.displayName, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                StatItem("العمليات", stat.count.toString())
                StatItem("نقدي", "${formatCurrency(stat.cashSales)}")
                StatItem("آجل", "${formatCurrency(stat.creditSales)}")
                StatItem("تكاليف", "${formatCurrency(stat.costs)}")
            }
        }
    }
}

@Composable
fun RowScope.StatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, color: Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface) {
    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        icon?.let { Icon(it, contentDescription = "", tint = color, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.size(4.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color, textAlign = TextAlign.Center)
        Text(label, fontSize = 10.sp, color = color.copy(alpha = 0.7f), textAlign = TextAlign.Center)
    }
}

fun formatCurrency(amount: Long): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(amount)
}

fun formatDate(instant: Instant): String {
    val localDate = LocalDate.ofInstant(instant, ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("yyyy/MM/dd").format(localDate)
}

fun formatMonth(instant: Instant): String {
    val localDate = LocalDate.ofInstant(instant, ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("yyyy/MM").format(localDate)
}