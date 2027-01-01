package com.rootlocalghost.finflow.domain.util

import com.rootlocalghost.finflow.domain.model.Wallet
import com.rootlocalghost.finflow.domain.model.WalletTransfer
import com.rootlocalghost.finflow.domain.model.WalletWithBalance

/**
 * Deterministic Kotlin math helpers for Multi-Wallet balances, transfers,
 * and safe-to-spend calculations so AI outputs always rely on verified numbers.
 */
object DeterministicBudgetMath {

    fun computeWalletBalances(
        wallets: List<Wallet>,
        transfers: List<WalletTransfer>,
        defaultWalletDelta: Double = 0.0
    ): List<WalletWithBalance> {
        val incoming = mutableMapOf<Long, Double>()
        val outgoing = mutableMapOf<Long, Double>()
        transfers.forEach { tr ->
            if (tr.amount > 0.0) {
                outgoing[tr.fromWalletId] = (outgoing[tr.fromWalletId] ?: 0.0) + tr.amount
                incoming[tr.toWalletId] = (incoming[tr.toWalletId] ?: 0.0) + tr.amount
            }
        }
        return wallets.map { wallet ->
            val inc = incoming[wallet.id] ?: 0.0
            val out = outgoing[wallet.id] ?: 0.0
            val ledgerDelta = if (wallet.isDefault) defaultWalletDelta else 0.0
            WalletWithBalance(
                wallet = wallet,
                computedBalance = wallet.initialBalance + inc - out + ledgerDelta,
                incomingTransfers = inc,
                outgoingTransfers = out
            )
        }
    }

    fun totalNetWalletBalance(balances: List<WalletWithBalance>): Double {
        return balances.filterNot { it.wallet.isArchived }.sumOf { it.computedBalance }
    }

    fun recommendedMonthlySavings(
        reliableRecurringIncome: Double,
        fixedObligations: Double,
        targetSavingsPercent: Double = 20.0
    ): Double {
        if (reliableRecurringIncome <= 0.0) return 0.0
        val disposable = (reliableRecurringIncome - fixedObligations.coerceAtLeast(0.0)).coerceAtLeast(0.0)
        val pctAmount = reliableRecurringIncome * (targetSavingsPercent.coerceIn(0.0, 80.0) / 100.0)
        return minOf(disposable, pctAmount)
    }

    fun safeDailySpend(
        monthlyIncome: Double,
        monthlyExpenseSoFar: Double,
        savingsTarget: Double,
        daysRemainingInMonth: Int
    ): Double {
        val days = daysRemainingInMonth.coerceAtLeast(1)
        val headroom = (monthlyIncome - savingsTarget - monthlyExpenseSoFar).coerceAtLeast(0.0)
        return headroom / days
    }
}
