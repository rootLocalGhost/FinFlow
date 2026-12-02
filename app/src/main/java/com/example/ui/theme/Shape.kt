package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// Official Material 3 Expressive 10-step corner radius scale:
// 0dp (None), 4dp, 8dp, 12dp, 16dp, 20dp, 28dp, 32dp, 48dp, Full (CircleShape).
val CornerNoneDp = 0.dp
val CornerExtraSmallDp = 4.dp
val CornerSmallDp = 8.dp
val CornerMediumDp = 12.dp
val CornerLargeDp = 16.dp
val CornerLargeIncreasedDp = 20.dp
val CornerExtraLargeDp = 28.dp
val CornerExtraLargeIncreasedDp = 32.dp
val CornerExtraExtraLargeDp = 48.dp

// Official Material 3 Expressive 10-step Shape tokens
val CornerNoneShape: Shape = RectangleShape
val CornerExtraSmallShape = RoundedCornerShape(CornerExtraSmallDp)
val CornerSmallShape = RoundedCornerShape(CornerSmallDp)
val CornerMediumShape = RoundedCornerShape(CornerMediumDp)
val CornerLargeShape = RoundedCornerShape(CornerLargeDp)
val CornerLargeIncreasedShape = RoundedCornerShape(CornerLargeIncreasedDp)
val CornerExtraLargeShape = RoundedCornerShape(CornerExtraLargeDp)
val CornerExtraLargeIncreasedShape = RoundedCornerShape(CornerExtraLargeIncreasedDp)
val CornerExtraExtraLargeShape = RoundedCornerShape(CornerExtraExtraLargeDp)
val CornerFullShape: Shape = CircleShape

// Partial-corner variants for sheets, menus, and drawers
val CornerExtraLargeTopShape = RoundedCornerShape(
    topStart = CornerExtraLargeDp,
    topEnd = CornerExtraLargeDp
)
val CornerExtraLargeIncreasedTopShape = RoundedCornerShape(
    topStart = CornerExtraLargeIncreasedDp,
    topEnd = CornerExtraLargeIncreasedDp
)

/**
 * Optical roundness rule for nested containers:
 * inner radius = outer radius - padding.
 * Never reuse the outer container's radius on a nested child.
 */
fun innerCornerRadius(outer: Dp, padding: Dp): Dp = (outer - padding).coerceAtLeast(0.dp)

/**
 * Convenience [RoundedCornerShape] applying the optical [innerCornerRadius] rule.
 */
fun innerCornerShape(outer: Dp, padding: Dp): RoundedCornerShape =
    RoundedCornerShape(innerCornerRadius(outer, padding))

val ExpressiveShapes = Shapes(
    extraSmall = CornerExtraSmallShape,
    small = CornerSmallShape,
    medium = CornerMediumShape,
    large = CornerLargeShape,
    extraLarge = CornerExtraLargeShape
)

/**
 * Material 3 Expressive scalloped / burst shape.
 *
 * Reserved strictly for decorative icon badges, avatar masks, and non-interactive
 * visual accents — never apply to text-heavy containers.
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

/** Decorative icon badge shapes — use only for icon badges, never text-heavy containers. */
val ExpressiveBadgeScallop = ExpressiveScallopShape(lobes = 10, depthFraction = 0.085f)
val ExpressiveBadgeClover = ExpressiveScallopShape(lobes = 4, depthFraction = 0.14f)
val ExpressiveBadgeBurst = ExpressiveScallopShape(lobes = 12, depthFraction = 0.10f)
val ExpressiveBadgeHexScallop = ExpressiveScallopShape(lobes = 6, depthFraction = 0.075f)
