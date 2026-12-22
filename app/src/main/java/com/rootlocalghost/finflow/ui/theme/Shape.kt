package com.rootlocalghost.finflow.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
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

/**
 * Converts a Material 3 Expressive [RoundedPolygon] (normalized 0..1 space) into a Compose [Shape]
 * that can be used anywhere, including default parameter values.
 */
private class RoundedPolygonShape(private val polygon: RoundedPolygon) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val composePath = polygon.toPath().asComposePath()
        val matrix = Matrix().apply {
            scale(size.width, size.height)
        }
        composePath.transform(matrix)
        return Outline.Generic(composePath)
    }
}

/**
 * Official Material 3 Expressive decorative shapes from [MaterialShapes] —
 * reserved strictly for icon badges, avatar masks, and data-point markers,
 * never on text-heavy containers.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val ExpressiveBadgeScallop: Shape = RoundedPolygonShape(MaterialShapes.Cookie9Sided)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val ExpressiveBadgeClover: Shape = RoundedPolygonShape(MaterialShapes.Clover4Leaf)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val ExpressiveBadgeBurst: Shape = RoundedPolygonShape(MaterialShapes.SoftBurst)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val ExpressiveBadgeHexScallop: Shape = RoundedPolygonShape(MaterialShapes.Cookie6Sided)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val ExpressiveBadgeFlower: Shape = RoundedPolygonShape(MaterialShapes.Flower)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val ExpressiveBadgeSunny: Shape = RoundedPolygonShape(MaterialShapes.Sunny)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val ExpressiveBadgeGem: Shape = RoundedPolygonShape(MaterialShapes.Gem)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val ExpressiveBadgePuffy: Shape = RoundedPolygonShape(MaterialShapes.Puffy)

fun com.rootlocalghost.finflow.domain.model.BalanceCardAnimation.toExpressiveShape(): Shape = when (this) {
    com.rootlocalghost.finflow.domain.model.BalanceCardAnimation.COOKIE_9 -> ExpressiveBadgeScallop
    com.rootlocalghost.finflow.domain.model.BalanceCardAnimation.SOFT_BURST -> ExpressiveBadgeBurst
    com.rootlocalghost.finflow.domain.model.BalanceCardAnimation.CLOVER_4 -> ExpressiveBadgeClover
    com.rootlocalghost.finflow.domain.model.BalanceCardAnimation.FLOWER -> ExpressiveBadgeFlower
    com.rootlocalghost.finflow.domain.model.BalanceCardAnimation.SUNNY -> ExpressiveBadgeSunny
    com.rootlocalghost.finflow.domain.model.BalanceCardAnimation.PUFFY -> ExpressiveBadgePuffy
    com.rootlocalghost.finflow.domain.model.BalanceCardAnimation.GEM -> ExpressiveBadgeGem
    com.rootlocalghost.finflow.domain.model.BalanceCardAnimation.COOKIE_6 -> ExpressiveBadgeHexScallop
}
