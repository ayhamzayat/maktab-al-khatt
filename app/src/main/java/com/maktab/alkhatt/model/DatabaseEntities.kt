package com.maktab.alkhatt.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.TypeConverters
import com.maktab.alkhatt.db.converters.Converters
import java.time.Instant

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "phone") val phone: String = "",
    @ColumnInfo(name = "whatsapp") val whatsapp: String = "",
    @ColumnInfo(name = "note") val note: String = "",
    @ColumnInfo(name = "opening_balance") val openingBalance: Long = 0,
    @ColumnInfo(name = "current_balance") val currentBalance: Long = 0,
    @ColumnInfo(name = "debt_limit") val debtLimit: Long = 0,
    @ColumnInfo(name = "account_type") val accountType: AccountType = AccountType.SUB,
    @ColumnInfo(name = "party_role") val partyRole: PartyRole = PartyRole.CUSTOMER,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Instant = Instant.now(),
    @ColumnInfo(name = "updated_at") val updatedAt: Instant = Instant.now()
) {
    companion object {
        const val SUPPLIER_NAME = "المورد (سيرياتيل/MTN)"
        const val GENERAL_CUSTOMER_NAME = "زبون عام"
        const val CASHBOX_NAME = "الصندوق"
    }
}

@Entity(tableName = "saved_numbers")
data class SavedNumber(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "account_id", index = true) val accountId: Long,
    @ColumnInfo(name = "number") val number: String,
    @ColumnInfo(name = "city_code") val cityCode: String = "",
    @ColumnInfo(name = "company") val company: Company = Company.SYRIATEL,
    @ColumnInfo(name = "note") val note: String = "",
    @ColumnInfo(name = "is_default") val isDefault: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Instant = Instant.now()
)

@Entity(tableName = "denominations")
data class Denomination(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "company") val company: Company,
    @ColumnInfo(name = "operation_type") val operationType: OperationType,
    @ColumnInfo(name = "value") val value: Long,
    @ColumnInfo(name = "sale_price") val salePrice: Long,
    @ColumnInfo(name = "cost") val cost: Long,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Instant = Instant.now(),
    @ColumnInfo(name = "updated_at") val updatedAt: Instant = Instant.now()
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "account_id", index = true) val accountId: Long,
    @ColumnInfo(name = "company") val company: Company,
    @ColumnInfo(name = "operation_type") val operationType: OperationType,
    @ColumnInfo(name = "phone_number") val phoneNumber: String,
    @ColumnInfo(name = "denomination_id") val denominationId: Long = 0,
    @ColumnInfo(name = "amount") val amount: Long,
    @ColumnInfo(name = "cost") val cost: Long = 0,
    @ColumnInfo(name = "commission_rate") val commissionRate: Double,
    @ColumnInfo(name = "commission_amount") val commissionAmount: Long,
    @ColumnInfo(name = "payment_method") val paymentMethod: PaymentMethod,
    @ColumnInfo(name = "status") val status: TransactionStatus,
    @ColumnInfo(name = "ussd_code") val ussdCode: String = "",
    @ColumnInfo(name = "response") val response: String = "",
    @ColumnInfo(name = "note") val note: String = "",
    @ColumnInfo(name = "is_demo") val isDemo: Boolean,
    @ColumnInfo(name = "created_at") val createdAt: Instant = Instant.now(),
    @ColumnInfo(name = "executed_at") val executedAt: Instant = Instant.now()
)

@Entity(tableName = "movements")
data class Movement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "account_id", index = true) val accountId: Long,
    @ColumnInfo(name = "movement_type") val movementType: MovementType,
    @ColumnInfo(name = "amount") val amount: Long,
    @ColumnInfo(name = "is_cash") val isCash: Boolean,
    @ColumnInfo(name = "note") val note: String = "",
    @ColumnInfo(name = "transaction_id") val transactionId: Long = 0,
    @ColumnInfo(name = "created_at") val createdAt: Instant = Instant.now()
)

@Entity(tableName = "cashbox")
data class Cashbox(
    @PrimaryKey(autoGenerate = true) val id: Long = 1,
    @ColumnInfo(name = "balance") val balance: Long = 0,
    @ColumnInfo(name = "pending_commission") val pendingCommission: Long = 0,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant = Instant.now()
)

@Entity(tableName = "ussd_templates")
data class UssdTemplate(
    @PrimaryKey @ColumnInfo(name = "operation_key") val operationKey: String,
    @ColumnInfo(name = "template") val template: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant = Instant.now()
)

@Entity(tableName = "settings")
data class Setting(
    @PrimaryKey val key: String,
    @ColumnInfo(name = "value") val value: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant = Instant.now()
)

@Entity(tableName = "exchange_rates")
data class ExchangeRate(
    @PrimaryKey val currency: String,
    @ColumnInfo(name = "rate") val rate: Double,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant = Instant.now()
)

@Entity(tableName = "backup_history")
data class BackupHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "file_path") val filePath: String,
    @ColumnInfo(name = "file_size") val fileSize: Long,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "created_at") val createdAt: Instant = Instant.now()
)