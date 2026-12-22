package com.rootlocalghost.finflow.ui.theme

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
    val screenHorizontal = 20.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp

    val screenTop = 16.dp
    val screenBottomWithNav = 128.dp
    val screenBottomSubPage = 104.dp
    val sectionGap = 20.dp
    val cardPadding = 18.dp
    val cardPaddingLarge = 22.dp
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
