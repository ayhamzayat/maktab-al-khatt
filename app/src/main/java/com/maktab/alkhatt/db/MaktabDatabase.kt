package com.maktab.alkhatt.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.maktab.alkhatt.db.converters.Converters
import com.maktab.alkhatt.db.dao.*
import com.maktab.alkhatt.model.*

@Database(
    entities = [
        Account::class,
        SavedNumber::class,
        Denomination::class,
        Transaction::class,
        Movement::class,
        Cashbox::class,
        UssdTemplate::class,
        Setting::class,
        ExchangeRate::class,
        BackupHistory::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class MaktabDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun savedNumberDao(): SavedNumberDao
    abstract fun denominationDao(): DenominationDao
    abstract fun transactionDao(): TransactionDao
    abstract fun movementDao(): MovementDao
    abstract fun cashboxDao(): CashboxDao
    abstract fun ussdTemplateDao(): UssdTemplateDao
    abstract fun settingDao(): SettingDao
    abstract fun exchangeRateDao(): ExchangeRateDao
    abstract fun backupHistoryDao(): BackupHistoryDao

    companion object {
        @Volatile private var INSTANCE: MaktabDatabase? = null

        fun getInstance(context: Context): MaktabDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MaktabDatabase::class.java,
                    "maktab_database.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}