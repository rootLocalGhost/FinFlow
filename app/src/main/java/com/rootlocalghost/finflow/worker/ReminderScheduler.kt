package com.rootlocalghost.finflow.worker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.rootlocalghost.finflow.domain.model.CustomReminderSchedule
import com.rootlocalghost.finflow.domain.model.UserPreferences
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private const val UNIQUE_WORK_NAME = "finflow_periodic_smart_reminders"
    private const val UNIQUE_MAINTENANCE_WORK_NAME = "finflow_daily_finance_maintenance"
    private const val ALARM_REQUEST_CODE = 5109
    private const val SNOOZE_REQUEST_CODE = 5110

    fun ensureDailyMaintenanceWork(context: Context) {
        val input = androidx.work.Data.Builder()
            .putBoolean(SmartReminderWorker.KEY_MAINTENANCE_ONLY, true)
            .build()
        val request = PeriodicWorkRequestBuilder<SmartReminderWorker>(
            6L,
            TimeUnit.HOURS,
            30L,
            TimeUnit.MINUTES
        )
            .setInputData(input)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_MAINTENANCE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun syncReminders(context: Context, prefs: UserPreferences) {
        if (!prefs.remindersEnabled) {
            cancelAll(context)
            return
        }

        val frequency = prefs.reminderFrequencyPerDay.coerceIn(1, 6)
        val activeMinutes = computeActiveWindowMinutes(prefs)
        val intervalMinutes = (activeMinutes / frequency).coerceAtLeast(15L)

        val periodicRequest = PeriodicWorkRequestBuilder<SmartReminderWorker>(
            intervalMinutes,
            TimeUnit.MINUTES,
            15L,
            TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            periodicRequest
        )

        scheduleNextAlarmFallback(context, prefs)
    }

    fun scheduleNextAlarmFallback(context: Context, prefs: UserPreferences) {
        if (!prefs.remindersEnabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val customConfig = prefs.customNotificationConfig

        val triggerMillis: Long? = if (customConfig.customSchedulesEnabled) {
            computeNextCustomTriggerMillis(prefs, customConfig.schedules)
        } else {
            computeNextAutoTriggerMillis(prefs)
        }

        if (triggerMillis == null) return

        val pendingIntent = buildAlarmPendingIntent(context, ALARM_REQUEST_CODE)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerMillis,
            pendingIntent
        )
    }

    fun scheduleSnoozeAlarm(context: Context, delayMinutes: Int = 30) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerMillis = System.currentTimeMillis() + delayMinutes * 60_000L
        val pendingIntent = buildAlarmPendingIntent(context, SNOOZE_REQUEST_CODE)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerMillis,
            pendingIntent
        )
    }

    fun cancelAll(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        alarmManager?.cancel(buildAlarmPendingIntent(context, ALARM_REQUEST_CODE))
        alarmManager?.cancel(buildAlarmPendingIntent(context, SNOOZE_REQUEST_CODE))
    }

    private fun computeNextCustomTriggerMillis(
        prefs: UserPreferences,
        schedules: List<CustomReminderSchedule>,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        val active = schedules.filter { it.enabled && it.daysOfWeek.isNotEmpty() }
        if (active.isEmpty()) return null

        var earliest: Long? = null
        val base = Calendar.getInstance().apply { timeInMillis = nowMillis }

        for (dayOffset in 0..7) {
            val candidateDay = (base.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val dow = candidateDay.get(Calendar.DAY_OF_WEEK)

            for (sched in active) {
                if (dow !in sched.daysOfWeek) continue
                if (prefs.isWithinQuietHours(sched.hour, sched.minute)) continue

                val trigger = (candidateDay.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, sched.hour)
                    set(Calendar.MINUTE, sched.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (trigger.timeInMillis > nowMillis + 5_000L) {
                    if (earliest == null || trigger.timeInMillis < earliest) {
                        earliest = trigger.timeInMillis
                    }
                }
            }
            if (earliest != null) break
        }
        return earliest
    }

    private fun computeNextAutoTriggerMillis(prefs: UserPreferences): Long {
        val frequency = prefs.reminderFrequencyPerDay.coerceIn(1, 6)
        val activeMinutes = computeActiveWindowMinutes(prefs)
        val intervalMinutes = (activeMinutes / frequency).coerceAtLeast(30L)

        val triggerCal = Calendar.getInstance().apply {
            add(Calendar.MINUTE, intervalMinutes.toInt())
        }

        if (prefs.isWithinQuietHours(
                triggerCal.get(Calendar.HOUR_OF_DAY),
                triggerCal.get(Calendar.MINUTE)
            )
        ) {
            val endHour = prefs.quietHoursEndHour
            val endMin = prefs.quietHoursEndMinute
            val adjusted = Calendar.getInstance().apply {
                timeInMillis = triggerCal.timeInMillis
                set(Calendar.HOUR_OF_DAY, endHour)
                set(Calendar.MINUTE, endMin)
                set(Calendar.SECOND, 0)
                if (timeInMillis <= triggerCal.timeInMillis) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            triggerCal.timeInMillis = adjusted.timeInMillis
        }
        return triggerCal.timeInMillis
    }

    private fun buildAlarmPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun computeActiveWindowMinutes(prefs: UserPreferences): Long {
        val start = prefs.quietHoursStartHour * 60 + prefs.quietHoursStartMinute
        val end = prefs.quietHoursEndHour * 60 + prefs.quietHoursEndMinute
        val quietDuration = when {
            start == end -> 0
            start < end -> end - start
            else -> (24 * 60 - start) + end
        }
        val active = (24 * 60 - quietDuration).coerceAtLeast(60)
        return active.toLong()
    }
}
