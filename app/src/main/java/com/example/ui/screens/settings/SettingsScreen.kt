package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.domain.model.UserPreferences
import com.example.ui.theme.ExpressiveBadgeBurst
import com.example.ui.theme.ExpressiveBadgeClover
import com.example.ui.theme.ExpressiveBadgeHexScallop
import com.example.ui.theme.ExpressiveBadgeScallop

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    activeBudgetCount: Int,
    activeRecurringBillsCount: Int,
    hasGeminiKey: Boolean,
    onSetUnlockHighRefreshRate: (Boolean) -> Unit,
    onSetUseDynamicColor: (Boolean) -> Unit,
    onSetAmoledBlack: (Boolean) -> Unit,
    onSetRemindersEnabled: (Boolean) -> Unit,
    onSetMonthlyBudgetsEnabled: (Boolean) -> Unit,
    onSetShowFloatingGeminiPill: (Boolean) -> Unit,
    onSetVoiceAutoSend: (Boolean) -> Unit,
    onSetAiAutoExecuteTools: (Boolean) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenAppearanceSettings: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onOpenNavigationSettings: () -> Unit,
    onOpenBudgetSettings: () -> Unit,
    onOpenCustomNotifications: () -> Unit,
    onOpenRecurringBills: () -> Unit,
    onOpenDataSecurity: () -> Unit,
    onOpenWhatsNew: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("settings_screen"),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Clean Header matching reference screenshot
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "FinFlow v${BuildConfig.VERSION_NAME} · ${preferences.currencyCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onOpenWhatsNew) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = "What's new"
                        )
                    }
                }
            }

            // Quick toggles 2-column pill grid matching reference screenshot
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Quick toggles",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    val toggles = listOf(
                        QuickToggleSpec("120Hz Smooth", Icons.Rounded.Speed, preferences.unlockHighRefreshRate) {
                            onSetUnlockHighRefreshRate(!preferences.unlockHighRefreshRate)
                        },
                        QuickToggleSpec("Material You", Icons.Rounded.Wallpaper, preferences.useDynamicColor) {
                            onSetUseDynamicColor(!preferences.useDynamicColor)
                        },
                        QuickToggleSpec("AMOLED", Icons.Rounded.DarkMode, preferences.amoledBlack) {
                            onSetAmoledBlack(!preferences.amoledBlack)
                        },
                        QuickToggleSpec("Reminders", Icons.Rounded.NotificationsActive, preferences.remindersEnabled) {
                            onSetRemindersEnabled(!preferences.remindersEnabled)
                        },
                        QuickToggleSpec("Budgets", Icons.Rounded.Savings, preferences.monthlyBudgetsEnabled) {
                            onSetMonthlyBudgetsEnabled(!preferences.monthlyBudgetsEnabled)
                        },
                        QuickToggleSpec("Floating AI", Icons.Rounded.AutoAwesome, preferences.showFloatingGeminiPill) {
                            onSetShowFloatingGeminiPill(!preferences.showFloatingGeminiPill)
                        },
                        QuickToggleSpec("Voice Send", Icons.Rounded.Mic, preferences.voiceAutoSend) {
                            onSetVoiceAutoSend(!preferences.voiceAutoSend)
                        },
                        QuickToggleSpec("Auto-Run", Icons.Rounded.Fingerprint, preferences.aiAutoExecuteTools) {
                            onSetAiAutoExecuteTools(!preferences.aiAutoExecuteTools)
                        }
                    )

                    toggles.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { item ->
                                QuickTogglePill(
                                    spec = item,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Everything else — Expressive Bento Grid matching reference screenshot
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Everything else",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Full-width top card: Display & Font
                    SettingsBentoCard(
                        title = "Display & Font",
                        subtitle = "${if (preferences.unlockHighRefreshRate) "120Hz" else "Auto"} · ${preferences.fontStyle.label}",
                        icon = Icons.Rounded.Speed,
                        badgeShape = ExpressiveBadgeBurst,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        accentColor = MaterialTheme.colorScheme.primary,
                        onClick = onOpenDisplaySettings,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 2-column Bento row: Appearance (fills exact height of 2 stacked cards on right)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsBentoCard(
                            title = "Look & feel",
                            subtitle = "${preferences.themeMode.label} · ${preferences.paletteStyle.label}",
                            icon = Icons.Rounded.Palette,
                            badgeShape = ExpressiveBadgeScallop,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                            accentColor = MaterialTheme.colorScheme.secondary,
                            showColorDots = true,
                            onClick = onOpenAppearanceSettings,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingsBentoCard(
                                title = "Gemini AI",
                                subtitle = if (hasGeminiKey) "Connected" else "Setup key",
                                icon = Icons.Rounded.AutoAwesome,
                                badgeShape = ExpressiveBadgeClover,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f),
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                onClick = onOpenAiSettings,
                                compact = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                            SettingsBentoCard(
                                title = "Home & Nav",
                                subtitle = "Tabs & card",
                                icon = Icons.Rounded.DashboardCustomize,
                                badgeShape = ExpressiveBadgeHexScallop,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                accentColor = MaterialTheme.colorScheme.primary,
                                onClick = onOpenNavigationSettings,
                                compact = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }

                    // Full-width card: Budgets & Bills
                    SettingsBentoCard(
                        title = "Budgets & Bills",
                        subtitle = "$activeBudgetCount budgets · $activeRecurringBillsCount recurring bills",
                        icon = Icons.Rounded.EventRepeat,
                        badgeShape = ExpressiveBadgeHexScallop,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        onClick = onOpenBudgetSettings,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Bottom 2-column row: Alerts & Data/Lock
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsBentoCard(
                            title = "Alerts",
                            subtitle = if (preferences.remindersEnabled) "Active" else "Paused",
                            icon = Icons.Rounded.NotificationsActive,
                            badgeShape = ExpressiveBadgeClover,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            accentColor = MaterialTheme.colorScheme.secondary,
                            onClick = onOpenCustomNotifications,
                            compact = true,
                            modifier = Modifier.weight(1f)
                        )
                        SettingsBentoCard(
                            title = "Data & Lock",
                            subtitle = if (preferences.biometricLockEnabled) "Locked" else "Backup",
                            icon = Icons.Rounded.Storage,
                            badgeShape = ExpressiveBadgeScallop,
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = onOpenDataSecurity,
                            compact = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Quick link to Recurring Bills
                    SettingsBentoCard(
                        title = "Recurring",
                        subtitle = "$activeRecurringBillsCount active schedules",
                        icon = Icons.Rounded.EventRepeat,
                        badgeShape = ExpressiveBadgeBurst,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = onOpenRecurringBills,
                        compact = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

private data class QuickToggleSpec(
    val label: String,
    val icon: ImageVector,
    val isOn: Boolean,
    val onClick: () -> Unit
)

@Composable
private fun QuickTogglePill(
    spec: QuickToggleSpec,
    modifier: Modifier = Modifier
) {
    val bg = if (spec.isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow
    val fg = if (spec.isOn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val subFg = if (spec.isOn) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = CircleShape,
        color = bg,
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = spec.onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = spec.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (spec.isOn) "On" else "Off",
                    style = MaterialTheme.typography.labelSmall,
                    color = subFg
                )
            }
        }
    }
}

@Composable
private fun SettingsBentoCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeShape: Shape,
    containerColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showColorDots: Boolean = false,
    compact: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = containerColor,
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Decorative expressive watermark shape in bottom-right corner
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 22.dp, y = 22.dp)
                    .size(if (compact) 84.dp else 120.dp)
                    .clip(badgeShape)
                    .background(accentColor.copy(alpha = 0.14f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 14.dp else 22.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(badgeShape)
                        .background(accentColor.copy(alpha = 0.18f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (showColorDots) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.tertiary,
                                MaterialTheme.colorScheme.secondary
                            ).forEach { dotColor ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                        .border(2.dp, containerColor, CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
