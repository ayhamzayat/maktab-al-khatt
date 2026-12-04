package com.maktab.alkhatt.db.converters

import androidx.room.TypeConverter
import com.maktab.alkhatt.model.*
import java.time.Instant

class Converters {

    @TypeConverter
    fun fromInstant(value: Long?): Instant? {
        return value?.let { Instant.ofEpochMilli(it) }
    }

    @TypeConverter
    fun fromInstant(value: Instant?): Long? {
        return value?.toEpochMilli()
    }

    @TypeConverter
    fun fromCompany(value: String?): Company? {
        return value?.let { Company.valueOf(it) }
    }

    @TypeConverter
    fun fromCompany(value: Company?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromOperationType(value: String?): OperationType? {
        return value?.let { OperationType.valueOf(it) }
    }

    @TypeConverter
    fun fromOperationType(value: OperationType?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromPaymentMethod(value: String?): PaymentMethod? {
        return value?.let { PaymentMethod.valueOf(it) }
    }

    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromTransactionStatus(value: String?): TransactionStatus? {
        return value?.let { TransactionStatus.valueOf(it) }
    }

    @TypeConverter
    fun fromTransactionStatus(value: TransactionStatus?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromMovementType(value: String?): MovementType? {
        return value?.let { MovementType.valueOf(it) }
    }

    @TypeConverter
    fun fromMovementType(value: MovementType?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromAccountType(value: String?): AccountType? {
        return value?.let { AccountType.valueOf(it) }
    }

    @TypeConverter
    fun fromAccountType(value: AccountType?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromPartyRole(value: String?): PartyRole? {
        return value?.let { PartyRole.valueOf(it) }
    }

    @TypeConverter
    fun fromPartyRole(value: PartyRole?): String? {
        return value?.name
    }
}