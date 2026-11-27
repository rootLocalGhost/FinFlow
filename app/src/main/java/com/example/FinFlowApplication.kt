package com.example

import android.app.Application
import com.example.data.ai.ByokGeminiClient
import com.example.data.preferences.PreferencesDataStore
import com.example.data.repository.FinanceRepository
import com.example.security.TinkGeminiKeyVault
import com.example.worker.ReminderNotificationHelper
import com.example.worker.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FinFlowApplication : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val preferencesDataStore: PreferencesDataStore by lazy {
        PreferencesDataStore(this)
    }

    val keyVault: TinkGeminiKeyVault by lazy {
        TinkGeminiKeyVault(this)
    }

    val geminiClient: ByokGeminiClient by lazy {
        ByokGeminiClient(keyVault)
    }

    val repository: FinanceRepository by lazy {
        FinanceRepository(this, preferencesDataStore)
    }

    override fun onCreate() {
        super.onCreate()
        ReminderNotificationHelper.createNotificationChannel(this)
        ReminderScheduler.ensureDailyMaintenanceWork(this)
        applicationScope.launch {
            repository.ensureDefaultCategories()
            repository.processDueRecurringBills()
            repository.evaluateBudgetThresholdsForCurrentMonth()
        }
    }
}
