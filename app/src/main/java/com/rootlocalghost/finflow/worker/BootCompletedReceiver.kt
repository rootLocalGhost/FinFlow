package com.rootlocalghost.finflow.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rootlocalghost.finflow.data.preferences.PreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val prefs = PreferencesDataStore(context.applicationContext).getPreferencesOnce()
                    if (prefs.remindersEnabled) {
                        ReminderScheduler.syncReminders(context.applicationContext, prefs)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
