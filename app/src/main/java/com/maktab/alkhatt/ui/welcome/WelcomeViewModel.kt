package com.maktab.alkhatt.ui.welcome

import kotlinx.coroutines.flow.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maktab.alkhatt.repository.AccountRepository
import com.maktab.alkhatt.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class WelcomeViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _welcomeCompleted = MutableStateFlow(false)
    val welcomeCompleted = _welcomeCompleted.asStateFlow()

    private val _termsAccepted = MutableStateFlow(false)
    val termsAccepted = _termsAccepted.asStateFlow()

    private val _commissionRate = MutableStateFlow(2.0)
    val commissionRate = _commissionRate.asStateFlow()

    fun loadSettings() {
        viewModelScope.launch {
            val completed = settingsRepository.welcomeCompleted.first()
            val accepted = settingsRepository.termsAccepted.first()
            val rate = settingsRepository.commissionRate.first()
            _welcomeCompleted.value = completed
            _termsAccepted.value = accepted
            _commissionRate.value = rate
        }
    }

    fun setTermsAccepted(accepted: Boolean) {
        _termsAccepted.value = accepted
    }

    fun setCommissionRate(rate: Double) {
        _commissionRate.value = rate.coerceIn(0.0, 100.0)
    }

    fun completeWelcome() {
        viewModelScope.launch {
            settingsRepository.setWelcomeCompleted(true)
            settingsRepository.setTermsAccepted(_termsAccepted.value)
            settingsRepository.setCommissionRate(_commissionRate.value)
            awaitInitializeDefaults()
            _welcomeCompleted.value = true
        }
    }

    private suspend fun awaitInitializeDefaults() {
        accountRepository.initializeDefaultAccounts()
    }
}