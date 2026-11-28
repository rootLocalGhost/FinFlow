package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// Official Material 3 Expressive 10-step corner radius tokens
val CornerExtraSmallDp = 4.dp
val CornerSmallDp = 8.dp
val CornerMediumDp = 12.dp
val CornerLargeDp = 16.dp
val CornerLargeIncreasedDp = 20.dp
val CornerExtraLargeDp = 28.dp
val CornerExtraLargeIncreasedDp = 32.dp
val CornerExtraExtraLargeDp = 48.dp

/**
 * Optical roundness rule: inner radius = outer radius - padding.
 */
fun innerCornerRadius(outer: Dp, padding: Dp): Dp = (outer - padding).coerceAtLeast(4.dp)

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(CornerExtraSmallDp),
    small = RoundedCornerShape(CornerSmallDp),
    medium = RoundedCornerShape(CornerMediumDp),
    large = RoundedCornerShape(CornerLargeDp),
    extraLarge = RoundedCornerShape(CornerExtraLargeDp)
)

/**
 * Material 3 Expressive scalloped / burst shape for icon badges and decorative watermarks.
 */
class ExpressiveScallopShape(
    private val lobes: Int = 10,
    private val depthFraction: Float = 0.09f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = min(cx, cy)
        val steps = lobes * 12
        for (i in 0..steps) {
            val theta = (i.toFloat() / steps) * (2f * PI.toFloat())
            val wave = (1f + cos(lobes * theta)) * 0.5f
            val r = maxR * (1f - depthFraction * (1f - wave))
            val x = cx + r * cos(theta)
            val y = cy + r * sin(theta)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

val ExpressiveBadgeScallop = ExpressiveScallopShape(lobes = 10, depthFraction = 0.085f)
val ExpressiveBadgeClover = ExpressiveScallopShape(lobes = 4, depthFraction = 0.14f)
val ExpressiveBadgeBurst = ExpressiveScallopShape(lobes = 12, depthFraction = 0.10f)
val ExpressiveBadgeHexScallop = ExpressiveScallopShape(lobes = 6, depthFraction = 0.075f)
