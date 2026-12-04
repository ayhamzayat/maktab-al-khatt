package com.maktab.alkhatt.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder
import com.maktab.alkhatt.model.Company
import com.maktab.alkhatt.model.OperationType
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import java.util.concurrent.ConcurrentHashMap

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

class SettingsDataStore private constructor(
    private val dataStore: RxDataStore
) {

    companion object {
        @Volatile private var INSTANCE: SettingsDataStore? = null

        fun getInstance(context: Context): SettingsDataStore {
            return INSTANCE ?: synchronized(this) {
                val dataStore = RxPreferenceDataStoreBuilder(context, "maktab_settings").build()
                SettingsDataStore(dataStore)
            }
        }
    }

    val demoMode: Flowable<Boolean> = dataStore.data
        .map { it[SettingsKeys.DEMO_MODE] ?: true }

    val commissionRate: Flowable<Double> = dataStore.data
        .map { it[SettingsKeys.COMMISSION_RATE] ?: 2.0 }

    val commissionNumber: Flowable<String> = dataStore.data
        .map { it[SettingsKeys.COMMISSION_NUMBER] ?: "" }

    val syriatelSimSlot: Flowable<Int> = dataStore.data
        .map { it[SettingsKeys.SYRIATEL_SIM_SLOT] ?: 0 }

    val mtnSimSlot: Flowable<Int> = dataStore.data
        .map { it[SettingsKeys.MTN_SIM_SLOT] ?: 1 }

    val executionMode: Flowable<String> = dataStore.data
        .map { it[SettingsKeys.EXECUTION_MODE] ?: "direct" }

    val pinEnabled: Flowable<Boolean> = dataStore.data
        .map { it[SettingsKeys.PIN_ENABLED] ?: false }

    val pinHash: Flowable<String?> = dataStore.data
        .map { it[SettingsKeys.PIN_HASH] }

    val defaultDebtLimit: Flowable<Long> = dataStore.data
        .map { it[SettingsKeys.DEFAULT_DEBT_LIMIT] ?: 0L }

    val usdRate: Flowable<Double> = dataStore.data
        .map { it[SettingsKeys.USD_RATE] ?: 0.0 }

    val tryRate: Flowable<Double> = dataStore.data
        .map { it[SettingsKeys.TRY_RATE] ?: 0.0 }

    val welcomeCompleted: Flowable<Boolean> = dataStore.data
        .map { it[SettingsKeys.WELCOME_COMPLETED] ?: false }

    val termsAccepted: Flowable<Boolean> = dataStore.data
        .map { it[SettingsKeys.TERMS_ACCEPTED] ?: false }

    suspend fun setDemoMode(enabled: Boolean) {
        dataStore.updateDataAsync { it.putBoolean(SettingsKeys.DEMO_MODE, enabled) }.await()
    }

    suspend fun setCommissionRate(rate: Double) {
        dataStore.updateDataAsync { it.putDouble(SettingsKeys.COMMISSION_RATE, rate) }.await()
    }

    suspend fun setCommissionNumber(number: String) {
        dataStore.updateDataAsync { it.putString(SettingsKeys.COMMISSION_NUMBER, number) }.await()
    }

    suspend fun setSyriatelSimSlot(slot: Int) {
        dataStore.updateDataAsync { it.putInt(SettingsKeys.SYRIATEL_SIM_SLOT, slot) }.await()
    }

    suspend fun setMtnSimSlot(slot: Int) {
        dataStore.updateDataAsync { it.putInt(SettingsKeys.MTN_SIM_SLOT, slot) }.await()
    }

    suspend fun setExecutionMode(mode: String) {
        dataStore.updateDataAsync { it.putString(SettingsKeys.EXECUTION_MODE, mode) }.await()
    }

    suspend fun setPinEnabled(enabled: Boolean) {
        dataStore.updateDataAsync { it.putBoolean(SettingsKeys.PIN_ENABLED, enabled) }.await()
    }

    suspend fun setPinHash(hash: String?) {
        dataStore.updateDataAsync { prefs ->
            hash?.let { prefs.putString(SettingsKeys.PIN_HASH, it) } ?: prefs.remove(SettingsKeys.PIN_HASH)
        }.await()
    }

    suspend fun setDefaultDebtLimit(limit: Long) {
        dataStore.updateDataAsync { it.putLong(SettingsKeys.DEFAULT_DEBT_LIMIT, limit) }.await()
    }

    suspend fun setUsdRate(rate: Double) {
        dataStore.updateDataAsync { it.putDouble(SettingsKeys.USD_RATE, rate) }.await()
    }

    suspend fun setTryRate(rate: Double) {
        dataStore.updateDataAsync { it.putDouble(SettingsKeys.TRY_RATE, rate) }.await()
    }

    suspend fun setWelcomeCompleted(completed: Boolean) {
        dataStore.updateDataAsync { it.putBoolean(SettingsKeys.WELCOME_COMPLETED, completed) }.await()
    }

    suspend fun setTermsAccepted(accepted: Boolean) {
        dataStore.updateDataAsync { it.putBoolean(SettingsKeys.TERMS_ACCEPTED, accepted) }.await()
    }

    suspend fun setUssdTemplate(company: Company, type: OperationType, template: String) {
        dataStore.updateDataAsync { it.putString(SettingsKeys.ussdTemplateKey(company, type), template) }.await()
    }

    fun getUssdTemplate(company: Company, type: OperationType): Flowable<String> {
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
        dataStore.updateDataAsync { it.putString(key, data) }.await()
    }

    fun getDenominations(company: Company, type: OperationType): Flowable<Map<Long, Triple<Long, Long, Boolean>>> {
        return dataStore.data.map { prefs ->
            val result = mutableMapOf<Long, Triple<Long, Long, Boolean>>()
            prefs.entries.forEach { entry ->
                val key = entry.key
                val prefix = "denom_${company.name}_${type.name}_"
                if (key.startsWith(prefix)) {
                    val valueStr = key.substring(prefix.length)
                    valueStr.toLongOrNull()?.let { value ->
                        val parts = entry.value.split(",")
                        if (parts.size == 3) {
                            val salePrice = parts[0].toLongOrNull() ?: 0L
                            val cost = parts[1].toLongOrNull() ?: 0L
                            val active = parts[2].toBooleanOrNull() ?: false
                            result[value] = Triple(salePrice, cost, active)
                        }
                    }
                }
            }
            result
        }
    }
}