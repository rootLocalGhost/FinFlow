package com.rootlocalghost.finflow.domain.util

import com.rootlocalghost.finflow.data.ai.ByokGeminiClient
import com.rootlocalghost.finflow.domain.model.CategoryBudgetStatus
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.DebtOwed
import com.rootlocalghost.finflow.domain.model.DebtPayoffRecommendation
import com.rootlocalghost.finflow.domain.model.FinancialAdvisorySummary
import com.rootlocalghost.finflow.domain.model.GeminiModelTier
import com.rootlocalghost.finflow.domain.model.IncomeCycleStatus
import com.rootlocalghost.finflow.domain.model.IncomeSourceStatusSummary
import com.rootlocalghost.finflow.domain.model.MonthSummary
import com.rootlocalghost.finflow.domain.model.PayoffTimingRecommendation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeout

object FinancialAdvisoryEngine {

    fun buildAdvisory(
        monthSummary: MonthSummary,
        currencySymbol: String,
        budgetStatuses: List<CategoryBudgetStatus>,
        debts: List<DebtOwed>,
        incomeSummaries: List<IncomeSourceStatusSummary>
    ): FinancialAdvisorySummary {
        val currentBalance = monthSummary.netBalance
        val activePayables = debts
            .filter { !it.isSettled && it.direction == DebtDirection.OWED_TO_OTHERS && it.remainingAmount > 0.0 }
            .sortedWith(
                compareBy<DebtOwed> { it.dueDate ?: Long.MAX_VALUE }
                    .thenBy { it.remainingAmount }
            )
        val activeReceivables = debts
            .filter { !it.isSettled && it.direction == DebtDirection.OWED_BY_OTHERS && it.remainingAmount > 0.0 }
            .sortedWith(
                compareByDescending<DebtOwed> { it.isOverdue() }
                    .thenBy { it.dueDate ?: Long.MAX_VALUE }
                    .thenByDescending { it.remainingAmount }
            )

        val upcomingSources = incomeSummaries
            .filter { it.source.isActive }
            .sortedWith(
                compareBy<IncomeSourceStatusSummary> {
                    if (it.cycleStatus == IncomeCycleStatus.IN_WINDOW) 0 else 1
                }.thenBy { it.daysUntilNextWindow }
                    .thenByDescending { it.source.expectedAmount }
            )

        val remainingBudgetCommitments = budgetStatuses
            .sumOf { (it.monthlyLimit - it.spentAmount).coerceAtLeast(0.0) }
        val reserveBuffer = (remainingBudgetCommitments * 0.35).coerceAtLeast(currentBalance.coerceAtLeast(0.0) * 0.15)
        val safeSpend = (currentBalance - reserveBuffer).coerceAtLeast(0.0)

        val overBudgets = budgetStatuses.filter { it.isOverLimit }
        val nearBudgets = budgetStatuses.filter { it.isNearingLimit && !it.isOverLimit }

        val spendingHeadline: String
        val spendingGuidance: String

        when {
            currentBalance <= 0.0 -> {
                val nextSource = upcomingSources.firstOrNull()
                spendingHeadline = "Preserve cash until next inflow"
                spendingGuidance = if (nextSource != null) {
                    "Current balance is ${Formatters.formatMoney(currentBalance, currencySymbol)}. Hold discretionary spending until ${nextSource.source.name} (${nextSource.windowLabel}, ~${Formatters.formatMoney(nextSource.source.expectedAmount, currencySymbol)}) arrives."
                } else {
                    "Current balance is tight (${Formatters.formatMoney(currentBalance, currencySymbol)}). Focus strictly on essentials and follow up on pending receivables."
                }
            }
            overBudgets.isNotEmpty() -> {
                val topOver = overBudgets.first()
                spendingHeadline = "Rebalance ${topOver.category.name} spending"
                spendingGuidance = "${topOver.category.name} is at ${topOver.percentUsed}% of its cap. Cap discretionary spend to ${Formatters.formatMoney(safeSpend, currencySymbol)} for the rest of the cycle."
            }
            nearBudgets.isNotEmpty() -> {
                val topNear = nearBudgets.first()
                spendingHeadline = "Safe to spend: ${Formatters.formatMoney(safeSpend, currencySymbol)}"
                spendingGuidance = "${topNear.category.name} has ${Formatters.formatMoney(topNear.remainingAmount.coerceAtLeast(0.0), currencySymbol)} left (${topNear.percentUsed}% used). Keep remaining budget cushion intact."
            }
            else -> {
                spendingHeadline = "Healthy headroom: ${Formatters.formatMoney(safeSpend, currencySymbol)}"
                spendingGuidance = "After setting aside ${Formatters.formatMoney(reserveBuffer, currencySymbol)} as buffer, you can allocate ${Formatters.formatMoney(safeSpend, currencySymbol)} toward savings or debt payoff."
            }
        }

        val recommendations = mutableListOf<DebtPayoffRecommendation>()
        var simulatedAvailableCash = safeSpend

        activePayables.take(3).forEach { debt ->
            val canPayNow = simulatedAvailableCash >= debt.remainingAmount
            val bestCoveringSource = upcomingSources.firstOrNull {
                it.source.expectedAmount >= debt.remainingAmount
            } ?: upcomingSources.firstOrNull()

            if (canPayNow) {
                simulatedAvailableCash -= debt.remainingAmount
                recommendations.add(
                    DebtPayoffRecommendation(
                        debt = debt,
                        timing = PayoffTimingRecommendation.PAY_NOW,
                        fundingSourceName = bestCoveringSource?.source?.name,
                        headline = "Pay ${debt.personName} (${Formatters.formatMoney(debt.remainingAmount, currencySymbol)}) now",
                        rationale = "Your current balance comfortably covers this without breaching your ${Formatters.formatMoney(reserveBuffer, currencySymbol)} buffer."
                    )
                )
            } else {
                val sourceHint = if (bestCoveringSource != null) {
                    "Fund from ${bestCoveringSource.source.name} (${bestCoveringSource.windowLabel}, ~${Formatters.formatMoney(bestCoveringSource.source.expectedAmount, currencySymbol)})"
                } else {
                    "Wait until your next income inflow before clearing in full"
                }
                val partialHint = if (simulatedAvailableCash >= debt.remainingAmount * 0.25 && simulatedAvailableCash > 0.0) {
                    " You can safely pay ${Formatters.formatMoney(simulatedAvailableCash, currencySymbol)} now and settle the rest after payout."
                } else {
                    ""
                }
                recommendations.add(
                    DebtPayoffRecommendation(
                        debt = debt,
                        timing = PayoffTimingRecommendation.DEFER_TO_PAYOUT,
                        fundingSourceName = bestCoveringSource?.source?.name,
                        headline = "Defer ${debt.personName} (${Formatters.formatMoney(debt.remainingAmount, currencySymbol)})",
                        rationale = "$sourceHint.$partialHint".trim()
                    )
                )
            }
        }

        val overdueReceivables = activeReceivables.filter { it.isOverdue() }
        overdueReceivables.take(2).forEach { receivable ->
            val days = receivable.daysUncollected()
            recommendations.add(
                0,
                DebtPayoffRecommendation(
                    debt = receivable,
                    timing = PayoffTimingRecommendation.FOLLOW_UP_COLLECT,
                    fundingSourceName = null,
                    headline = "Overdue: Collect ${Formatters.formatMoney(receivable.remainingAmount, currencySymbol)} from ${receivable.personName}",
                    rationale = if (receivable.dueDate != null && receivable.dueDate < System.currentTimeMillis()) {
                        "Past due (${Formatters.formatDateChip(receivable.dueDate)}) — follow up now to recover liquid cash."
                    } else {
                        "Uncollected for $days days (1 month+) — send a reminder to recover this balance."
                    }
                )
            )
        }

        activeReceivables.filterNot { it.isOverdue() }.take(2).forEach { receivable ->
            recommendations.add(
                DebtPayoffRecommendation(
                    debt = receivable,
                    timing = PayoffTimingRecommendation.FOLLOW_UP_COLLECT,
                    fundingSourceName = null,
                    headline = "Collect ${Formatters.formatMoney(receivable.remainingAmount, currencySymbol)} from ${receivable.personName}",
                    rationale = "Active receivable that adds ${Formatters.formatMoney(receivable.remainingAmount, currencySymbol)} back to your wallet."
                )
            )
        }

        return FinancialAdvisorySummary(
            spendingHeadline = spendingHeadline,
            spendingGuidance = spendingGuidance,
            safeDiscretionaryBudget = safeSpend,
            debtRecommendations = recommendations
        )
    }

    suspend fun generateGeminiAdvisoryInsight(
        snapshotPrompt: String,
        geminiClient: ByokGeminiClient,
        modelId: String = GeminiModelTier.FLASH.modelId
    ): Result<String> = runCatching {
        withTimeout(60_000L) {
            val prompt = """
                You are FinFlow's concise financial advisor. Respond in clear, concise English.
                Given this exact user financial snapshot, produce a sharp 3-bullet action plan covering:
                1. Where to allocate or cap spending right now.
                2. Which specific debt to pay or collect first, and which income source payout window should fund it (pay now vs wait for next payout).
                3. One high-impact savings tip.
                Keep it under 95 words, plain text bullets starting with "• ", no markdown headers.

                $snapshotPrompt
            """.trimIndent()
            geminiClient.generateText(
                userPrompt = prompt,
                modelId = modelId
            ).getOrThrow()
        }
    }.onFailure {
        if (it is CancellationException) throw it
    }

    suspend fun refineGeminiAdvisoryInsight(
        snapshotPrompt: String,
        previousInsight: String,
        userFeedback: String,
        geminiClient: ByokGeminiClient,
        modelId: String = GeminiModelTier.FLASH.modelId
    ): Result<String> = runCatching {
        withTimeout(60_000L) {
            val prompt = """
                You are FinFlow's concise financial advisor.
                The user reviewed your previous action plan and replied with a correction/preference:
                User reply: "$userFeedback"

                Previous plan:
                $previousInsight

                Live financial snapshot:
                $snapshotPrompt

                Regenerate an updated 3-bullet action plan incorporating the user's feedback.
                Keep it under 95 words, plain text bullets starting with "• ", no markdown headers.
            """.trimIndent()
            geminiClient.generateText(
                userPrompt = prompt,
                modelId = modelId
            ).getOrThrow()
        }
    }.onFailure {
        if (it is CancellationException) throw it
    }
}
