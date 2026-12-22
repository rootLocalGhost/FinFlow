package com.rootlocalghost.finflow.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rootlocalghost.finflow.data.preferences.PreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        if (intent?.action == ReminderNotificationHelper.ACTION_SNOOZE_30M) {
            ReminderNotificationHelper.dismissReminderNotification(appContext)
            ReminderScheduler.scheduleSnoozeAlarm(appContext, delayMinutes = 30)
            return
        }
        if (intent?.action == ReminderNotificationHelper.ACTION_DISMISS_BUDGET_ALERT) {
            val notifId = intent.getIntExtra(ReminderNotificationHelper.EXTRA_NOTIFICATION_ID, -1)
            if (notifId != -1) {
                ReminderNotificationHelper.dismissBudgetAlertNotification(appContext, notifId)
            }
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesDataStore(appContext).getPreferencesOnce()
                if (prefs.remindersEnabled) {
                    val now = Calendar.getInstance()
                    if (!prefs.isWithinQuietHours(
                            now.get(Calendar.HOUR_OF_DAY),
                            now.get(Calendar.MINUTE)
                        )
                    ) {
                        ReminderNotificationHelper.showReminderNotification(appContext, prefs)
                    }
                    ReminderScheduler.scheduleNextAlarmFallback(appContext, prefs)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
