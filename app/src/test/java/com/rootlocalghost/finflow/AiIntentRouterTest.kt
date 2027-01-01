package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.domain.ai.AiIntentRouter
import com.rootlocalghost.finflow.domain.ai.AiToolScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiIntentRouterTest {

    @Test
    fun settingsOnlyPromptsExcludeFinanceContext() {
        val scope = AiIntentRouter.route("Switch to black mode and JetBrains Mono font")
        assertEquals(AiToolScope.SETTINGS_ONLY, scope)
        assertFalse(scope.includesFinanceContextHeader)
    }

    @Test
    fun nextMonthIncomeQuestionRoutesToFinanceQuery() {
        val scope = AiIntentRouter.route("What will I earn next month?")
        assertEquals(AiToolScope.FINANCE_QUERY, scope)
        assertTrue(scope.includesFinanceContextHeader)
    }

    @Test
    fun expensePlanRequestRoutesToMoneyPlanning() {
        val scope = AiIntentRouter.route("Make an expense plan for my salary")
        assertEquals(AiToolScope.MONEY_PLANNING, scope)
    }

    @Test
    fun quickLogWithNumberRoutesToQuickLog() {
        val scope = AiIntentRouter.route("Spent 350 on groceries")
        assertEquals(AiToolScope.QUICK_LOG, scope)
    }

    @Test
    fun attachmentsAlwaysRouteToFullScope() {
        val scope = AiIntentRouter.route("turn on dark mode", hasAttachments = true)
        assertEquals(AiToolScope.FULL, scope)
    }
}
