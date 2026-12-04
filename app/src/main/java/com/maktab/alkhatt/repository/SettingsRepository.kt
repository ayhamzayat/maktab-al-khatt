package com.maktab.alkhatt.repository

import kotlinx.coroutines.flow.*
import com.maktab.alkhatt.datastore.SettingsDataStore
import com.maktab.alkhatt.model.Company
import com.maktab.alkhatt.model.OperationType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) {

    val demoMode: Flow<Boolean> = settingsDataStore.demoMode
    val commissionRate: Flow<Double> = settingsDataStore.commissionRate
    val commissionNumber: Flow<String> = settingsDataStore.commissionNumber
    val syriatelSimSlot: Flow<Int> = settingsDataStore.syriatelSimSlot
    val mtnSimSlot: Flow<Int> = settingsDataStore.mtnSimSlot
    val executionMode: Flow<String> = settingsDataStore.executionMode
    val pinEnabled: Flow<Boolean> = settingsDataStore.pinEnabled
    val pinHash: Flow<String?> = settingsDataStore.pinHash
    val defaultDebtLimit: Flow<Long> = settingsDataStore.defaultDebtLimit
    val usdRate: Flow<Double> = settingsDataStore.usdRate
    val tryRate: Flow<Double> = settingsDataStore.tryRate
    val welcomeCompleted: Flow<Boolean> = settingsDataStore.welcomeCompleted
    val termsAccepted: Flow<Boolean> = settingsDataStore.termsAccepted

    suspend fun setDemoMode(enabled: Boolean) = settingsDataStore.setDemoMode(enabled)
    suspend fun setCommissionRate(rate: Double) = settingsDataStore.setCommissionRate(rate)
    suspend fun setCommissionNumber(number: String) = settingsDataStore.setCommissionNumber(number)
    suspend fun setSyriatelSimSlot(slot: Int) = settingsDataStore.setSyriatelSimSlot(slot)
    suspend fun setMtnSimSlot(slot: Int) = settingsDataStore.setMtnSimSlot(slot)
    suspend fun setExecutionMode(mode: String) = settingsDataStore.setExecutionMode(mode)
    suspend fun setPinEnabled(enabled: Boolean) = settingsDataStore.setPinEnabled(enabled)
    suspend fun setPinHash(hash: String?) = settingsDataStore.setPinHash(hash)
    suspend fun setDefaultDebtLimit(limit: Long) = settingsDataStore.setDefaultDebtLimit(limit)
    suspend fun setUsdRate(rate: Double) = settingsDataStore.setUsdRate(rate)
    suspend fun setTryRate(rate: Double) = settingsDataStore.setTryRate(rate)
    suspend fun setWelcomeCompleted(completed: Boolean) = settingsDataStore.setWelcomeCompleted(completed)
    suspend fun setTermsAccepted(accepted: Boolean) = settingsDataStore.setTermsAccepted(accepted)

    suspend fun setUssdTemplate(company: Company, type: OperationType, template: String) =
        settingsDataStore.setUssdTemplate(company, type, template)

    fun getUssdTemplate(company: Company, type: OperationType): Flow<String> =
        settingsDataStore.getUssdTemplate(company, type)

    suspend fun setDenomination(company: Company, type: OperationType, value: Long, salePrice: Long, cost: Long, active: Boolean) =
        settingsDataStore.setDenomination(company, type, value, salePrice, cost, active)

    fun getDenominations(company: Company, type: OperationType) =
        settingsDataStore.getDenominations(company, type)
}