package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.BalanceCardAnimation
import com.example.domain.model.BalanceCardGradientPreset
import com.example.domain.model.UserPreferences
import com.example.domain.util.Formatters
import com.example.ui.theme.CornerExtraLargeDp
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalNumericFontFamily
import com.example.ui.theme.LocalUserPreferences
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    val isDarkTheme = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme

    val gradientColors = when (preferences.balanceCardGradientPreset) {
        BalanceCardGradientPreset.THEME_PRIMARY -> {
            val stop1 = if (isDarkTheme) {
                lerp(colorScheme.primaryContainer, colorScheme.primary, 0.42f)
            } else {
                colorScheme.primary
            }
            val stop2 = if (isDarkTheme) {
                lerp(colorScheme.secondaryContainer, colorScheme.secondary, 0.36f)
            } else {
                colorScheme.secondary
            }
            val stop3 = if (isDarkTheme) {
                lerp(colorScheme.tertiaryContainer, colorScheme.tertiary, 0.42f)
            } else {
                colorScheme.tertiary
            }
            if (preferences.balanceCardUseThreeStops) {
                listOf(stop1, stop2, stop3)
            } else {
                listOf(stop1, stop3)
            }
        }
        BalanceCardGradientPreset.CUSTOM -> {
            if (preferences.balanceCardUseThreeStops) {
                listOf(
                    Color(preferences.balanceCardColor1Hex),
                    Color(preferences.balanceCardColor2Hex),
                    Color(preferences.balanceCardColor3Hex)
                )
            } else {
                listOf(
                    Color(preferences.balanceCardColor1Hex),
                    Color(preferences.balanceCardColor2Hex)
                )
            }
        }
        else -> {
            val preset = preferences.balanceCardGradientPreset
            if (preferences.balanceCardUseThreeStops || preset.useThreeStops) {
                listOf(
                    Color(preset.color1Hex),
                    Color(preset.color2Hex),
                    Color(preset.color3Hex)
                )
            } else {
                listOf(
                    Color(preset.color1Hex),
                    Color(preset.color2Hex)
                )
            }
        }
    }

    val contrastScrimAlpha = computeContrastScrimAlpha(gradientColors)

    val animMode = preferences.balanceCardAnimation
    val cycleProgress: Float
    val shimmerSweep: Float
    val wavePulse: Float
    if (animMode != BalanceCardAnimation.NONE) {
        val infiniteTransition = rememberInfiniteTransition(label = "balance_card_motion")
        val c by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cycle_progress"
        )
        val s by infiniteTransition.animateFloat(
            initialValue = -0.45f,
            targetValue = 1.45f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_sweep"
        )
        val w by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "wave_pulse"
        )
        cycleProgress = c
        shimmerSweep = s
        wavePulse = w
    } else {
        cycleProgress = 0f
        shimmerSweep = 0f
        wavePulse = 0f
    }

    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    val smoothTiltX by animateFloatAsState(
        targetValue = tiltX,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "tilt_x"
    )
    val smoothTiltY by animateFloatAsState(
        targetValue = tiltY,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "tilt_y"
    )

    val animatedBalanceValue by animateFloatAsState(
        targetValue = netBalance.toFloat(),
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "counter_roll_balance"
    )
    val displayedBalance = if (animMode == BalanceCardAnimation.COUNTER_ROLL) {
        animatedBalanceValue.toDouble()
    } else {
        netBalance
    }

    val baseAngleRad = (preferences.balanceCardAngleDeg * PI / 180.0).toFloat()
    val twoPi = (2.0 * PI).toFloat()

    val haptics = LocalHapticFeedback.current
    var swipeDragAccum by remember { mutableFloatStateOf(0f) }
    val canSwipeMonth = !isCompactPreview && onPreviousMonth != null && onNextMonth != null

    Surface(
        shape = RoundedCornerShape(CornerExtraLargeDp),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                if (animMode == BalanceCardAnimation.INTERACTIVE_PARALLAX) {
                    val idleYaw = sin(cycleProgress * twoPi) * 1.4f
                    val idlePitch = cos(cycleProgress * twoPi) * 1.0f
                    rotationX = smoothTiltY * 7f + idlePitch
                    rotationY = -smoothTiltX * 7f + idleYaw
                    cameraDistance = 14f * density
                }
            }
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
                } else if (animMode == BalanceCardAnimation.INTERACTIVE_PARALLAX) {
                    Modifier.pointerInput(animMode) {
                        detectDragGestures(
                            onDragEnd = {
                                tiltX = 0f
                                tiltY = 0f
                            },
                            onDragCancel = {
                                tiltX = 0f
                                tiltY = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                tiltX = (tiltX + dragAmount.x / 110f).coerceIn(-1f, 1f)
                                tiltY = (tiltY + dragAmount.y / 110f).coerceIn(-1f, 1f)
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
            .testTag(if (isCompactPreview) "balance_studio_preview_card" else "hero_balance_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f
                val cy = h * 0.5f

                val activeAngle = if (animMode == BalanceCardAnimation.MESH_AURORA) {
                    baseAngleRad + sin(cycleProgress * twoPi) * 0.28f
                } else {
                    baseAngleRad
                }
                val dx = cos(activeAngle) * w * 0.52f
                val dy = sin(activeAngle) * h * 0.52f

                drawRect(
                    brush = Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset(cx - dx, cy - dy),
                        end = Offset(cx + dx, cy + dy)
                    )
                )

                val accentTint1 = gradientColors.last()
                val accentTint2 = gradientColors.first()

                when (animMode) {
                    BalanceCardAnimation.MESH_AURORA -> {
                        val theta = cycleProgress * twoPi
                        val orb1 = Offset(
                            x = w * (0.22f + 0.22f * cos(theta)),
                            y = h * (0.25f + 0.18f * sin(theta))
                        )
                        val orb2 = Offset(
                            x = w * (0.78f + 0.18f * sin(theta * 1.1f)),
                            y = h * (0.68f + 0.20f * cos(theta))
                        )
                        val orb3 = Offset(
                            x = w * (0.55f + 0.24f * cos(theta + 2.1f)),
                            y = h * (0.35f + 0.22f * sin(theta + 1.4f))
                        )

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(accentTint1.copy(alpha = 0.45f), Color.Transparent),
                                center = orb1,
                                radius = size.maxDimension * 0.65f
                            ),
                            center = orb1,
                            radius = size.maxDimension * 0.65f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                                center = orb2,
                                radius = size.maxDimension * 0.58f
                            ),
                            center = orb2,
                            radius = size.maxDimension * 0.58f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(accentTint2.copy(alpha = 0.35f), Color.Transparent),
                                center = orb3,
                                radius = size.maxDimension * 0.52f
                            ),
                            center = orb3,
                            radius = size.maxDimension * 0.52f
                        )

                        // Flowing translucent silk ribbon curves
                        val waveLift = sin(theta) * (h * 0.10f)
                        val waveShift = cos(theta) * (h * 0.08f)
                        val ribbonPath = Path().apply {
                            moveTo(0f, h * 0.72f + waveLift)
                            cubicTo(
                                w * 0.32f, h * 0.48f - waveShift,
                                w * 0.66f, h * 0.92f + waveLift,
                                w, h * 0.58f - waveShift
                            )
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(
                            path = ribbonPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.16f),
                                    Color.White.copy(alpha = 0.02f)
                                ),
                                startY = h * 0.45f,
                                endY = h
                            )
                        )

                        val ribbonPath2 = Path().apply {
                            moveTo(0f, h * 0.85f - waveShift)
                            cubicTo(
                                w * 0.38f, h * 0.96f + waveLift,
                                w * 0.72f, h * 0.54f - waveLift,
                                w, h * 0.78f + waveShift
                            )
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(
                            path = ribbonPath2,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.12f),
                                    Color.Transparent
                                ),
                                startY = h * 0.5f,
                                endY = h
                            )
                        )
                    }

                    BalanceCardAnimation.BREATHING_GLOW -> {
                        val origin = Offset(w * 0.86f, h * 0.24f)
                        // Soft rhythmic backdrop glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.20f + 0.12f * wavePulse),
                                    Color.Transparent
                                ),
                                center = origin,
                                radius = size.maxDimension * (0.48f + 0.14f * wavePulse)
                            ),
                            center = origin,
                            radius = size.maxDimension * (0.48f + 0.14f * wavePulse)
                        )

                        // Three staggered expanding luminous ripple rings
                        for (ringIdx in 0..2) {
                            val t = (cycleProgress + ringIdx / 3f) % 1f
                            val radius = size.minDimension * (0.22f + t * 1.15f)
                            val alpha = (1f - t) * 0.28f
                            drawCircle(
                                color = Color.White.copy(alpha = alpha),
                                radius = radius,
                                center = origin,
                                style = Stroke(width = (2.2f - t * 1.2f).dp.toPx())
                            )
                        }

                        // Smooth diagonal prism light sweep
                        val beamCenter = shimmerSweep * w
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.18f),
                                    Color.Transparent
                                ),
                                start = Offset(beamCenter - w * 0.28f, 0f),
                                end = Offset(beamCenter + w * 0.28f, h)
                            )
                        )
                    }

                    BalanceCardAnimation.INTERACTIVE_PARALLAX -> {
                        val theta = cycleProgress * twoPi
                        val shiftX = (smoothTiltX * 18.dp.toPx()) + cos(theta) * 6.dp.toPx()
                        val shiftY = (smoothTiltY * 14.dp.toPx()) + sin(theta) * 4.dp.toPx()

                        // Layered topographic contour arcs that shift with tilt depth
                        for (i in 1..4) {
                            val depth = i * 0.32f
                            val arcCenter = Offset(
                                x = w * 0.88f + shiftX * depth,
                                y = h * 0.22f + shiftY * depth
                            )
                            val radius = size.minDimension * (0.38f + i * 0.26f)
                            drawCircle(
                                color = Color.White.copy(alpha = 0.20f - i * 0.03f),
                                radius = radius,
                                center = arcCenter,
                                style = Stroke(width = 1.4.dp.toPx())
                            )
                        }

                        // Specular holographic sheen tracking finger tilt + ambient sweep
                        val sheenX = w * (0.5f + smoothTiltX * 0.38f + (shimmerSweep - 0.5f) * 0.35f)
                        val sheenY = h * (0.45f + smoothTiltY * 0.38f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.26f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.Transparent
                                ),
                                center = Offset(sheenX, sheenY),
                                radius = size.maxDimension * 0.55f
                            ),
                            center = Offset(sheenX, sheenY),
                            radius = size.maxDimension * 0.55f
                        )
                    }

                    BalanceCardAnimation.COUNTER_ROLL -> {
                        val beamCenter = shimmerSweep * (w * 1.2f)
                        // Twin angled kinetic light ribbons
                        val bandWidth = w * 0.24f
                        val slant = h * 0.35f
                        val band1 = Path().apply {
                            moveTo(beamCenter - bandWidth, 0f)
                            lineTo(beamCenter, 0f)
                            lineTo(beamCenter - slant, h)
                            lineTo(beamCenter - bandWidth - slant, h)
                            close()
                        }
                        drawPath(
                            path = band1,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.14f),
                                    Color.White.copy(alpha = 0.03f)
                                )
                            )
                        )

                        // Subtle architectural corner rings
                        val ringCenter = Offset(w * 0.90f, h * 0.86f)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.14f),
                            radius = size.minDimension * (0.42f + 0.05f * wavePulse),
                            center = ringCenter,
                            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.09f),
                            radius = size.minDimension * (0.64f - 0.05f * wavePulse),
                            center = ringCenter,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }

                    BalanceCardAnimation.LIQUID_WAVES -> {
                        val theta = cycleProgress * twoPi
                        for (layer in 0..2) {
                            val phase = theta + layer * 1.4f
                            val baseY = h * (0.48f + layer * 0.16f)
                            val amp = h * (0.09f - layer * 0.015f)
                            val wavePath = Path().apply {
                                moveTo(0f, baseY + sin(phase) * amp)
                                cubicTo(
                                    w * 0.33f, baseY - cos(phase) * amp,
                                    w * 0.66f, baseY + sin(phase + 1.2f) * amp,
                                    w, baseY - sin(phase) * amp
                                )
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(
                                path = wavePath,
                                color = Color.White.copy(alpha = 0.09f + layer * 0.04f)
                            )
                        }
                    }

                    BalanceCardAnimation.PLASMA_ORBS -> {
                        val theta = cycleProgress * twoPi
                        val orbs = listOf(
                            Offset(w * (0.25f + 0.18f * cos(theta)), h * (0.3f + 0.2f * sin(theta))) to 0.45f,
                            Offset(w * (0.75f + 0.15f * sin(theta * 1.3f)), h * (0.65f + 0.2f * cos(theta))) to 0.52f,
                            Offset(w * (0.5f + 0.22f * cos(theta + 2.4f)), h * (0.5f + 0.18f * sin(theta + 1.8f))) to 0.38f
                        )
                        orbs.forEachIndexed { idx, (center, radiusScale) ->
                            val r = size.minDimension * radiusScale * (0.9f + 0.15f * wavePulse)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (idx == 1) 0.24f else 0.18f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = r
                                ),
                                center = center,
                                radius = r
                            )
                        }
                    }

                    BalanceCardAnimation.STARFIELD_SPARKLE -> {
                        val theta = cycleProgress * twoPi
                        val stars = listOf(
                            0.14f to 0.22f, 0.28f to 0.65f, 0.42f to 0.18f,
                            0.58f to 0.78f, 0.72f to 0.32f, 0.86f to 0.58f,
                            0.22f to 0.84f, 0.66f to 0.14f, 0.91f to 0.24f
                        )
                        stars.forEachIndexed { idx, (sx, sy) ->
                            val twinkle = (0.35f + 0.65f * ((1f + sin(theta + idx * 0.9f)) * 0.5f))
                            val pos = Offset(w * sx, h * sy)
                            drawCircle(
                                color = Color.White.copy(alpha = 0.42f * twinkle),
                                radius = (2.2f + (idx % 3) * 1.1f).dp.toPx() * (0.8f + 0.3f * twinkle),
                                center = pos
                            )
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                                center = Offset(w * 0.78f, h * 0.26f),
                                radius = size.maxDimension * 0.55f
                            ),
                            center = Offset(w * 0.78f, h * 0.26f),
                            radius = size.maxDimension * 0.55f
                        )
                    }

                    BalanceCardAnimation.GEOMETRIC_PULSE -> {
                        val anchor = Offset(w * 0.84f, h * 0.28f)
                        for (i in 0..3) {
                            val t = (cycleProgress + i * 0.25f) % 1f
                            val radius = size.minDimension * (0.18f + t * 0.95f)
                            drawCircle(
                                color = Color.White.copy(alpha = (1f - t) * 0.24f),
                                radius = radius,
                                center = anchor,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                        }
                        val pulseShift = wavePulse * 12.dp.toPx()
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.minDimension * 0.44f + pulseShift,
                            center = Offset(w * 0.12f, h * 0.88f)
                        )
                    }

                    BalanceCardAnimation.NONE -> {
                        // Crisp satin finish with subtle corner architectural line
                        val anchor = Offset(w * 0.92f, h * 0.18f)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.10f),
                            radius = size.minDimension * 0.58f,
                            center = anchor,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.06f),
                            radius = size.minDimension * 0.82f,
                            center = anchor,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                }

                if (contrastScrimAlpha > 0f) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = contrastScrimAlpha * 0.65f),
                                Color.Black.copy(alpha = contrastScrimAlpha)
                            )
                        )
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (isCompactPreview) 16.dp else 22.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompactPreview) 8.dp else 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Wallet,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.current_balance),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }

                    if (!isCompactPreview) {
                        Surface(
                            onClick = onAddBalanceClick,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier.testTag("add_balance_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.add_balance),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.add_balance),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = animMode.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Text(
                    text = Formatters.formatMoney(
                        amount = displayedBalance,
                        symbol = currencySymbol,
                        alwaysShowDecimals = true
                    ),
                    style = (if (isCompactPreview) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall).copy(
                        fontFamily = numericFont,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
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
                        val subline = buildString {
                            if (openingBalance != 0.0) {
                                append("Carried ")
                                append(Formatters.formatCompactMoney(openingBalance, currencySymbol, showSign = true))
                            } else {
                                append("Cash flow")
                            }
                            if (balanceAdjustments != 0.0) {
                                append(" · Adj ")
                                append(Formatters.formatMoney(balanceAdjustments, currencySymbol, showSign = true))
                            }
                        }
                        Text(
                            text = subline,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )

                        if (totalIncome > 0.0) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "${savingsRate.toInt()}% saved",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (!monthLabel.isNullOrBlank()) {
                        Surface(
                            onClick = { onJumpCurrentMonth?.invoke() },
                            enabled = onJumpCurrentMonth != null,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.testTag("balance_card_month_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (canSwipeMonth) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronLeft,
                                        contentDescription = "Swipe right for previous month",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = if (canSwipeMonth) "$monthLabel · Swipe" else monthLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (canSwipeMonth) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Swipe left for next month",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reusable animated expressive card surface used across all hero and summary cards in the app.
 */
@Composable
fun ExpressiveAnimatedCardSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(CornerExtraLargeDp),
    gradientColors: List<Color>? = null,
    preferences: UserPreferences = LocalUserPreferences.current,
    content: @Composable BoxScope.() -> Unit
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val resolvedColors = gradientColors ?: when (preferences.balanceCardGradientPreset) {
        BalanceCardGradientPreset.THEME_PRIMARY -> {
            val s1 = if (isDarkTheme) lerp(colorScheme.primaryContainer, colorScheme.primary, 0.42f) else colorScheme.primary
            val s2 = if (isDarkTheme) lerp(colorScheme.tertiaryContainer, colorScheme.tertiary, 0.42f) else colorScheme.tertiary
            listOf(s1, s2)
        }
        BalanceCardGradientPreset.CUSTOM -> listOf(
            Color(preferences.balanceCardColor1Hex),
            Color(preferences.balanceCardColor2Hex)
        )
        else -> listOf(
            Color(preferences.balanceCardGradientPreset.color1Hex),
            Color(preferences.balanceCardGradientPreset.color2Hex)
        )
    }

    val animMode = preferences.balanceCardAnimation
    val cycleProgress: Float
    val wavePulse: Float
    val shimmerSweep: Float
    if (animMode != BalanceCardAnimation.NONE) {
        val infiniteTransition = rememberInfiniteTransition(label = "expressive_card_bg")
        val c by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bg_cycle"
        )
        val w by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bg_pulse"
        )
        val s by infiniteTransition.animateFloat(
            initialValue = -0.45f,
            targetValue = 1.45f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bg_shimmer"
        )
        cycleProgress = c
        wavePulse = w
        shimmerSweep = s
    } else {
        cycleProgress = 0f
        wavePulse = 0f
        shimmerSweep = 0f
    }

    val twoPi = (2.0 * PI).toFloat()
    val baseAngleRad = (preferences.balanceCardAngleDeg * PI / 180.0).toFloat()
    val contrastScrimAlpha = computeContrastScrimAlpha(resolvedColors)

    Surface(
        shape = shape,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f
                val cy = h * 0.5f
                val dx = cos(baseAngleRad) * w * 0.52f
                val dy = sin(baseAngleRad) * h * 0.52f

                drawRect(
                    brush = Brush.linearGradient(
                        colors = resolvedColors,
                        start = Offset(cx - dx, cy - dy),
                        end = Offset(cx + dx, cy + dy)
                    )
                )

                val theta = cycleProgress * twoPi
                when (animMode) {
                    BalanceCardAnimation.MESH_AURORA, BalanceCardAnimation.INTERACTIVE_PARALLAX -> {
                        val orb = Offset(w * (0.25f + 0.2f * cos(theta)), h * (0.3f + 0.18f * sin(theta)))
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                                center = orb,
                                radius = size.maxDimension * 0.6f
                            ),
                            center = orb,
                            radius = size.maxDimension * 0.6f
                        )
                    }
                    BalanceCardAnimation.BREATHING_GLOW, BalanceCardAnimation.GEOMETRIC_PULSE -> {
                        val anchor = Offset(w * 0.85f, h * 0.25f)
                        for (i in 0..2) {
                            val t = (cycleProgress + i / 3f) % 1f
                            drawCircle(
                                color = Color.White.copy(alpha = (1f - t) * 0.24f),
                                radius = size.minDimension * (0.2f + t * 1.0f),
                                center = anchor,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                        }
                    }
                    BalanceCardAnimation.LIQUID_WAVES -> {
                        for (layer in 0..1) {
                            val phase = theta + layer * 1.5f
                            val baseY = h * (0.55f + layer * 0.18f)
                            val amp = h * 0.08f
                            val p = Path().apply {
                                moveTo(0f, baseY + sin(phase) * amp)
                                cubicTo(w * 0.35f, baseY - cos(phase) * amp, w * 0.68f, baseY + sin(phase) * amp, w, baseY)
                                lineTo(w, h); lineTo(0f, h); close()
                            }
                            drawPath(p, color = Color.White.copy(alpha = 0.10f + layer * 0.04f))
                        }
                    }
                    BalanceCardAnimation.PLASMA_ORBS -> {
                        val orb1 = Offset(w * (0.25f + 0.16f * cos(theta)), h * (0.35f + 0.2f * sin(theta)))
                        val orb2 = Offset(w * (0.75f + 0.16f * sin(theta)), h * (0.65f + 0.2f * cos(theta)))
                        listOf(orb1, orb2).forEach { c ->
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                                    center = c,
                                    radius = size.minDimension * (0.42f + 0.08f * wavePulse)
                                ),
                                center = c,
                                radius = size.minDimension * (0.42f + 0.08f * wavePulse)
                            )
                        }
                    }
                    BalanceCardAnimation.STARFIELD_SPARKLE -> {
                        val pts = listOf(0.16f to 0.25f, 0.35f to 0.7f, 0.55f to 0.22f, 0.78f to 0.65f, 0.88f to 0.28f)
                        pts.forEachIndexed { idx, (sx, sy) ->
                            val tw = 0.35f + 0.65f * ((1f + sin(theta + idx)) * 0.5f)
                            drawCircle(Color.White.copy(alpha = 0.42f * tw), radius = 2.6.dp.toPx(), center = Offset(w * sx, h * sy))
                        }
                    }
                    BalanceCardAnimation.COUNTER_ROLL -> {
                        val beamX = shimmerSweep * w * 1.2f
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent),
                                start = Offset(beamX - w * 0.25f, 0f),
                                end = Offset(beamX + w * 0.25f, h)
                            )
                        )
                    }
                    BalanceCardAnimation.NONE -> {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.minDimension * 0.58f,
                            center = Offset(w * 0.9f, h * 0.2f),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                }

                if (contrastScrimAlpha > 0f) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = contrastScrimAlpha * 0.65f),
                                Color.Black.copy(alpha = contrastScrimAlpha)
                            )
                        )
                    )
                }
            }
            content()
        }
    }
}

private fun computeContrastScrimAlpha(colors: List<Color>): Float {
    if (colors.isEmpty()) return 0f
    val avgLum = colors.map { it.luminance() }.average().toFloat()
    val maxLum = colors.maxOf { it.luminance() }
    val effectiveLum = maxOf(avgLum, maxLum * 0.85f)
    if (effectiveLum <= 0.16f) return 0f
    return ((effectiveLum - 0.12f) * 0.85f).coerceIn(0.22f, 0.68f)
}

/**
 * Unified animated hero summary card matching ExpressiveBalanceCard across all tabs
 * (Account Balance, Expected Monthly Inflows, Net Debt Position, Monthly Committed, Analytics).
 */
@Composable
fun ExpressiveHeroSummaryCard(
    title: String,
    primaryValue: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    subtitle: String? = null,
    monthLabel: String? = null,
    onPreviousMonth: (() -> Unit)? = null,
    onNextMonth: (() -> Unit)? = null,
    onJumpCurrentMonth: (() -> Unit)? = null,
    compact: Boolean = false,
    preferences: UserPreferences = LocalUserPreferences.current,
    extraContent: (@Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit)? = null
) {
    val numericFont = LocalNumericFontFamily.current
    val haptics = LocalHapticFeedback.current
    var swipeDragAccum by remember { mutableFloatStateOf(0f) }
    val canSwipeMonth = onPreviousMonth != null && onNextMonth != null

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
            } else {
                Modifier
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compact) 16.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(if (compact) 30.dp else 34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(if (compact) 16.dp else 18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!badgeText.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Text(
                text = primaryValue,
                style = (if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall).copy(
                    fontFamily = numericFont,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }

            if (!monthLabel.isNullOrBlank()) {
                Surface(
                    onClick = { onJumpCurrentMonth?.invoke() },
                    enabled = onJumpCurrentMonth != null,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (canSwipeMonth) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Swipe right for previous month",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = if (canSwipeMonth) "$monthLabel · Swipe" else monthLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (canSwipeMonth) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Swipe left for next month",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            if (extraContent != null) {
                extraContent()
            }
        }
    }
}
