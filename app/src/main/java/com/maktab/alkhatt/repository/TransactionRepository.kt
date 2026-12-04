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
class TransactionRepository @Inject constructor(
    private val db: MaktabDatabase,
    private val accountRepository: AccountRepository,
    private val settingsDataStore: SettingsDataStore
) {

    val transactionDao = db.transactionDao()
    val movementDao = db.movementDao()
    val cashboxDao = db.cashboxDao()
    val denominationDao = db.denominationDao()
    val ussdTemplateDao = db.ussdTemplateDao()

    suspend fun initializeCashbox(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cashbox = cashboxDao.get() ?: Cashbox()
            cashboxDao.insert(cashbox)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCashboxFlow() = cashboxDao.getFlow()

    suspend fun getDenominations(company: Company, type: OperationType): Flow<List<Denomination>> =
        denominationDao.getByCompanyAndType(company, type)

    suspend fun getAllDenominations(): List<Denomination> = denominationDao.getAllActive()

    suspend fun addDenomination(denomination: Denomination): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val id = denominationDao.insert(denomination)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateDenomination(denomination: Denomination): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            denominationDao.update(denomination.copy(updatedAt = Instant.now()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDenomination(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            denominationDao.delete(denominationDao.getById(id)!!)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setDenominationActive(id: Long, active: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            denominationDao.setActive(id, active)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUssdTemplate(company: Company, type: OperationType): Flow<String> =
        settingsDataStore.getUssdTemplate(company, type)

    suspend fun setUssdTemplate(company: Company, type: OperationType, template: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            settingsDataStore.setUssdTemplate(company, type, template)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildUssdCode(template: String, phoneNumber: String, amount: Long): String {
        return template
            .replace("%NUMBER", phoneNumber)
            .replace("%AMOUNT", amount.toString())
    }

    private fun identifyCompany(phoneNumber: String): Company? {
        return PhoneValidator.identifyCompany(phoneNumber)
    }

    private fun validatePhoneNumber(phoneNumber: String): Boolean {
        return PhoneValidator.isValidSyrianMobile(phoneNumber)
    }

    @Suppress("UNUSED_PARAMETER")
    suspend fun processSale(
        accountId: Long,
        company: Company,
        operationType: OperationType,
        phoneNumber: String,
        denominationId: Long,
        amount: Long,
        paymentMethod: PaymentMethod,
        isDemo: Boolean,
        note: String
    ): Result<Transaction> = withContext(Dispatchers.IO) {
        try {
            if (!validatePhoneNumber(phoneNumber)) {
                return@withContext Result.failure(IllegalArgumentException("رقم هاتف غير صالح"))
            }

            val identifiedCompany = identifyCompany(phoneNumber)
            if (identifiedCompany != company) {
                return@withContext Result.failure(IllegalArgumentException("الرقم لا يتبع الشركة المختارة"))
            }

            val commissionRate = settingsDataStore.commissionRate.firstOrNull() ?: 2.0
            val denomination = if (denominationId > 0) denominationDao.getById(denominationId) else null
            val cost = denomination?.cost ?: 0L
            val commissionAmount = (amount * commissionRate / 100).toLong()

            val template = settingsDataStore.getUssdTemplate(company, operationType).firstOrNull()
                ?: getDefaultUssdTemplate(company, operationType)
            val ussdCode = buildUssdCode(template, phoneNumber, amount)

            val status = if (isDemo) TransactionStatus.DEMO else TransactionStatus.UNKNOWN

            val transaction = Transaction(
                accountId = accountId,
                company = company,
                operationType = operationType,
                phoneNumber = phoneNumber,
                denominationId = denominationId,
                amount = amount,
                cost = cost,
                commissionRate = commissionRate,
                commissionAmount = commissionAmount,
                paymentMethod = paymentMethod,
                status = status,
                ussdCode = ussdCode,
                isDemo = isDemo,
                note = note
            )

            val transactionId = transactionDao.insert(transaction)

            val movements = mutableListOf<Movement>()

            if (paymentMethod == PaymentMethod.CASH) {
                movements.add(Movement(
                    accountId = accountId,
                    movementType = if (operationType == OperationType.UNITS || operationType == OperationType.CASH)
                        MovementType.SALE_CASH else MovementType.SALE_CASH,
                    amount = amount,
                    isCash = true,
                    note = "بيع ${operationType.name} - ${company.name}",
                    transactionId = transactionId
                ))

                cashboxDao.adjustBalance(amount, Instant.now())
            } else {
                movements.add(Movement(
                    accountId = accountId,
                    movementType = if (operationType == OperationType.UNITS || operationType == OperationType.CASH)
                        MovementType.SALE_CREDIT else MovementType.SALE_CREDIT,
                    amount = amount,
                    isCash = false,
                    note = "بيع آجل ${operationType.name} - ${company.name}",
                    transactionId = transactionId
                ))
            }

            movements.add(Movement(
                accountId = accountId,
                movementType = MovementType.PURCHASE_CASH,
                amount = cost,
                isCash = true,
                note = "كلفة ${operationType.name} - ${company.name}",
                transactionId = transactionId
            ))
            cashboxDao.adjustBalance(-cost, Instant.now())

            cashboxDao.adjustPendingCommission(commissionAmount, Instant.now())

            movementDao.insertAll(movements)
            accountRepository.adjustCustomerBalance(accountId, if (paymentMethod == PaymentMethod.CASH) amount else -amount)

            Result.success(transaction.copy(id = transactionId))
        } catch (e: Exception) {
            Result.failure(e)
        }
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

    suspend fun updateTransactionStatus(transactionId: Long, status: TransactionStatus, response: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val transaction = transactionDao.getById(transactionId) ?: return@withContext Result.failure(IllegalArgumentException("معاملة غير موجودة"))
            val updated = transaction.copy(
                status = status,
                response = response,
                executedAt = Instant.now()
            )
            transactionDao.update(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun executeUssd(transactionId: Long): Result<String> = withContext(Dispatchers.IO) {
        try {
            val transaction = transactionDao.getById(transactionId) ?: return@withContext Result.failure(IllegalArgumentException("معاملة غير موجودة"))
            if (transaction.isDemo) {
                return@withContext Result.failure(IllegalStateException("لا يمكن تنفيذ عملية تجريبية"))
            }
            Result.success(transaction.ussdCode)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendCommission(): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val cashbox = cashboxDao.get() ?: return@withContext Result.failure(IllegalStateException("الصندوق غير مهيأ"))
            val commission = cashbox.pendingCommission
            if (commission <= 0) {
                return@withContext Result.success(0L)
            }
            cashboxDao.clearPendingCommission(Instant.now())
            Result.success(commission)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addMovement(
        accountId: Long,
        movementType: MovementType,
        amount: Long,
        isCash: Boolean,
        note: String
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val movement = Movement(
                accountId = accountId,
                movementType = movementType,
                amount = amount,
                isCash = isCash,
                note = note
            )
            val id = movementDao.insert(movement)
            if (isCash) {
                when (movementType) {
                    MovementType.RECEIPT, MovementType.SALE_CASH -> cashboxDao.adjustBalance(amount, Instant.now())
                    MovementType.PAYMENT, MovementType.PURCHASE_CASH -> cashboxDao.adjustBalance(-amount, Instant.now())
                    else -> Unit
                }
            }
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getTransactionsFlow(): Flow<List<Transaction>> = transactionDao.getRecentFlow(100)

    fun getTransactionsByAccount(accountId: Long): Flow<List<Transaction>> = transactionDao.getByAccountId(accountId)

    fun getTransactionsByDateRange(start: Instant, end: Instant): Flow<List<Transaction>> = transactionDao.getByDateRange(start, end)

    fun getMovementsByAccount(accountId: Long): Flow<List<Movement>> = movementDao.getByAccountId(accountId)

    fun getMovementsByDateRange(start: Instant, end: Instant): Flow<List<Movement>> = movementDao.getByDateRange(start, end)

    suspend fun getDailyReport(date: Instant): ReportData = withContext(Dispatchers.IO) {
        val startOfDay = LocalDate.ofInstant(date, ZoneId.systemDefault()).atStartOfDay(ZoneId.systemDefault()).toInstant()
        val endOfDay = startOfDay.plusSeconds(86400)

        val transactions = transactionDao.getByDateRange(startOfDay, endOfDay).first()
        val movements = movementDao.getByDateRange(startOfDay, endOfDay).first()

        val sales = transactions.filter { it.paymentMethod == PaymentMethod.CASH && !it.isDemo }.sumOf { it.amount }
        val creditSales = transactions.filter { it.paymentMethod == PaymentMethod.DEBT && !it.isDemo }.sumOf { it.amount }
        val costs = transactions.filter { !it.isDemo }.sumOf { it.cost }
        val commission = transactions.filter { !it.isDemo }.sumOf { it.commissionAmount }

        ReportData(
            date = date,
            totalSales = sales,
            totalCreditSales = creditSales,
            totalCosts = costs,
            totalCommission = commission,
            netProfit = sales - costs,
            transactionsCount = transactions.size,
            movements = movements
        )
    }

    suspend fun getMonthlyReport(year: Int, month: Int): ReportData = withContext(Dispatchers.IO) {
        val start = LocalDate.of(year, month, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()
        val end = start.plusSeconds((LocalDate.of(year, month, 1).lengthOfMonth() * 86400L))

        val transactions = transactionDao.getByDateRange(start, end).first()
        val movements = movementDao.getByDateRange(start, end).first()

        val sales = transactions.filter { it.paymentMethod == PaymentMethod.CASH && !it.isDemo }.sumOf { it.amount }
        val creditSales = transactions.filter { it.paymentMethod == PaymentMethod.DEBT && !it.isDemo }.sumOf { it.amount }
        val costs = transactions.filter { !it.isDemo }.sumOf { it.cost }
        val commission = transactions.filter { !it.isDemo }.sumOf { it.commissionAmount }

        ReportData(
            date = start,
            totalSales = sales,
            totalCreditSales = creditSales,
            totalCosts = costs,
            totalCommission = commission,
            netProfit = sales - costs,
            transactionsCount = transactions.size,
            movements = movements
        )
    }

    suspend fun getPeriodStats(start: Instant, end: Instant): PeriodStats = withContext(Dispatchers.IO) {
        val transactions = transactionDao.getByDateRange(start, end).first()

        val byCompany = mutableMapOf<Company, CompanyStats>()
        val byType = mutableMapOf<OperationType, TypeStats>()

        transactions.filter { !it.isDemo }.forEach { t ->
            val companyStat = byCompany.getOrPut(t.company) { CompanyStats() }.apply {
                count++
                if (t.paymentMethod == PaymentMethod.CASH) cashSales += t.amount
                else creditSales += t.amount
                costs += t.cost
                commission += t.commissionAmount
            }

            val typeStat = byType.getOrPut(t.operationType) { TypeStats() }.apply {
                count++
                if (t.paymentMethod == PaymentMethod.CASH) cashSales += t.amount
                else creditSales += t.amount
                costs += t.cost
            }
        }

        PeriodStats(byCompany = byCompany, byType = byType)
    }

    data class ReportData(
        val date: Instant,
        val totalSales: Long,
        val totalCreditSales: Long,
        val totalCosts: Long,
        val totalCommission: Long,
        val netProfit: Long,
        val transactionsCount: Int,
        val movements: List<Movement>
    )

    data class CompanyStats(
        var count: Int = 0,
        var cashSales: Long = 0,
        var creditSales: Long = 0,
        var costs: Long = 0,
        var commission: Long = 0
    )

    data class TypeStats(
        var count: Int = 0,
        var cashSales: Long = 0,
        var creditSales: Long = 0,
        var costs: Long = 0
    )

    data class PeriodStats(
        val byCompany: Map<Company, CompanyStats>,
        val byType: Map<OperationType, TypeStats>
    )
}