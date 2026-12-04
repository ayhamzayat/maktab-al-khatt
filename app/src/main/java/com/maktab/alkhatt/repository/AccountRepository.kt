package com.maktab.alkhatt.repository

import kotlinx.coroutines.flow.*
import com.maktab.alkhatt.datastore.SettingsDataStore
import com.maktab.alkhatt.db.MaktabDatabase
import com.maktab.alkhatt.db.dao.*
import com.maktab.alkhatt.model.*
import com.maktab.alkhatt.utils.PhoneValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepository @Inject constructor(
    private val db: MaktabDatabase,
    private val settingsDataStore: SettingsDataStore
) {

    val accountDao = db.accountDao()
    val savedNumberDao = db.savedNumberDao()

    fun getAllCustomersFlow(): Flow<List<Account>> = accountDao.getByRoleFlow(PartyRole.CUSTOMER)

    fun getAllSuppliersFlow(): Flow<List<Account>> = accountDao.getByRoleFlow(PartyRole.SUPPLIER)

    fun getCashboxFlow(): Flow<Account?> = accountDao.getByRoleFlow(PartyRole.CASHBOX)
        .map { it.firstOrNull() }

    fun getGeneralCustomerFlow(): Flow<Account?> = accountDao.getByRoleFlow(PartyRole.GENERAL_CUSTOMER)
        .map { it.firstOrNull() }

    suspend fun getAllCustomers(): List<Account> = accountDao.getAllActive().filter { it.partyRole == PartyRole.CUSTOMER }

    suspend fun getAllAccountsWithSavedNumbers(): List<Account> = accountDao.getAccountsWithSavedNumbers()

    suspend fun searchCustomers(query: String): Flow<List<Account>> = accountDao.searchAccounts(query)

    suspend fun getCustomerById(id: Long): Account? = accountDao.getById(id)

    suspend fun getSavedNumbers(accountId: Long): Flow<List<SavedNumber>> = savedNumberDao.getByAccountId(accountId)

    suspend fun getDefaultSavedNumber(accountId: Long): SavedNumber? = savedNumberDao.getDefaultByAccountId(accountId)

    @Suppress("UNUSED_PARAMETER")
    suspend fun addCustomer(
        name: String,
        phone: String,
        whatsapp: String,
        note: String,
        openingBalance: Long,
        debtLimit: Long
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val account = Account(
                name = name,
                phone = phone,
                whatsapp = whatsapp,
                note = note,
                openingBalance = openingBalance,
                currentBalance = openingBalance,
                debtLimit = debtLimit,
                accountType = AccountType.SUB,
                partyRole = PartyRole.CUSTOMER
            )
            val id = accountDao.insert(account)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCustomer(account: Account): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            accountDao.update(account.copy(updatedAt = Instant.now()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCustomer(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            savedNumberDao.deleteByAccountId(id)
            accountDao.getById(id)?.let { accountDao.delete(it) }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addSavedNumber(number: SavedNumber): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val id = savedNumberDao.insert(number)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSavedNumber(number: SavedNumber): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            savedNumberDao.update(number)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSavedNumber(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            savedNumberDao.delete(savedNumberDao.getById(id)!!)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setDefaultSavedNumber(accountId: Long, numberId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val numbers = savedNumberDao.getByAccountId(accountId).first()
            numbers.forEach { n ->
                if (n.isDefault || n.id == numberId) {
                    savedNumberDao.update(n.copy(isDefault = n.id == numberId))
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adjustCustomerBalance(accountId: Long, amount: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            accountDao.adjustBalance(accountId, amount, Instant.now())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCustomerBalance(accountId: Long): Long? = accountDao.getCurrentBalance(accountId)

    suspend fun getCustomerDebtLimit(accountId: Long): Long? = accountDao.getDebtLimit(accountId)

    suspend fun canSellOnDebt(accountId: Long, amount: Long): Boolean = withContext(Dispatchers.IO) {
        val balance = accountDao.getCurrentBalance(accountId) ?: 0L
        val limit = accountDao.getDebtLimit(accountId) ?: 0L
        return@withContext (balance + amount) <= limit
    }

    suspend fun initializeDefaultAccounts(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val supplierCount = accountDao.countByRole(PartyRole.SUPPLIER)
            val generalCustomerCount = accountDao.countByRole(PartyRole.GENERAL_CUSTOMER)
            val cashboxCount = accountDao.countByRole(PartyRole.CASHBOX)

            if (supplierCount == 0) {
                val supplier = Account(
                    name = Account.SUPPLIER_NAME,
                    partyRole = PartyRole.SUPPLIER,
                    accountType = AccountType.MAIN
                )
                accountDao.insert(supplier)
            }

            if (generalCustomerCount == 0) {
                val general = Account(
                    name = Account.GENERAL_CUSTOMER_NAME,
                    partyRole = PartyRole.GENERAL_CUSTOMER,
                    accountType = AccountType.MAIN
                )
                accountDao.insert(general)
            }

            if (cashboxCount == 0) {
                val cashbox = Account(
                    name = Account.CASHBOX_NAME,
                    partyRole = PartyRole.CASHBOX,
                    accountType = AccountType.MAIN
                )
                accountDao.insert(cashbox)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}