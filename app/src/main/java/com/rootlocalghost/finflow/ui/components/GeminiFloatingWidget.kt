package com.rootlocalghost.finflow.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rootlocalghost.finflow.ui.screens.assistant.AssistantScreen
import com.rootlocalghost.finflow.ui.screens.assistant.FinFlowChatViewModel
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GeminiFloatingWidget(
    chatViewModel: FinFlowChatViewModel,
    liveFinancialSnapshot: String,
    currencySymbol: String = "৳",
    isOpen: Boolean,
    isTransparent: Boolean = false,
    onToggleOpen: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {}
) {
    val motionScheme = MaterialTheme.motionScheme
    val snapSpatialSpec = motionScheme.fastSpatialSpec<Float>()
    val containerSpatialSpec = motionScheme.defaultSpatialSpec<Float>()
    val effectsSpec = motionScheme.fastEffectsSpec<Float>()
    val scope = rememberCoroutineScope()

    BackHandler(enabled = isOpen) {
        onToggleOpen(false)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val edgeMarginPx = with(density) { 14.dp.toPx() }
        val pillWidthPx = with(density) { 128.dp.toPx() }
        val topMinPx = with(density) { 72.dp.toPx() }
        val bottomClearPx = with(density) { 144.dp.toPx() }
        val maxX = with(density) { maxWidth.toPx() - pillWidthPx - edgeMarginPx }.coerceAtLeast(edgeMarginPx)
        val maxY = with(density) { maxHeight.toPx() - bottomClearPx }.coerceAtLeast(topMinPx)

        // Default position: tucked cleanly at the bottom-right right above the dock/FAB instead of screen center.
        val offsetX = remember { Animatable(maxX) }
        val offsetY = remember { Animatable(maxY) }

        LaunchedEffect(maxX, maxY) {
            if (offsetX.value > maxX) offsetX.snapTo(maxX)
            if (offsetY.value > maxY) offsetY.snapTo(maxY)
        }

        // Compact Draggable Edge-Snapping Gemini Pill
        AnimatedVisibility(
            visible = !isOpen,
            enter = fadeIn(animationSpec = effectsSpec) + scaleIn(
                initialScale = 0.78f,
                animationSpec = snapSpatialSpec
            ),
            exit = fadeOut(animationSpec = effectsSpec) + scaleOut(
                targetScale = 0.78f,
                animationSpec = snapSpatialSpec
            ),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            val pillContainerColor = if (isTransparent) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
            Surface(
                onClick = { onToggleOpen(true) },
                shape = CircleShape,
                color = pillContainerColor,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shadowElevation = if (isTransparent) 2.dp else 8.dp,
                border = BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                ),
                modifier = Modifier
                    .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                    .pointerInput(maxX, maxY) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo((offsetX.value + dragAmount.x).coerceIn(edgeMarginPx, maxX))
                                offsetY.snapTo((offsetY.value + dragAmount.y).coerceIn(topMinPx, maxY))
                            }
                        }
                    }
                    .testTag("gemini_floating_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(ExpressiveBadgeScallop)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Gemini AI",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Gemini",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }

        // Smooth Container / Scale Expandable Gemini Chat Overlay
        val originX = ((offsetX.value + pillWidthPx / 2f) / with(density) { maxWidth.toPx().coerceAtLeast(1f) }).coerceIn(0.1f, 0.9f)
        val originY = ((offsetY.value) / with(density) { maxHeight.toPx().coerceAtLeast(1f) }).coerceIn(0.1f, 0.9f)
        AnimatedVisibility(
            visible = isOpen,
            enter = fadeIn(animationSpec = effectsSpec) + scaleIn(
                initialScale = 0.84f,
                transformOrigin = TransformOrigin(originX, originY),
                animationSpec = containerSpatialSpec
            ),
            exit = fadeOut(animationSpec = effectsSpec) + scaleOut(
                targetScale = 0.84f,
                transformOrigin = TransformOrigin(originX, originY),
                animationSpec = snapSpatialSpec
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    AssistantScreen(
                        chatViewModel = chatViewModel,
                        liveFinancialSnapshot = liveFinancialSnapshot,
                        currencySymbol = currencySymbol,
                        bottomBarClearance = 0.dp,
                        onOpenSettings = {
                            onToggleOpen(false)
                            onOpenSettings()
                        },
                        onCloseOverlay = { onToggleOpen(false) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
