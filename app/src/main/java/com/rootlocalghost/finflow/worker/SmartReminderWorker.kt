package com.rootlocalghost.finflow.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rootlocalghost.finflow.FinFlowApplication
import com.rootlocalghost.finflow.data.preferences.PreferencesDataStore
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.util.Formatters
import kotlinx.coroutines.flow.first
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
                val overdue = repo.allDebtsOwed.first().filter {
                    it.direction == DebtDirection.OWED_BY_OTHERS && it.isOverdue()
                }
                if (overdue.isNotEmpty()) {
                    val total = overdue.sumOf { it.remainingAmount }
                    ReminderNotificationHelper.showOverdueDebtNotification(
                        context = applicationContext,
                        overdueCount = overdue.size,
                        topPersonName = overdue.first().personName,
                        totalOverdueFormatted = Formatters.formatMoney(total, prefs.currencySymbol)
                    )
                }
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
                if (prefs.aiProactivePromptsEnabled) {
                    ReminderNotificationHelper.showMoneyCheckInPromptNotification(applicationContext)
                } else {
                    ReminderNotificationHelper.showReminderNotification(applicationContext, prefs)
                }
            }
        }

        ReminderScheduler.scheduleNextAlarmFallback(applicationContext, prefs)
        return Result.success()
    }

    companion object {
        const val KEY_MAINTENANCE_ONLY = "maintenance_only"
    }
}
