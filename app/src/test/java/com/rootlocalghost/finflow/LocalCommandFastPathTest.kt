package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.domain.ai.LocalCommandFastPath
import com.rootlocalghost.finflow.domain.ai.LocalFastPathAction
import com.rootlocalghost.finflow.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalCommandFastPathTest {

    @Test
    fun matchesDarkAndBlackModesLocally() {
        val dark = LocalCommandFastPath.match("turn on dark mode") as LocalFastPathAction.SetTheme
        assertEquals(ThemeMode.DARK, dark.mode)
        assertEquals(false, dark.amoledBlack)

        val black = LocalCommandFastPath.match("switch to black mode!") as LocalFastPathAction.SetTheme
        assertEquals(ThemeMode.DARK, black.mode)
        assertEquals(true, black.amoledBlack)
    }

    @Test
    fun matchesBalanceAndBackupLocally() {
        assertTrue(LocalCommandFastPath.match("what is my balance?") is LocalFastPathAction.ShowCurrentBalance)
        assertTrue(LocalCommandFastPath.match("backup now") is LocalFastPathAction.TriggerLocalBackup)
    }

    @Test
    fun skipsCompoundRequestsForGemini() {
        assertNull(LocalCommandFastPath.match("turn on dark mode and show my food spending"))
    }
}
