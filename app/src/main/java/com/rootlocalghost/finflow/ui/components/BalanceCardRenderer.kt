package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.R
import com.rootlocalghost.finflow.domain.model.BalanceCardAnimation
import com.rootlocalghost.finflow.domain.model.UserPreferences
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeDp
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeBurst
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeClover
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.theme.LocalUserPreferences
import com.rootlocalghost.finflow.ui.theme.toExpressiveShape

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveBalanceCard(
    netBalance: Double,
    balanceAdjustments: Double,
    totalIncome: Double,
    savingsRate: Float,
    currencySymbol: String,
    preferences: UserPreferences,
    onAddBalanceClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCompactPreview: Boolean = false,
    openingBalance: Double = 0.0,
    monthLabel: String? = null,
    onPreviousMonth: (() -> Unit)? = null,
    onNextMonth: (() -> Unit)? = null,
    onJumpCurrentMonth: (() -> Unit)? = null
) {
    val numericFont = LocalNumericFontFamily.current
    val motionScheme = MaterialTheme.motionScheme
    val animatedBalanceValue by animateFloatAsState(
        targetValue = netBalance.toFloat(),
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "balance_roll"
    )
    val haptics = LocalHapticFeedback.current
    var swipeDragAccum by remember { mutableFloatStateOf(0f) }
    val canSwipeMonth = !isCompactPreview && onPreviousMonth != null && onNextMonth != null

    ExpressiveAnimatedCardSurface(
        shape = RoundedCornerShape(CornerExtraLargeDp),
        preferences = preferences,
        modifier = modifier
            .then(
                if (canSwipeMonth) {
                    Modifier.pointerInput(onPreviousMonth, onNextMonth) {
                        val thresholdPx = 72.dp.toPx()
                        detectHorizontalDragGestures(
                            onDragStart = { swipeDragAccum = 0f },
                            onDragEnd = { swipeDragAccum = 0f },
                            onDragCancel = { swipeDragAccum = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                swipeDragAccum += dragAmount
                                if (swipeDragAccum >= thresholdPx) {
                                    swipeDragAccum = 0f
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPreviousMonth()
                                } else if (swipeDragAccum <= -thresholdPx) {
                                    swipeDragAccum = 0f
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onNextMonth()
                                }
                            }
                        )
                    }
                } else Modifier
            )
            .testTag(if (isCompactPreview) "balance_studio_preview_card" else "hero_balance_card")
    ) {
        val fg = MaterialTheme.colorScheme.onPrimaryContainer
        val primaryAccent = MaterialTheme.colorScheme.primary
        val onPrimary = MaterialTheme.colorScheme.onPrimary

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isCompactPreview) 18.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactPreview) 12.dp else 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(preferences.balanceCardAnimation.toExpressiveShape())
                            .background(primaryAccent)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wallet,
                            contentDescription = null,
                            tint = onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.current_balance),
                        style = FinFlowEmphasizedType.titleMedium,
                        color = fg
                    )
                }

                if (!isCompactPreview && !monthLabel.isNullOrBlank()) {
                    Surface(
                        onClick = { onJumpCurrentMonth?.invoke() },
                        enabled = onJumpCurrentMonth != null,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        contentColor = fg,
                        modifier = Modifier.testTag("balance_card_month_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (canSwipeMonth) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = "Previous month",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = monthLabel,
                                style = FinFlowEmphasizedType.labelMedium
                            )
                            if (canSwipeMonth) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Next month",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                } else if (isCompactPreview) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        contentColor = fg
                    ) {
                        Text(
                            text = preferences.balanceCardAnimation.label,
                            style = FinFlowEmphasizedType.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Text(
                text = Formatters.formatMoney(
                    amount = animatedBalanceValue.toDouble(),
                    symbol = currencySymbol,
                    alwaysShowDecimals = true
                ),
                style = (if (isCompactPreview) FinFlowEmphasizedType.headlineMedium else FinFlowEmphasizedType.displayMedium).copy(
                    fontFamily = numericFont,
                    fontWeight = FontWeight.Bold
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(if (isCompactPreview) "preview_balance_text" else "current_balance_text")
            )

            if (!isCompactPreview) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (totalIncome > 0.0) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                                contentColor = fg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(ExpressiveBadgeClover)
                                            .background(primaryAccent)
                                    )
                                    Text(
                                        text = "${savingsRate.toInt()}% saved",
                                        style = FinFlowEmphasizedType.labelMedium
                                    )
                                }
                            }
                        }
                        if (balanceAdjustments != 0.0) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                contentColor = fg
                            ) {
                                Text(
                                    text = Formatters.formatCompactMoney(balanceAdjustments, currencySymbol, showSign = true),
                                    style = FinFlowEmphasizedType.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onAddBalanceClick,
                        shape = CircleShape,
                        color = primaryAccent,
                        contentColor = onPrimary,
                        modifier = Modifier.testTag("add_balance_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.add_balance),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.add_balance),
                                style = FinFlowEmphasizedType.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pure Material 3 Expressive tonal card surface with animated [MaterialShapes] silhouettes.
 * Replaces legacy glassmorphism, dark scrims, and gradient meshes.
 */
@Composable
fun ExpressiveAnimatedCardSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(CornerExtraLargeDp),
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    @Suppress("UNUSED_PARAMETER") gradientColors: List<Color>? = null,
    preferences: UserPreferences = LocalUserPreferences.current,
    content: @Composable BoxScope.() -> Unit
) {
    val primaryBgShape = preferences.balanceCardAnimation.toExpressiveShape()
    val secondaryBgShape = when (preferences.balanceCardAnimation) {
        BalanceCardAnimation.CLOVER_4 -> ExpressiveBadgeScallop
        BalanceCardAnimation.SOFT_BURST -> ExpressiveBadgeClover
        else -> ExpressiveBadgeBurst
    }

    val infinite = rememberInfiniteTransition(label = "expressive_hero_shape_bg")
    val rotSlow by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 32000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_rot_slow"
    )
    val rotCounter by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_rot_counter"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_breathe"
    )

    Surface(
        shape = shape,
        color = containerColor,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Large primary animated M3 Expressive shape silhouette
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 44.dp, y = 44.dp)
                    .size(196.dp)
                    .graphicsLayer {
                        rotationZ = rotSlow
                        scaleX = breathe
                        scaleY = breathe
                    }
                    .clip(primaryBgShape)
                    .background(accentColor.copy(alpha = 0.14f))
            )

            // Secondary counter-rotating M3 Expressive shape silhouette
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-32).dp, y = (-32).dp)
                    .size(120.dp)
                    .graphicsLayer {
                        rotationZ = rotCounter
                        scaleX = 2f - breathe
                        scaleY = 2f - breathe
                    }
                    .clip(secondaryBgShape)
                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f))
            )

            // Floating small accent shape
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-18).dp, y = 18.dp)
                    .size(46.dp)
                    .graphicsLayer {
                        rotationZ = -rotSlow * 0.6f
                        scaleX = breathe
                        scaleY = breathe
                    }
                    .clip(primaryBgShape)
                    .background(accentColor.copy(alpha = 0.09f))
            )

            content()
        }
    }
}

/**
 * Unified animated Material 3 Expressive hero summary card across Ledger, Income, Debts, Bills, and Analytics.
 */
@Composable
fun ExpressiveHeroSummaryCard(
    title: String,
    primaryValue: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    subtitle: String? = null,
    monthLabel: String? = null,
    onPreviousMonth: (() -> Unit)? = null,
    onNextMonth: (() -> Unit)? = null,
    onJumpCurrentMonth: (() -> Unit)? = null,
    compact: Boolean = false,
    preferences: UserPreferences = LocalUserPreferences.current,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val numericFont = LocalNumericFontFamily.current
    val haptics = LocalHapticFeedback.current
    var swipeDragAccum by remember { mutableFloatStateOf(0f) }
    val canSwipeMonth = onPreviousMonth != null && onNextMonth != null

    val fg = MaterialTheme.colorScheme.onPrimaryContainer
    val primaryAccent = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    ExpressiveAnimatedCardSurface(
        shape = RoundedCornerShape(CornerExtraLargeDp),
        preferences = preferences,
        modifier = modifier.then(
            if (canSwipeMonth) {
                Modifier.pointerInput(onPreviousMonth, onNextMonth) {
                    val thresholdPx = 72.dp.toPx()
                    detectHorizontalDragGestures(
                        onDragStart = { swipeDragAccum = 0f },
                        onDragEnd = { swipeDragAccum = 0f },
                        onDragCancel = { swipeDragAccum = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            swipeDragAccum += dragAmount
                            if (swipeDragAccum >= thresholdPx) {
                                swipeDragAccum = 0f
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPreviousMonth()
                            } else if (swipeDragAccum <= -thresholdPx) {
                                swipeDragAccum = 0f
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNextMonth()
                            }
                        }
                    )
                }
            } else Modifier
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compact) 18.dp else 22.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(if (compact) 36.dp else 40.dp)
                            .clip(preferences.balanceCardAnimation.toExpressiveShape())
                            .background(primaryAccent)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = onPrimary,
                            modifier = Modifier.size(if (compact) 18.dp else 20.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = if (compact) FinFlowEmphasizedType.titleSmall else FinFlowEmphasizedType.titleMedium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!monthLabel.isNullOrBlank()) {
                        Surface(
                            onClick = { onJumpCurrentMonth?.invoke() },
                            enabled = onJumpCurrentMonth != null,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            contentColor = fg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (canSwipeMonth) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronLeft,
                                        contentDescription = "Previous month",
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Text(
                                    text = monthLabel,
                                    style = FinFlowEmphasizedType.labelSmall
                                )
                                if (canSwipeMonth) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Next month",
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (!badgeText.isNullOrBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                            contentColor = fg
                        ) {
                            Text(
                                text = badgeText,
                                style = FinFlowEmphasizedType.labelSmall,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = primaryValue,
                style = (if (compact) FinFlowEmphasizedType.headlineMedium else FinFlowEmphasizedType.displaySmall).copy(
                    fontFamily = numericFont,
                    fontWeight = FontWeight.Bold
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = fg.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (extraContent != null) {
                extraContent()
            }
        }
    }
}
