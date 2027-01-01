package com.rootlocalghost.finflow.domain.ai

import com.rootlocalghost.finflow.domain.model.ExpensePlan
import com.rootlocalghost.finflow.domain.model.TransactionWithCategory
import com.rootlocalghost.finflow.domain.util.Formatters
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

/**
 * Cuts AI token usage via compact pipe-delimited tables and rolling history compaction.
 */
object TokenSavingsFormatter {

    private const val MAX_VERBATIM_MESSAGES = 10
    private const val MAX_OLD_TEXT_CHARS = 360

    fun formatTransactionsTable(
        items: List<TransactionWithCategory>,
        currencySymbol: String
    ): String {
        if (items.isEmpty()) return "No transactions matched."
        val header = "id|date|type|amt($currencySymbol)|cat|note"
        val rows = items.map { item ->
            val typeCode = when (item.transaction.type.name) {
                "INCOME" -> "I"
                "SAVINGS" -> "S"
                else -> "E"
            }
            val safeNote = item.transaction.note.replace("|", "/").replace("\n", " ").take(40)
            val safeCat = item.category.name.replace("|", "/")
            val amt = String.format(java.util.Locale.US, "%.2f", item.transaction.amount)
                .removeSuffix(".00")
            "${item.transaction.id}|${Formatters.formatDateChip(item.transaction.timestamp)}|$typeCode|$amt|$safeCat|$safeNote"
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun formatPlanCompact(plan: ExpensePlan, currencySymbol: String): String {
        val header = "PLAN #${plan.id}: ${plan.title} (${plan.yearMonth}) | Total=${Formatters.formatMoney(plan.totalBudgetAmount, currencySymbol)} | Applied=${plan.isApplied} | Refinements=${plan.refinementCount}"
        val rows = plan.items.mapIndexed { idx, item ->
            "${idx + 1}|${item.label}|${item.bucket.name}|${String.format(java.util.Locale.US, "%.0f", item.plannedAmount)}"
        }
        return (listOf(header, "#|label|bucket|planned") + rows).joinToString("\n")
    }

    /**
     * Compacts older turns to keep prompt tokens small while preserving the most recent turns verbatim.
     */
    fun compactHistory(history: List<JsonObject>): List<JsonObject> {
        if (history.size <= MAX_VERBATIM_MESSAGES) return history

        val splitIdx = history.size - MAX_VERBATIM_MESSAGES
        val older = history.take(splitIdx).map { msg ->
            val role = msg["role"]?.let { (it as? JsonPrimitive)?.contentOrNull } ?: "user"
            val parts = msg["parts"]?.let { runCatching { it.jsonArray }.getOrNull() } ?: JsonArray(emptyList())
            val compactedParts = buildJsonArray {
                parts.forEach { elem ->
                    val obj = runCatching { elem.jsonObject }.getOrNull() ?: return@forEach
                    when {
                        obj.containsKey("functionResponse") -> {
                            val fr = obj["functionResponse"]?.jsonObject
                            val name = fr?.get("name")?.let { (it as? JsonPrimitive)?.contentOrNull } ?: "tool"
                            add(buildJsonObject {
                                put("text", "[Earlier tool result: $name ok]")
                            })
                        }
                        obj.containsKey("text") -> {
                            val text = (obj["text"] as? JsonPrimitive)?.contentOrNull.orEmpty()
                            val trimmed = if (text.length > MAX_OLD_TEXT_CHARS) {
                                text.take(MAX_OLD_TEXT_CHARS) + "..."
                            } else {
                                text
                            }
                            add(buildJsonObject { put("text", trimmed) })
                        }
                        else -> add(obj)
                    }
                }
            }
            buildJsonObject {
                put("role", role)
                put("parts", compactedParts)
            }
        }

        // Preserve valid role alternation; drop leading orphaned model/tool messages if needed.
        val merged = older + history.drop(splitIdx)
        val firstUserIdx = merged.indexOfFirst {
            (it["role"] as? JsonPrimitive)?.contentOrNull == "user"
        }
        return if (firstUserIdx > 0) merged.drop(firstUserIdx) else merged
    }

    fun estimateTokens(text: String): Int = (text.length / 4).coerceAtLeast(1)
}
