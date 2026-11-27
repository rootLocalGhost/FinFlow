package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.example.ui.FinFlowApp
import com.example.ui.viewmodel.FinFlowViewModel

class MainActivity : AppCompatActivity() {

    private val viewModel: FinFlowViewModel by viewModels {
        FinFlowViewModel.Factory(application as FinFlowApplication)
    }

    private var quickLogLaunchCounter by mutableIntStateOf(0)
    private var openChatLaunchCounter by mutableIntStateOf(0)
    private var openDebtsLaunchCounter by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        handleNavigationIntent(intent)

        setContent {
            FinFlowApp(
                viewModel = viewModel,
                launchQuickLogSignal = quickLogLaunchCounter,
                launchChatSignal = openChatLaunchCounter,
                launchDebtsSignal = openDebtsLaunchCounter
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNavigationIntent(intent)
    }

    private fun handleNavigationIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(EXTRA_OPEN_QUICK_LOG, false)) {
            intent.removeExtra(EXTRA_OPEN_QUICK_LOG)
            quickLogLaunchCounter++
        }
        if (intent.getBooleanExtra(EXTRA_OPEN_CHAT, false)) {
            intent.removeExtra(EXTRA_OPEN_CHAT)
            openChatLaunchCounter++
        }
        if (intent.getBooleanExtra(EXTRA_OPEN_DEBTS, false)) {
            intent.removeExtra(EXTRA_OPEN_DEBTS)
            openDebtsLaunchCounter++
        }
    }

    companion object {
        const val EXTRA_OPEN_QUICK_LOG = "com.aistudio.finflow.EXTRA_OPEN_QUICK_LOG"
        const val EXTRA_OPEN_CHAT = "com.aistudio.finflow.EXTRA_OPEN_CHAT"
        const val EXTRA_OPEN_DEBTS = "com.aistudio.finflow.EXTRA_OPEN_DEBTS"
    }
}
