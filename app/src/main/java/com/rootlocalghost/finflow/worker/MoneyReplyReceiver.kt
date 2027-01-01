package com.rootlocalghost.finflow.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import com.rootlocalghost.finflow.FinFlowApplication
import com.rootlocalghost.finflow.ui.viewmodel.MoneyStudioController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Handles inline replies sent directly from FinFlow's money allocation and check-in notifications.
 */
class MoneyReplyReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REPLY_MONEY_PROMPT) return
        val remoteInput = RemoteInput.getResultsFromIntent(intent) ?: return
        val replyText = remoteInput.getCharSequence(KEY_MONEY_REPLY_TEXT)?.toString()?.trim().orEmpty()
        if (replyText.isEmpty()) return

        val app = context.applicationContext as? FinFlowApplication ?: return
        val pendingResult = goAsync()
        val notificationId = intent.getIntExtra(
            ReminderNotificationHelper.EXTRA_NOTIFICATION_ID,
            ReminderNotificationHelper.MONEY_PROMPT_NOTIFICATION_ID
        )

        app.applicationScope.launch(Dispatchers.IO) {
            try {
                val prefs = app.preferencesDataStore.getPreferencesOnce()
                val controller = MoneyStudioController(
                    context = app,
                    repository = app.repository,
                    preferencesDataStore = app.preferencesDataStore,
                    geminiClient = app.geminiClient
                )
                val result = controller.handlePrompt(
                    prompt = replyText,
                    currencySymbol = prefs.currencySymbol,
                    currencyCode = prefs.currencyCode
                )
                val replyMessage = result.fold(
                    onSuccess = { it.replyText.ifBlank { "Updated your Money Studio plan." } },
                    onFailure = { err -> err.localizedMessage ?: "Open FinFlow to continue." }
                )
                ReminderNotificationHelper.showMoneyReplyResultNotification(
                    context = app,
                    notificationId = notificationId,
                    resultText = replyMessage
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_REPLY_MONEY_PROMPT = "com.rootlocalghost.finflow.ACTION_REPLY_MONEY_PROMPT"
        const val KEY_MONEY_REPLY_TEXT = "key_money_reply_text"
    }
}
