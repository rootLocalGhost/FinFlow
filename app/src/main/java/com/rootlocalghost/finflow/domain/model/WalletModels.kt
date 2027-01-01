package com.rootlocalghost.finflow.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class WalletType(val label: String) {
    CASH("Cash"),
    BANK("Bank"),
    MOBILE_WALLET("Mobile Wallet"),
    CREDIT_CARD("Card"),
    SAVINGS_ACCOUNT("Savings Account")
}

@Serializable
data class Wallet(
    val id: Long = 0L,
    val name: String,
    val type: WalletType = WalletType.CASH,
    val initialBalance: Double = 0.0,
    val colorHex: Long = 0xFFB8F229L,
    val iconKey: String = "account_balance_wallet",
    val isDefault: Boolean = false,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class WalletTransfer(
    val id: Long = 0L,
    val fromWalletId: Long,
    val toWalletId: Long,
    val amount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class WalletWithBalance(
    val wallet: Wallet,
    val computedBalance: Double,
    val incomingTransfers: Double = 0.0,
    val outgoingTransfers: Double = 0.0
)
