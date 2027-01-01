package com.rootlocalghost.finflow

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.rootlocalghost.finflow.data.local.FinFlowDatabase
import com.rootlocalghost.finflow.data.local.entity.AiChatMessageEntity
import com.rootlocalghost.finflow.data.local.entity.AiMemoryFactEntity
import com.rootlocalghost.finflow.data.local.entity.AiPinnedCardEntity
import com.rootlocalghost.finflow.data.local.entity.WalletEntity
import com.rootlocalghost.finflow.data.local.entity.WalletTransferEntity
import com.rootlocalghost.finflow.domain.model.WalletType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class RoomMigrationV7ToV8Test {

    @Test
    fun roomV8_supportsWalletsTransfersAndAiHistoryDao() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, FinFlowDatabase::class.java)
            .addMigrations(FinFlowDatabase.MIGRATION_7_8)
            .allowMainThreadQueries()
            .build()
        try {
            val walletDao = db.walletDao()
            val cashId = walletDao.insertWallet(
                WalletEntity(name = "Cash", type = WalletType.CASH.name, initialBalance = 5000.0, isDefault = true)
            )
            val bkashId = walletDao.insertWallet(
                WalletEntity(name = "bKash", type = WalletType.MOBILE_WALLET.name, initialBalance = 1000.0)
            )
            walletDao.insertTransfer(
                WalletTransferEntity(fromWalletId = cashId, toWalletId = bkashId, amount = 750.0, note = "Top up")
            )
            assertEquals(2, walletDao.getAllWalletsOnce().size)
            assertEquals(1, walletDao.getAllTransfersOnce().size)
            assertEquals(750.0, walletDao.getAllTransfersOnce().first().amount, 0.001)

            val aiDao = db.aiHistoryDao()
            aiDao.upsertMemoryFact(
                AiMemoryFactEntity(id = "f1", text = "12k from Sajib sir was loan repayment", category = "debt")
            )
            aiDao.upsertChatMessages(
                listOf(AiChatMessageEntity(id = "m1", isUser = true, text = "Check balance"))
            )
            aiDao.upsertPinnedCard(
                AiPinnedCardEntity(id = "p1", title = "Salary Plan", markdown = "- **Save**: 20%")
            )
            assertEquals(1, aiDao.getMemoryFactsOnce().size)
            assertEquals(1, aiDao.getChatMessagesOnce().size)
            assertEquals(1, aiDao.getPinnedCardsOnce().size)
        } finally {
            db.close()
        }
    }
}
