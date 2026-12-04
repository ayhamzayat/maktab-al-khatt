package com.maktab.alkhatt.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.TrendingUp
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
    val viewModel: ReportsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    val dailyReport by viewModel.dailyReportFlow.observeAsState(initial = null)
    val monthlyReport by viewModel.monthlyReportFlow.observeAsState(initial = null)
    val periodStats by viewModel.periodStatsFlow.observeAsState(initial = null)
    val startDate by viewModel.startDate.observeAsState(initial = Instant.now())
    val endDate by viewModel.endDate.observeAsState(initial = Instant.now())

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
                    spacer(Modifier.size(16.dp))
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
                    spacer(Modifier.size(16.dp))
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
                    spacer(Modifier.size(16.dp))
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

        spacer(Modifier.size(16.dp))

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
            Text(company.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = when (company) {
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
            Text(type.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
fun StatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, color: Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface) {
    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        icon?.let { Icon(it, contentDescription = "", tint = color, modifier = Modifier.size(20.dp)) }
        spacer(Modifier.size(4.dp))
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