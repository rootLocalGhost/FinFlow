package com.rootlocalghost.finflow.ui.components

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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeBurst
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeClover
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * FinFlow Material 3 Expressive kinetic launch experience.
 * Automatically adapts to the device's dynamic theme colors and never displays a static logo.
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

    val outerBurstScale = remember { Animatable(0.25f) }
    val outerBurstRot = remember { Animatable(-48f) }
    val cloverScale = remember { Animatable(0.4f) }
    val cloverRot = remember { Animatable(32f) }
    val emblemScale = remember { Animatable(0.45f) }
    val spineReveal = remember { Animatable(0f) }
    val midBarReveal = remember { Animatable(0f) }
    val sparkPop = remember { Animatable(0f) }
    val textReveal = remember { Animatable(0f) }
    val animChoreographyDone = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val jobs = listOf(
            launch { outerBurstScale.animateTo(1f, animationSpec = defaultSpatial) },
            launch { outerBurstRot.animateTo(0f, animationSpec = slowEffects) },
            launch {
                delay(25)
                cloverScale.animateTo(1f, animationSpec = defaultSpatial)
            },
            launch {
                delay(25)
                cloverRot.animateTo(0f, animationSpec = slowEffects)
            },
            launch {
                delay(40)
                emblemScale.animateTo(1f, animationSpec = defaultSpatial)
            },
            launch {
                delay(70)
                spineReveal.animateTo(1f, animationSpec = defaultSpatial)
            },
            launch {
                delay(120)
                midBarReveal.animateTo(1f, animationSpec = defaultSpatial)
            },
            launch {
                delay(165)
                sparkPop.animateTo(1f, animationSpec = fastSpatial)
            },
            launch {
                delay(150)
                textReveal.animateTo(1f, animationSpec = defaultEffects)
            }
        )
        jobs.forEach { it.join() }
        delay(80)
        animChoreographyDone.snapTo(1f)
    }

    LaunchedEffect(isReadyToDismiss, animChoreographyDone.value) {
        if (isReadyToDismiss && animChoreographyDone.value >= 1f) {
            onLaunchAnimationFinished()
        }
    }

    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.surface)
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
                modifier = Modifier.size(196.dp)
            ) {
                // Outer animated M3 Expressive SoftBurst halo
                Box(
                    modifier = Modifier
                        .size(184.dp)
                        .graphicsLayer {
                            scaleX = outerBurstScale.value
                            scaleY = outerBurstScale.value
                            rotationZ = outerBurstRot.value
                        }
                        .clip(ExpressiveBadgeBurst)
                        .background(colorScheme.primaryContainer.copy(alpha = 0.55f))
                )

                // Middle counter-rotating M3 Expressive Clover4Leaf layer
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .graphicsLayer {
                            scaleX = cloverScale.value
                            scaleY = cloverScale.value
                            rotationZ = cloverRot.value
                        }
                        .clip(ExpressiveBadgeClover)
                        .background(colorScheme.tertiaryContainer.copy(alpha = 0.7f))
                )

                // Inner dynamic-theme-matched animated FinFlow mark
                FinFlowAnimatedLogoMark(
                    size = 112.dp,
                    badgeScale = emblemScale.value,
                    orbitProgress = outerBurstScale.value,
                    spineReveal = spineReveal.value,
                    midBarReveal = midBarReveal.value,
                    coinPop = sparkPop.value
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textReveal.value
                    translationY = (1f - textReveal.value) * 20f
                }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "FinFlow",
                        style = FinFlowEmphasizedType.displaySmall,
                        color = colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = colorScheme.primaryContainer
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(ExpressiveBadgeScallop)
                                    .background(colorScheme.primary)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dynamic-color-matched animated FinFlow geometric emblem mirroring the new launcher & splash logo.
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
    val containerColor = colorScheme.primary
    val fgPrimary = colorScheme.onPrimary
    val fgSecondary = colorScheme.primaryContainer
    val orbitColor = colorScheme.primary.copy(alpha = 0.32f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        // Expressive scalloped container matching Material 3 Expressive shapes
        Box(
            modifier = Modifier
                .size(size * 0.84f)
                .graphicsLayer {
                    val s = badgeScale.coerceAtLeast(0.01f)
                    scaleX = s
                    scaleY = s
                }
                .clip(ExpressiveBadgeScallop)
                .background(containerColor)
        )

        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val unit = w / 108f

            val strokePx = 3f * unit
            val inset = 3.5f * unit
            drawArc(
                color = orbitColor,
                startAngle = -90f,
                sweepAngle = 300f * orbitProgress.coerceIn(0f, 1.15f),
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
                val spineS = spineReveal.coerceIn(0.01f, 1.15f)
                scale(
                    scaleX = spineS,
                    scaleY = spineS,
                    pivot = Offset(49f * unit, 54f * unit)
                ) {
                    val spinePath = Path().apply {
                        moveTo(35f * unit, 71f * unit)
                        cubicTo(35f * unit, 74.8f * unit, 38.1f * unit, 78f * unit, 42f * unit, 78f * unit)
                        cubicTo(45.9f * unit, 78f * unit, 49f * unit, 74.8f * unit, 49f * unit, 71f * unit)
                        lineTo(49f * unit, 47f * unit)
                        cubicTo(49f * unit, 44.8f * unit, 50.8f * unit, 43f * unit, 53f * unit, 43f * unit)
                        lineTo(70f * unit, 43f * unit)
                        cubicTo(73.9f * unit, 43f * unit, 77f * unit, 39.9f * unit, 77f * unit, 36f * unit)
                        cubicTo(77f * unit, 32.1f * unit, 73.9f * unit, 29f * unit, 70f * unit, 29f * unit)
                        lineTo(46f * unit, 29f * unit)
                        cubicTo(39.9f * unit, 29f * unit, 35f * unit, 33.9f * unit, 35f * unit, 40f * unit)
                        close()
                    }
                    drawPath(path = spinePath, color = fgPrimary)
                }

                val midOffsetX = (1f - midBarReveal) * (-12f * unit)
                val midAlpha = midBarReveal.coerceIn(0f, 1f)
                translate(left = midOffsetX) {
                    drawRoundRect(
                        color = fgSecondary.copy(alpha = midAlpha),
                        topLeft = Offset(51f * unit, 49f * unit),
                        size = Size(23f * unit, 11f * unit),
                        cornerRadius = CornerRadius(5.5f * unit, 5.5f * unit)
                    )
                }

                val sparkScale = coinPop.coerceIn(0f, 1.25f)
                if (sparkScale > 0.02f) {
                    rotate(
                        degrees = (1f - coinPop.coerceIn(0f, 1f)) * -45f,
                        pivot = Offset(65f * unit, 71f * unit)
                    ) {
                        scale(
                            scaleX = sparkScale,
                            scaleY = sparkScale,
                            pivot = Offset(65f * unit, 71f * unit)
                        ) {
                            val sparkPath = Path().apply {
                                moveTo(65f * unit, 63.5f * unit)
                                cubicTo(67.2f * unit, 63.5f * unit, 67.8f * unit, 64.1f * unit, 67.8f * unit, 66.3f * unit)
                                cubicTo(67.8f * unit, 67.5f * unit, 68.5f * unit, 68.2f * unit, 69.7f * unit, 68.2f * unit)
                                cubicTo(71.9f * unit, 68.2f * unit, 72.5f * unit, 68.8f * unit, 72.5f * unit, 71f * unit)
                                cubicTo(72.5f * unit, 73.2f * unit, 71.9f * unit, 73.8f * unit, 69.7f * unit, 73.8f * unit)
                                cubicTo(68.5f * unit, 73.8f * unit, 67.8f * unit, 74.5f * unit, 67.8f * unit, 75.7f * unit)
                                cubicTo(67.8f * unit, 77.9f * unit, 67.2f * unit, 78.5f * unit, 65f * unit, 78.5f * unit)
                                cubicTo(62.8f * unit, 78.5f * unit, 62.2f * unit, 77.9f * unit, 62.2f * unit, 75.7f * unit)
                                cubicTo(62.2f * unit, 74.5f * unit, 61.5f * unit, 73.8f * unit, 60.3f * unit, 73.8f * unit)
                                cubicTo(58.1f * unit, 73.8f * unit, 57.5f * unit, 73.2f * unit, 57.5f * unit, 71f * unit)
                                cubicTo(57.5f * unit, 68.8f * unit, 58.1f * unit, 68.2f * unit, 60.3f * unit, 68.2f * unit)
                                cubicTo(61.5f * unit, 68.2f * unit, 62.2f * unit, 67.5f * unit, 62.2f * unit, 66.3f * unit)
                                cubicTo(62.2f * unit, 64.1f * unit, 62.8f * unit, 63.5f * unit, 65f * unit, 63.5f * unit)
                                close()
                            }
                            drawPath(path = sparkPath, color = fgPrimary)
                        }
                    }
                }
            }
        }
    }
}
