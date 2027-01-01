package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.data.local.PersistedAdvisoryEntry
import com.rootlocalghost.finflow.data.local.PersistedAiState
import com.rootlocalghost.finflow.data.local.PersistedChatMessage
import com.rootlocalghost.finflow.data.local.PersistedPinnedCard
import com.rootlocalghost.finflow.data.local.PersistedStudioNote
import com.rootlocalghost.finflow.domain.model.BackupCategoryDto
import com.rootlocalghost.finflow.domain.model.BackupExpensePlanDto
import com.rootlocalghost.finflow.domain.model.BackupExpensePlanItemDto
import com.rootlocalghost.finflow.domain.model.BackupPayload
import com.rootlocalghost.finflow.domain.model.HomeSection
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.UserPreferences
import com.rootlocalghost.finflow.domain.model.backupJson
import com.rootlocalghost.finflow.domain.model.toBackupDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupAndAiStatePersistenceTest {

    @Test
    fun backupPayload_roundTripsPreferencesExpensePlansAndAiState() {
        val customOrder = listOf(
            HomeSection.MONEY_STUDIO,
            HomeSection.BALANCE_CARD,
            HomeSection.RECENT_ACTIVITY
        ) + HomeSection.entries.filterNot {
            it in setOf(HomeSection.MONEY_STUDIO, HomeSection.BALANCE_CARD, HomeSection.RECENT_ACTIVITY)
        }
        val prefs = UserPreferences(
            homeSectionOrder = customOrder,
            homeShowMoneyStudio = true,
            confirmBeforeDelete = false,
            floatingGeminiPillTransparent = true
        )
        val aiState = PersistedAiState(
            moneyStudioNotes = listOf(
                PersistedStudioNote(isUser = true, text = "Plan my salary"),
                PersistedStudioNote(isUser = false, text = "## Salary Plan\n- **Rent**: 15,000", badge = "420 tok")
            ),
            moneyStudioPinnedPlanIds = listOf(7L),
            moneyStudioPinnedCards = listOf(
                PersistedPinnedCard(id = "card-1", title = "Pinned Tip", markdown = "Save **20%** first.")
            ),
            smartAdvisoryInsight = "Trim dining out by 15%.",
            smartAdvisoryHistory = listOf(
                PersistedAdvisoryEntry(prompt = "How do I save more?", insightMarkdown = "Trim dining out by 15%.")
            ),
            chatMessages = listOf(
                PersistedChatMessage(isUser = true, text = "Check balance"),
                PersistedChatMessage(isUser = false, text = "Your balance is **৳ 48,250**.")
            )
        )
        val payload = BackupPayload(
            schemaVersion = 7,
            categories = listOf(
                BackupCategoryDto(
                    id = 1L,
                    name = "Salary",
                    iconKey = "work",
                    colorHex = 0xFF0E8A5FL,
                    type = TransactionType.INCOME,
                    isDefault = true
                )
            ),
            transactions = emptyList(),
            preferences = prefs.toBackupDto(),
            expensePlans = listOf(
                BackupExpensePlanDto(
                    id = 7L,
                    title = "Salary Plan",
                    yearMonth = "2027-01",
                    totalBudgetAmount = 50000.0,
                    isActive = true,
                    items = listOf(
                        BackupExpensePlanItemDto(
                            label = "Rent",
                            bucket = "BILLS",
                            plannedAmount = 15000.0,
                            sortOrder = 0
                        )
                    )
                )
            ),
            aiState = aiState
        )

        val encoded = backupJson.encodeToString(BackupPayload.serializer(), payload)
        val decoded = backupJson.decodeFromString(BackupPayload.serializer(), encoded)

        assertEquals(7, decoded.schemaVersion)
        val decodedPrefs = requireNotNull(decoded.preferences)
        assertEquals(HomeSection.MONEY_STUDIO.name, decodedPrefs.homeSectionOrder.first())
        assertEquals(false, decodedPrefs.confirmBeforeDelete)
        assertEquals(1, decoded.expensePlans.size)
        assertEquals("Salary Plan", decoded.expensePlans.first().title)
        assertEquals(1, decoded.expensePlans.first().items.size)
        val decodedAi = requireNotNull(decoded.aiState)
        assertEquals(2, decodedAi.moneyStudioNotes.size)
        assertEquals(listOf(7L), decodedAi.moneyStudioPinnedPlanIds)
        assertEquals(1, decodedAi.moneyStudioPinnedCards.size)
        assertEquals("Trim dining out by 15%.", decodedAi.smartAdvisoryInsight)
        assertEquals(2, decodedAi.chatMessages.size)
    }

    @Test
    fun backupPayload_importsLegacyV6JsonWithoutAiOrPlans() {
        val legacyJson = """
            {
              "schemaVersion": 6,
              "exportedAt": 1700000000000,
              "categories": [
                {
                  "id": 1,
                  "name": "Food",
                  "iconKey": "restaurant",
                  "colorHex": 4292898131,
                  "type": "EXPENSE",
                  "isDefault": true
                }
              ],
              "transactions": []
            }
        """.trimIndent()

        val decoded = backupJson.decodeFromString(BackupPayload.serializer(), legacyJson)
        assertEquals(6, decoded.schemaVersion)
        assertTrue(decoded.expensePlans.isEmpty())
        assertEquals(null, decoded.aiState)
    }
}
