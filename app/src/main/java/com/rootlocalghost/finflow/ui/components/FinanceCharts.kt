package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.PieChartOutline
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.CategoryBreakdown
import com.rootlocalghost.finflow.domain.model.MonthlyCashFlowPoint
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.CornerLargeDp
import com.rootlocalghost.finflow.ui.theme.CornerSmallDp
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.theme.resolvedAccentColor
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InteractiveCategoryDonutChart(
    breakdowns: List<CategoryBreakdown>,
    currencySymbol: String,
    emptyTitle: String,
    emptySubtitle: String,
    modifier: Modifier = Modifier,
    selectedCategoryId: Long? = null,
    onCategorySelected: ((Category?) -> Unit)? = null
) {
    val numericFont = LocalNumericFontFamily.current
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    var internalSelectedIndex by remember(breakdowns) { mutableIntStateOf(-1) }
    val selectedIndex = if (selectedCategoryId != null) {
        breakdowns.indexOfFirst { it.category.id == selectedCategoryId }
    } else {
        internalSelectedIndex
    }
    val sweepProgress = remember { Animatable(0f) }

    LaunchedEffect(breakdowns) {
        sweepProgress.snapTo(0f)
        sweepProgress.animateTo(
            targetValue = 1f,
            animationSpec = spatialSpec
        )
    }

    if (breakdowns.isEmpty()) {
        ChartEmptyState(
            icon = Icons.Rounded.PieChartOutline,
            title = emptyTitle,
            subtitle = emptySubtitle,
            modifier = modifier
        )
        return
    }

    val totalAmount = remember(breakdowns) { breakdowns.sumOf { it.totalAmount } }
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val resolvedColors = breakdowns.mapIndexed { idx, item -> item.category.resolvedAccentColor(idx) }

    fun toggleSlice(foundIdx: Int) {
        val next = if (selectedIndex == foundIdx) -1 else foundIdx
        internalSelectedIndex = next
        onCategorySelected?.invoke(breakdowns.getOrNull(next)?.category)
    }

    val fastSpatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val slicePopFractions = breakdowns.mapIndexed { idx, _ ->
        val pop by animateFloatAsState(
            targetValue = if (selectedIndex == idx) 1f else 0f,
            animationSpec = fastSpatialSpec,
            label = "donut_slice_pop_$idx"
        )
        pop
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_donut_chart"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(216.dp),
            contentAlignment = Alignment.Center
        ) {
            val chartSummaryDesc = breakdowns.take(5).joinToString(", ") {
                "${it.category.name} ${it.percentage.toInt()}%"
            }
            Canvas(
                modifier = Modifier
                    .size(210.dp)
                    .semantics {
                        contentDescription = "Category breakdown chart: $chartSummaryDesc"
                    }
                    .pointerInput(breakdowns, selectedIndex) {
                        detectTapGestures { offset ->
                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            val dx = offset.x - centerX
                            val dy = offset.y - centerY
                            val dist = hypot(dx, dy)
                            val outerRadius = size.width / 2f
                            val innerRadius = outerRadius * 0.42f
                            if (dist in innerRadius..outerRadius) {
                                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                angle = (angle + 90f + 360f) % 360f
                                var acc = 0f
                                var found = -1
                                breakdowns.forEachIndexed { idx, item ->
                                    val sweep = (item.percentage / 100f) * 360f
                                    if (angle >= acc && angle < acc + sweep) {
                                        found = idx
                                    }
                                    acc += sweep
                                }
                                toggleSlice(found)
                            } else {
                                toggleSlice(-1)
                            }
                        }
                    }
            ) {
                val baseStroke = 25.dp.toPx()
                val activeStrokeBonus = 8.dp.toPx()
                val popDistancePx = 7.dp.toPx()
                val inset = (baseStroke + activeStrokeBonus) / 2f + popDistancePx + 4.dp.toPx()
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                val baseTopLeft = Offset(inset, inset)

                // Subtle background track
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = baseTopLeft,
                    size = arcSize,
                    style = Stroke(width = baseStroke)
                )

                val gapDegrees = if (breakdowns.size > 1) 3.5f else 0f
                var startAngle = -90f
                val progress = sweepProgress.value

                breakdowns.forEachIndexed { idx, item ->
                    val rawSweep = (item.percentage / 100f) * 360f * progress
                    val sweep = (rawSweep - gapDegrees).coerceAtLeast(1.5f)
                    val pop = slicePopFractions.getOrElse(idx) { 0f }
                    val isSelected = selectedIndex == idx
                    val sliceColor = resolvedColors[idx]
                    val alpha = if (selectedIndex == -1 || isSelected) 1f else 0.35f

                    val midAngleRad = Math.toRadians((startAngle + rawSweep / 2f).toDouble())
                    val offsetX = (cos(midAngleRad) * popDistancePx * pop).toFloat()
                    val offsetY = (sin(midAngleRad) * popDistancePx * pop).toFloat()

                    drawArc(
                        color = sliceColor.copy(alpha = alpha),
                        startAngle = startAngle + gapDegrees / 2f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(baseTopLeft.x + offsetX, baseTopLeft.y + offsetY),
                        size = arcSize,
                        style = Stroke(
                            width = baseStroke + activeStrokeBonus * pop,
                            cap = StrokeCap.Round
                        )
                    )
                    startAngle += rawSweep
                }
            }

            val centerEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            // Center Readout
            AnimatedContent(
                targetState = selectedIndex,
                transitionSpec = { fadeIn(animationSpec = centerEffectsSpec) togetherWith fadeOut(animationSpec = centerEffectsSpec) },
                label = "donut_center_readout"
            ) { idx ->
                val selected = breakdowns.getOrNull(idx)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = selected?.category?.name ?: "Total",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = Formatters.formatCompactMoney(
                            selected?.totalAmount ?: totalAmount,
                            currencySymbol
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = numericFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    if (selected != null) {
                        Text(
                            text = "${String.format(java.util.Locale.US, "%.1f", selected.percentage)}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = resolvedColors.getOrElse(idx) { selected.category.resolvedAccentColor(idx) },
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "${breakdowns.size} categories",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val chipEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
        // Interactive Legend Chips
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            breakdowns.take(6).forEachIndexed { idx, item ->
                val isSelected = selectedIndex == idx
                val dotColor = resolvedColors[idx]
                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) dotColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    animationSpec = chipEffectsSpec,
                    label = "donut_chip_bg_$idx"
                )
                Surface(
                    onClick = { toggleSlice(idx) },
                    shape = RoundedCornerShape(50),
                    color = chipBg,
                    modifier = Modifier.then(
                        if (isSelected) {
                            Modifier.border(1.5.dp, dotColor, RoundedCornerShape(50))
                        } else {
                            Modifier
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item.category.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${item.percentage.toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CashFlowTrendCanvasChart(
    points: List<MonthlyCashFlowPoint>,
    currencySymbol: String,
    modifier: Modifier = Modifier,
    onPointSelected: ((MonthlyCashFlowPoint) -> Unit)? = null
) {
    val financeColors = LocalFinanceColors.current
    val numericFont = LocalNumericFontFamily.current
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val highlightBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    val animProgress = remember { Animatable(0f) }
    var selectedIdx by remember(points) { mutableIntStateOf(points.lastIndex.coerceAtLeast(0)) }

    LaunchedEffect(points) {
        animProgress.snapTo(0f)
        animProgress.animateTo(1f, animationSpec = spatialSpec)
    }

    val hasAnyData = remember(points) {
        points.any { it.income > 0.0 || it.expense > 0.0 || it.savings > 0.0 }
    }

    if (!hasAnyData) {
        ChartEmptyState(
            icon = Icons.Rounded.AutoGraph,
            title = "Cash-flow trends await",
            subtitle = "Log income, expenses, or savings to visualize your 6-month momentum.",
            modifier = modifier
        )
        return
    }

    val maxValue = remember(points) {
        val rawMax = points.maxOfOrNull { max(it.income, max(it.expense, it.savings)) } ?: 1.0
        if (rawMax <= 0.0) 1.0 else rawMax * 1.15
    }

    val activePoint = points.getOrNull(selectedIdx)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cash_flow_trend_chart")
    ) {
        // Selected month inspector bar
        if (activePoint != null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(CornerLargeDp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Formatters.formatMonthYear(activePoint.year, activePoint.month),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MiniTrendBadge(
                            color = financeColors.income,
                            text = Formatters.formatCompactMoney(activePoint.income, currencySymbol),
                            fontFamily = numericFont
                        )
                        MiniTrendBadge(
                            color = financeColors.expense,
                            text = Formatters.formatCompactMoney(activePoint.expense, currencySymbol),
                            fontFamily = numericFont
                        )
                        MiniTrendBadge(
                            color = financeColors.savings,
                            text = Formatters.formatCompactMoney(activePoint.savings, currencySymbol),
                            fontFamily = numericFont
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Native Canvas grouped bars + savings trend line
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        if (points.isNotEmpty()) {
                            val slotWidth = size.width / points.size.toFloat()
                            val idx = (offset.x / slotWidth).toInt().coerceIn(0, points.lastIndex)
                            selectedIdx = idx
                            onPointSelected?.invoke(points[idx])
                        }
                    }
                }
        ) {
            val chartHeight = size.height - 12.dp.toPx()
            val slotWidth = size.width / points.size.coerceAtLeast(1).toFloat()
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

            // Horizontal dashed gridlines
            for (step in 0..3) {
                val y = chartHeight * (step / 3f) + 6.dp.toPx()
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
            }

            val barWidth = (slotWidth * 0.21f).coerceIn(8.dp.toPx(), 16.dp.toPx())
            val barGap = 3.dp.toPx()
            val totalGroupWidth = barWidth * 3 + barGap * 2
            val baselineY = chartHeight + 6.dp.toPx()
            val progress = animProgress.value
            val savingsLinePoints = mutableListOf<Offset>()

            points.forEachIndexed { idx, pt ->
                val slotStart = idx * slotWidth
                val groupStart = slotStart + (slotWidth - totalGroupWidth) / 2f

                if (idx == selectedIdx) {
                    drawRoundRect(
                        color = highlightBg,
                        topLeft = Offset(slotStart + 4.dp.toPx(), 2.dp.toPx()),
                        size = Size(slotWidth - 8.dp.toPx(), baselineY),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                    )
                }

                val values = listOf(
                    pt.income to financeColors.income,
                    pt.expense to financeColors.expense,
                    pt.savings to financeColors.savings
                )

                values.forEachIndexed { barIdx, (value, color) ->
                    val ratio = (value / maxValue).toFloat().coerceIn(0f, 1f)
                    val barHeight = (ratio * chartHeight * progress).coerceAtLeast(
                        if (value > 0.0) 4.dp.toPx() else 0f
                    )
                    val x = groupStart + barIdx * (barWidth + barGap)
                    if (barHeight > 0f) {
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x, baselineY - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                    if (barIdx == 2) {
                        savingsLinePoints.add(
                            Offset(x + barWidth / 2f, baselineY - barHeight)
                        )
                    }
                }
            }

            // Subtle smooth cubic curve connecting savings trajectory
            if (savingsLinePoints.size >= 2) {
                val path = Path().apply {
                    moveTo(savingsLinePoints.first().x, savingsLinePoints.first().y)
                    for (i in 0 until savingsLinePoints.lastIndex) {
                        val p0 = savingsLinePoints[i]
                        val p1 = savingsLinePoints[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }
                drawPath(
                    path = path,
                    color = financeColors.savings.copy(alpha = 0.7f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Month labels row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIdx
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(CornerSmallDp))
                        .clickable {
                            selectedIdx = idx
                            onPointSelected?.invoke(pt)
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendDot(color = financeColors.income, label = "Income")
            ChartLegendDot(color = financeColors.expense, label = "Expense")
            ChartLegendDot(color = financeColors.savings, label = "Savings")
        }
    }
}

@Composable
private fun MiniTrendBadge(
    color: Color,
    text: String,
    fontFamily: androidx.compose.ui.text.font.FontFamily
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ChartEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
