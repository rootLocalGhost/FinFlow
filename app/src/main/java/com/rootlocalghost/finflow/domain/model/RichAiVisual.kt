package com.rootlocalghost.finflow.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RichFlowStep(
    val title: String,
    val subtitle: String = "",
    val badge: String = ""
)

@Serializable
data class RichVisualSlice(
    val label: String,
    val value: Double
)

@Serializable
data class RichVisualBar(
    val label: String,
    val value: Double,
    val target: Double? = null,
    val valueLabel: String = ""
)

@Serializable
data class RichChecklistItem(
    val text: String,
    val done: Boolean = false,
    val tag: String = ""
)

/**
 * Native, theme-matched visual blocks rendered in both Money Studio and FinFlow Coach Chat.
 */
@Serializable
sealed interface RichAiVisual {
    val title: String

    @Serializable
    @SerialName("flowchart")
    data class Flowchart(
        override val title: String,
        val subtitle: String = "",
        val steps: List<RichFlowStep> = emptyList()
    ) : RichAiVisual

    @Serializable
    @SerialName("pie")
    data class PieChart(
        override val title: String,
        val totalLabel: String = "TOTAL",
        val unitPrefix: String = "",
        val slices: List<RichVisualSlice> = emptyList()
    ) : RichAiVisual

    @Serializable
    @SerialName("bar")
    data class BarChart(
        override val title: String,
        val unitPrefix: String = "",
        val bars: List<RichVisualBar> = emptyList()
    ) : RichAiVisual

    @Serializable
    @SerialName("table")
    data class Table(
        override val title: String,
        val headers: List<String> = emptyList(),
        val rows: List<List<String>> = emptyList()
    ) : RichAiVisual

    @Serializable
    @SerialName("comparison")
    data class Comparison(
        override val title: String,
        val leftTitle: String,
        val leftItems: List<String> = emptyList(),
        val rightTitle: String,
        val rightItems: List<String> = emptyList(),
        val verdict: String = ""
    ) : RichAiVisual

    @Serializable
    @SerialName("checklist")
    data class Checklist(
        override val title: String,
        val items: List<RichChecklistItem> = emptyList()
    ) : RichAiVisual
}
