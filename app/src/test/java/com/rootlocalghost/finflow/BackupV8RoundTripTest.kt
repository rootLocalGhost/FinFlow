package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.domain.model.BackupCategoryDto
import com.rootlocalghost.finflow.domain.model.BackupPayload
import com.rootlocalghost.finflow.domain.model.BackupWalletDto
import com.rootlocalghost.finflow.domain.model.BackupWalletTransferDto
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.WalletType
import com.rootlocalghost.finflow.domain.model.backupJson
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupV8RoundTripTest {

    @Test
    fun backupV8_roundTripsWalletsAndTransfers() {
        val payload = BackupPayload(
            schemaVersion = 8,
            categories = listOf(
                BackupCategoryDto(
                    id = 1L,
                    name = "Cash",
                    iconKey = "work",
                    colorHex = 0xFF0E8A5FL,
                    type = TransactionType.INCOME,
                    isDefault = true
                )
            ),
            transactions = emptyList(),
            wallets = listOf(
                BackupWalletDto(id = 1L, name = "Main", type = WalletType.CASH.name, initialBalance = 5000.0, isDefault = true),
                BackupWalletDto(id = 2L, name = "bKash", type = WalletType.MOBILE_WALLET.name, initialBalance = 1200.0)
            ),
            walletTransfers = listOf(
                BackupWalletTransferDto(id = 10L, fromWalletId = 1L, toWalletId = 2L, amount = 500.0, note = "Top up")
            )
        )

        val encoded = backupJson.encodeToString(BackupPayload.serializer(), payload)
        val decoded = backupJson.decodeFromString(BackupPayload.serializer(), encoded)

        assertEquals(8, decoded.schemaVersion)
        assertEquals(2, decoded.wallets.size)
        assertEquals("bKash", decoded.wallets[1].name)
        assertEquals(1, decoded.walletTransfers.size)
        assertEquals(500.0, decoded.walletTransfers.first().amount, 0.001)
    }
}
