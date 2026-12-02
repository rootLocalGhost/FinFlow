package com.example.ui.theme

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp

/**
 * Standardized 4dp/8dp-aligned spacing and layout tokens for FinFlow.
 *
 * Keeps horizontal margins, section gaps, bottom-nav clearance, and adaptive
 * max content width consistent across all screens and sheets.
 */
object FinFlowSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val screenHorizontal = 18.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp

    val screenTop = 12.dp
    val screenBottomWithNav = 124.dp
    val screenBottomSubPage = 100.dp
    val sectionGap = 16.dp
    val cardPadding = 16.dp
    val cardPaddingLarge = 20.dp
    val maxContentWidth = 720.dp
    val minTouchTarget = 48.dp

    val topLevelScreenPadding = PaddingValues(
        start = screenHorizontal,
        end = screenHorizontal,
        top = screenTop,
        bottom = screenBottomWithNav
    )

    val subPageScreenPadding = PaddingValues(
        start = screenHorizontal,
        end = screenHorizontal,
        top = screenTop,
        bottom = screenBottomSubPage
    )
}
