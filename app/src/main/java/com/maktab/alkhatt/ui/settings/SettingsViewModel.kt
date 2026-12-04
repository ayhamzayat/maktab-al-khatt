package com.maktab.alkhatt.ui.settings

import kotlinx.coroutines.flow.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maktab.alkhatt.model.Company
import com.maktab.alkhatt.model.OperationType
import com.maktab.alkhatt.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val demoMode: Flow<Boolean> = settingsRepository.demoMode
    val commissionRate: Flow<Double> = settingsRepository.commissionRate
    val commissionNumber: Flow<String> = settingsRepository.commissionNumber
    val syriatelSimSlot: Flow<Int> = settingsRepository.syriatelSimSlot
    val mtnSimSlot: Flow<Int> = settingsRepository.mtnSimSlot
    val executionMode: Flow<String> = settingsRepository.executionMode
    val pinEnabled: Flow<Boolean> = settingsRepository.pinEnabled
    val defaultDebtLimit: Flow<Long> = settingsRepository.defaultDebtLimit
    val usdRate: Flow<Double> = settingsRepository.usdRate
    val tryRate: Flow<Double> = settingsRepository.tryRate

    private val _ussdTemplates = MutableStateFlow<Map<String, String>>(emptyMap())
    val ussdTemplates: Flow<Map<String, String>> = _ussdTemplates.asStateFlow()

    private val _denominations = MutableStateFlow<Map<String, Map<Long, Triple<Long, Long, Boolean>>>>(emptyMap())
    val denominations: Flow<Map<String, Map<Long, Triple<Long, Long, Boolean>>>> = _denominations.asStateFlow()

    fun loadUssdTemplates() {
        viewModelScope.launch {
            val companies = listOf(Company.SYRIATEL, Company.MTN)
            val types = listOf(OperationType.UNITS, OperationType.CASH, OperationType.BILL)
            val result = mutableMapOf<String, String>()
            companies.forEach { company ->
                types.forEach { type ->
                    val template = settingsRepository.getUssdTemplate(company, type).first()
                    result["${company.name}_${type.name}"] = template
                }
            }
            _ussdTemplates.value = result
        }
    }

    fun loadDenominations() {
        viewModelScope.launch {
            val companies = listOf(Company.SYRIATEL, Company.MTN)
            val types = listOf(OperationType.UNITS, OperationType.CASH, OperationType.BILL)
            val result = mutableMapOf<String, Map<Long, Triple<Long, Long, Boolean>>>()
            companies.forEach { company ->
                types.forEach { type ->
                    val dens = settingsRepository.getDenominations(company, type).first()
                    result["${company.name}_${type.name}"] = dens
                }
            }
            _denominations.value = result
        }
    }

    fun setDemoMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDemoMode(enabled) }
    }

    fun setCommissionRate(rate: Double) {
        viewModelScope.launch { settingsRepository.setCommissionRate(rate.coerceIn(0.0, 100.0)) }
    }

    fun setCommissionNumber(number: String) {
        viewModelScope.launch { settingsRepository.setCommissionNumber(number) }
    }

    fun setSyriatelSimSlot(slot: Int) {
        viewModelScope.launch { settingsRepository.setSyriatelSimSlot(slot) }
    }

    fun setMtnSimSlot(slot: Int) {
        viewModelScope.launch { settingsRepository.setMtnSimSlot(slot) }
    }

    fun setExecutionMode(mode: String) {
        viewModelScope.launch { settingsRepository.setExecutionMode(mode) }
    }

    fun setPinEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setPinEnabled(enabled) }
    }

    fun setDefaultDebtLimit(limit: Long) {
        viewModelScope.launch { settingsRepository.setDefaultDebtLimit(limit) }
    }

    fun setUsdRate(rate: Double) {
        viewModelScope.launch { settingsRepository.setUsdRate(rate) }
    }

    fun setTryRate(rate: Double) {
        viewModelScope.launch { settingsRepository.setTryRate(rate) }
    }

    fun setUssdTemplate(company: Company, type: OperationType, template: String) {
        viewModelScope.launch {
            settingsRepository.setUssdTemplate(company, type, template)
            loadUssdTemplates()
        }
    }

    fun setDenomination(company: Company, type: OperationType, value: Long, salePrice: Long, cost: Long, active: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDenomination(company, type, value, salePrice, cost, active)
            loadDenominations()
        }
    }

    fun removeDenomination(company: Company, type: OperationType, value: Long) {
        viewModelScope.launch {
            settingsRepository.setDenomination(company, type, value, 0, 0, false)
            loadDenominations()
        }
    }
}