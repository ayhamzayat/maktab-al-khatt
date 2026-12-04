package com.maktab.alkhatt.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.maktab.alkhatt.model.*
import java.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(account: Account): Long

    @Update
    suspend fun update(account: Account): Int

    @Delete
    suspend fun delete(account: Account): Int

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getById(id: Long): Account?

    @Query("SELECT * FROM accounts WHERE party_role = :role AND is_active = 1")
    suspend fun getByRole(role: PartyRole): List<Account>

    @Query("SELECT * FROM accounts WHERE party_role = :role AND is_active = 1 ORDER BY name ASC")
    fun getByRoleFlow(role: PartyRole): Flow<List<Account>>

    @Query("SELECT * FROM accounts WHERE is_active = 1 ORDER BY name ASC")
    fun getAllActiveFlow(): Flow<List<Account>>

    @Query("SELECT * FROM accounts WHERE is_active = 1 ORDER BY name ASC")
    suspend fun getAllActive(): List<Account>

    @Query("SELECT * FROM accounts WHERE (name LIKE :query OR phone LIKE :query) AND is_active = 1 ORDER BY name ASC")
    fun searchAccounts(query: String): Flow<List<Account>>

    @Query("SELECT * FROM accounts WHERE id IN (SELECT account_id FROM saved_numbers)")
    suspend fun getAccountsWithSavedNumbers(): List<Account>

    @Query("SELECT * FROM accounts WHERE party_role = :role AND current_balance >= debt_limit AND debt_limit > 0")
    suspend fun getAccountsAtDebtLimit(role: PartyRole): List<Account>

    @Query("UPDATE accounts SET current_balance = :newBalance, updated_at = (CAST(strftime('%s', 'now') AS INTEGER) * 1000) WHERE id = :accountId")
    suspend fun updateBalance(accountId: Long, newBalance: Long): Int

    @Query("UPDATE accounts SET current_balance = current_balance + :amount, updated_at = :now WHERE id = :id")
    suspend fun adjustBalance(id: Long, amount: Long, now: Instant)

    @Query("SELECT current_balance FROM accounts WHERE id = :id")
    suspend fun getCurrentBalance(id: Long): Long?

    @Query("SELECT debt_limit FROM accounts WHERE id = :id")
    suspend fun getDebtLimit(id: Long): Long?

    @Query("SELECT COUNT(*) FROM accounts WHERE party_role = :role")
    suspend fun countByRole(role: PartyRole): Int
}

@Dao
interface SavedNumberDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(number: SavedNumber): Long

    @Update
    suspend fun update(number: SavedNumber): Int

    @Delete
    suspend fun delete(number: SavedNumber): Int

    @Query("SELECT * FROM saved_numbers WHERE account_id = :accountId ORDER BY is_default DESC, created_at ASC")
    fun getByAccountId(accountId: Long): Flow<List<SavedNumber>>

    @Query("SELECT * FROM saved_numbers WHERE account_id = :accountId AND is_default = 1")
    suspend fun getDefaultByAccountId(accountId: Long): SavedNumber?

    @Query("SELECT * FROM saved_numbers WHERE id = :id")
    suspend fun getById(id: Long): SavedNumber?

    @Query("DELETE FROM saved_numbers WHERE account_id = :accountId")
    suspend fun deleteByAccountId(accountId: Long): Int
}

@Dao
interface DenominationDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(denomination: Denomination): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(denominations: List<Denomination>): List<Long>

    @Update
    suspend fun update(denomination: Denomination): Int

    @Delete
    suspend fun delete(denomination: Denomination): Int

    @Query("SELECT * FROM denominations WHERE company = :company AND operation_type = :type AND is_active = 1 ORDER BY value ASC")
    fun getByCompanyAndType(company: Company, type: OperationType): Flow<List<Denomination>>

    @Query("SELECT * FROM denominations WHERE company = :company AND is_active = 1 ORDER BY operation_type, value ASC")
    suspend fun getByCompany(company: Company): List<Denomination>

    @Query("SELECT * FROM denominations WHERE is_active = 1 ORDER BY company, operation_type, value ASC")
    suspend fun getAllActive(): List<Denomination>

    @Query("SELECT * FROM denominations WHERE id = :id")
    suspend fun getById(id: Long): Denomination?

    @Query("DELETE FROM denominations WHERE company = :company AND operation_type = :type")
    suspend fun deleteByCompanyAndType(company: Company, type: OperationType): Int

    @Query("UPDATE denominations SET is_active = :active WHERE id = :id")
    suspend fun setActive(id: Long, active: Boolean): Int
}

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(transaction: Transaction): Long

    @Update
    suspend fun update(transaction: Transaction): Int

    @Delete
    suspend fun delete(transaction: Transaction): Int

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): Transaction?

    @Query("SELECT * FROM transactions ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getRecent(limit: Int, offset: Int): List<Transaction>

    @Query("SELECT * FROM transactions ORDER BY created_at DESC LIMIT :limit")
    fun getRecentFlow(limit: Int): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE account_id = :accountId ORDER BY created_at DESC")
    fun getByAccountId(accountId: Long): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE date(created_at) = date(:date) ORDER BY created_at DESC")
    fun getByDate(date: Instant): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE company = :company ORDER BY created_at DESC")
    fun getByCompany(company: Company): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE operation_type = :type ORDER BY created_at DESC")
    fun getByType(type: OperationType): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE status = :status ORDER BY created_at DESC")
    fun getByStatus(status: TransactionStatus): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE payment_method = :method ORDER BY created_at DESC")
    fun getByPaymentMethod(method: PaymentMethod): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE date(created_at) BETWEEN date(:start) AND date(:end) ORDER BY created_at DESC")
    fun getByDateRange(start: Instant, end: Instant): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE (phone_number LIKE :query OR note LIKE :query) ORDER BY created_at DESC")
    suspend fun search(query: String): List<Transaction>

    @Query("SELECT SUM(commission_amount) FROM transactions WHERE status = :status AND is_demo = 0")
    suspend fun getTotalCommission(status: TransactionStatus): Long?

    @Query("SELECT SUM(commission_amount) FROM transactions WHERE status = :status AND is_demo = 0 AND date(created_at) BETWEEN date(:start) AND date(:end)")
    suspend fun getTotalCommissionInRange(status: TransactionStatus, start: Instant, end: Instant): Long?

    @Query("SELECT COUNT(*) FROM transactions WHERE status = :status")
    suspend fun countByStatus(status: TransactionStatus): Int

    @Query("SELECT SUM(amount) FROM transactions WHERE company = :company AND operation_type = :type AND status = :status AND date(created_at) BETWEEN date(:start) AND date(:end)")
    suspend fun getSumByCompanyAndType(company: Company, type: OperationType, status: TransactionStatus, start: Instant, end: Instant): Long?

    @Query("SELECT SUM(cost) FROM transactions WHERE company = :company AND operation_type = :type AND status = :status AND date(created_at) BETWEEN date(:start) AND date(:end)")
    suspend fun getCostSumByCompanyAndType(company: Company, type: OperationType, status: TransactionStatus, start: Instant, end: Instant): Long?
}

@Dao
interface MovementDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(movement: Movement): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(movements: List<Movement>): List<Long>

    @Update
    suspend fun update(movement: Movement): Int

    @Delete
    suspend fun delete(movement: Movement): Int

    @Query("SELECT * FROM movements WHERE account_id = :accountId ORDER BY created_at DESC")
    fun getByAccountId(accountId: Long): Flow<List<Movement>>

    @Query("SELECT * FROM movements WHERE transaction_id = :transactionId")
    suspend fun getByTransactionId(transactionId: Long): List<Movement>

    @Query("SELECT * FROM movements WHERE date(created_at) BETWEEN date(:start) AND date(:end) ORDER BY created_at DESC")
    fun getByDateRange(start: Instant, end: Instant): Flow<List<Movement>>

    @Query("SELECT * FROM movements WHERE movement_type = :type ORDER BY created_at DESC")
    fun getByType(type: MovementType): Flow<List<Movement>>

    @Query("SELECT SUM(CASE WHEN is_cash = 1 THEN amount ELSE 0 END) - SUM(CASE WHEN is_cash = 0 THEN amount ELSE 0 END) FROM movements WHERE account_id = :accountId")
    suspend fun getNetCashFlow(accountId: Long): Long?

    @Query("SELECT SUM(amount) FROM movements WHERE movement_type IN ('RECEIPT', 'SALE_CASH') AND date(created_at) BETWEEN date(:start) AND date(:end)")
    suspend fun getTotalReceipts(start: Instant, end: Instant): Long?

    @Query("SELECT SUM(amount) FROM movements WHERE movement_type IN ('PAYMENT', 'PURCHASE_CASH') AND date(created_at) BETWEEN date(:start) AND date(:end)")
    suspend fun getTotalPayments(start: Instant, end: Instant): Long?
}

@Dao
interface CashboxDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cashbox: Cashbox): Long

    @Update
    suspend fun update(cashbox: Cashbox): Int

    @Query("SELECT * FROM cashbox WHERE id = 1")
    suspend fun get(): Cashbox?

    @Query("SELECT * FROM cashbox WHERE id = 1")
    fun getFlow(): Flow<Cashbox?>

    @Query("UPDATE cashbox SET balance = balance + :amount, updated_at = :now WHERE id = 1")
    suspend fun adjustBalance(amount: Long, now: Instant): Int

    @Query("UPDATE cashbox SET pending_commission = pending_commission + :amount, updated_at = :now WHERE id = 1")
    suspend fun adjustPendingCommission(amount: Long, now: Instant): Int

    @Query("UPDATE cashbox SET pending_commission = 0, updated_at = :now WHERE id = 1")
    suspend fun clearPendingCommission(now: Instant): Int
}

@Dao
interface UssdTemplateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: UssdTemplate): Long

    @Update
    suspend fun update(template: UssdTemplate): Int

    @Query("SELECT * FROM ussd_templates WHERE operation_key = :key")
    suspend fun getByKey(key: String): UssdTemplate?

    @Query("SELECT * FROM ussd_templates")
    suspend fun getAll(): List<UssdTemplate>

    @Query("DELETE FROM ussd_templates WHERE operation_key = :key")
    suspend fun delete(key: String): Int
}

@Dao
interface SettingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(setting: Setting): Long

    @Update
    suspend fun update(setting: Setting): Int

    @Query("SELECT * FROM settings WHERE key = :key")
    suspend fun getByKey(key: String): Setting?

    @Query("SELECT * FROM settings")
    suspend fun getAll(): List<Setting>

    @Query("DELETE FROM settings WHERE key = :key")
    suspend fun delete(key: String): Int
}

@Dao
interface ExchangeRateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rate: ExchangeRate): Long

    @Update
    suspend fun update(rate: ExchangeRate): Int

    @Query("SELECT * FROM exchange_rates WHERE currency = :currency")
    suspend fun getByCurrency(currency: String): ExchangeRate?

    @Query("SELECT * FROM exchange_rates")
    suspend fun getAll(): List<ExchangeRate>

    @Query("DELETE FROM exchange_rates WHERE currency = :currency")
    suspend fun delete(currency: String): Int
}

@Dao
interface BackupHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: BackupHistory): Long

    @Query("SELECT * FROM backup_history ORDER BY created_at DESC")
    suspend fun getAll(): List<BackupHistory>

    @Query("SELECT * FROM backup_history ORDER BY created_at DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<BackupHistory>

    @Query("SELECT created_at FROM backup_history WHERE type = :type ORDER BY created_at DESC LIMIT 1")
    suspend fun getLastBackupTime(type: String): Instant?

    @Query("DELETE FROM backup_history WHERE id = :id")
    suspend fun delete(id: Long): Int
}