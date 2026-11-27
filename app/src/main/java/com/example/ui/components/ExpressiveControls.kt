package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * Approved Material 3 Expressive connected ButtonGroup replacing legacy SegmentedButtonRow.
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
    ButtonGroup(
        overflowIndicator = {},
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        options.forEachIndexed { index, label ->
            val checked = selectedIndex == index
            val customActiveBg = activeContainerColors?.getOrNull(index)
            val customActiveFg = activeContentColors?.getOrNull(index)

            customItem(
                buttonGroupContent = {
                    val colors = if (customActiveBg != null) {
                        ToggleButtonDefaults.toggleButtonColors(
                            checkedContainerColor = customActiveBg,
                            checkedContentColor = customActiveFg ?: MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        ToggleButtonDefaults.toggleButtonColors(
                            checkedContainerColor = MaterialTheme.colorScheme.primary,
                            checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ToggleButton(
                        checked = checked,
                        onCheckedChange = { onSelect(index) },
                        shapes = when {
                            options.size == 1 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            index == options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        },
                        colors = colors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${tagPrefix}_$index")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                menuContent = {}
            )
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
        val itemWidth = ((availableForItems - (2.dp * (count - 1))) / count).coerceIn(38.dp, 54.dp)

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

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.padding(horizontal = 3.dp)
    ) {
        destinations.forEach { dest ->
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
                targetValue = if (dest.selected) 1.12f else 1.0f,
                animationSpec = fastSpatialSpec,
                label = "nav_scale_${dest.testTag}"
            )

            FilledIconToggleButton(
                checked = dest.selected,
                onCheckedChange = { dest.onClick() },
                colors = IconButtonDefaults.filledIconToggleButtonColors(
                    containerColor = animatedContainerColor,
                    contentColor = animatedContentColor,
                    checkedContainerColor = animatedContainerColor,
                    checkedContentColor = animatedContentColor
                ),
                modifier = Modifier
                    .width(itemWidth)
                    .height(48.dp)
                    .testTag(dest.testTag)
            ) {
                Icon(
                    imageVector = if (dest.selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                    modifier = Modifier
                        .size(21.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                )
            }
        }
    }
}
