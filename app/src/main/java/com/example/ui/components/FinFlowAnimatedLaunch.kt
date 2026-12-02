package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ExpressiveBadgeBurst
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * FinFlow v3.0.0 Material 3 Expressive kinetic launch experience.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FinFlowAnimatedLaunchScreen(
    isReadyToDismiss: Boolean,
    onLaunchAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.motionScheme
    val slowEffects = motionScheme.slowEffectsSpec<Float>()
    val defaultEffects = motionScheme.defaultEffectsSpec<Float>()
    val defaultSpatial = motionScheme.defaultSpatialSpec<Float>()
    val fastSpatial = motionScheme.fastSpatialSpec<Float>()

    val burstScale = remember { Animatable(0.3f) }
    val burstRotation = remember { Animatable(-28f) }
    val emblemScale = remember { Animatable(0.55f) }
    val spineReveal = remember { Animatable(0f) }
    val midBarReveal = remember { Animatable(0f) }
    val coinPop = remember { Animatable(0f) }
    val textReveal = remember { Animatable(0f) }
    val animChoreographyDone = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val jobs = listOf(
            launch { burstScale.animateTo(1f, animationSpec = defaultSpatial) },
            launch { burstRotation.animateTo(0f, animationSpec = slowEffects) },
            launch { emblemScale.animateTo(1f, animationSpec = defaultSpatial) },
            launch {
                delay(35)
                spineReveal.animateTo(1f, animationSpec = defaultSpatial)
            },
            launch {
                delay(95)
                midBarReveal.animateTo(1f, animationSpec = defaultSpatial)
            },
            launch {
                delay(150)
                coinPop.animateTo(1f, animationSpec = fastSpatial)
            },
            launch {
                delay(140)
                textReveal.animateTo(1f, animationSpec = defaultEffects)
            }
        )
        jobs.forEach { it.join() }
        delay(50)
        animChoreographyDone.snapTo(1f)
    }

    LaunchedEffect(isReadyToDismiss, animChoreographyDone.value) {
        if (isReadyToDismiss && animChoreographyDone.value >= 1f) {
            onLaunchAnimationFinished()
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val bgBrush = Brush.radialGradient(
        colors = listOf(
            colorScheme.primaryContainer.copy(alpha = 0.50f * textReveal.value.coerceAtLeast(0.2f)),
            colorScheme.tertiaryContainer.copy(alpha = 0.22f * textReveal.value.coerceAtLeast(0.2f)),
            colorScheme.background
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .background(bgBrush)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (isReadyToDismiss) onLaunchAnimationFinished() }
            )
            .semantics { contentDescription = "FinFlow launching" }
            .testTag("finflow_animated_launch"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(168.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .graphicsLayer {
                            scaleX = burstScale.value
                            scaleY = burstScale.value
                            rotationZ = burstRotation.value
                            alpha = 0.36f
                        }
                        .clip(ExpressiveBadgeBurst)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(colorScheme.primaryContainer, colorScheme.tertiaryContainer)
                            )
                        )
                )

                FinFlowAnimatedLogoMark(
                    size = 112.dp,
                    badgeScale = emblemScale.value,
                    orbitProgress = burstScale.value,
                    spineReveal = spineReveal.value,
                    midBarReveal = midBarReveal.value,
                    coinPop = coinPop.value
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textReveal.value
                    translationY = (1f - textReveal.value) * 18f
                }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "FinFlow",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colorScheme.onBackground
                    )
                    Surface(
                        shape = CircleShape,
                        color = colorScheme.primary
                    ) {
                        Text(
                            text = "3.0",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(colorScheme.primary, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Intelligent Personal Banking",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dynamic-color-matched animated FinFlow geometric emblem mirroring the adaptive launcher icon.
 */
@Composable
fun FinFlowAnimatedLogoMark(
    size: Dp,
    badgeScale: Float = 1f,
    orbitProgress: Float = 1f,
    spineReveal: Float = 1f,
    midBarReveal: Float = 1f,
    coinPop: Float = 1f,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerStart = colorScheme.primary
    val containerEnd = colorScheme.tertiary
    val fgPrimary = colorScheme.onPrimary
    val fgSecondary = colorScheme.primaryContainer
    val orbitColor = colorScheme.primary.copy(alpha = 0.32f)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val unit = w / 108f

        val strokePx = 3.2f * unit
        val inset = 4.5f * unit
        drawArc(
            color = orbitColor,
            startAngle = -90f,
            sweepAngle = 315f * orbitProgress.coerceIn(0f, 1.15f),
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2f, h - inset * 2f),
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )

        scale(
            scaleX = badgeScale.coerceAtLeast(0.01f),
            scaleY = badgeScale.coerceAtLeast(0.01f),
            pivot = Offset(w / 2f, h / 2f)
        ) {
            val badgeMargin = 13f * unit
            val badgeSize = w - badgeMargin * 2f
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(containerStart, containerEnd),
                    start = Offset(badgeMargin, badgeMargin),
                    end = Offset(w - badgeMargin, h - badgeMargin)
                ),
                topLeft = Offset(badgeMargin, badgeMargin),
                size = Size(badgeSize, badgeSize),
                cornerRadius = CornerRadius(24f * unit, 24f * unit)
            )

            val spineS = spineReveal.coerceIn(0.01f, 1.15f)
            scale(
                scaleX = spineS,
                scaleY = spineS,
                pivot = Offset(44f * unit, 54f * unit)
            ) {
                val spinePath = Path().apply {
                    moveTo(32f * unit, 74f * unit)
                    cubicTo(32f * unit, 77.3f * unit, 34.7f * unit, 80f * unit, 38f * unit, 80f * unit)
                    cubicTo(41.3f * unit, 80f * unit, 44f * unit, 77.3f * unit, 44f * unit, 74f * unit)
                    lineTo(44f * unit, 40f * unit)
                    lineTo(70f * unit, 40f * unit)
                    cubicTo(73.3f * unit, 40f * unit, 76f * unit, 37.3f * unit, 76f * unit, 34f * unit)
                    cubicTo(76f * unit, 30.7f * unit, 73.3f * unit, 28f * unit, 70f * unit, 28f * unit)
                    lineTo(40f * unit, 28f * unit)
                    cubicTo(35.6f * unit, 28f * unit, 32f * unit, 31.6f * unit, 32f * unit, 36f * unit)
                    close()
                }
                drawPath(path = spinePath, color = fgPrimary)
            }

            val midOffsetX = (1f - midBarReveal) * (-14f * unit)
            val midAlpha = midBarReveal.coerceIn(0f, 1f)
            translate(left = midOffsetX) {
                drawRoundRect(
                    color = fgSecondary.copy(alpha = midAlpha),
                    topLeft = Offset(48f * unit, 47f * unit),
                    size = Size(22f * unit, 10f * unit),
                    cornerRadius = CornerRadius(5f * unit, 5f * unit)
                )
            }

            val coinScale = coinPop.coerceIn(0f, 1.25f)
            if (coinScale > 0.02f) {
                drawCircle(
                    color = fgPrimary,
                    radius = 7f * unit * coinScale,
                    center = Offset(63f * unit, 71f * unit)
                )
            }
        }
    }
}
