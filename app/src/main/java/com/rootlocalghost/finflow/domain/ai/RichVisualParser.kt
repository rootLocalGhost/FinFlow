package com.rootlocalghost.finflow.domain.ai

import com.rootlocalghost.finflow.domain.model.RichAiVisual
import com.rootlocalghost.finflow.domain.model.RichChecklistItem
import com.rootlocalghost.finflow.domain.model.RichFlowStep
import com.rootlocalghost.finflow.domain.model.RichVisualBar
import com.rootlocalghost.finflow.domain.model.RichVisualSlice
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

/**
 * Parses structured visual blocks (finflow-visual JSON or Mermaid flowchart syntax)
 * into native [RichAiVisual] models with safe fallback on malformed input.
 */
object RichVisualParser {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun parseFromCodeBlock(language: String, code: String): RichAiVisual? {
        val lang = language.trim().lowercase()
        val body = code.trim()
        if (body.isEmpty()) return null
        return when {
            lang == "finflow-visual" || lang == "visual" -> parseJsonVisual(body)
            lang == "mermaid" -> parseMermaidFlowchart(body)
            else -> null
        }
    }

    fun parseJsonVisual(rawJson: String): RichAiVisual? {
        // First try strict sealed serialization
        runCatching {
            return json.decodeFromString(RichAiVisual.serializer(), rawJson)
        }
        // Fallback tolerant parser for minor Gemini key variations
        val obj = runCatching { json.parseToJsonElement(rawJson).jsonObject }.getOrNull() ?: return null
        val type = obj.str("type").lowercase()
        val title = obj.str("title").ifBlank { "Visual Summary" }
        return when (type) {
            "flowchart", "flow" -> {
                val steps = obj.arr("steps").mapNotNull { elem ->
                    val s = runCatching { elem.jsonObject }.getOrNull() ?: return@mapNotNull null
                    val st = s.str("title").ifBlank { s.str("label") }
                    if (st.isBlank()) return@mapNotNull null
                    RichFlowStep(
                        title = st,
                        subtitle = s.str("subtitle").ifBlank { s.str("detail") },
                        badge = s.str("badge").ifBlank { s.str("amount") }
                    )
                }
                if (steps.isEmpty()) null else RichAiVisual.Flowchart(title, obj.str("subtitle"), steps)
            }
            "pie", "donut", "pie_chart" -> {
                val slices = obj.arr("slices").ifEmpty { obj.arr("items") }.mapNotNull { elem ->
                    val s = runCatching { elem.jsonObject }.getOrNull() ?: return@mapNotNull null
                    val label = s.str("label").ifBlank { s.str("name") }
                    val value = s.dbl("value") ?: s.dbl("amount") ?: 0.0
                    if (label.isBlank() || value <= 0.0) return@mapNotNull null
                    RichVisualSlice(label, value)
                }
                if (slices.isEmpty()) null else RichAiVisual.PieChart(
                    title = title,
                    totalLabel = obj.str("totalLabel").ifBlank { "TOTAL" },
                    unitPrefix = obj.str("unitPrefix"),
                    slices = slices
                )
            }
            "bar", "bar_chart", "bars" -> {
                val bars = obj.arr("bars").ifEmpty { obj.arr("items") }.mapNotNull { elem ->
                    val s = runCatching { elem.jsonObject }.getOrNull() ?: return@mapNotNull null
                    val label = s.str("label").ifBlank { s.str("name") }
                    val value = s.dbl("value") ?: s.dbl("amount") ?: 0.0
                    if (label.isBlank() || value < 0.0) return@mapNotNull null
                    RichVisualBar(
                        label = label,
                        value = value,
                        target = s.dbl("target"),
                        valueLabel = s.str("valueLabel")
                    )
                }
                if (bars.isEmpty()) null else RichAiVisual.BarChart(
                    title = title,
                    unitPrefix = obj.str("unitPrefix"),
                    bars = bars
                )
            }
            "table" -> {
                val headers = obj.arr("headers").mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                val rows = obj.arr("rows").mapNotNull { rowElem ->
                    val arr = runCatching { rowElem.jsonArray }.getOrNull() ?: return@mapNotNull null
                    arr.map { (it as? JsonPrimitive)?.contentOrNull.orEmpty() }
                }
                if (headers.isEmpty() && rows.isEmpty()) null else RichAiVisual.Table(title, headers, rows)
            }
            "comparison", "compare" -> {
                val left = obj.arr("leftItems").mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                val right = obj.arr("rightItems").mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                if (left.isEmpty() && right.isEmpty()) null else RichAiVisual.Comparison(
                    title = title,
                    leftTitle = obj.str("leftTitle").ifBlank { "Option A" },
                    leftItems = left,
                    rightTitle = obj.str("rightTitle").ifBlank { "Option B" },
                    rightItems = right,
                    verdict = obj.str("verdict")
                )
            }
            "checklist", "timeline", "steps" -> {
                val items = obj.arr("items").mapNotNull { elem ->
                    val s = runCatching { elem.jsonObject }.getOrNull()
                    if (s != null) {
                        val txt = s.str("text").ifBlank { s.str("title") }
                        if (txt.isBlank()) return@mapNotNull null
                        RichChecklistItem(
                            text = txt,
                            done = (s["done"] as? JsonPrimitive)?.booleanOrNull ?: false,
                            tag = s.str("tag")
                        )
                    } else {
                        val txt = (elem as? JsonPrimitive)?.contentOrNull.orEmpty()
                        if (txt.isBlank()) return@mapNotNull null
                        RichChecklistItem(text = txt)
                    }
                }
                if (items.isEmpty()) null else RichAiVisual.Checklist(title, items)
            }
            else -> null
        }
    }

    /**
     * Parses common Mermaid `flowchart`/`graph` edge lines like `A["Income ৳10k"] --> B["Bills ৳4k"]`
     * into a clean native vertical [RichAiVisual.Flowchart].
     */
    fun parseMermaidFlowchart(mermaid: String): RichAiVisual.Flowchart? {
        val lines = mermaid.replace("\r\n", "\n")
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("%%") }
        if (lines.isEmpty()) return null
        val header = lines.first().lowercase()
        if (!header.startsWith("flowchart") && !header.startsWith("graph")) return null

        val nodeLabels = linkedMapOf<String, String>()
        val edgeRegex = Regex("""([A-Za-z0-9_]+)(?:\["?([^"\]]+)"?\]|\(([^)]+)\)|\{([^}]+)\})?\s*--?>\s*(?:\|([^|]+)\|\s*)?([A-Za-z0-9_]+)(?:\["?([^"\]]+)"?\]|\(([^)]+)\)|\{([^}]+)\})?""")

        lines.drop(1).forEach { line ->
            val m = edgeRegex.find(line) ?: return@forEach
            val fromId = m.groupValues[1]
            val fromLabel = m.groupValues[2].ifBlank { m.groupValues[3] }.ifBlank { m.groupValues[4] }
            val toId = m.groupValues[6]
            val toLabel = m.groupValues[7].ifBlank { m.groupValues[8] }.ifBlank { m.groupValues[9] }

            if (fromLabel.isNotBlank() || fromId !in nodeLabels) {
                nodeLabels[fromId] = fromLabel.ifBlank { fromId }.replace("<br/>", " ").replace("<br>", " ").trim()
            }
            if (toLabel.isNotBlank() || toId !in nodeLabels) {
                nodeLabels[toId] = toLabel.ifBlank { toId }.replace("<br/>", " ").replace("<br>", " ").trim()
            }
        }

        if (nodeLabels.isEmpty()) return null
        val steps = nodeLabels.values.mapIndexed { idx, label ->
            RichFlowStep(title = label, badge = "Step ${idx + 1}")
        }
        return RichAiVisual.Flowchart(title = "Flowchart", steps = steps)
    }

    private fun JsonObject.str(key: String): String =
        (this[key] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()

    private fun JsonObject.dbl(key: String): Double? =
        (this[key] as? JsonPrimitive)?.doubleOrNull

    private fun JsonObject.arr(key: String): JsonArray =
        this[key]?.let { runCatching { it.jsonArray }.getOrNull() } ?: JsonArray(emptyList())
}
