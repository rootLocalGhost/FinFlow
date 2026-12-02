package com.example.ui.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import com.example.ui.components.ExpressiveAnimatedCardSurface
import com.example.ui.components.ExpressiveScreenHeader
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
                .widthIn(max = com.example.ui.theme.FinFlowSpacing.maxContentWidth)
                .testTag("settings_screen"),
            contentPadding = com.example.ui.theme.FinFlowSpacing.topLevelScreenPadding,
            verticalArrangement = Arrangement.spacedBy(com.example.ui.theme.FinFlowSpacing.sectionGap)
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
                ExpressiveAnimatedCardSurface(
                    shape = RoundedCornerShape(28.dp),
                    preferences = preferences
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(ExpressiveBadgeBurst)
                                        .background(Color.White.copy(alpha = 0.22f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Workspace & Vault",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${preferences.currencyCode} (${preferences.currencySymbol}) · ${preferences.themeMode.label}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.86f)
                                    )
                                }
                            }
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
                    QuickControlChipSpec("120Hz", Icons.Rounded.Speed, preferences.unlockHighRefreshRate) {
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

            // Section 1: Money & Automation
            item {
                SettingsGroupCard(
                    sectionTitle = "Money & Automation",
                    rows = listOf(
                        SettingsRowSpec(
                            title = "Budgets & Category Limits",
                            subtitle = if (preferences.monthlyBudgetsEnabled) {
                                "$activeBudgetCount monthly caps active"
                            } else {
                                "Monthly limits paused"
                            },
                            icon = Icons.Rounded.Savings,
                            badgeShape = ExpressiveBadgeScallop,
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = onOpenBudgetSettings
                        ),
                        SettingsRowSpec(
                            title = "Recurring Bills & Auto-Log",
                            subtitle = "$activeRecurringBillsCount active schedules",
                            icon = Icons.Rounded.EventRepeat,
                            badgeShape = ExpressiveBadgeBurst,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            onClick = onOpenRecurringBills
                        ),
                        SettingsRowSpec(
                            title = "Smart Reminders & Quiet Hours",
                            subtitle = if (preferences.remindersEnabled) "Active" else "Paused",
                            icon = Icons.Rounded.NotificationsActive,
                            badgeShape = ExpressiveBadgeClover,
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            onClick = onOpenCustomNotifications
                        )
                    )
                )
            }

            // Section 2: Intelligence & Workspace
            item {
                SettingsGroupCard(
                    sectionTitle = "Intelligence & Workspace",
                    rows = listOf(
                        SettingsRowSpec(
                            title = "Gemini AI & BYOK Key",
                            subtitle = if (hasGeminiKey) "Connected · ${preferences.effectiveGeminiModelId}" else "Add personal API key",
                            icon = Icons.Rounded.AutoAwesome,
                            badgeShape = ExpressiveBadgeHexScallop,
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            onClick = onOpenAiSettings
                        ),
                        SettingsRowSpec(
                            title = "Home Cards & Navigation",
                            subtitle = "Tab order, visibility & balance card studio",
                            icon = Icons.Rounded.DashboardCustomize,
                            badgeShape = ExpressiveBadgeScallop,
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = onOpenNavigationSettings
                        )
                    )
                )
            }

            // Section 3: Visuals, Display & Vault
            item {
                SettingsGroupCard(
                    sectionTitle = "Visuals, Display & Vault",
                    rows = listOf(
                        SettingsRowSpec(
                            title = "Appearance & Color Palette",
                            subtitle = "${preferences.themeMode.label} · ${preferences.paletteStyle.label}",
                            icon = Icons.Rounded.Palette,
                            badgeShape = ExpressiveBadgeBurst,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            onClick = onOpenAppearanceSettings
                        ),
                        SettingsRowSpec(
                            title = "Display & Typography",
                            subtitle = "${if (preferences.unlockHighRefreshRate) "120Hz" else "Auto"} · ${preferences.fontStyle.label}",
                            icon = Icons.Rounded.Speed,
                            badgeShape = ExpressiveBadgeClover,
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = onOpenDisplaySettings
                        ),
                        SettingsRowSpec(
                            title = "Data, Backup & Security",
                            subtitle = if (preferences.biometricLockEnabled) "Biometric lock enabled · JSON & SQLite" else "JSON & SQLite backup · Currency",
                            icon = Icons.Rounded.Storage,
                            badgeShape = ExpressiveBadgeHexScallop,
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            onClick = onOpenDataSecurity
                        )
                    )
                )
            }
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
        color = Color.White.copy(alpha = 0.2f),
        modifier = Modifier.heightIn(min = com.example.ui.theme.FinFlowSpacing.minTouchTarget)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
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
