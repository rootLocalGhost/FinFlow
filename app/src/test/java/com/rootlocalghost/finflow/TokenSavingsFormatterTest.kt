package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.domain.ai.TokenSavingsFormatter
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenSavingsFormatterTest {

    @Test
    fun formatsCompactPipeDelimitedTable() {
        val sample = listOf(
            TransactionWithCategory(
                transaction = Transaction(id = 7, amount = 350.0, type = TransactionType.EXPENSE, categoryId = 1, note = "Lunch | cafe"),
                category = Category(id = 1, name = "Food", iconKey = "restaurant", colorHex = 0xFF000000L, type = TransactionType.EXPENSE)
            )
        )
        val table = TokenSavingsFormatter.formatTransactionsTable(sample, "৳")
        assertTrue(table.startsWith("id|date|type|amt(৳)|cat|note"))
        assertTrue(table.contains("|E|350|Food|Lunch / cafe"))
    }

    @Test
    fun compactsLongHistoryAndStripsOldToolResponses() {
        val history = (0 until 14).map { idx ->
            val role = if (idx % 2 == 0) "user" else "model"
            buildJsonObject {
                put("role", role)
                put("parts", buildJsonArray {
                    if (idx == 0) {
                        add(buildJsonObject {
                            put("functionResponse", buildJsonObject {
                                put("name", "list_transactions")
                                put("response", buildJsonObject { put("big", "x".repeat(500)) })
                            })
                        })
                    } else {
                        add(buildJsonObject { put("text", "Turn $idx message") })
                    }
                })
            }
        }
        val compacted = TokenSavingsFormatter.compactHistory(history)
        assertEquals(14, compacted.size)
        val firstSerialized = compacted.first().toString()
        assertTrue(firstSerialized.contains("Earlier tool result: list_transactions ok"))
    }
}
