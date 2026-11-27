package com.example.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.FinFlowApplication
import com.example.data.preferences.PreferencesDataStore
import java.util.Calendar

class SmartReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? FinFlowApplication
        val prefs = PreferencesDataStore(applicationContext).getPreferencesOnce()

        // Always process due recurring bills & budget alert thresholds cleanly
        app?.repository?.let { repo ->
            runCatching {
                repo.processDueRecurringBills()
                repo.evaluateBudgetThresholdsForCurrentMonth()
            }
        }

        val isMaintenanceOnly = inputData.getBoolean(KEY_MAINTENANCE_ONLY, false)
        if (isMaintenanceOnly || !prefs.remindersEnabled) {
            return Result.success()
        }

        if (!prefs.customNotificationConfig.customSchedulesEnabled) {
            val now = Calendar.getInstance()
            val hour = now.get(Calendar.HOUR_OF_DAY)
            val minute = now.get(Calendar.MINUTE)
            if (!prefs.isWithinQuietHours(hour, minute)) {
                ReminderNotificationHelper.showReminderNotification(applicationContext, prefs)
            }
        }

        ReminderScheduler.scheduleNextAlarmFallback(applicationContext, prefs)
        return Result.success()
    }

    companion object {
        const val KEY_MAINTENANCE_ONLY = "maintenance_only"
    }
}
