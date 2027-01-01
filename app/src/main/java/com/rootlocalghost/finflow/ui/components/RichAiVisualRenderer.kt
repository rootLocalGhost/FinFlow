package com.rootlocalghost.finflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.RichAiVisual
import com.rootlocalghost.finflow.ui.theme.CornerLargeShape
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.JetBrainsMonoFamily
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import java.util.Locale

@Composable
private fun rememberVisualThemePalette(): List<Color> {
    val colors = MaterialTheme.colorScheme
    val finance = LocalFinanceColors.current
    return remember(colors, finance) {
        listOf(
            colors.primary,
            colors.tertiary,
            finance.savings,
            colors.secondary,
            finance.income,
            finance.warning,
            lerp(colors.primary, colors.tertiary, 0.5f),
            lerp(colors.secondary, finance.savings, 0.45f)
        )
    }
}

/**
 * Renders any [RichAiVisual] natively using the active Material 3 theme palette.
 */
@Composable
fun RichAiVisualCard(
    visual: RichAiVisual,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = CornerLargeShape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = visual.title,
                style = FinFlowEmphasizedType.titleSmall,
                color = colors.onSurface
            )

            when (visual) {
                is RichAiVisual.Flowchart -> FlowchartVisualContent(visual)
                is RichAiVisual.PieChart -> PieVisualContent(visual)
                is RichAiVisual.BarChart -> BarVisualContent(visual)
                is RichAiVisual.Table -> TableVisualContent(visual)
                is RichAiVisual.Comparison -> ComparisonVisualContent(visual)
                is RichAiVisual.Checklist -> ChecklistVisualContent(visual)
            }
        }
    }
}

@Composable
private fun FlowchartVisualContent(visual: RichAiVisual.Flowchart) {
    val colors = MaterialTheme.colorScheme
    val palette = rememberVisualThemePalette()
    if (visual.subtitle.isNotBlank()) {
        Text(
            text = visual.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        visual.steps.forEachIndexed { idx, step ->
            val accent = palette[idx % palette.size]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(ExpressiveBadgeScallop)
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.onSurface
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface
                        )
                        if (step.subtitle.isNotBlank()) {
                            Text(
                                text = step.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                    if (step.badge.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryContainer
                        ) {
                            Text(
                                text = step.badge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.onPrimaryContainer,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
            if (idx < visual.steps.lastIndex) {
                Icon(
                    imageVector = Icons.Rounded.ArrowDownward,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier
                        .padding(vertical = 3.dp)
                        .size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun PieVisualContent(visual: RichAiVisual.PieChart) {
    val colors = MaterialTheme.colorScheme
    val palette = rememberVisualThemePalette()
    val total = visual.slices.sumOf { it.value }.coerceAtLeast(1.0)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(modifier = Modifier.size(112.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(104.dp)) {
                val stroke = 18.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                var startAngle = -90f
                visual.slices.forEachIndexed { idx, slice ->
                    val sweep = ((slice.value / total) * 360.0).toFloat()
                    drawArc(
                        color = palette[idx % palette.size],
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = visual.totalLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = "${visual.unitPrefix}${fmtCompact(total)}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.onSurface,
                    maxLines = 1
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            visual.slices.take(6).forEachIndexed { idx, slice ->
                val pct = ((slice.value / total) * 100.0).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(palette[idx % palette.size])
                    )
                    Text(
                        text = slice.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BarVisualContent(visual: RichAiVisual.BarChart) {
    val colors = MaterialTheme.colorScheme
    val palette = rememberVisualThemePalette()
    val maxVal = visual.bars.maxOfOrNull { maxOf(it.value, it.target ?: 0.0) }?.coerceAtLeast(1.0) ?: 1.0
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        visual.bars.forEachIndexed { idx, bar ->
            val fraction = (bar.value / maxVal).toFloat().coerceIn(0f, 1f)
            val labelText = bar.valueLabel.ifBlank { "${visual.unitPrefix}${fmtCompact(bar.value)}" }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = bar.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = colors.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceContainerHighest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = fraction.coerceAtLeast(if (bar.value > 0.0) 0.04f else 0f))
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(palette[idx % palette.size])
                    )
                }
            }
        }
    }
}

@Composable
private fun TableVisualContent(visual: RichAiVisual.Table) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceContainerHigh)
            .horizontalScroll(rememberScrollState())
    ) {
        if (visual.headers.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .background(colors.primaryContainer)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                visual.headers.forEach { header ->
                    Text(
                        text = header,
                        style = FinFlowEmphasizedType.labelSmall,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.widthIn(min = 68.dp, max = 160.dp)
                    )
                }
            }
        }
        visual.rows.forEachIndexed { idx, row ->
            if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { cell ->
                    Text(
                        text = cell,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = colors.onSurface,
                        modifier = Modifier.widthIn(min = 68.dp, max = 160.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ComparisonVisualContent(visual: RichAiVisual.Comparison) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.primaryContainer,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = visual.leftTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer
                    )
                    visual.leftItems.forEach { item ->
                        Text(
                            text = "• $item",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onPrimaryContainer
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.secondaryContainer,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = visual.rightTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSecondaryContainer
                    )
                    visual.rightItems.forEach { item ->
                        Text(
                            text = "• $item",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSecondaryContainer
                        )
                    }
                }
            }
        }
        if (visual.verdict.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = visual.verdict,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ChecklistVisualContent(visual: RichAiVisual.Checklist) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        visual.items.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (item.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (item.done) colors.primary else colors.onSurfaceVariant,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp)
                )
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (item.done) colors.onSurfaceVariant else colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (item.tag.isNotBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = colors.surfaceContainerHighest
                    ) {
                        Text(
                            text = item.tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun fmtCompact(value: Double): String {
    return when {
        value >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
        value >= 1_000 -> String.format(Locale.US, "%.1fk", value / 1_000.0)
        else -> String.format(Locale.US, "%.0f", value)
    }
}
