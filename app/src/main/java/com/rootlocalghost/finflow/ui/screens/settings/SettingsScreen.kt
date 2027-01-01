package com.rootlocalghost.finflow.ui.screens.settings

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.BuildConfig
import com.rootlocalghost.finflow.data.local.LocalAutoBackupManager
import com.rootlocalghost.finflow.domain.model.ThemeMode
import com.rootlocalghost.finflow.domain.model.UserPreferences
import com.rootlocalghost.finflow.ui.theme.JetBrainsMonoFamily
import com.rootlocalghost.finflow.ui.components.ExpressiveAnimatedCardSurface
import com.rootlocalghost.finflow.ui.components.ExpressiveBentoCard
import com.rootlocalghost.finflow.ui.components.ExpressiveScreenHeader
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeBurst
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeClover
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeFlower
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeGem
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeHexScallop
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeSunny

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
                .widthIn(max = com.rootlocalghost.finflow.ui.theme.FinFlowSpacing.maxContentWidth)
                .testTag("settings_screen"),
            contentPadding = com.rootlocalghost.finflow.ui.theme.FinFlowSpacing.topLevelScreenPadding,
            verticalArrangement = Arrangement.spacedBy(com.rootlocalghost.finflow.ui.theme.FinFlowSpacing.sectionGap)
        ) {
            item {
                ExpressiveScreenHeader(
                    title = "Settings",
                    subtitle = "FinFlow Control Center · v${BuildConfig.VERSION_NAME}",
                    trailing = {
                        Surface(
                            onClick = onOpenWhatsNew,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Campaign,
                                    contentDescription = "What's new"
                                )
                            }
                        }
                    }
                )
            }

            // FinFlow Status Overview Card
            item {
                val context = LocalContext.current
                val backupList = remember(context) { LocalAutoBackupManager.listBackups(context) }
                val backupKb = remember(backupList) {
                    (backupList.sumOf { it.length() } / 1024L).coerceAtLeast(if (backupList.isEmpty()) 0L else 1L)
                }
                val modeLabel = when {
                    preferences.themeMode == ThemeMode.DARK && preferences.amoledBlack -> "Black"
                    else -> preferences.themeMode.label
                }
                val fontShortLabel = when (preferences.fontStyle.label) {
                    "Google Sans Rounded" -> "GS Rounded"
                    "Jakarta + Inter + Mono" -> "Jakarta/Inter"
                    "JetBrains Mono" -> "JB Mono"
                    "System Default" -> "System"
                    else -> preferences.fontStyle.label
                }

                ExpressiveAnimatedCardSurface(
                    shape = RoundedCornerShape(28.dp),
                    preferences = preferences
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(ExpressiveBadgeBurst)
                                        .background(MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Workspace & Vault",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "${preferences.currencyCode} (${preferences.currencySymbol}) · $modeLabel · ${if (preferences.useDynamicColor) "Dynamic" else "Signature Lime"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                onClick = onOpenWhatsNew,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Compact 3-up live overview metrics to fill space usefully
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OverviewMetricChip(
                                label = "Backups",
                                value = "${backupList.size}/7 · ${backupKb}KB",
                                onClick = onOpenDataSecurity,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            OverviewMetricChip(
                                label = "Font",
                                value = fontShortLabel,
                                onClick = onOpenDisplaySettings,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            OverviewMetricChip(
                                label = "Active",
                                value = "${activeBudgetCount}B · ${activeRecurringBillsCount}R",
                                onClick = onOpenBudgetSettings,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPillBadge(
                                icon = Icons.Rounded.AutoAwesome,
                                label = if (hasGeminiKey) "Gemini Active" else "AI Setup Needed",
                                onClick = onOpenAiSettings
                            )
                            StatusPillBadge(
                                icon = Icons.Rounded.Lock,
                                label = if (preferences.biometricLockEnabled) "Vault Locked" else "Vault Open",
                                onClick = onOpenDataSecurity
                            )
                        }
                    }
                }
            }

            // Horizontal Quick Controls Strip
            item {
                val quickControls = listOf(
                    QuickControlChipSpec("Smooth Motion", Icons.Rounded.Speed, preferences.unlockHighRefreshRate) {
                        onSetUnlockHighRefreshRate(!preferences.unlockHighRefreshRate)
                    },
                    QuickControlChipSpec("Material You", Icons.Rounded.Wallpaper, preferences.useDynamicColor) {
                        onSetUseDynamicColor(!preferences.useDynamicColor)
                    },
                    QuickControlChipSpec("AMOLED", Icons.Rounded.DarkMode, preferences.amoledBlack) {
                        onSetAmoledBlack(!preferences.amoledBlack)
                    },
                    QuickControlChipSpec("Reminders", Icons.Rounded.NotificationsActive, preferences.remindersEnabled) {
                        onSetRemindersEnabled(!preferences.remindersEnabled)
                    },
                    QuickControlChipSpec("Budgets", Icons.Rounded.Savings, preferences.monthlyBudgetsEnabled) {
                        onSetMonthlyBudgetsEnabled(!preferences.monthlyBudgetsEnabled)
                    },
                    QuickControlChipSpec("Floating AI", Icons.Rounded.AutoAwesome, preferences.showFloatingGeminiPill) {
                        onSetShowFloatingGeminiPill(!preferences.showFloatingGeminiPill)
                    },
                    QuickControlChipSpec("Voice Send", Icons.Rounded.Mic, preferences.voiceAutoSend) {
                        onSetVoiceAutoSend(!preferences.voiceAutoSend)
                    },
                    QuickControlChipSpec("Auto-Run", Icons.Rounded.Fingerprint, preferences.aiAutoExecuteTools) {
                        onSetAiAutoExecuteTools(!preferences.aiAutoExecuteTools)
                    }
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Quick Controls",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 6.dp)
                    ) {
                        items(quickControls) { item ->
                            QuickControlChip(spec = item)
                        }
                    }
                }
            }

            // 2-Column Expressive Bento Grid for Settings Hubs (uniform equal-height rows)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpressiveBentoCard(
                            title = "Appearance",
                            subtitle = "${preferences.themeMode.label} · ${preferences.paletteStyle.label}",
                            icon = Icons.Rounded.Palette,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            badgeShape = ExpressiveBadgeBurst,
                            onClick = onOpenAppearanceSettings,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("settings_card_appearance_&_color_palette")
                        )
                        ExpressiveBentoCard(
                            title = "Card & Nav",
                            subtitle = preferences.balanceCardAnimation.label,
                            icon = Icons.Rounded.DashboardCustomize,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            badgeShape = ExpressiveBadgeScallop,
                            onClick = onOpenNavigationSettings,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("settings_card_home_cards_&_navigation")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpressiveBentoCard(
                            title = "Gemini AI",
                            subtitle = if (hasGeminiKey) "Connected" else "Setup key",
                            icon = Icons.Rounded.AutoAwesome,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            badgeShape = ExpressiveBadgeFlower,
                            onClick = onOpenAiSettings,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("settings_card_gemini_ai_&_byok_key")
                        )
                        ExpressiveBentoCard(
                            title = "Budgets",
                            subtitle = if (preferences.monthlyBudgetsEnabled) "$activeBudgetCount active" else "Paused",
                            icon = Icons.Rounded.Savings,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            badgeShape = ExpressiveBadgeClover,
                            onClick = onOpenBudgetSettings,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("settings_card_budgets_&_category_limits")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpressiveBentoCard(
                            title = "Bills",
                            subtitle = "$activeRecurringBillsCount schedules",
                            icon = Icons.Rounded.EventRepeat,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            badgeShape = ExpressiveBadgeSunny,
                            onClick = onOpenRecurringBills,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("settings_card_recurring_bills_&_auto-log")
                        )
                        ExpressiveBentoCard(
                            title = "Reminders",
                            subtitle = if (preferences.remindersEnabled) "Active" else "Paused",
                            icon = Icons.Rounded.NotificationsActive,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            badgeShape = ExpressiveBadgeHexScallop,
                            onClick = onOpenCustomNotifications,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("settings_card_smart_reminders_&_quiet_hours")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpressiveBentoCard(
                            title = "Display",
                            subtitle = "${if (preferences.unlockHighRefreshRate) "Smooth Motion" else "Auto"} · ${preferences.fontStyle.label}",
                            icon = Icons.Rounded.Speed,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            badgeShape = ExpressiveBadgeClover,
                            onClick = onOpenDisplaySettings,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("settings_card_display_&_typography")
                        )
                        ExpressiveBentoCard(
                            title = "Vault & Data",
                            subtitle = if (preferences.biometricLockEnabled) "Locked" else "Backup & PIN",
                            icon = Icons.Rounded.Storage,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            badgeShape = ExpressiveBadgeGem,
                            onClick = onOpenDataSecurity,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("settings_card_data,_backup_&_security")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewMetricChip(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatusPillBadge(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        modifier = Modifier.heightIn(min = com.rootlocalghost.finflow.ui.theme.FinFlowSpacing.minTouchTarget)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class QuickControlChipSpec(
    val label: String,
    val icon: ImageVector,
    val isOn: Boolean,
    val onClick: () -> Unit
)

@Composable
private fun QuickControlChip(spec: QuickControlChipSpec) {
    val bg by animateColorAsState(
        targetValue = if (spec.isOn) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        label = "quick_chip_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (spec.isOn) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "quick_chip_fg"
    )
    Surface(
        onClick = spec.onClick,
        shape = CircleShape,
        color = bg,
        contentColor = fg,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .then(
                if (spec.isOn) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .testTag("quick_toggle_${spec.label.lowercase().replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = spec.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (spec.isOn) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

private data class SettingsRowSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val badgeShape: Shape,
    val accentColor: Color,
    val onClick: () -> Unit
)

@Composable
private fun SettingsGroupCard(
    sectionTitle: String,
    rows: List<SettingsRowSpec>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = sectionTitle,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                rows.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clickable(onClick = row.onClick)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("settings_card_${row.title.lowercase().replace(" ", "_")}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(row.badgeShape)
                                .background(row.accentColor.copy(alpha = 0.14f))
                        ) {
                            Icon(
                                imageVector = row.icon,
                                contentDescription = null,
                                tint = row.accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = row.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (idx < rows.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                    }
                }
            }
        }
    }
}
