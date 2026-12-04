package com.maktab.alkhatt.di

import android.content.Context
import com.maktab.alkhatt.db.MaktabDatabase
import com.maktab.alkhatt.datastore.SettingsDataStore
import com.maktab.alkhatt.repository.AccountRepository
import com.maktab.alkhatt.repository.BackupRepository
import com.maktab.alkhatt.repository.SettingsRepository
import com.maktab.alkhatt.repository.TransactionRepository
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val AppModule = module {
    single<MaktabDatabase> { MaktabDatabase.getInstance(androidContext()) }
    single<SettingsDataStore> { SettingsDataStore.getInstance(androidContext()) }

    single<AccountRepository> { AccountRepository(get(), get()) }
    single<TransactionRepository> { TransactionRepository(get(), get(), get()) }
    single<SettingsRepository> { SettingsRepository(get()) }
    single<BackupRepository> { BackupRepository(androidContext(), get(), get().backupHistoryDao()) }

    viewModel { MainViewModel(get(), get(), get(), get()) }
    viewModel { WelcomeViewModel(get(), get()) }
    viewModel { SettingsViewModel(get(), get()) }
    viewModel { SaleViewModel(get(), get(), get()) }
    viewModel { CustomersViewModel(get(), get()) }
    viewModel { CashboxViewModel(get(), get()) }
    viewModel { ReportsViewModel(get()) }
    viewModel { BackupViewModel(get()) }
    viewModel { PinLockViewModel(get(), get()) }
}