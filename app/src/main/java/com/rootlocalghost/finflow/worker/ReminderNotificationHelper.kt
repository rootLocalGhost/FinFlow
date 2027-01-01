package com.rootlocalghost.finflow.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.rootlocalghost.finflow.MainActivity
import com.rootlocalghost.finflow.R
import com.rootlocalghost.finflow.domain.model.NotificationQuickAction
import com.rootlocalghost.finflow.domain.model.UserPreferences

object ReminderNotificationHelper {

    const val CHANNEL_ID = "finflow_smart_reminders"
    const val BUDGET_CHANNEL_ID = "finflow_budget_alerts"
    const val NOTIFICATION_ID = 4021
    const val MONEY_PROMPT_NOTIFICATION_ID = 4350
    private const val BUDGET_ALERT_BASE_ID = 4200
    private const val AUTO_BILL_NOTIFICATION_ID = 4199
    private const val OVERDUE_DEBT_NOTIFICATION_ID = 4299
    const val ACTION_SNOOZE_30M = "com.rootlocalghost.finflow.ACTION_SNOOZE_30M"
    const val ACTION_DISMISS_BUDGET_ALERT = "com.rootlocalghost.finflow.ACTION_DISMISS_BUDGET_ALERT"
    const val EXTRA_NOTIFICATION_ID = "com.rootlocalghost.finflow.EXTRA_NOTIFICATION_ID"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val reminderChannel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.reminder_channel_desc)
                enableVibration(true)
            }
            val budgetChannel = NotificationChannel(
                BUDGET_CHANNEL_ID,
                context.getString(R.string.budget_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.budget_channel_desc)
                enableVibration(true)
            }
            manager.createNotificationChannel(reminderChannel)
            manager.createNotificationChannel(budgetChannel)
        }
    }

    fun showOverdueDebtNotification(
        context: Context,
        overdueCount: Int,
        topPersonName: String,
        totalOverdueFormatted: String
    ): Boolean {
        if (overdueCount <= 0 || !hasNotificationPermission(context)) return false
        createNotificationChannel(context)
        val openDebtsIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_DEBTS, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            OVERDUE_DEBT_NOTIFICATION_ID,
            openDebtsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = if (overdueCount == 1) {
            "Overdue Receivable: $topPersonName"
        } else {
            "$overdueCount Overdue Receivables"
        }
        val body = "$totalOverdueFormatted uncollected past 30 days. Tap to follow up."
        val notification = NotificationCompat.Builder(context, BUDGET_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_finflow)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(OVERDUE_DEBT_NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showBudgetAlertNotification(
        context: Context,
        categoryId: Long,
        categoryName: String,
        percentUsed: Int,
        isExceeded: Boolean,
        spentFormatted: String,
        limitFormatted: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val notificationId = BUDGET_ALERT_BASE_ID + (categoryId.toInt() and 0x7FFF)
        val title = if (isExceeded) {
            context.getString(R.string.budget_alert_title_exceeded, categoryName, percentUsed)
        } else {
            context.getString(R.string.budget_alert_title_warning, categoryName, percentUsed)
        }
        val body = context.getString(R.string.budget_alert_body, spentFormatted, limitFormatted)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_DISMISS_BUDGET_ALERT
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 1000,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, BUDGET_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_finflow)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setOngoing(true)
            .setAutoCancel(false)
            .addAction(
                R.drawable.ic_notification_finflow,
                context.getString(R.string.budget_alert_dismiss),
                dismissPendingIntent
            )
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(
                notificationId,
                notification
            )
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun dismissBudgetAlertNotification(context: Context, notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }

    fun showAutoBillLoggedNotification(
        context: Context,
        count: Int,
        titlesSummary: String
    ): Boolean {
        if (count <= 0 || !hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val title = if (count == 1) {
            "Recurring bill auto-logged"
        } else {
            "$count recurring bills auto-logged"
        }
        val body = "Recorded for this cycle: $titlesSummary"

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            AUTO_BILL_NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, BUDGET_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_finflow)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(AUTO_BILL_NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun dismissReminderNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    fun showReminderNotification(context: Context, prefs: UserPreferences? = null): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val config = prefs?.customNotificationConfig
        val title = config?.customTitle?.trim()?.takeIf { it.isNotEmpty() }
            ?: context.getString(R.string.reminder_title)
        val body = config?.customBody?.trim()?.takeIf { it.isNotEmpty() }
            ?: context.getString(R.string.reminder_body)

        val openQuickLogIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_QUICK_LOG, true)
        }

        val contentPendingIntent = PendingIntent.getActivity(
            context,
            1001,
            openQuickLogIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_finflow)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)

        val actions = config?.enabledActions ?: setOf(NotificationQuickAction.LOG_EXPENSE)
        actions.take(3).forEachIndexed { idx, action ->
            when (action) {
                NotificationQuickAction.LOG_EXPENSE -> {
                    val pi = PendingIntent.getActivity(
                        context,
                        1010 + idx,
                        openQuickLogIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    builder.addAction(R.drawable.ic_notification_finflow, action.label, pi)
                }
                NotificationQuickAction.OPEN_CHAT -> {
                    val chatIntent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra(MainActivity.EXTRA_OPEN_CHAT, true)
                    }
                    val pi = PendingIntent.getActivity(
                        context,
                        1020 + idx,
                        chatIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    builder.addAction(R.drawable.ic_notification_finflow, action.label, pi)
                }
                NotificationQuickAction.OPEN_DEBTS -> {
                    val debtsIntent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra(MainActivity.EXTRA_OPEN_DEBTS, true)
                    }
                    val pi = PendingIntent.getActivity(
                        context,
                        1030 + idx,
                        debtsIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    builder.addAction(R.drawable.ic_notification_finflow, action.label, pi)
                }
                NotificationQuickAction.SNOOZE_30M -> {
                    val snoozeIntent = Intent(context, ReminderAlarmReceiver::class.java).apply {
                        this.action = ACTION_SNOOZE_30M
                    }
                    val pi = PendingIntent.getBroadcast(
                        context,
                        1040 + idx,
                        snoozeIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    builder.addAction(R.drawable.ic_notification_finflow, action.label, pi)
                }
            }
        }

        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showMoneyAllocationPromptNotification(
        context: Context,
        amountFormatted: String,
        sourceName: String
    ): Boolean {
        return showInlineReplyMoneyNotification(
            context = context,
            title = "Received $amountFormatted ($sourceName)",
            body = "What do you want to do with the money? Reply to build a plan.",
            replyHint = "e.g., save 20%, rest for bills & food"
        )
    }

    fun showMoneyCheckInPromptNotification(
        context: Context,
        detail: String = "What have you done with the money? Reply to log or update your plan."
    ): Boolean {
        return showInlineReplyMoneyNotification(
            context = context,
            title = "Quick Money Check-In",
            body = detail,
            replyHint = "e.g., spent 350 on lunch, paid rent"
        )
    }

    private fun showInlineReplyMoneyNotification(
        context: Context,
        title: String,
        body: String,
        replyHint: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val openHomeIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            MONEY_PROMPT_NOTIFICATION_ID,
            openHomeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val remoteInput = RemoteInput.Builder(MoneyReplyReceiver.KEY_MONEY_REPLY_TEXT)
            .setLabel(replyHint)
            .build()

        val replyIntent = Intent(context, MoneyReplyReceiver::class.java).apply {
            action = MoneyReplyReceiver.ACTION_REPLY_MONEY_PROMPT
            putExtra(EXTRA_NOTIFICATION_ID, MONEY_PROMPT_NOTIFICATION_ID)
        }
        val replyFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val replyPendingIntent = PendingIntent.getBroadcast(
            context,
            MONEY_PROMPT_NOTIFICATION_ID + 1,
            replyIntent,
            replyFlags
        )

        val replyAction = NotificationCompat.Action.Builder(
            R.drawable.ic_notification_finflow,
            "Reply",
            replyPendingIntent
        ).addRemoteInput(remoteInput).build()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_finflow)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(replyAction)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(MONEY_PROMPT_NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showMoneyReplyResultNotification(
        context: Context,
        notificationId: Int,
        resultText: String
    ) {
        if (!hasNotificationPermission(context)) return
        createNotificationChannel(context)
        val openHomeIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openHomeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_finflow)
            .setContentTitle("FinFlow Money Studio")
            .setContentText(resultText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(resultText))
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked before delivery.
        }
    }
}
