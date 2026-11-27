package com.example.ui.screens.settings

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.BuildConfig
import com.example.R
import com.example.domain.model.AccentPalette
import com.example.domain.model.AppFontStyle
import com.example.domain.model.BalanceCardAnimation
import com.example.domain.model.BalanceCardGradientPreset
import com.example.domain.model.DefaultCurrencyOptions
import com.example.domain.model.DefaultGeminiModels
import com.example.domain.model.HomeSection
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import com.example.domain.util.Formatters
import com.example.security.BiometricHelper
import com.example.ui.components.ExpressiveBalanceCard
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.screens.onboarding.checkIgnoringBatteryOptimizations
import com.example.ui.theme.fontFamilyForStyle
import com.example.ui.viewmodel.GeminiTestState
import com.example.worker.ReminderNotificationHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@SuppressLint("BatteryLife")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    activeBudgetCount: Int,
    activeRecurringBillsCount: Int,
    hasGeminiKey: Boolean,
    maskedGeminiKeyPreview: String,
    geminiTestState: GeminiTestState?,
    isRefreshingGeminiModels: Boolean,
    onSaveGeminiApiKey: (String) -> Unit,
    onClearGeminiApiKey: () -> Unit,
    onTestGeminiConnection: (String?) -> Unit,
    onDismissGeminiTestStatus: () -> Unit,
    onRefreshGeminiModels: () -> Unit,
    onSetSelectedGeminiModelId: (String) -> Unit,
    onSetMonthlyBudgetsEnabled: (Boolean) -> Unit,
    onSetHomeSectionVisible: (HomeSection, Boolean) -> Unit,
    onApplyHomeLayoutPreset: (minimal: Boolean) -> Unit,
    onOpenBudgetSettings: () -> Unit,
    onOpenRecurringBills: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAmoledBlack: (Boolean) -> Unit,
    onSetUseDynamicColor: (Boolean) -> Unit,
    onSetHarmonizeCategoryColors: (Boolean) -> Unit,
    onSetAccentPalette: (AccentPalette) -> Unit,
    onSetCustomPaletteColors: (useCustom: Boolean, primaryHex: Long, secondaryHex: Long, tertiaryHex: Long) -> Unit,
    onSetBalanceCardAnimation: (BalanceCardAnimation) -> Unit,
    onSetBalanceCardGradientPreset: (BalanceCardGradientPreset) -> Unit,
    onSetBalanceCardCustomGradient: (color1Hex: Long, color2Hex: Long, color3Hex: Long, useThreeStops: Boolean, angleDeg: Float) -> Unit,
    onSetFontStyle: (AppFontStyle) -> Unit,
    onSetCurrency: (symbol: String, code: String) -> Unit,
    onSetRemindersEnabled: (Boolean) -> Unit,
    onSetReminderFrequency: (Int) -> Unit,
    onSetQuietHoursStart: (Int, Int) -> Unit,
    onSetQuietHoursEnd: (Int, Int) -> Unit,
    onOpenCustomNotifications: () -> Unit,
    onSendTestReminder: () -> Unit,
    onSetBiometricLock: (Boolean) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onExportSqliteBackup: (Uri) -> Unit,
    onImportSqliteBackup: (Uri) -> Unit,
    onOpenWhatsNew: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val canUseBiometrics = remember(context) { BiometricHelper.canAuthenticate(context) }

    var geminiKeyDraft by remember { mutableStateOf("") }
    var showGeminiKeyPlaintext by remember { mutableStateOf(false) }

    var hasNotifications by remember {
        mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(context))
    }
    var isIgnoringBattery by remember {
        mutableStateOf(checkIgnoringBatteryOptimizations(context))
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasNotifications = ReminderNotificationHelper.hasNotificationPermission(context)
        isIgnoringBattery = checkIgnoringBatteryOptimizations(context)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifications = granted || ReminderNotificationHelper.hasNotificationPermission(context)
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }

    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) pendingImportUri = uri
    }

    val exportSqliteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) onExportSqliteBackup(uri)
    }

    var pendingSqliteImportUri by remember { mutableStateOf<Uri?>(null) }
    val importSqliteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) pendingSqliteImportUri = uri
    }

    var pickingQuietStart by remember { mutableStateOf(false) }
    var pickingQuietEnd by remember { mutableStateOf(false) }
    var showCustomCurrencyDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("settings_screen"),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 124.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 0A. BYOK Personal Gemini AI Configuration
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.AutoAwesome,
                    title = stringResource(R.string.settings_gemini_title)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = if (hasGeminiKey) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (hasGeminiKey) "Encrypted in Android Keystore" else "Not configured yet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (hasGeminiKey) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ) {
                            Text(
                                text = if (hasGeminiKey && maskedGeminiKeyPreview.isNotBlank()) {
                                    maskedGeminiKeyPreview
                                } else if (hasGeminiKey) {
                                    "Saved"
                                } else {
                                    "Optional"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (hasGeminiKey) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Paste your personal Google Gemini API key to enable AI financial coaching, receipt photo scanning, and smart voice parsing. Stored locally via Tink AEAD.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = geminiKeyDraft,
                        onValueChange = {
                            geminiKeyDraft = it.trim()
                            onDismissGeminiTestStatus()
                        },
                        label = {
                            Text(if (hasGeminiKey) "Replace saved Gemini API key" else "Paste Gemini API key (AIza...)")
                        },
                        singleLine = true,
                        visualTransformation = if (showGeminiKeyPlaintext) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { showGeminiKeyPlaintext = !showGeminiKeyPlaintext },
                                modifier = Modifier.testTag("toggle_gemini_key_visibility")
                            ) {
                                Icon(
                                    imageVector = if (showGeminiKeyPlaintext) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (showGeminiKeyPlaintext) "Hide API key" else "Reveal API key"
                                )
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gemini_api_key_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onSaveGeminiApiKey(geminiKeyDraft)
                                geminiKeyDraft = ""
                            },
                            enabled = geminiKeyDraft.length >= 12,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_gemini_key_button")
                        ) {
                            Text("Save Key")
                        }

                        FilledTonalButton(
                            onClick = {
                                val candidate = geminiKeyDraft.takeIf { it.isNotBlank() }
                                onTestGeminiConnection(candidate)
                            },
                            enabled = (geminiKeyDraft.isNotBlank() || hasGeminiKey) &&
                                geminiTestState !is GeminiTestState.Testing,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_gemini_key_button")
                        ) {
                            if (geminiTestState is GeminiTestState.Testing) {
                                LoadingIndicator(modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Testing")
                            } else {
                                Text("Test Key")
                            }
                        }

                        if (hasGeminiKey) {
                            OutlinedButton(
                                onClick = {
                                    geminiKeyDraft = ""
                                    onClearGeminiApiKey()
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("clear_gemini_key_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Clear Gemini key",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = geminiTestState is GeminiTestState.Success || geminiTestState is GeminiTestState.Error) {
                        val isSuccess = geminiTestState is GeminiTestState.Success
                        val statusMsg = when (geminiTestState) {
                            is GeminiTestState.Success -> geminiTestState.message
                            is GeminiTestState.Error -> geminiTestState.message
                            else -> ""
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSuccess) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .testTag("gemini_test_status_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (isSuccess) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = statusMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSuccess) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.settings_gemini_model_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onRefreshGeminiModels,
                            enabled = hasGeminiKey && !isRefreshingGeminiModels,
                            modifier = Modifier.testTag("refresh_gemini_models_button")
                        ) {
                            if (isRefreshingGeminiModels) {
                                LoadingIndicator(modifier = Modifier.size(16.dp))
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.settings_gemini_refresh_models),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isRefreshingGeminiModels) "Refreshing…" else "Refresh")
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    var showAllModels by remember { mutableStateOf(false) }
                    val allModels = preferences.cachedGeminiModels.ifEmpty { DefaultGeminiModels }
                    val activeModelId = preferences.effectiveGeminiModelId
                    val displayedModels = if (showAllModels || allModels.size <= 4) {
                        allModels
                    } else {
                        val selectedOption = allModels.firstOrNull { it.modelId == activeModelId }
                        val head = allModels.take(4)
                        if (selectedOption != null && head.none { it.modelId == selectedOption.modelId }) {
                            listOf(selectedOption) + allModels.take(3)
                        } else {
                            head
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        displayedModels.forEach { option ->
                            val isSelected = option.modelId == activeModelId
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                1.5.dp,
                                                MaterialTheme.colorScheme.primary,
                                                RoundedCornerShape(16.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { onSetSelectedGeminiModelId(option.modelId) }
                                    .testTag("gemini_model_option_${option.modelId}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = option.description.ifBlank { option.modelId },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected model",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (allModels.size > 4) {
                            TextButton(
                                onClick = { showAllModels = !showAllModels },
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .testTag("toggle_all_gemini_models")
                            ) {
                                Text(
                                    if (showAllModels) "Show fewer models"
                                    else "Show all ${allModels.size} models"
                                )
                            }
                        }
                    }
                }
            }

            // 0B. Optional Monthly Category Budgets & Recurring Bills
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Speed,
                    title = "Budgets & Recurring Bills"
                ) {
                    SettingsSwitchRow(
                        title = "Enable Category Spending Limits",
                        subtitle = "Track monthly category caps on your dashboard & trigger 80% / 100% budget alerts",
                        checked = preferences.monthlyBudgetsEnabled,
                        onCheckedChange = onSetMonthlyBudgetsEnabled,
                        testTag = "settings_monthly_budgets_switch"
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenBudgetSettings)
                            .testTag("open_budget_settings_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Configure Category Limits",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (activeBudgetCount == 0) {
                                        "No category limits defined yet"
                                    } else {
                                        "$activeBudgetCount ${if (activeBudgetCount == 1) "category has" else "categories have"} a monthly cap"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Monthly Budget Settings",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenRecurringBills)
                            .testTag("open_recurring_bills_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventRepeat,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Recurring Bills & Auto-Logging",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (activeRecurringBillsCount == 0) {
                                            "Schedule monthly rent, utilities & subscriptions"
                                        } else {
                                            "$activeRecurringBillsCount active recurring ${if (activeRecurringBillsCount == 1) "bill" else "bills"}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Recurring Bills",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 1. Appearance & Theme Mode
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Contrast,
                    title = "Theme & Display"
                ) {
                    Text(
                        text = "Theme Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ExpressiveConnectedButtonGroup(
                        options = ThemeMode.entries.map { it.label },
                        selectedIndex = ThemeMode.entries.indexOf(preferences.themeMode),
                        onSelect = { idx -> onSetThemeMode(ThemeMode.entries[idx]) },
                        tagPrefix = "theme_mode"
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.height(10.dp))

                    SettingsSwitchRow(
                        title = "AMOLED Pitch Black",
                        subtitle = "Pure #000000 surfaces in Dark Mode for OLED screens",
                        checked = preferences.amoledBlack,
                        onCheckedChange = onSetAmoledBlack,
                        testTag = "amoled_black_switch"
                    )
                }
            }

            // 2. Color Source: Material You vs Custom Palettes
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Palette,
                    title = "Color Source"
                ) {
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Wallpaper,
                        title = "System Wallpaper (Material You)",
                        subtitle = if (supportsDynamicColor) {
                            "Extract adaptive colors directly from your Android wallpaper"
                        } else {
                            "Requires Android 12+ · Using curated palette below"
                        },
                        checked = preferences.useDynamicColor && !preferences.useCustomPalette && supportsDynamicColor,
                        enabled = supportsDynamicColor,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                onSetCustomPaletteColors(
                                    false,
                                    preferences.customPrimaryHex,
                                    preferences.customSecondaryHex,
                                    preferences.customTertiaryHex
                                )
                            }
                            onSetUseDynamicColor(enabled)
                        },
                        testTag = "dynamic_color_switch"
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (preferences.useDynamicColor && !preferences.useCustomPalette && supportsDynamicColor) {
                            "Curated Palettes (tap any palette to switch)"
                        } else {
                            "Curated Accent Palettes"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccentPalette.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { palette ->
                                    val selected = (!preferences.useDynamicColor || !supportsDynamicColor) &&
                                        !preferences.useCustomPalette &&
                                        preferences.accentPalette == palette
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(20.dp))
                                            .then(
                                                if (selected) {
                                                    Modifier.border(
                                                        2.dp,
                                                        MaterialTheme.colorScheme.primary,
                                                        RoundedCornerShape(20.dp)
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable {
                                                onSetUseDynamicColor(false)
                                                onSetCustomPaletteColors(
                                                    false,
                                                    preferences.customPrimaryHex,
                                                    preferences.customSecondaryHex,
                                                    preferences.customTertiaryHex
                                                )
                                                onSetAccentPalette(palette)
                                            }
                                            .testTag("palette_option_${palette.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(palette.seedHex)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = "Selected",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = palette.label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = palette.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.height(12.dp))

                    SettingsSwitchRow(
                        title = "Custom Color Studio",
                        subtitle = "Pick your own Primary, Secondary & Tertiary colors with live M3 theming",
                        checked = preferences.useCustomPalette,
                        onCheckedChange = { useCustom ->
                            if (useCustom) onSetUseDynamicColor(false)
                            onSetCustomPaletteColors(
                                useCustom,
                                preferences.customPrimaryHex,
                                preferences.customSecondaryHex,
                                preferences.customTertiaryHex
                            )
                        },
                        testTag = "custom_palette_switch"
                    )

                    if (preferences.useCustomPalette) {
                        Spacer(modifier = Modifier.height(12.dp))
                        CustomPalettePickerPanel(
                            primaryHex = preferences.customPrimaryHex,
                            secondaryHex = preferences.customSecondaryHex,
                            tertiaryHex = preferences.customTertiaryHex,
                            onColorsChanged = { p, s, t ->
                                onSetUseDynamicColor(false)
                                onSetCustomPaletteColors(true, p, s, t)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.height(12.dp))

                    SettingsSwitchRow(
                        title = "Harmonize Category Colors with Theme",
                        subtitle = if (preferences.harmonizeCategoryColors) {
                            "Unified Theme Mode: badges, charts & category accents match your active Material You / custom theme"
                        } else {
                            "Semantic Mode: traditional Green Income, Red Expense & Blue Savings accents"
                        },
                        checked = preferences.harmonizeCategoryColors,
                        onCheckedChange = onSetHarmonizeCategoryColors,
                        testTag = "harmonize_category_colors_switch"
                    )
                }
            }

            // 2A. Customize Home Screen Sections
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.DashboardCustomize,
                    title = stringResource(R.string.settings_home_layout_title)
                ) {
                    Text(
                        text = stringResource(R.string.settings_home_layout_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onApplyHomeLayoutPreset(false) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_preset_all_button")
                        ) {
                            Text(stringResource(R.string.home_preset_all))
                        }
                        OutlinedButton(
                            onClick = { onApplyHomeLayoutPreset(true) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_preset_minimal_button")
                        ) {
                            Text(stringResource(R.string.home_preset_minimal))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HomeSection.entries.forEachIndexed { idx, section ->
                        if (idx > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        val isChecked = when (section) {
                            HomeSection.BALANCE_CARD -> preferences.homeShowBalanceCard
                            HomeSection.QUICK_METRICS -> preferences.homeShowQuickMetrics
                            HomeSection.SMART_ADVISORY -> preferences.homeShowSmartAdvisory
                            HomeSection.MONTHLY_BUDGETS -> preferences.monthlyBudgetsEnabled
                            HomeSection.RECURRING_BILLS -> preferences.homeShowRecurringBills
                            HomeSection.DEBTS_SUMMARY -> preferences.homeShowDebtsSummary
                            HomeSection.SPENDING_CHART -> preferences.homeShowSpendingChart
                            HomeSection.CASH_FLOW_TREND -> preferences.homeShowCashFlowTrend
                            HomeSection.RECENT_ACTIVITY -> preferences.homeShowRecentActivity
                        }
                        SettingsSwitchRow(
                            title = section.title,
                            subtitle = section.subtitle,
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                if (section == HomeSection.MONTHLY_BUDGETS) {
                                    onSetMonthlyBudgetsEnabled(checked)
                                } else {
                                    onSetHomeSectionVisible(section, checked)
                                }
                            },
                            testTag = "home_section_switch_${section.name.lowercase()}"
                        )
                    }
                }
            }

            // 2B. Balance Card Studio
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Brush,
                    title = stringResource(R.string.settings_balance_studio_title)
                ) {
                    Text(
                        text = stringResource(R.string.settings_balance_studio_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveBalanceCard(
                        netBalance = 48250.0,
                        balanceAdjustments = 0.0,
                        totalIncome = 65000.0,
                        savingsRate = 28f,
                        currencySymbol = preferences.currencySymbol,
                        preferences = preferences,
                        onAddBalanceClick = {},
                        isCompactPreview = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.balance_anim_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(BalanceCardAnimation.entries) { anim ->
                            val selected = preferences.balanceCardAnimation == anim
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                1.5.dp,
                                                MaterialTheme.colorScheme.primary,
                                                RoundedCornerShape(14.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { onSetBalanceCardAnimation(anim) }
                                    .testTag("balance_anim_${anim.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Text(
                                        text = anim.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    Text(
                                        text = anim.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.balance_gradient_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(BalanceCardGradientPreset.entries) { preset ->
                            val selected = preferences.balanceCardGradientPreset == preset
                            val swatchColor = if (preset == BalanceCardGradientPreset.THEME_PRIMARY) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color(preset.color1Hex)
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                1.5.dp,
                                                MaterialTheme.colorScheme.primary,
                                                RoundedCornerShape(16.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { onSetBalanceCardGradientPreset(preset) }
                                    .testTag("balance_preset_${preset.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                    )
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    if (preferences.balanceCardGradientPreset == BalanceCardGradientPreset.CUSTOM) {
                        Spacer(modifier = Modifier.height(12.dp))
                        var activeStop by remember { mutableIntStateOf(0) }
                        val stopColors = listOf(
                            preferences.balanceCardColor1Hex,
                            preferences.balanceCardColor2Hex,
                            preferences.balanceCardColor3Hex
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Stop 1", "Stop 2", "Stop 3").forEachIndexed { idx, label ->
                                val selected = activeStop == idx
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(stopColors[idx]),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .then(
                                            if (selected) {
                                                Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(12.dp))
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { activeStop = idx }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SwatchSeeds) { seed ->
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(seed))
                                        .clickable {
                                            val c1 = if (activeStop == 0) seed else preferences.balanceCardColor1Hex
                                            val c2 = if (activeStop == 1) seed else preferences.balanceCardColor2Hex
                                            val c3 = if (activeStop == 2) seed else preferences.balanceCardColor3Hex
                                            onSetBalanceCardCustomGradient(
                                                c1,
                                                c2,
                                                c3,
                                                preferences.balanceCardUseThreeStops,
                                                preferences.balanceCardAngleDeg
                                            )
                                        }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SettingsSwitchRow(
                        title = "3-Stop Gradient Blend",
                        subtitle = "Add a rich mid-tone stop across your wallet card",
                        checked = preferences.balanceCardUseThreeStops,
                        onCheckedChange = { threeStops ->
                            onSetBalanceCardCustomGradient(
                                preferences.balanceCardColor1Hex,
                                preferences.balanceCardColor2Hex,
                                preferences.balanceCardColor3Hex,
                                threeStops,
                                preferences.balanceCardAngleDeg
                            )
                        },
                        testTag = "balance_three_stops_switch"
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.balance_angle_label),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${preferences.balanceCardAngleDeg.roundToInt()}°",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = preferences.balanceCardAngleDeg,
                        onValueChange = { angle ->
                            onSetBalanceCardCustomGradient(
                                preferences.balanceCardColor1Hex,
                                preferences.balanceCardColor2Hex,
                                preferences.balanceCardColor3Hex,
                                preferences.balanceCardUseThreeStops,
                                angle
                            )
                        },
                        valueRange = 0f..360f,
                        modifier = Modifier.testTag("balance_angle_slider")
                    )
                }
            }

            // 3. Expressive Font Selector with Live Specimen Previews
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.FontDownload,
                    title = "Expressive Typography"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppFontStyle.entries.forEach { style ->
                            val selected = preferences.fontStyle == style
                            val (displayFamily, bodyFamily, numericFamily) = fontFamilyForStyle(style)
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                2.dp,
                                                MaterialTheme.colorScheme.primary,
                                                RoundedCornerShape(20.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { onSetFontStyle(style) }
                                    .testTag("font_style_${style.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = style.label,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = displayFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = style.tagline,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = bodyFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${preferences.currencySymbol} 12,450",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = numericFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Currency Configuration
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.CurrencyExchange,
                    title = "Currency Symbol"
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(DefaultCurrencyOptions) { option ->
                            val selected = preferences.currencyCode == option.code &&
                                preferences.currencySymbol == option.symbol
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSetCurrency(option.symbol, option.code) }
                                    .testTag("currency_option_${option.code}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = option.symbol,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = option.code,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(
                        onClick = { showCustomCurrencyDialog = true },
                        modifier = Modifier.testTag("custom_currency_button")
                    ) {
                        Text("Set custom currency symbol (${preferences.currencySymbol} ${preferences.currencyCode})")
                    }
                }
            }

            // 5. Smart Daily Reminders & Quiet Hours
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Smart Daily Reminders"
                ) {
                    SettingsSwitchRow(
                        title = "Enable Smart Reminders",
                        subtitle = "Friendly nudges with Quick Log inline notification action",
                        checked = preferences.remindersEnabled,
                        onCheckedChange = onSetRemindersEnabled,
                        testTag = "reminders_enabled_switch"
                    )

                    if (preferences.remindersEnabled) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Daily Frequency",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${preferences.reminderFrequencyPerDay}x per day",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = preferences.reminderFrequencyPerDay.toFloat(),
                            onValueChange = { onSetReminderFrequency(it.roundToInt()) },
                            valueRange = 1f..6f,
                            steps = 4,
                            modifier = Modifier.testTag("reminder_frequency_slider")
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Quiet Hours (No notifications sent)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { pickingQuietStart = true }
                                    .testTag("quiet_hours_start_button")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Start",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = Formatters.formatHourMinute(
                                            preferences.quietHoursStartHour,
                                            preferences.quietHoursStartMinute
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { pickingQuietEnd = true }
                                    .testTag("quiet_hours_end_button")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "End",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = Formatters.formatHourMinute(
                                            preferences.quietHoursEndHour,
                                            preferences.quietHoursEndMinute
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Live Permission Status & Test Trigger
                        if (!hasNotifications && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(
                                onClick = {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Grant Notification Permission")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (!isIgnoringBattery) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(
                                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                                        ).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Allow Unrestricted Background Delivery")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        FilledTonalButton(
                            onClick = onSendTestReminder,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("send_test_reminder_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Test Reminder Now")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    val enabledScheduleCount = preferences.customNotificationConfig.schedules.count { it.enabled }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenCustomNotifications)
                            .testTag("open_custom_notifications_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Custom Notification Scheduler",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (preferences.customNotificationConfig.customSchedulesEnabled) {
                                        "$enabledScheduleCount active custom times · ${preferences.customNotificationConfig.enabledActions.size} quick actions"
                                    } else {
                                        "Configure exact times, days, custom message & notification action buttons"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Custom Notification Scheduler",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 6. Data Management & Security
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Fingerprint,
                    title = "Security & Local Backup"
                ) {
                    SettingsSwitchRow(
                        title = "Biometric App Lock",
                        subtitle = if (canUseBiometrics) {
                            "Require fingerprint, face, or PIN when opening FinFlow"
                        } else {
                            "Set up screen lock or biometrics in Android settings first"
                        },
                        checked = preferences.biometricLockEnabled,
                        enabled = canUseBiometrics || preferences.biometricLockEnabled,
                        onCheckedChange = { enable ->
                            if (!enable) {
                                onSetBiometricLock(false)
                            } else if (activity != null && canUseBiometrics) {
                                BiometricHelper.authenticate(
                                    activity = activity,
                                    title = "Enable Biometric Lock",
                                    subtitle = "Verify your identity to enable FinFlow lock",
                                    onSuccess = { onSetBiometricLock(true) },
                                    onError = { }
                                )
                            }
                        },
                        testTag = "biometric_lock_switch"
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "JSON Backup & Restore (SAF)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Export all categories, transactions, and settings to a portable JSON file or restore anytime without storage permissions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                exportBackupLauncher.launch("finflow_backup_$stamp.json")
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_backup_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Upload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export JSON")
                        }

                        FilledTonalButton(
                            onClick = {
                                importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_backup_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import JSON")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Raw SQLite Database Snapshot (.db)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Export an exact verified SQLite database file or restore a raw .db snapshot across devices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                exportSqliteLauncher.launch("finflow_snapshot_$stamp.db")
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_sqlite_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Upload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export .db")
                        }

                        FilledTonalButton(
                            onClick = {
                                importSqliteLauncher.launch(arrayOf("application/octet-stream", "application/x-sqlite3", "*/*"))
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_sqlite_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restore .db")
                        }
                    }
                }
            }

            // 7. About & Release Notes
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Info,
                    title = stringResource(R.string.settings_about_title)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FinFlow v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Build ${BuildConfig.VERSION_CODE} · Material 3 Expressive",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = onOpenWhatsNew,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("open_whats_new_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NewReleases,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.settings_whats_new_cta))
                        }
                    }
                }
            }
        }
    }

    if (pickingQuietStart) {
        val state = rememberTimePickerState(
            initialHour = preferences.quietHoursStartHour,
            initialMinute = preferences.quietHoursStartMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { pickingQuietStart = false },
            title = { Text("Quiet Hours Start") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetQuietHoursStart(state.hour, state.minute)
                        pickingQuietStart = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { pickingQuietStart = false }) { Text("Cancel") }
            }
        )
    }

    if (pickingQuietEnd) {
        val state = rememberTimePickerState(
            initialHour = preferences.quietHoursEndHour,
            initialMinute = preferences.quietHoursEndMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { pickingQuietEnd = false },
            title = { Text("Quiet Hours End") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetQuietHoursEnd(state.hour, state.minute)
                        pickingQuietEnd = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { pickingQuietEnd = false }) { Text("Cancel") }
            }
        )
    }

    if (showCustomCurrencyDialog) {
        var symbol by remember { mutableStateOf(preferences.currencySymbol) }
        var code by remember { mutableStateOf(preferences.currencyCode) }
        AlertDialog(
            onDismissRequest = { showCustomCurrencyDialog = false },
            title = { Text("Custom Currency") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = symbol,
                        onValueChange = { if (it.length <= 4) symbol = it },
                        label = { Text("Symbol (e.g. ৳, $, €)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = code,
                        onValueChange = { if (it.length <= 6) code = it.uppercase() },
                        label = { Text("Currency Code (e.g. BDT)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetCurrency(symbol, code)
                        showCustomCurrencyDialog = false
                    },
                    enabled = symbol.isNotBlank()
                ) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomCurrencyDialog = false }) { Text("Cancel") }
            }
        )
    }

    pendingImportUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImportUri = null },
            title = { Text("Restore JSON Backup?") },
            text = {
                Text("Importing this JSON backup will replace your current categories, transactions, budgets, recurring bills, and debts.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportBackup(uri)
                        pendingImportUri = null
                    }
                ) { Text("Restore Now") }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportUri = null }) { Text("Cancel") }
            }
        )
    }

    pendingSqliteImportUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingSqliteImportUri = null },
            title = { Text("Restore SQLite Snapshot?") },
            text = {
                Text("Restoring a raw .db snapshot validates schema integrity and replaces your entire local FinFlow database.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportSqliteBackup(uri)
                        pendingSqliteImportUri = null
                    }
                ) { Text("Restore .db") }
            },
            dismissButton = {
                TextButton(onClick = { pendingSqliteImportUri = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.testTag(testTag)
        )
    }
}

private val SwatchSeeds = listOf(
    0xFF0B6E4F, 0xFF00796B, 0xFF0B5D8E, 0xFF2855C7,
    0xFF6B3FA0, 0xFFB02E6E, 0xFFB44B27, 0xFFC77700,
    0xFF3E6355, 0xFF4B5E71, 0xFF5D547D, 0xFF6A5E2F
)

@Composable
private fun CustomPalettePickerPanel(
    primaryHex: Long,
    secondaryHex: Long,
    tertiaryHex: Long,
    onColorsChanged: (primary: Long, secondary: Long, tertiary: Long) -> Unit
) {
    var selectedRole by remember { mutableStateOf(0) } // 0=Primary, 1=Secondary, 2=Tertiary
    val currentHex = when (selectedRole) {
        0 -> primaryHex
        1 -> secondaryHex
        else -> tertiaryHex
    }

    val hsl = remember(currentHex) {
        FloatArray(3).also { out ->
            ColorUtils.colorToHSL(Color(currentHex).toArgb(), out)
        }
    }

    fun emitUpdatedColor(newHex: Long) {
        when (selectedRole) {
            0 -> onColorsChanged(newHex, secondaryHex, tertiaryHex)
            1 -> onColorsChanged(primaryHex, newHex, tertiaryHex)
            else -> onColorsChanged(primaryHex, secondaryHex, newHex)
        }
    }

    fun emitFromHsl(h: Float, s: Float, l: Float) {
        val argb = ColorUtils.HSLToColor(floatArrayOf(h.coerceIn(0f, 360f), s.coerceIn(0.15f, 1f), l.coerceIn(0.18f, 0.72f)))
        val unsignedHex = (argb.toLong() and 0x00FFFFFFL) or 0xFF000000L
        emitUpdatedColor(unsignedHex)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_palette_picker")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Tri-Color Swatch Preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    Triple(0, "Primary", primaryHex),
                    Triple(1, "Secondary", secondaryHex),
                    Triple(2, "Tertiary", tertiaryHex)
                ).forEach { (idx, label, hex) ->
                    val isSelected = selectedRole == idx
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(hex),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(14.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedRole = idx }
                            .testTag("custom_color_role_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Quick Swatch Strip
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SwatchSeeds) { seed ->
                    val isCurrent = (seed and 0xFFFFFFL) == (currentHex and 0xFFFFFFL)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(seed))
                            .then(
                                if (isCurrent) {
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { emitUpdatedColor(seed) }
                            .testTag("custom_swatch_${seed.toString(16)}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCurrent) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected swatch",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Hue & Saturation Sliders
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Hue", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = "#${(currentHex and 0xFFFFFFL).toString(16).uppercase().padStart(6, '0')}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = hsl[0],
                    onValueChange = { newHue -> emitFromHsl(newHue, hsl[1], hsl[2]) },
                    valueRange = 0f..360f,
                    modifier = Modifier.testTag("custom_color_hue_slider")
                )

                Text("Vibrancy", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = hsl[1],
                    onValueChange = { newSat -> emitFromHsl(hsl[0], newSat, hsl[2]) },
                    valueRange = 0.15f..1.0f,
                    modifier = Modifier.testTag("custom_color_sat_slider")
                )

                Text("Tone", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = hsl[2],
                    onValueChange = { newLight -> emitFromHsl(hsl[0], hsl[1], newLight) },
                    valueRange = 0.20f..0.68f,
                    modifier = Modifier.testTag("custom_color_tone_slider")
                )
            }
        }
    }
}
