package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.data.repository.FinanceRepository
import com.rootlocalghost.finflow.domain.model.BudgetAlertLevel
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.CategoryBudgetStatus
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.DebtOwed
import com.rootlocalghost.finflow.domain.model.GeminiModelTier
import com.rootlocalghost.finflow.domain.model.HomeSection
import com.rootlocalghost.finflow.domain.model.IncomeCycleStatus
import com.rootlocalghost.finflow.domain.model.IncomeFrequency
import com.rootlocalghost.finflow.domain.model.IncomeSource
import com.rootlocalghost.finflow.domain.model.IncomeSourcePayment
import com.rootlocalghost.finflow.domain.model.MonthSummary
import com.rootlocalghost.finflow.domain.model.PayoffTimingRecommendation
import com.rootlocalghost.finflow.domain.model.RecurringBill
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.UserPreferences
import com.rootlocalghost.finflow.domain.util.CalculatorEngine
import com.rootlocalghost.finflow.domain.util.FinancialAdvisoryEngine
import com.rootlocalghost.finflow.domain.util.IncomeScheduleCalculator
import com.rootlocalghost.finflow.domain.util.MultimodalMediaHelper
import com.rootlocalghost.finflow.domain.util.RecurringAndAlertEvaluator
import com.rootlocalghost.finflow.domain.util.SqliteBackupValidator
import com.rootlocalghost.finflow.domain.util.VoiceTransactionParser
import com.rootlocalghost.finflow.security.TinkGeminiKeyVault
import com.rootlocalghost.finflow.ui.theme.resolveCategoryColorArgb
import com.rootlocalghost.finflow.ui.viewmodel.FinFlowUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

    @Test
    fun calculator_evaluatesPrecedenceCorrectly() {
        assertEquals(210.0, CalculatorEngine.evaluate("120+45×2")!!, 0.001)
        assertEquals(12.5, CalculatorEngine.evaluate("25÷2")!!, 0.001)
        assertEquals(150.75, CalculatorEngine.evaluate("200-49.25")!!, 0.001)
        assertNull(CalculatorEngine.evaluate("10÷0"))
    }

    @Test
    fun quietHours_handlesOvernightAndDaytimeRanges() {
        val overnight = UserPreferences(
            quietHoursStartHour = 23,
            quietHoursStartMinute = 0,
            quietHoursEndHour = 8,
            quietHoursEndMinute = 0
        )
        assertTrue(overnight.isWithinQuietHours(23, 30))
        assertTrue(overnight.isWithinQuietHours(3, 15))
        assertFalse(overnight.isWithinQuietHours(8, 0))
        assertFalse(overnight.isWithinQuietHours(14, 30))

        val daytime = UserPreferences(
            quietHoursStartHour = 13,
            quietHoursStartMinute = 0,
            quietHoursEndHour = 15,
            quietHoursEndMinute = 0
        )
        assertTrue(daytime.isWithinQuietHours(13, 45))
        assertFalse(daytime.isWithinQuietHours(15, 0))
    }

    @Test
    fun categoryBudgetStatus_detectsNearingAndOverLimit() {
        val dining = Category(
            id = 1L,
            name = "Food & Dining",
            iconKey = "restaurant",
            colorHex = 0xFFE65100L,
            type = TransactionType.EXPENSE
        )
        val safe = CategoryBudgetStatus(
            category = dining,
            monthlyLimit = 10000.0,
            spentAmount = 6000.0,
            warningThresholdPercent = 80
        )
        assertEquals(60, safe.percentUsed)
        assertFalse(safe.isNearingLimit)
        assertFalse(safe.isOverLimit)

        val nearing = safe.copy(spentAmount = 8500.0)
        assertEquals(85, nearing.percentUsed)
        assertTrue(nearing.isNearingLimit)
        assertFalse(nearing.isOverLimit)
        assertEquals(1500.0, nearing.remainingAmount, 0.001)

        val exceeded = safe.copy(spentAmount = 11200.0)
        assertTrue(exceeded.isNearingLimit)
        assertTrue(exceeded.isOverLimit)
        assertEquals(-1200.0, exceeded.remainingAmount, 0.001)
    }

    @Test
    fun debtOwed_computesRemainingRepaidAndNetBalance() {
        val receivable = DebtOwed(
            id = 1L,
            personName = "Rafiq",
            totalAmount = 5000.0,
            paidAmount = 1250.0,
            direction = DebtDirection.OWED_BY_OTHERS
        )
        val payable = DebtOwed(
            id = 2L,
            personName = "Nadia",
            totalAmount = 2000.0,
            paidAmount = 500.0,
            direction = DebtDirection.OWED_TO_OTHERS
        )
        assertEquals(3750.0, receivable.remainingAmount, 0.001)
        assertEquals(0.25f, receivable.repaidFraction, 0.001f)
        assertEquals(1500.0, payable.remainingAmount, 0.001)

        val state = FinFlowUiState(
            totalOwedToMe = receivable.remainingAmount,
            totalIOweOthers = payable.remainingAmount
        )
        assertEquals(2250.0, state.netDebtBalance, 0.001)

        val overpaid = receivable.copy(paidAmount = 6000.0, isSettled = true)
        assertEquals(0.0, overpaid.remainingAmount, 0.001)
        assertEquals(1.0f, overpaid.repaidFraction, 0.001f)
    }

    @Test
    fun voiceParser_extractsAmountTypeAndCategory() {
        val categories = listOf(
            Category(id = 1L, name = "Groceries", iconKey = "shopping_cart", colorHex = 0xFF2E7D32L, type = TransactionType.EXPENSE),
            Category(id = 2L, name = "Freelance", iconKey = "laptop_mac", colorHex = 0xFF00838FL, type = TransactionType.INCOME),
            Category(id = 3L, name = "Emergency Fund", iconKey = "shield", colorHex = 0xFFD84315L, type = TransactionType.SAVINGS)
        )

        val exp = VoiceTransactionParser.parseDeterministic("Spent 500 on groceries", categories)
        assertEquals(500.0, exp.amount!!, 0.001)
        assertEquals(TransactionType.EXPENSE, exp.type)
        assertEquals(1L, exp.categoryId)

        val inc = VoiceTransactionParser.parseDeterministic("Earned 2000 from tutoring", categories)
        assertEquals(2000.0, inc.amount!!, 0.001)
        assertEquals(TransactionType.INCOME, inc.type)
        assertEquals(2L, inc.categoryId)

        val sav = VoiceTransactionParser.parseDeterministic("Saved 1500 to emergency fund", categories)
        assertEquals(1500.0, sav.amount!!, 0.001)
        assertEquals(TransactionType.SAVINGS, sav.type)
        assertEquals(3L, sav.categoryId)
    }

    @Test
    fun categoryDeduplication_removesCaseAndWhitespaceDuplicates() {
        val raw = listOf(
            Category(id = 1L, name = "Groceries", iconKey = "shopping_cart", colorHex = 0xFF000000L, type = TransactionType.EXPENSE),
            Category(id = 2L, name = "  groceries ", iconKey = "shopping_cart", colorHex = 0xFF000000L, type = TransactionType.EXPENSE),
            Category(id = 3L, name = "Groceries", iconKey = "shopping_cart", colorHex = 0xFF000000L, type = TransactionType.INCOME)
        )
        val deduped = FinanceRepository.deduplicateCategoryList(raw)
        assertEquals(2, deduped.size)
        assertEquals(listOf(1L, 3L), deduped.map { it.id })
    }

    @Test
    fun incomeScheduleCalculator_tracksOutsideWindowPayoutsAndVariance() {
        val source = IncomeSource(
            id = 10L,
            name = "Primary Salary",
            expectedAmount = 50000.0,
            expectedStartDay = 1,
            expectedEndDay = 5,
            frequency = IncomeFrequency.MONTHLY
        )
        val paidLateCal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 12, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val payments = listOf(
            IncomeSourcePayment(
                id = 1L,
                sourceId = 10L,
                amount = 52000.0,
                receivedAt = paidLateCal.timeInMillis
            )
        )
        val summary = IncomeScheduleCalculator.summarizeSource(
            source = source,
            allPayments = payments,
            year = 2026,
            month = Calendar.NOVEMBER,
            nowMillis = paidLateCal.timeInMillis
        )
        assertEquals(IncomeCycleStatus.RECEIVED_LATE, summary.cycleStatus)
        assertEquals(52000.0, summary.receivedThisMonth, 0.001)
        assertEquals(2000.0, summary.varianceAmount, 0.001)
        assertEquals("1st – 5th monthly", summary.windowLabel)
    }

    @Test
    fun financialAdvisoryEngine_prioritizesPayNowVsDeferToIncomeSource() {
        val summary = MonthSummary(
            year = 2026,
            month = Calendar.NOVEMBER,
            totalIncome = 10000.0,
            totalExpense = 6000.0,
            totalSavings = 0.0,
            balanceAdjustments = 0.0
        ) // netBalance = 4000 -> 15% buffer (600) -> safeSpend = 3400
        val smallPayable = DebtOwed(
            id = 1L,
            personName = "Karim",
            totalAmount = 1500.0,
            paidAmount = 0.0,
            direction = DebtDirection.OWED_TO_OTHERS,
            dueDate = 1000L
        )
        val largePayable = DebtOwed(
            id = 2L,
            personName = "Tania",
            totalAmount = 12000.0,
            paidAmount = 0.0,
            direction = DebtDirection.OWED_TO_OTHERS,
            dueDate = 2000L
        )
        val salarySource = IncomeSource(
            id = 5L,
            name = "Salary",
            expectedAmount = 45000.0,
            expectedStartDay = 1,
            expectedEndDay = 5
        )
        val sourceSummary = IncomeScheduleCalculator.summarizeSource(
            source = salarySource,
            allPayments = emptyList(),
            year = 2026,
            month = Calendar.NOVEMBER
        )

        val advisory = FinancialAdvisoryEngine.buildAdvisory(
            monthSummary = summary,
            currencySymbol = "৳",
            budgetStatuses = emptyList(),
            debts = listOf(largePayable, smallPayable),
            incomeSummaries = listOf(sourceSummary)
        )

        assertEquals(2, advisory.debtRecommendations.size)
        val first = advisory.debtRecommendations[0]
        val second = advisory.debtRecommendations[1]
        assertEquals("Karim", first.debt.personName)
        assertEquals(PayoffTimingRecommendation.PAY_NOW, first.timing)
        assertEquals("Tania", second.debt.personName)
        assertEquals(PayoffTimingRecommendation.DEFER_TO_PAYOUT, second.timing)
        assertEquals("Salary", second.fundingSourceName)
    }

    @Test
    fun sqliteBackupValidator_verifiesMagicHeaderAndRequiredTables() {
        val validHeader = "SQLite format 3\u0000extra_bytes".toByteArray(Charsets.US_ASCII)
        val invalidHeader = "Not a SQLite database".toByteArray(Charsets.US_ASCII)
        val shortHeader = "SQLite".toByteArray(Charsets.US_ASCII)

        assertTrue(SqliteBackupValidator.hasValidSqliteHeader(validHeader))
        assertFalse(SqliteBackupValidator.hasValidSqliteHeader(invalidHeader))
        assertFalse(SqliteBackupValidator.hasValidSqliteHeader(shortHeader))

        assertTrue(SqliteBackupValidator.hasRequiredSchemaTables(setOf("categories", "transactions", "debts_owed")))
        assertFalse(SqliteBackupValidator.hasRequiredSchemaTables(setOf("categories")))
        assertFalse(SqliteBackupValidator.hasRequiredSchemaTables(emptySet()))
    }

    @Test
    fun resolveCategoryColorArgb_respectsSemanticVsHarmonizedModes() {
        val rawHex = 0xFFE65100L
        val primary = 0xFF0B6E4F.toInt()
        val secondary = 0xFF436457.toInt()
        val tertiary = 0xFF396374.toInt()

        val semanticArgb = resolveCategoryColorArgb(
            categoryColorHex = rawHex,
            categoryId = 2L,
            categoryType = TransactionType.EXPENSE,
            harmonize = false,
            primaryArgb = primary,
            secondaryArgb = secondary,
            tertiaryArgb = tertiary,
            isDarkTheme = false
        )
        assertEquals(rawHex.toInt(), semanticArgb)

        val harmonizedLightArgb = resolveCategoryColorArgb(
            categoryColorHex = rawHex,
            categoryId = 2L,
            categoryType = TransactionType.EXPENSE,
            harmonize = true,
            primaryArgb = primary,
            secondaryArgb = secondary,
            tertiaryArgb = tertiary,
            isDarkTheme = false
        )
        val harmonizedDarkArgb = resolveCategoryColorArgb(
            categoryColorHex = rawHex,
            categoryId = 2L,
            categoryType = TransactionType.EXPENSE,
            harmonize = true,
            primaryArgb = primary,
            secondaryArgb = secondary,
            tertiaryArgb = tertiary,
            isDarkTheme = true
        )
        assertNotEquals(rawHex.toInt(), harmonizedLightArgb)
        assertNotEquals(harmonizedLightArgb, harmonizedDarkArgb)
    }

    @Test
    fun recurringBillEvaluator_enforcesDueDayAndMonthlyIdempotency() {
        val bill = RecurringBill(
            id = 1L,
            title = "Fiber Internet",
            amount = 1200.0,
            categoryId = 3L,
            dueDayOfMonth = 10,
            autoLogEnabled = true,
            isActive = true,
            lastLoggedYearMonth = "2026-10"
        )

        assertFalse(RecurringAndAlertEvaluator.isBillDueForAutoLog(bill, currentDayOfMonth = 9, currentYearMonth = "2026-11"))
        assertTrue(RecurringAndAlertEvaluator.isBillDueForAutoLog(bill, currentDayOfMonth = 10, currentYearMonth = "2026-11"))

        val alreadyLogged = bill.copy(lastLoggedYearMonth = "2026-11")
        assertFalse(RecurringAndAlertEvaluator.isBillDueForAutoLog(alreadyLogged, currentDayOfMonth = 15, currentYearMonth = "2026-11"))

        val paused = bill.copy(isActive = false)
        assertFalse(RecurringAndAlertEvaluator.isBillDueForAutoLog(paused, currentDayOfMonth = 15, currentYearMonth = "2026-11"))
    }

    @Test
    fun budgetAlertTransition_progressesOnlyUpwardWithoutDuplicates() {
        val category = Category(
            id = 5L,
            name = "Dining",
            iconKey = "restaurant",
            colorHex = 0xFFE65100L,
            type = TransactionType.EXPENSE
        )
        val under80 = CategoryBudgetStatus(category, monthlyLimit = 1000.0, spentAmount = 700.0, warningThresholdPercent = 80)
        val at85 = under80.copy(spentAmount = 850.0)
        val at105 = under80.copy(spentAmount = 1050.0)

        assertNull(RecurringAndAlertEvaluator.evaluateBudgetAlertTransition(under80, BudgetAlertLevel.NONE))
        assertEquals(BudgetAlertLevel.WARNING_80, RecurringAndAlertEvaluator.evaluateBudgetAlertTransition(at85, BudgetAlertLevel.NONE))
        assertNull(RecurringAndAlertEvaluator.evaluateBudgetAlertTransition(at85, BudgetAlertLevel.WARNING_80))
        assertEquals(BudgetAlertLevel.EXCEEDED_100, RecurringAndAlertEvaluator.evaluateBudgetAlertTransition(at105, BudgetAlertLevel.WARNING_80))
        assertNull(RecurringAndAlertEvaluator.evaluateBudgetAlertTransition(at105, BudgetAlertLevel.EXCEEDED_100))
    }

    @Test
    fun byokGeminiKeyVault_masksKeyPreviewAndProvidesModelIds() {
        assertEquals("AIza••••••••WXYZ", TinkGeminiKeyVault.buildMaskedPreview("AIzaSyDummyKey123456WXYZ"))
        assertEquals("••••ab", TinkGeminiKeyVault.buildMaskedPreview("1234ab"))
        assertEquals("gemini-flash-lite-latest", GeminiModelTier.FLASH.modelId)
        assertEquals("gemini-2.5-pro", GeminiModelTier.PRO.modelId)
    }

    @Test
    fun voiceParser_normalizesBengaliDigitsAndBanglaTranscripts() {
        assertEquals("12345.67", VoiceTransactionParser.normalizeDigits("১২৩৪৫.৬৭"))

        val categories = listOf(
            Category(id = 1L, name = "Groceries", iconKey = "shopping_cart", colorHex = 0xFF2E7D32L, type = TransactionType.EXPENSE),
            Category(id = 2L, name = "Freelance", iconKey = "laptop_mac", colorHex = 0xFF00838FL, type = TransactionType.INCOME),
            Category(id = 3L, name = "Emergency Fund", iconKey = "shield", colorHex = 0xFFD84315L, type = TransactionType.SAVINGS)
        )

        val banglaExp = VoiceTransactionParser.parseDeterministic("বাজারে ৫০০ টাকা খরচ", categories)
        assertEquals(500.0, banglaExp.amount!!, 0.001)
        assertEquals(TransactionType.EXPENSE, banglaExp.type)
        assertEquals(1L, banglaExp.categoryId)

        val banglaInc = VoiceTransactionParser.parseDeterministic("টিউশনি থেকে ২৫০০ টাকা আয়", categories)
        assertEquals(2500.0, banglaInc.amount!!, 0.001)
        assertEquals(TransactionType.INCOME, banglaInc.type)
        assertEquals(2L, banglaInc.categoryId)
    }

    @Test
    fun userPreferences_effectiveGeminiModelId_prefersSelectedOrFallsBackToTier() {
        val custom = UserPreferences(
            geminiModelTier = GeminiModelTier.FLASH,
            selectedGeminiModelId = "gemini-2.5-pro"
        )
        assertEquals("gemini-2.5-pro", custom.effectiveGeminiModelId)

        val blankFallback = UserPreferences(
            geminiModelTier = GeminiModelTier.PRO,
            selectedGeminiModelId = "   "
        )
        assertEquals("gemini-2.5-pro", blankFallback.effectiveGeminiModelId)
    }

    @Test
    fun multimodalMediaHelper_validatesImageAndMediaSizeLimits() {
        assertFalse(MultimodalMediaHelper.validateAttachmentSizeBytes(0L, isImage = true))
        assertTrue(
            MultimodalMediaHelper.validateAttachmentSizeBytes(
                MultimodalMediaHelper.MAX_IMAGE_ENCODED_BYTES,
                isImage = true
            )
        )
        assertFalse(
            MultimodalMediaHelper.validateAttachmentSizeBytes(
                MultimodalMediaHelper.MAX_IMAGE_ENCODED_BYTES + 1L,
                isImage = true
            )
        )
        assertTrue(
            MultimodalMediaHelper.validateAttachmentSizeBytes(
                MultimodalMediaHelper.MAX_MEDIA_RAW_BYTES,
                isImage = false
            )
        )
        assertFalse(
            MultimodalMediaHelper.validateAttachmentSizeBytes(
                MultimodalMediaHelper.MAX_MEDIA_RAW_BYTES + 1L,
                isImage = false
            )
        )
    }

    @Test
    fun homeSectionPreferences_defaultAllVisibleAndDistinctHarmonizedSlots() {
        val defaults = UserPreferences()
        assertEquals(14, HomeSection.entries.size)
        assertTrue(defaults.homeShowBalanceCard)
        assertTrue(defaults.homeShowMoneyStudio)
        assertTrue(defaults.homeShowPinnedStudio)
        assertTrue(defaults.homeShowQuickActions)
        assertTrue(defaults.homeShowQuickMetrics)
        assertTrue(defaults.homeShowSafeToSpend)
        assertTrue(defaults.homeShowSavingsGoals)
        assertFalse(defaults.homeShowSmartAdvisory)
        assertTrue(defaults.monthlyBudgetsEnabled)
        assertTrue(defaults.homeShowRecurringBills)
        assertTrue(defaults.homeShowDebtsSummary)
        assertTrue(defaults.homeShowSpendingChart)
        assertTrue(defaults.homeShowCashFlowTrend)
        assertTrue(defaults.homeShowRecentActivity)
        assertTrue(defaults.floatingGeminiPillTransparent)

        val primary = 0xFF0B6E4F.toInt()
        val secondary = 0xFF436457.toInt()
        val tertiary = 0xFF396374.toInt()
        val slotColors = (0 until 5).map { slot ->
            resolveCategoryColorArgb(
                categoryColorHex = 0xFFE65100L,
                categoryId = slot.toLong(),
                categoryType = TransactionType.EXPENSE,
                harmonize = true,
                primaryArgb = primary,
                secondaryArgb = secondary,
                tertiaryArgb = tertiary,
                isDarkTheme = false,
                slotIndex = slot
            )
        }
        assertEquals(5, slotColors.distinct().size)
    }

    @Test
    fun debtOwed_detectsOneMonthUncollectedOverdueAndPrioritizesAdvisory() {
        val now = System.currentTimeMillis()
        val thirtyFiveDaysAgo = now - (35L * 24L * 60L * 60L * 1000L)
        val fiveDaysAgo = now - (5L * 24L * 60L * 60L * 1000L)

        val overdueReceivable = DebtOwed(
            id = 1L,
            personName = "Rahim",
            totalAmount = 2000.0,
            paidAmount = 0.0,
            direction = DebtDirection.OWED_BY_OTHERS,
            createdAt = thirtyFiveDaysAgo
        )
        val freshReceivable = DebtOwed(
            id = 2L,
            personName = "Karim",
            totalAmount = 1500.0,
            paidAmount = 0.0,
            direction = DebtDirection.OWED_BY_OTHERS,
            createdAt = fiveDaysAgo
        )
        val settledReceivable = overdueReceivable.copy(id = 3L, isSettled = true, paidAmount = 2000.0)

        assertTrue(overdueReceivable.isOverdue(now))
        assertTrue(overdueReceivable.daysUncollected(now) >= 35)
        assertFalse(freshReceivable.isOverdue(now))
        assertFalse(settledReceivable.isOverdue(now))

        val advisory = FinancialAdvisoryEngine.buildAdvisory(
            monthSummary = MonthSummary(year = 2026, month = 10, totalIncome = 20000.0, totalExpense = 5000.0),
            currencySymbol = "৳",
            budgetStatuses = emptyList(),
            debts = listOf(freshReceivable, overdueReceivable),
            incomeSummaries = emptyList()
        )
        assertTrue(advisory.debtRecommendations.isNotEmpty())
        assertTrue(advisory.debtRecommendations.first().headline.startsWith("Overdue:"))
        assertEquals(overdueReceivable.id, advisory.debtRecommendations.first().debt.id)
    }

    @Test
    fun monthSummary_carriesOverOpeningBalanceAndCumulativeSavings() {
        val summary = MonthSummary(
            year = 2026,
            month = Calendar.DECEMBER,
            totalIncome = 10000.0,
            totalExpense = 2500.0,
            totalSavings = 1000.0,
            balanceAdjustments = 500.0,
            openingBalance = 15000.0,
            cumulativeSavings = 6000.0
        )
        assertEquals(6500.0, summary.cashFlowNet, 0.001)
        assertEquals(22000.0, summary.netBalance, 0.001)
        assertEquals(6000.0, summary.cumulativeSavings, 0.001)

        // Saving 1000 in a month with 0 income/expense reduces spendable netBalance by 1000
        val savingsOnly = MonthSummary(
            year = 2026,
            month = Calendar.DECEMBER,
            totalIncome = 0.0,
            totalExpense = 0.0,
            totalSavings = 1000.0,
            openingBalance = 0.0,
            cumulativeSavings = 1000.0
        )
        assertEquals(-1000.0, savingsOnly.netBalance, 0.001)
    }

    @Test
    fun calculator_handlesLeadingUnaryAndInvalidOperators() {
        assertEquals(5.0, CalculatorEngine.evaluate("-5+10")!!, 0.001)
        assertEquals(-100.0, CalculatorEngine.evaluate("-100")!!, 0.001)
        assertEquals(5.0, CalculatorEngine.evaluate("×5")!!, 0.001)
    }

    @Test
    fun voiceParser_prefersPriceOverItemQuantity() {
        val cats = listOf(
            Category(1L, "Food & Dining", "restaurant", 0xFFE06D53, TransactionType.EXPENSE, true),
            Category(2L, "Salary", "work", 0xFF0E8A5F, TransactionType.INCOME, true)
        )
        val parsed = VoiceTransactionParser.parseDeterministic("2 coffees for 300", cats)
        assertEquals(300.0, parsed.amount!!, 0.001)
        assertEquals(TransactionType.EXPENSE, parsed.type)
    }

    @Test
    fun categoryBudgetStatus_roundsPercentUsedConsistently() {
        val cat = Category(1L, "Food", "restaurant", 0xFFE06D53, TransactionType.EXPENSE)
        val nearThreshold = CategoryBudgetStatus(
            category = cat,
            monthlyLimit = 1000.0,
            spentAmount = 799.0,
            warningThresholdPercent = 80
        )
        assertEquals(80, nearThreshold.percentUsed)
        assertTrue(nearThreshold.isNearingLimit)
    }

    @Test
    fun transaction_supportsRefundLinkAndForeignCurrencyMetadata() {
        val fxTx = com.rootlocalghost.finflow.domain.model.Transaction(
            id = 10L,
            amount = 12000.0,
            type = TransactionType.EXPENSE,
            categoryId = 1L,
            note = "Hotel",
            originalCurrencyCode = "USD",
            originalAmount = 100.0,
            exchangeRate = 120.0
        )
        val refundTx = com.rootlocalghost.finflow.domain.model.Transaction(
            id = 11L,
            amount = 3000.0,
            type = TransactionType.INCOME,
            categoryId = 1L,
            note = "Refund · Hotel",
            refundOfTransactionId = 10L
        )
        assertEquals("USD", fxTx.originalCurrencyCode)
        assertEquals(100.0, fxTx.originalAmount!!, 0.001)
        assertEquals(120.0, fxTx.exchangeRate!!, 0.001)
        assertEquals(10L, refundTx.refundOfTransactionId)
    }
}
