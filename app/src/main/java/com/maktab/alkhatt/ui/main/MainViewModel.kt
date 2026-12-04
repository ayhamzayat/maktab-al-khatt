package com.maktab.alkhatt.ui.main

import kotlinx.coroutines.flow.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maktab.alkhatt.repository.AccountRepository
import com.maktab.alkhatt.repository.TransactionRepository
import com.maktab.alkhatt.repository.SettingsRepository
import com.maktab.alkhatt.model.Cashbox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

class MainViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val cashboxFlow: Flow<Cashbox?> = transactionRepository.getCashboxFlow()
    val pendingCommissionFlow: Flow<Long> = settingsRepository.commissionRate
        .combine(transactionRepository.getCashboxFlow()) { rate, cashbox ->
            cashbox?.pendingCommission ?: 0L
        }

    val demoModeFlow: Flow<Boolean> = settingsRepository.demoMode
    val welcomeCompletedFlow: Flow<Boolean> = settingsRepository.welcomeCompleted

    fun sendCommission() {
        viewModelScope.launch {
            transactionRepository.sendCommission()
        }
    }
}