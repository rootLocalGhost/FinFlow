package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Shape
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeDp
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeDp
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedDp
import com.rootlocalghost.finflow.ui.theme.CornerLargeShape
import com.rootlocalghost.finflow.ui.theme.CornerMediumDp
import com.rootlocalghost.finflow.ui.theme.CornerSmallDp
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.ui.theme.innerCornerRadius
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.composed
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * Material 3 Expressive Bento-style segmented toggle row used across Ledger, Income, Debts, Bills, and Analytics.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveConnectedButtonGroup(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "group_opt",
    activeContainerColors: List<Color>? = null,
    activeContentColors: List<Color>? = null
) {
    val motionScheme = MaterialTheme.motionScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { index, label ->
            val checked = selectedIndex == index
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val targetBg = if (checked) {
                activeContainerColors?.getOrNull(index) ?: MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
            val targetFg = if (checked) {
                activeContentColors?.getOrNull(index) ?: MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            val containerColor by animateColorAsState(
                targetValue = targetBg,
                animationSpec = motionScheme.fastEffectsSpec(),
                label = "toggle_bg_$index"
            )
            val contentColor by animateColorAsState(
                targetValue = targetFg,
                animationSpec = motionScheme.fastEffectsSpec(),
                label = "toggle_fg_$index"
            )
            val cornerRadius by animateDpAsState(
                targetValue = when {
                    isPressed -> CornerMediumDp
                    checked -> CornerLargeIncreasedDp
                    else -> CornerLargeDp
                },
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "toggle_corner_$index"
            )
            val scale by animateFloatAsState(
                targetValue = if (isPressed) 0.95f else 1f,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "toggle_scale_$index"
            )

            Surface(
                onClick = { onSelect(index) },
                interactionSource = interactionSource,
                shape = RoundedCornerShape(cornerRadius),
                color = containerColor,
                contentColor = contentColor,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .semantics {
                        selected = checked
                        role = Role.Tab
                    }
                    .testTag("${tagPrefix}_$index")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (checked) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 10.dp, y = 10.dp)
                                .size(38.dp)
                                .clip(ExpressiveBadgeScallop)
                                .background(contentColor.copy(alpha = 0.10f))
                        )
                    }
                    Text(
                        text = label,
                        style = if (checked) FinFlowEmphasizedType.labelLarge else MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

data class FloatingNavDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val selected: Boolean,
    val onClick: () -> Unit
)

/**
 * Material 3 Expressive Floating Navigation Bar built on HorizontalFloatingToolbar.
 * Smoothly recenters and expands across available space when the docked FAB is hidden.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveFloatingNavigationBar(
    destinations: List<FloatingNavDestination>,
    modifier: Modifier = Modifier,
    showFab: Boolean = true,
    floatingActionButton: (@Composable () -> Unit)? = null
) {
    val motionScheme = MaterialTheme.motionScheme
    val sizeSpatialSpec = motionScheme.defaultSpatialSpec<IntSize>()
    val dpSpatialSpec = motionScheme.defaultSpatialSpec<Dp>()
    val floatSpatialSpec = motionScheme.fastSpatialSpec<Float>()
    val fastEffectsSpec = motionScheme.fastEffectsSpec<Float>()
    val fabVisible = showFab && floatingActionButton != null

    val fabReserve by animateDpAsState(
        targetValue = if (fabVisible) 64.dp else 0.dp,
        animationSpec = dpSpatialSpec,
        label = "nav_fab_reserve"
    )
    val fabGap by animateDpAsState(
        targetValue = if (fabVisible) 8.dp else 0.dp,
        animationSpec = dpSpatialSpec,
        label = "nav_fab_gap"
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val count = destinations.size.coerceAtLeast(1)
        val availableForItems = (maxWidth - fabReserve - 28.dp).coerceAtLeast(180.dp)
        val itemWidth = ((availableForItems - (2.dp * (count - 1))) / count).coerceIn(FinFlowSpacing.minTouchTarget, 56.dp)

        Row(
            modifier = Modifier
                .height(FloatingToolbarDefaults.ContainerSize)
                .animateContentSize(animationSpec = sizeSpatialSpec),
            horizontalArrangement = Arrangement.spacedBy(fabGap, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalFloatingToolbar(
                expanded = true,
                colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(
                    toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    toolbarContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .animateContentSize(animationSpec = sizeSpatialSpec)
                    .testTag("expressive_floating_nav_bar")
            ) {
                FloatingNavItemsContent(
                    destinations = destinations,
                    itemWidth = itemWidth
                )
            }

            AnimatedVisibility(
                visible = fabVisible,
                enter = expandHorizontally(animationSpec = sizeSpatialSpec) +
                    scaleIn(initialScale = 0.7f, animationSpec = floatSpatialSpec) +
                    fadeIn(animationSpec = fastEffectsSpec),
                exit = shrinkHorizontally(animationSpec = sizeSpatialSpec) +
                    scaleOut(targetScale = 0.7f, animationSpec = floatSpatialSpec) +
                    fadeOut(animationSpec = fastEffectsSpec)
            ) {
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    floatingActionButton?.invoke()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FloatingNavItemsContent(
    destinations: List<FloatingNavDestination>,
    itemWidth: Dp
) {
    val fastSpatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fastEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    val selectedShapes = listOf(
        com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop,
        com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeClover,
        com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeBurst,
        com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeHexScallop
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        destinations.forEachIndexed { index, dest ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val animatedContainerColor by animateColorAsState(
                targetValue = if (dest.selected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    Color.Transparent
                },
                animationSpec = fastEffectsSpec,
                label = "nav_container_${dest.testTag}"
            )
            val animatedContentColor by animateColorAsState(
                targetValue = if (dest.selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = fastEffectsSpec,
                label = "nav_content_${dest.testTag}"
            )
            val iconScale by animateFloatAsState(
                targetValue = when {
                    isPressed -> 0.88f
                    dest.selected -> 1.14f
                    else -> 1.0f
                },
                animationSpec = fastSpatialSpec,
                label = "nav_scale_${dest.testTag}"
            )
            val itemShape = if (dest.selected) {
                selectedShapes[index % selectedShapes.size]
            } else {
                CircleShape
            }

            // Keep selected M3 Expressive tab shape strictly square (equal width and height) so it never squashes.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(itemWidth)
                    .height(48.dp)
            ) {
                Surface(
                    onClick = dest.onClick,
                    interactionSource = interactionSource,
                    shape = itemShape,
                    color = animatedContainerColor,
                    contentColor = animatedContentColor,
                    modifier = Modifier
                        .size(48.dp)
                        .semantics {
                            selected = dest.selected
                            role = Role.Tab
                        }
                        .testTag(dest.testTag)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (dest.selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveCircularThemeButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "theme_btn_scale"
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "theme_btn_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "theme_btn_fg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "theme_btn_border"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .defaultMinSize(minWidth = FinFlowSpacing.minTouchTarget, minHeight = FinFlowSpacing.minTouchTarget)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                this.selected = selected
                role = Role.RadioButton
            }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
    ) {
        Surface(
            shape = CircleShape,
            color = containerColor,
            contentColor = contentColor,
            modifier = Modifier
                .size(60.dp)
                .then(
                    if (selected) {
                        Modifier.border(2.dp, borderColor, CircleShape)
                    } else Modifier
                )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = if (selected) FinFlowEmphasizedType.labelMedium else MaterialTheme.typography.labelMedium
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressivePaletteCircle(
    primaryColor: Color,
    secondaryColor: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "palette_btn_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "palette_btn_border"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .defaultMinSize(minWidth = FinFlowSpacing.minTouchTarget, minHeight = FinFlowSpacing.minTouchTarget)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                this.selected = selected
                role = Role.RadioButton
            }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .size(60.dp)
                .then(
                    if (selected) {
                        Modifier.border(2.5.dp, borderColor, CircleShape)
                    } else Modifier
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .clip(CircleShape)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(primaryColor)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(secondaryColor)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveQuickTogglePill(
    icon: ImageVector,
    title: String,
    isOn: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val motionScheme = MaterialTheme.motionScheme
    val containerColor by animateColorAsState(
        targetValue = if (isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "quick_toggle_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isOn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "quick_toggle_fg"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isOn) CornerLargeDp else 26.dp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "quick_toggle_shape"
    )

    Surface(
        onClick = { onToggle(!isOn) },
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isOn) "On" else "Off",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOn) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveBentoCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingBadge: String? = null,
    badgeShape: Shape = ExpressiveBadgeScallop
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val outerCorner by animateDpAsState(
        targetValue = if (isPressed) CornerLargeDp else CornerExtraLargeDp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "bento_corner"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "bento_scale"
    )
    val cardPadding = 18.dp
    val infinite = rememberInfiniteTransition(label = "bento_bg_motion")
    val bgRot by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bento_bg_rot"
    )
    val bgBreathe by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bento_bg_breathe"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(outerCorner),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 132.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Animated M3 Expressive shape watermark
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 22.dp, y = 22.dp)
                    .size(104.dp)
                    .graphicsLayer {
                        rotationZ = bgRot
                        scaleX = bgBreathe
                        scaleY = bgBreathe
                    }
                    .clip(badgeShape)
                    .background(contentColor.copy(alpha = 0.09f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 12.dp, y = (-14).dp)
                    .size(44.dp)
                    .graphicsLayer {
                        rotationZ = -bgRot * 0.7f
                        scaleX = 2f - bgBreathe
                        scaleY = 2f - bgBreathe
                    }
                    .clip(badgeShape)
                    .background(contentColor.copy(alpha = 0.06f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(cardPadding)
            ) {
                Surface(
                    shape = badgeShape,
                    color = contentColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = title,
                    style = FinFlowEmphasizedType.titleMedium,
                    color = contentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.78f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!trailingBadge.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = contentColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = trailingBadge,
                            style = FinFlowEmphasizedType.labelSmall,
                            color = contentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Editorial Material 3 Expressive screen header matching the Orion Store visual language.
 */
@Composable
fun ExpressiveScreenHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = FinFlowEmphasizedType.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

/**
 * 2-column Bento KPI card with scalloped/clover icon badge, decorative corner watermark,
 * bold numeric figure, and morphing spring press physics.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveMetricBentoTile(
    label: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeShape: Shape = ExpressiveBadgeScallop,
    selected: Boolean = false,
    compact: Boolean = false
) {
    val motionScheme = MaterialTheme.motionScheme
    val numericFont = LocalNumericFontFamily.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val outerCorner by animateDpAsState(
        targetValue = when {
            isPressed -> CornerLargeDp
            compact -> CornerLargeIncreasedDp
            else -> CornerExtraLargeDp
        },
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "metric_bento_corner"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "metric_bento_scale"
    )
    val infinite = rememberInfiniteTransition(label = "metric_bg_motion")
    val bgRot by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 26000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "metric_bg_rot"
    )
    val bgBreathe by infinite.animateFloat(
        initialValue = 0.93f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "metric_bg_breathe"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(outerCorner),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .then(
                if (selected) {
                    Modifier.border(
                        width = 2.dp,
                        color = accentColor,
                        shape = RoundedCornerShape(outerCorner)
                    )
                } else {
                    Modifier
                }
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                this.selected = selected
                role = Role.Tab
            }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(
                        x = if (compact) 16.dp else 20.dp,
                        y = if (compact) 16.dp else 20.dp
                    )
                    .size(if (compact) 64.dp else 94.dp)
                    .graphicsLayer {
                        rotationZ = bgRot
                        scaleX = bgBreathe
                        scaleY = bgBreathe
                    }
                    .clip(badgeShape)
                    .background(accentColor.copy(alpha = if (selected) 0.24f else 0.15f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 12.dp, y = (-12).dp)
                    .size(if (compact) 32.dp else 44.dp)
                    .graphicsLayer {
                        rotationZ = -bgRot * 0.65f
                        scaleX = 2f - bgBreathe
                        scaleY = 2f - bgBreathe
                    }
                    .clip(badgeShape)
                    .background(accentColor.copy(alpha = 0.08f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (compact) 11.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(if (compact) 28.dp else 36.dp)
                            .clip(badgeShape)
                            .background(accentColor.copy(alpha = if (selected) 0.26f else 0.18f))
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(if (compact) 15.dp else 18.dp)
                        )
                    }
                    if (!compact) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (compact) {
                        Text(
                            text = label,
                            style = if (selected) FinFlowEmphasizedType.labelSmall else MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = value,
                        style = (if (compact) FinFlowEmphasizedType.titleMedium else FinFlowEmphasizedType.headlineSmall).copy(
                            fontFamily = numericFont
                        ),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Material 3 Expressive bouncy spring press-and-release click modifier.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun Modifier.expressiveBounceClick(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "expressive_bounce"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed) CornerLargeDp else CornerExtraLargeDp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "expressive_corner_morph"
    )
    this
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(RoundedCornerShape(cornerRadius))
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.foundation.LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Material 3 Expressive filled button with spatial spring press-morph (`28dp` pill -> `14dp` squircle).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (isPressed) 14.dp else 28.dp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "exp_btn_corner"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "exp_btn_scale"
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        colors = colors,
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        content = content
    )
}

/**
 * Material 3 Expressive tonal button with spatial spring press-morph.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (isPressed) 14.dp else 28.dp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "exp_tonal_corner"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "exp_tonal_scale"
    )
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        colors = colors,
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        content = content
    )
}

/**
 * Material 3 Expressive outlined button with spatial spring press-morph.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (isPressed) 14.dp else 28.dp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "exp_outlined_corner"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "exp_outlined_scale"
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        colors = colors,
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        content = content
    )
}

/**
 * Material 3 Expressive Switch with animated check/close thumb icon.
 */
@Composable
fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize)
            )
        },
        modifier = modifier
    )
}

/**
 * Material 3 Expressive DropdownMenu with 24dp container corners and tonal surfaceContainerHigh.
 */
@Composable
fun ExpressiveDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        modifier = modifier.widthIn(min = 196.dp),
        content = content
    )
}

/**
 * Material 3 Expressive DropdownMenuItem with optional expressive shape badge and selected checkmark.
 */
@Composable
fun ExpressiveDropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    selected: Boolean = false,
    badgeShape: Shape = ExpressiveBadgeScallop,
    enabled: Boolean = true
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    } else {
        Color.Transparent
    }
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                style = if (selected) FinFlowEmphasizedType.labelLarge else MaterialTheme.typography.bodyMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = if (leadingIcon != null) {
            {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(badgeShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else null,
        trailingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else null,
        onClick = onClick,
        enabled = enabled,
        colors = MenuDefaults.itemColors(
            textColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .clip(CornerLargeShape)
            .background(bgColor)
    )
}

/**
 * Material 3 Expressive pill selector trigger for dropdown menus.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveDropdownTrigger(
    label: String,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val motionScheme = MaterialTheme.motionScheme
    val corner by animateDpAsState(
        targetValue = if (expanded) 14.dp else 24.dp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "dropdown_trigger_corner"
    )
    val iconRot by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "dropdown_chevron_rot"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(corner),
        color = if (expanded) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = FinFlowEmphasizedType.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer { rotationZ = iconRot }
            )
        }
    }
}
