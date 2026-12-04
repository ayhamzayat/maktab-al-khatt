package com.maktab.alkhatt

import android.app.Application
import android.content.Context
import com.maktab.alkhatt.db.MaktabDatabase
import com.maktab.alkhatt.datastore.SettingsDataStore
import com.maktab.alkhatt.di.AppModule
import com.maktab.alkhatt.repository.AccountRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MaktabApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MaktabApplication)
            modules(AppModule)
        }
        initializeDatabase()
    }

    private fun initializeDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            MaktabDatabase.getInstance(this@MaktabApplication)
            SettingsDataStore.getInstance(this@MaktabApplication)
        }
    }

    companion object {
        lateinit var instance: MaktabApplication
            private set

        fun getInstance(): MaktabApplication = instance
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        instance = this
    }
}