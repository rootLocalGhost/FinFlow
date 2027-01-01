package com.rootlocalghost.finflow.domain.ai

import com.rootlocalghost.finflow.domain.model.ThemeMode

sealed interface LocalFastPathAction {
    data class SetTheme(val mode: ThemeMode, val amoledBlack: Boolean, val reply: String, val badge: String) : LocalFastPathAction
    data class SetDynamicColor(val enabled: Boolean, val reply: String, val badge: String) : LocalFastPathAction
    data class SetSmoothMotion(val enabled: Boolean, val reply: String, val badge: String) : LocalFastPathAction
    data class SetHarmonizeColors(val enabled: Boolean, val reply: String, val badge: String) : LocalFastPathAction
    data object ShowCurrentBalance : LocalFastPathAction
    data object TriggerLocalBackup : LocalFastPathAction
}

/**
 * Handles deterministic commands locally with 0 AI tokens and <10 ms latency.
 * Never sends financial data over the network.
 */
object LocalCommandFastPath {

    private val compoundJoiners = listOf(" and ", " then ", " also ", ",", ";")

    fun match(input: String): LocalFastPathAction? {
        val raw = input.trim().lowercase().replace(Regex("[.!?]+$"), "").trim()
        if (raw.isEmpty() || raw.length > 64) return null

        // Leave compound multi-step requests to Gemini for full orchestration.
        if (compoundJoiners.any { raw.contains(it) }) return null

        return when {
            raw in setOf(
                "turn on black mode", "enable black mode", "black mode", "switch to black mode",
                "turn on amoled mode", "enable amoled mode", "amoled mode", "switch to amoled",
                "turn on amoled dark mode", "switch to amoled dark mode"
            ) -> LocalFastPathAction.SetTheme(
                mode = ThemeMode.DARK,
                amoledBlack = true,
                reply = "Switched to **Black (AMOLED)** mode.",
                badge = "Black mode enabled"
            )

            raw in setOf(
                "turn on dark mode", "enable dark mode", "dark mode", "switch to dark mode",
                "go dark", "use dark theme"
            ) -> LocalFastPathAction.SetTheme(
                mode = ThemeMode.DARK,
                amoledBlack = false,
                reply = "Switched to **Dark** mode.",
                badge = "Dark mode enabled"
            )

            raw in setOf(
                "turn on light mode", "enable light mode", "light mode", "switch to light mode",
                "turn off dark mode", "disable dark mode", "use light theme"
            ) -> LocalFastPathAction.SetTheme(
                mode = ThemeMode.LIGHT,
                amoledBlack = false,
                reply = "Switched to **Light** mode.",
                badge = "Light mode enabled"
            )

            raw in setOf(
                "system theme", "use system theme", "follow system theme", "switch to system theme",
                "auto theme"
            ) -> LocalFastPathAction.SetTheme(
                mode = ThemeMode.SYSTEM,
                amoledBlack = false,
                reply = "Switched to **System** theme mode.",
                badge = "System theme enabled"
            )

            raw in setOf(
                "enable dynamic colors", "enable dynamic color", "turn on dynamic colors",
                "turn on material you", "enable material you"
            ) -> LocalFastPathAction.SetDynamicColor(
                enabled = true,
                reply = "Enabled **Material You dynamic colors**.",
                badge = "Dynamic colors ON"
            )

            raw in setOf(
                "disable dynamic colors", "disable dynamic color", "turn off dynamic colors",
                "turn off material you", "use signature lime", "signature lime"
            ) -> LocalFastPathAction.SetDynamicColor(
                enabled = false,
                reply = "Switched back to **Signature Lime** palette.",
                badge = "Signature Lime ON"
            )

            raw in setOf(
                "enable smooth motion", "turn on smooth motion", "enable 120hz", "turn on 120hz"
            ) -> LocalFastPathAction.SetSmoothMotion(
                enabled = true,
                reply = "Enabled **Smooth Motion** high refresh rate.",
                badge = "Smooth Motion ON"
            )

            raw in setOf(
                "disable smooth motion", "turn off smooth motion", "disable 120hz", "turn off 120hz"
            ) -> LocalFastPathAction.SetSmoothMotion(
                enabled = false,
                reply = "Disabled **Smooth Motion** high refresh rate.",
                badge = "Smooth Motion OFF"
            )

            raw in setOf(
                "harmonize charts", "enable harmonize colors", "turn on harmonize colors"
            ) -> LocalFastPathAction.SetHarmonizeColors(
                enabled = true,
                reply = "Enabled **Harmonize Category Colors**.",
                badge = "Harmonized colors ON"
            )

            raw in setOf(
                "what is my balance", "what's my balance", "whats my balance", "current balance",
                "my balance", "show my balance", "show balance", "check balance"
            ) -> LocalFastPathAction.ShowCurrentBalance

            raw in setOf(
                "backup now", "create backup", "create local backup", "save backup",
                "save snapshot", "take snapshot"
            ) -> LocalFastPathAction.TriggerLocalBackup

            else -> null
        }
    }
}
