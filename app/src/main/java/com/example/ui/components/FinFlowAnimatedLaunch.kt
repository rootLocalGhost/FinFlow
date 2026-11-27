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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-screen Material You dynamic-color-matched animated launch experience.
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

    val badgeScale = remember { Animatable(0.58f) }
    val haloProgress = remember { Animatable(0f) }
    val orbitProgress = remember { Animatable(0f) }
    val spineReveal = remember { Animatable(0f) }
    val midBarReveal = remember { Animatable(0f) }
    val coinPop = remember { Animatable(0f) }
    val wordmarkAlpha = remember { Animatable(0f) }
    val wordmarkOffset = remember { Animatable(22f) }
    val animChoreographyDone = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val jobs = listOf(
            launch { haloProgress.animateTo(1f, animationSpec = slowEffects) },
            launch { badgeScale.animateTo(1f, animationSpec = defaultSpatial) },
            launch { orbitProgress.animateTo(1f, animationSpec = slowEffects) },
            launch {
                delay(40)
                spineReveal.animateTo(1f, animationSpec = defaultSpatial)
            },
            launch {
                delay(120)
                midBarReveal.animateTo(1f, animationSpec = defaultSpatial)
            },
            launch {
                delay(200)
                coinPop.animateTo(1f, animationSpec = fastSpatial)
            },
            launch {
                delay(180)
                launch { wordmarkAlpha.animateTo(1f, animationSpec = defaultEffects) }
                launch { wordmarkOffset.animateTo(0f, animationSpec = defaultSpatial) }
            }
        )
        jobs.forEach { it.join() }
        delay(220)
        animChoreographyDone.snapTo(1f)
    }

    LaunchedEffect(isReadyToDismiss, animChoreographyDone.value) {
        if (isReadyToDismiss && animChoreographyDone.value >= 1f) {
            onLaunchAnimationFinished()
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val auraBrush = Brush.radialGradient(
        colors = listOf(
            colorScheme.primaryContainer.copy(alpha = 0.55f * haloProgress.value),
            colorScheme.tertiaryContainer.copy(alpha = 0.28f * haloProgress.value),
            Color.Transparent
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (isReadyToDismiss) onLaunchAnimationFinished() }
            )
            .semantics { contentDescription = "FinFlow launching" }
            .testTag("animated_launch_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Ambient Material You breathing glow backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * (0.42f + 0.14f * haloProgress.value)
            drawCircle(
                brush = auraBrush,
                radius = radius,
                center = Offset(size.width * 0.5f, size.height * 0.44f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            FinFlowAnimatedLogoMark(
                size = 136.dp,
                badgeScale = badgeScale.value,
                orbitProgress = orbitProgress.value,
                spineReveal = spineReveal.value,
                midBarReveal = midBarReveal.value,
                coinPop = coinPop.value
            )

            Spacer(modifier = Modifier.height(26.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = wordmarkAlpha.value.coerceIn(0f, 1f)
                    translationY = wordmarkOffset.value
                }
            ) {
                Text(
                    text = "FinFlow",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = colorScheme.secondaryContainer.copy(alpha = 0.85f)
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
                            text = "Adaptive Personal Finance",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSecondaryContainer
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

        // Subtle sweeping Material You orbital arc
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
            // Squircle adaptive crest matching launcher silhouette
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

            // 1. Spine + Top Ascending Wave ("F" pillar + top wing)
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

            // 2. Middle Cash-Flow Bar (slides cleanly into position)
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

            // 3. Apex Wealth Coin Orb (expressive spring pop)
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
