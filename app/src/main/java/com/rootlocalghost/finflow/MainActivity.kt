package com.rootlocalghost.finflow

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.rootlocalghost.finflow.ui.FinFlowApp
import com.rootlocalghost.finflow.ui.viewmodel.FinFlowViewModel

import android.os.Build
import android.view.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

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
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(uiState.preferences.unlockHighRefreshRate) {
                applyHighRefreshRate(uiState.preferences.unlockHighRefreshRate)
            }

            FinFlowApp(
                viewModel = viewModel,
                launchQuickLogSignal = quickLogLaunchCounter,
                launchChatSignal = openChatLaunchCounter,
                launchDebtsSignal = openDebtsLaunchCounter
            )
        }
    }

    private fun applyHighRefreshRate(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val display = display
            if (display != null) {
                val modes = display.supportedModes
                val maxMode = if (enabled) {
                    modes.maxByOrNull { it.refreshRate }
                } else null
                val targetRate = maxMode?.refreshRate ?: 0f
                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = maxMode?.modeId ?: 0
                    preferredRefreshRate = if (enabled) targetRate else 0f
                }
            }
        } else {
            @Suppress("DEPRECATION")
            val modes = window.windowManager.defaultDisplay.supportedModes
            val maxRate = if (enabled) modes.maxOfOrNull { it.refreshRate } ?: 120f else 0f
            window.attributes = window.attributes.apply {
                preferredRefreshRate = maxRate
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onAppForegrounded()
    }

    override fun onStop() {
        super.onStop()
        viewModel.onAppBackgrounded()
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
        const val EXTRA_OPEN_QUICK_LOG = "com.rootlocalghost.finflow.EXTRA_OPEN_QUICK_LOG"
        const val EXTRA_OPEN_CHAT = "com.rootlocalghost.finflow.EXTRA_OPEN_CHAT"
        const val EXTRA_OPEN_DEBTS = "com.rootlocalghost.finflow.EXTRA_OPEN_DEBTS"
    }
}
