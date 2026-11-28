package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ExpressiveBadgeBurst
import com.example.ui.theme.ExpressiveBadgeScallop
import kotlinx.coroutines.delay

enum class InAppAlertTone {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}

data class ExpressiveNotificationData(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val message: String? = null,
    val tone: InAppAlertTone = InAppAlertTone.INFO,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val durationMillis: Long = 3500L
)

@Stable
class ExpressiveNotificationController {
    var current by mutableStateOf<ExpressiveNotificationData?>(null)
        private set

    fun show(
        title: String,
        message: String? = null,
        tone: InAppAlertTone = InAppAlertTone.INFO,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
        durationMillis: Long = 3500L
    ) {
        current = ExpressiveNotificationData(
            title = title,
            message = message,
            tone = tone,
            actionLabel = actionLabel,
            onAction = onAction,
            durationMillis = durationMillis
        )
    }

    fun dismiss() {
        current = null
    }
}

@Composable
fun rememberExpressiveNotificationController(): ExpressiveNotificationController {
    return remember { ExpressiveNotificationController() }
}

/**
 * Custom Material 3 Expressive in-app notification banner & popup host,
 * replacing plain system Snackbars/Toasts with bouncy spring transitions.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveInAppNotificationHost(
    controller: ExpressiveNotificationController,
    modifier: Modifier = Modifier
) {
    val notification = controller.current
    val motionScheme = MaterialTheme.motionScheme
    val spatialOffsetSpec = motionScheme.fastSpatialSpec<IntOffset>()
    val spatialFloatSpec = motionScheme.fastSpatialSpec<Float>()
    val effectsSpec = motionScheme.fastEffectsSpec<Float>()

    LaunchedEffect(notification?.id) {
        if (notification != null) {
            delay(notification.durationMillis)
            if (controller.current?.id == notification.id) {
                controller.dismiss()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = notification != null,
            enter = slideInVertically(initialOffsetY = { -it }, animationSpec = spatialOffsetSpec) +
                scaleIn(initialScale = 0.88f, animationSpec = spatialFloatSpec) +
                fadeIn(animationSpec = effectsSpec),
            exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = spatialOffsetSpec) +
                scaleOut(targetScale = 0.9f, animationSpec = spatialFloatSpec) +
                fadeOut(animationSpec = effectsSpec)
        ) {
            if (notification != null) {
                val (containerBg, contentFg, accentBg, icon) = when (notification.tone) {
                    InAppAlertTone.SUCCESS -> QuadStyle(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.onPrimaryContainer,
                        MaterialTheme.colorScheme.primary,
                        Icons.Rounded.CheckCircle
                    )
                    InAppAlertTone.WARNING -> QuadStyle(
                        MaterialTheme.colorScheme.tertiaryContainer,
                        MaterialTheme.colorScheme.onTertiaryContainer,
                        MaterialTheme.colorScheme.tertiary,
                        Icons.Rounded.WarningAmber
                    )
                    InAppAlertTone.ERROR -> QuadStyle(
                        MaterialTheme.colorScheme.errorContainer,
                        MaterialTheme.colorScheme.onErrorContainer,
                        MaterialTheme.colorScheme.error,
                        Icons.Rounded.NotificationsActive
                    )
                    InAppAlertTone.INFO -> QuadStyle(
                        MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.colorScheme.onSecondaryContainer,
                        MaterialTheme.colorScheme.secondary,
                        Icons.Rounded.AutoAwesome
                    )
                }

                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = containerBg,
                    contentColor = contentFg,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(if (notification.tone == InAppAlertTone.WARNING) ExpressiveBadgeBurst else ExpressiveBadgeScallop)
                                .background(accentBg)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = notification.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!notification.message.isNullOrBlank()) {
                                Text(
                                    text = notification.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = contentFg.copy(alpha = 0.85f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (!notification.actionLabel.isNullOrBlank() && notification.onAction != null) {
                            TextButton(
                                onClick = {
                                    val action = notification.onAction
                                    controller.dismiss()
                                    action()
                                }
                            ) {
                                Text(
                                    text = notification.actionLabel,
                                    fontWeight = FontWeight.Bold,
                                    color = accentBg
                                )
                            }
                        }
                        IconButton(
                            onClick = { controller.dismiss() },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class QuadStyle(
    val container: Color,
    val content: Color,
    val accent: Color,
    val icon: ImageVector
)
