package com.maktab.alkhatt.ui.reports

import kotlinx.coroutines.flow.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maktab.alkhatt.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

class ReportsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _startDate = MutableStateFlow(Instant.now())
    private val _endDate = MutableStateFlow(Instant.now())
    val startDate: Flow<Instant> = _startDate.asStateFlow()
    val endDate: Flow<Instant> = _endDate.asStateFlow()

    val dailyReportFlow: Flow<TransactionRepository.ReportData> = _startDate
        .map { date ->
            transactionRepository.getDailyReport(date)
        }
        .flattenMerge()

    val monthlyReportFlow: Flow<TransactionRepository.ReportData> = combine(_startDate, _endDate) { start, end ->
        val year = LocalDate.ofInstant(start, ZoneId.systemDefault()).year
        val month = LocalDate.ofInstant(start, ZoneId.systemDefault()).monthValue
        transactionRepository.getMonthlyReport(year, month)
    }.flattenMerge()

    val periodStatsFlow: Flow<TransactionRepository.PeriodStats> = combine(_startDate, _endDate) { start, end ->
        transactionRepository.getPeriodStats(start, end)
    }.flattenMerge()

    fun setDateRange(start: Instant, end: Instant) {
        _startDate.value = start
        _endDate.value = end
    }

    fun setToday() {
        val now = Instant.now()
        _startDate.value = now
        _endDate.value = now
    }

    fun setThisMonth() {
        val now = Instant.now()
        val localDate = LocalDate.ofInstant(now, ZoneId.systemDefault())
        val startOfMonth = localDate.withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant()
        val endOfMonth = localDate.withDayOfMonth(localDate.lengthOfMonth()).atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant()
        _startDate.value = startOfMonth
        _endDate.value = endOfMonth
    }
}