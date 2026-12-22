package com.rootlocalghost.finflow

import android.app.Application
import com.rootlocalghost.finflow.data.ai.ByokGeminiClient
import com.rootlocalghost.finflow.data.preferences.PreferencesDataStore
import com.rootlocalghost.finflow.data.repository.FinanceRepository
import com.rootlocalghost.finflow.security.TinkGeminiKeyVault
import com.rootlocalghost.finflow.worker.ReminderNotificationHelper
import com.rootlocalghost.finflow.worker.ReminderScheduler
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
