package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.domain.model.BackupPayload
import com.rootlocalghost.finflow.domain.model.BalanceCardAnimation
import com.rootlocalghost.finflow.domain.model.backupJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCompatibilityTest {

    @Test
    fun `v1 backup with retired animation value still decodes finance data`() {
        val backup = """
            {
              "schemaVersion": 5,
              "categories": [
                {
                  "id": 1,
                  "name": "Food",
                  "iconKey": "restaurant",
                  "colorHex": 4278190080,
                  "type": "EXPENSE",
                  "isDefault": true
                }
              ],
              "transactions": [
                {
                  "id": 2,
                  "amount": 12.5,
                  "type": "EXPENSE",
                  "categoryId": 1,
                  "note": "Lunch",
                  "timestamp": 1700000000000,
                  "createdAt": 1700000000000
                }
              ],
              "preferences": {
                "themeMode": "SYSTEM",
                "amoledBlack": false,
                "useDynamicColor": true,
                "accentPalette": "EMERALD_MINT",
                "fontStyle": "GOOGLE_SANS_FLEX",
                "currencySymbol": "$",
                "currencyCode": "USD",
                "remindersEnabled": true,
                "reminderFrequencyPerDay": 3,
                "quietHoursStartHour": 23,
                "quietHoursStartMinute": 0,
                "quietHoursEndHour": 8,
                "quietHoursEndMinute": 0,
                "balanceCardAnimation": "MESH_AURORA"
              }
            }
        """.trimIndent()

        val payload = backupJson.decodeFromString(BackupPayload.serializer(), backup)

        assertEquals(1, payload.categories.size)
        assertEquals(1, payload.transactions.size)
        assertEquals("Lunch", payload.transactions.single().note)
        assertEquals(BalanceCardAnimation.COOKIE_9, payload.preferences?.balanceCardAnimation)
        assertTrue(payload.budgets.isEmpty())
    }
}
