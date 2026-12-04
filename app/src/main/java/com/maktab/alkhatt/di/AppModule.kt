package com.maktab.alkhatt.di

import android.content.Context
import com.maktab.alkhatt.db.MaktabDatabase
import com.maktab.alkhatt.datastore.SettingsDataStore
import com.maktab.alkhatt.repository.AccountRepository
import com.maktab.alkhatt.repository.BackupRepository
import com.maktab.alkhatt.repository.SettingsRepository
import com.maktab.alkhatt.repository.TransactionRepository
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import com.maktab.alkhatt.ui.backup.BackupViewModel
import com.maktab.alkhatt.ui.cashbox.CashboxViewModel
import com.maktab.alkhatt.ui.customers.CustomersViewModel
import com.maktab.alkhatt.ui.main.MainViewModel
import com.maktab.alkhatt.ui.pin.PinLockViewModel
import com.maktab.alkhatt.ui.reports.ReportsViewModel
import com.maktab.alkhatt.ui.sale.SaleViewModel
import com.maktab.alkhatt.ui.settings.SettingsViewModel
import com.maktab.alkhatt.ui.welcome.WelcomeViewModel
import com.maktab.alkhatt.ui.transactions.TransactionsViewModel
import org.koin.dsl.module

val AppModule = module {
    single<MaktabDatabase> { MaktabDatabase.getInstance(androidContext()) }
    single<SettingsDataStore> { SettingsDataStore.getInstance(androidContext()) }

    single { AccountRepository(get(), get()) }
    single { TransactionRepository(get(), get(), get()) }
    single { SettingsRepository(get()) }
    single { BackupRepository(androidContext(), get(), get<MaktabDatabase>().backupHistoryDao()) }

    viewModel { MainViewModel(get(), get(), get()) }
    viewModel { WelcomeViewModel(get(), get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { SaleViewModel(get(), get(), get()) }
    viewModel { CustomersViewModel(get(), get()) }
    viewModel { CashboxViewModel(get(), get()) }
    viewModel { ReportsViewModel(get()) }
    viewModel { BackupViewModel(get()) }
    viewModel { PinLockViewModel(get()) }
    viewModel { TransactionsViewModel(get()) }
}
