package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.domain.model.Wallet
import com.rootlocalghost.finflow.domain.model.WalletTransfer
import com.rootlocalghost.finflow.domain.model.WalletType
import com.rootlocalghost.finflow.domain.util.DeterministicBudgetMath
import org.junit.Assert.assertEquals
import org.junit.Test

class DeterministicBudgetMathTest {

    @Test
    fun walletTransfers_preserveTotalNetBalance() {
        val wallets = listOf(
            Wallet(id = 1L, name = "Cash & Main", type = WalletType.CASH, initialBalance = 10_000.0, isDefault = true),
            Wallet(id = 2L, name = "bKash", type = WalletType.MOBILE_WALLET, initialBalance = 2_000.0, isDefault = false)
        )
        val transfers = listOf(
            WalletTransfer(id = 1L, fromWalletId = 1L, toWalletId = 2L, amount = 3_500.0, note = "Top up")
        )
        val balances = DeterministicBudgetMath.computeWalletBalances(
            wallets = wallets,
            transfers = transfers,
            defaultWalletDelta = 5_000.0
        )

        assertEquals(11_500.0, balances.first { it.wallet.id == 1L }.computedBalance, 0.001)
        assertEquals(5_500.0, balances.first { it.wallet.id == 2L }.computedBalance, 0.001)
        assertEquals(17_000.0, DeterministicBudgetMath.totalNetWalletBalance(balances), 0.001)
    }

    @Test
    fun recommendedMonthlySavings_capsAtDisposableIncome() {
        assertEquals(1_400.0, DeterministicBudgetMath.recommendedMonthlySavings(7_000.0, 4_000.0, 20.0), 0.001)
        assertEquals(1_000.0, DeterministicBudgetMath.recommendedMonthlySavings(7_000.0, 6_000.0, 25.0), 0.001)
        assertEquals(0.0, DeterministicBudgetMath.recommendedMonthlySavings(0.0, 4_000.0, 20.0), 0.001)
    }

    @Test
    fun safeDailySpend_handlesZeroRemainingDays() {
        assertEquals(200.0, DeterministicBudgetMath.safeDailySpend(10_000.0, 2_000.0, 2_000.0, 30), 0.001)
        assertEquals(6_000.0, DeterministicBudgetMath.safeDailySpend(10_000.0, 2_000.0, 2_000.0, 0), 0.001)
    }
}
