package com.maktab.alkhatt.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.maktab.alkhatt.model.Company
import com.maktab.alkhatt.model.OperationType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

object SettingsKeys {
    val DEMO_MODE = booleanPreferencesKey("demo_mode")
    val COMMISSION_RATE = doublePreferencesKey("commission_rate")
    val COMMISSION_NUMBER = stringPreferencesKey("commission_number")
    val SYRIATEL_SIM_SLOT = intPreferencesKey("syriatel_sim_slot")
    val MTN_SIM_SLOT = intPreferencesKey("mtn_sim_slot")
    val EXECUTION_MODE = stringPreferencesKey("execution_mode")
    val PIN_HASH = stringPreferencesKey("pin_hash")
    val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
    val DEFAULT_DEBT_LIMIT = longPreferencesKey("default_debt_limit")
    val USD_RATE = doublePreferencesKey("usd_rate")
    val TRY_RATE = doublePreferencesKey("try_rate")
    val LAST_BACKUP_TIME = longPreferencesKey("last_backup_time")
    val WELCOME_COMPLETED = booleanPreferencesKey("welcome_completed")
    val TERMS_ACCEPTED = booleanPreferencesKey("terms_accepted")

    fun ussdTemplateKey(company: Company, type: OperationType): Preferences.Key<String> =
        stringPreferencesKey("ussd_template_${company.name}_${type.name}")

    fun denominationKey(company: Company, type: OperationType, value: Long): Preferences.Key<String> =
        stringPreferencesKey("denom_${company.name}_${type.name}_$value")
}

private val Context.maktabSettings: DataStore<Preferences> by preferencesDataStore(name = "maktab_settings")

class SettingsDataStore private constructor(
    private val dataStore: DataStore<Preferences>
) {

    companion object {
        @Volatile private var INSTANCE: SettingsDataStore? = null

        fun getInstance(context: Context): SettingsDataStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsDataStore(context.applicationContext.maktabSettings).also { INSTANCE = it }
            }
        }
    }

    val demoMode: Flow<Boolean> = dataStore.data
        .map { it[SettingsKeys.DEMO_MODE] ?: true }

    val commissionRate: Flow<Double> = dataStore.data
        .map { it[SettingsKeys.COMMISSION_RATE] ?: 2.0 }

    val commissionNumber: Flow<String> = dataStore.data
        .map { it[SettingsKeys.COMMISSION_NUMBER] ?: "" }

    val syriatelSimSlot: Flow<Int> = dataStore.data
        .map { it[SettingsKeys.SYRIATEL_SIM_SLOT] ?: 0 }

    val mtnSimSlot: Flow<Int> = dataStore.data
        .map { it[SettingsKeys.MTN_SIM_SLOT] ?: 1 }

    val executionMode: Flow<String> = dataStore.data
        .map { it[SettingsKeys.EXECUTION_MODE] ?: "direct" }

    val pinEnabled: Flow<Boolean> = dataStore.data
        .map { it[SettingsKeys.PIN_ENABLED] ?: false }

    val pinHash: Flow<String?> = dataStore.data
        .map { it[SettingsKeys.PIN_HASH] }

    val defaultDebtLimit: Flow<Long> = dataStore.data
        .map { it[SettingsKeys.DEFAULT_DEBT_LIMIT] ?: 0L }

    val usdRate: Flow<Double> = dataStore.data
        .map { it[SettingsKeys.USD_RATE] ?: 0.0 }

    val tryRate: Flow<Double> = dataStore.data
        .map { it[SettingsKeys.TRY_RATE] ?: 0.0 }

    val welcomeCompleted: Flow<Boolean> = dataStore.data
        .map { it[SettingsKeys.WELCOME_COMPLETED] ?: false }

    val termsAccepted: Flow<Boolean> = dataStore.data
        .map { it[SettingsKeys.TERMS_ACCEPTED] ?: false }

    val lastBackupTime: Flow<Long> = dataStore.data
        .map { it[SettingsKeys.LAST_BACKUP_TIME] ?: 0L }

    suspend fun getLastBackupTime(): Long = lastBackupTime.first()

    suspend fun setLastBackupTime(time: Long) {
        dataStore.edit { it[SettingsKeys.LAST_BACKUP_TIME] = time }
    }

    suspend fun setDemoMode(enabled: Boolean) {
        dataStore.edit { it[SettingsKeys.DEMO_MODE] = enabled }
    }

    suspend fun setCommissionRate(rate: Double) {
        dataStore.edit { it[SettingsKeys.COMMISSION_RATE] = rate }
    }

    suspend fun setCommissionNumber(number: String) {
        dataStore.edit { it[SettingsKeys.COMMISSION_NUMBER] = number }
    }

    suspend fun setSyriatelSimSlot(slot: Int) {
        dataStore.edit { it[SettingsKeys.SYRIATEL_SIM_SLOT] = slot }
    }

    suspend fun setMtnSimSlot(slot: Int) {
        dataStore.edit { it[SettingsKeys.MTN_SIM_SLOT] = slot }
    }

    suspend fun setExecutionMode(mode: String) {
        dataStore.edit { it[SettingsKeys.EXECUTION_MODE] = mode }
    }

    suspend fun setPinEnabled(enabled: Boolean) {
        dataStore.edit { it[SettingsKeys.PIN_ENABLED] = enabled }
    }

    suspend fun setPinHash(hash: String?) {
        dataStore.edit { prefs ->
            if (hash != null) prefs[SettingsKeys.PIN_HASH] = hash else prefs.remove(SettingsKeys.PIN_HASH)
        }
    }

    suspend fun setDefaultDebtLimit(limit: Long) {
        dataStore.edit { it[SettingsKeys.DEFAULT_DEBT_LIMIT] = limit }
    }

    suspend fun setUsdRate(rate: Double) {
        dataStore.edit { it[SettingsKeys.USD_RATE] = rate }
    }

    suspend fun setTryRate(rate: Double) {
        dataStore.edit { it[SettingsKeys.TRY_RATE] = rate }
    }

    suspend fun setWelcomeCompleted(completed: Boolean) {
        dataStore.edit { it[SettingsKeys.WELCOME_COMPLETED] = completed }
    }

    suspend fun setTermsAccepted(accepted: Boolean) {
        dataStore.edit { it[SettingsKeys.TERMS_ACCEPTED] = accepted }
    }

    suspend fun setUssdTemplate(company: Company, type: OperationType, template: String) {
        dataStore.edit { it[SettingsKeys.ussdTemplateKey(company, type)] = template }
    }

    fun getUssdTemplate(company: Company, type: OperationType): Flow<String> {
        return dataStore.data
            .map { it[SettingsKeys.ussdTemplateKey(company, type)] ?: getDefaultUssdTemplate(company, type) }
    }

    private fun getDefaultUssdTemplate(company: Company, type: OperationType): String {
        return when {
            company == Company.SYRIATEL && type == OperationType.UNITS -> "*111*1*%NUMBER*%AMOUNT#"
            company == Company.SYRIATEL && type == OperationType.CASH -> "*111*2*%NUMBER*%AMOUNT#"
            company == Company.SYRIATEL && type == OperationType.BILL -> "*111*3*%NUMBER*%AMOUNT#"
            company == Company.MTN && type == OperationType.UNITS -> "*123*1*%NUMBER*%AMOUNT#"
            company == Company.MTN && type == OperationType.CASH -> "*123*2*%NUMBER*%AMOUNT#"
            company == Company.MTN && type == OperationType.BILL -> "*123*3*%NUMBER*%AMOUNT#"
            else -> ""
        }
    }

    suspend fun setDenomination(company: Company, type: OperationType, value: Long, salePrice: Long, cost: Long, active: Boolean) {
        val key = SettingsKeys.denominationKey(company, type, value)
        val data = "$salePrice,$cost,$active"
        dataStore.edit { it[key] = data }
    }

    fun getDenominations(company: Company, type: OperationType): Flow<Map<Long, Triple<Long, Long, Boolean>>> {
        return dataStore.data.map { prefs ->
            val result = mutableMapOf<Long, Triple<Long, Long, Boolean>>()
            val prefix = "denom_${company.name}_${type.name}_"
            prefs.asMap().forEach { (prefKey, prefValue) ->
                val key = prefKey.name
                if (key.startsWith(prefix) && prefValue is String) {
                    val valueStr = key.substring(prefix.length)
                    valueStr.toLongOrNull()?.let { value ->
                        val parts = prefValue.split(",")
                        if (parts.size == 3) {
                            val salePrice = parts[0].toLongOrNull() ?: 0L
                            val cost = parts[1].toLongOrNull() ?: 0L
                            val active = parts[2].toBooleanStrictOrNull() ?: false
                            result[value] = Triple(salePrice, cost, active)
                        }
                    }
                }
            }
            result
        }
    }
}