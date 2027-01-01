package com.rootlocalghost.finflow.ui.screens.settings

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import com.rootlocalghost.finflow.data.ai.AiSessionTokenStats
import com.rootlocalghost.finflow.data.local.LocalAutoBackupManager
import com.rootlocalghost.finflow.ui.theme.JetBrainsMonoFamily
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.rootlocalghost.finflow.domain.model.AccentPalette
import com.rootlocalghost.finflow.domain.model.AppFontStyle
import com.rootlocalghost.finflow.domain.model.BalanceCardAnimation
import com.rootlocalghost.finflow.domain.model.BalanceCardGradientPreset
import com.rootlocalghost.finflow.domain.model.DefaultCurrencyOptions
import com.rootlocalghost.finflow.domain.model.HomeSection
import com.rootlocalghost.finflow.domain.model.NavTabId
import com.rootlocalghost.finflow.domain.model.PaletteStyle
import com.rootlocalghost.finflow.domain.model.ThemeMode
import com.rootlocalghost.finflow.domain.model.UserPreferences
import com.rootlocalghost.finflow.security.BiometricHelper
import com.rootlocalghost.finflow.ui.components.ExpressiveBalanceCard
import com.rootlocalghost.finflow.ui.components.ExpressiveSwitch
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeShape
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedShape
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.applyPaletteStyle
import com.rootlocalghost.finflow.ui.theme.fontFamilyForStyle
import com.rootlocalghost.finflow.ui.theme.toExpressiveShape
import com.rootlocalghost.finflow.ui.viewmodel.GeminiTestState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSubPageScaffold(
    title: String,
    onNavigateBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, style = FinFlowEmphasizedType.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = FinFlowSpacing.maxContentWidth),
                contentPadding = FinFlowSpacing.subPageScreenPadding,
                verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(FinFlowSpacing.md), content = content)
                }
            }
        }
    }
}

@Composable
internal fun SettingsGroupCard(
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = CornerExtraLargeShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(FinFlowSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = FinFlowEmphasizedType.titleMedium
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = CornerLargeIncreasedShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(CornerLargeIncreasedShape)
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FinFlowSpacing.cardPadding, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = FinFlowSpacing.md)) {
                Text(title, style = FinFlowEmphasizedType.titleSmall)
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            ExpressiveSwitch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
fun DisplaySettingsScreen(
    preferences: UserPreferences,
    onSetUnlockHighRefreshRate: (Boolean) -> Unit,
    onSetFontStyle: (AppFontStyle) -> Unit,
    onSetFontWeightOffset: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    SettingsSubPageScaffold(title = "Display & Font", onNavigateBack = onNavigateBack) {
        SettingsSwitchRow(
            title = "Smooth Motion",
            subtitle = "Unlock max display refresh rate",
            checked = preferences.unlockHighRefreshRate,
            onCheckedChange = onSetUnlockHighRefreshRate
        )

        SettingsGroupCard(title = "Font") {
            val primaryFonts = listOf(AppFontStyle.GOOGLE_SANS_FLEX, AppFontStyle.SYSTEM_DEFAULT)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                primaryFonts.forEach { style ->
                    val selected = preferences.fontStyle == style
                    val label = if (style == AppFontStyle.GOOGLE_SANS_FLEX) "Default" else "System"
                    val (previewFamily, _, _) = fontFamilyForStyle(style, preferences.fontWeightOffset)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSetFontStyle(style) }
                            .padding(4.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(if (selected) CircleShape else RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .then(
                                    if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                        ) {
                            Text(
                                text = "Aa",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = previewFamily),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val extraFonts = AppFontStyle.entries.filter {
                    it != AppFontStyle.GOOGLE_SANS_FLEX && it != AppFontStyle.SYSTEM_DEFAULT
                }
                items(extraFonts) { style ->
                    val selected = preferences.fontStyle == style
                    Surface(
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onSetFontStyle(style) }
                    ) {
                        Text(
                            text = style.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        SettingsGroupCard(title = "Font Weight") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preferences.fontStyle.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (preferences.fontWeightOffset >= 0) "+${preferences.fontWeightOffset}" else "${preferences.fontWeightOffset}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = preferences.fontWeightOffset.toFloat(),
                onValueChange = { onSetFontWeightOffset((it / 50f).roundToInt() * 50) },
                valueRange = -200f..200f,
                steps = 7
            )
            Text(
                text = "${preferences.currencySymbol} 48,250.00 · FinFlow Preview",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AppearanceSettingsScreen(
    preferences: UserPreferences,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAmoledBlack: (Boolean) -> Unit,
    onSetUseDynamicColor: (Boolean) -> Unit,
    onSetPaletteStyle: (PaletteStyle) -> Unit,
    onSetAccentPalette: (AccentPalette) -> Unit,
    onSetHarmonizeCategoryColors: (Boolean) -> Unit,
    onNavigateBack: () -> Unit
) {
    val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val baseScheme = MaterialTheme.colorScheme

    SettingsSubPageScaffold(title = "Appearance", onNavigateBack = onNavigateBack) {
        // Theme selector card matching Screenshot 2
        SettingsGroupCard(title = "Theme") {
            val themeOptions = listOf(
                Triple("System", Icons.Rounded.BrightnessAuto) {
                    onSetThemeMode(ThemeMode.SYSTEM); onSetAmoledBlack(false)
                },
                Triple("Dark", Icons.Rounded.DarkMode) {
                    onSetThemeMode(ThemeMode.DARK); onSetAmoledBlack(false)
                },
                Triple("Light", Icons.Rounded.LightMode) {
                    onSetThemeMode(ThemeMode.LIGHT); onSetAmoledBlack(false)
                },
                Triple("Black", Icons.Rounded.Contrast) {
                    onSetThemeMode(ThemeMode.DARK); onSetAmoledBlack(true)
                }
            )
            val selectedIndex = when {
                preferences.themeMode == ThemeMode.SYSTEM -> 0
                preferences.themeMode == ThemeMode.DARK && preferences.amoledBlack -> 3
                preferences.themeMode == ThemeMode.DARK -> 1
                else -> 2
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                themeOptions.forEachIndexed { index, (label, icon, action) ->
                    val selected = index == selectedIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = action)
                            .padding(vertical = 4.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(if (selected) CircleShape else RoundedCornerShape(18.dp))
                                .background(
                                    if (index == 3) Color.Black
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .then(
                                    if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (index == 3) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Palette selector card matching Screenshot 2
        SettingsGroupCard(title = "Palette") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(PaletteStyle.entries) { style ->
                    val selected = preferences.paletteStyle == style
                    val preview = remember(baseScheme, style) {
                        baseScheme.applyPaletteStyle(style, darkTheme = false)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSetPaletteStyle(style) }
                            .padding(4.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(if (selected) CircleShape else RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .then(
                                    if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                        ) {
                            Canvas(modifier = Modifier.size(38.dp).clip(CircleShape)) {
                                drawArc(preview.primary, 180f, 90f, useCenter = true)
                                drawArc(preview.tertiary, 270f, 90f, useCenter = true)
                                drawArc(preview.secondary, 0f, 90f, useCenter = true)
                                drawArc(preview.primaryContainer, 90f, 90f, useCenter = true)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = style.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (supportsDynamicColor) {
            SettingsSwitchRow(
                title = "Material You",
                subtitle = "Sync with wallpaper colors",
                checked = preferences.useDynamicColor,
                onCheckedChange = onSetUseDynamicColor
            )
        }

        if (!preferences.useDynamicColor || !supportsDynamicColor) {
            SettingsGroupCard(title = "Seed Palette") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AccentPalette.entries) { palette ->
                        val selected = !preferences.useCustomPalette && preferences.accentPalette == palette
                        Surface(
                            shape = CircleShape,
                            color = if (selected) Color(palette.seedHex) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onSetAccentPalette(palette) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) Color.White else Color(palette.seedHex))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = palette.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        SettingsSwitchRow(
            title = "Harmonize Charts",
            subtitle = "Blend category colors with theme",
            checked = preferences.harmonizeCategoryColors,
            onCheckedChange = onSetHarmonizeCategoryColors
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AiSettingsScreen(
    preferences: UserPreferences,
    hasGeminiKey: Boolean,
    maskedGeminiKeyPreview: String,
    geminiTestState: GeminiTestState?,
    isRefreshingGeminiModels: Boolean,
    onSaveGeminiApiKey: (String) -> Unit,
    onClearGeminiApiKey: () -> Unit,
    onTestGeminiConnection: (String?) -> Unit,
    onRefreshGeminiModels: () -> Unit,
    onSetSelectedGeminiModelId: (String) -> Unit,
    onSetVoiceAutoSend: (Boolean) -> Unit,
    onSetAiAutoExecuteTools: (Boolean) -> Unit,
    sessionTokenStats: AiSessionTokenStats = AiSessionTokenStats(),
    onSetAiExplicitCachingEnabled: (Boolean) -> Unit = {},
    onSetAiShowTokenUsageBadge: (Boolean) -> Unit = {},
    onSetAiLocalFastPathEnabled: (Boolean) -> Unit = {},
    onSetAiProactivePromptsEnabled: (Boolean) -> Unit = {},
    onSetHomeShowMoneyStudio: (Boolean) -> Unit = {},
    onOpenAiProfileMemory: () -> Unit = {},
    onNavigateBack: () -> Unit
) {
    var keyDraft by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }

    SettingsSubPageScaffold(title = "Gemini AI", onNavigateBack = onNavigateBack) {
        SettingsGroupCard(title = "API Key (BYOK)") {
            Text(
                text = if (hasGeminiKey) "Active: $maskedGeminiKeyPreview" else "No key configured",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = keyDraft,
                onValueChange = { keyDraft = it },
                placeholder = { Text("Paste Gemini API key") },
                singleLine = true,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (keyDraft.isNotBlank()) {
                            onSaveGeminiApiKey(keyDraft.trim())
                            keyDraft = ""
                        }
                    },
                    enabled = keyDraft.isNotBlank(),
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save")
                }
                FilledTonalButton(
                    onClick = { onTestGeminiConnection(keyDraft.takeIf { it.isNotBlank() }) },
                    enabled = hasGeminiKey || keyDraft.isNotBlank(),
                    shape = CircleShape
                ) {
                    Text("Test")
                }
                if (hasGeminiKey) {
                    OutlinedButton(onClick = onClearGeminiApiKey, shape = CircleShape) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
            when (geminiTestState) {
                is GeminiTestState.Testing -> Row(verticalAlignment = Alignment.CenterVertically) {
                    LoadingIndicator(modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Testing connection...", style = MaterialTheme.typography.bodySmall)
                }
                is GeminiTestState.Success -> Text(
                    text = geminiTestState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                is GeminiTestState.Error -> Text(
                    text = geminiTestState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                null -> {}
            }
        }

        SettingsGroupCard(title = "Model") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preferences.effectiveGeminiModelId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(onClick = onRefreshGeminiModels, enabled = hasGeminiKey && !isRefreshingGeminiModels) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh models")
                }
            }
            var modelSearchQuery by remember { mutableStateOf("") }
            OutlinedTextField(
                value = modelSearchQuery,
                onValueChange = { modelSearchQuery = it },
                placeholder = { Text("Search Gemini models...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            val filteredModels = remember(preferences.cachedGeminiModels, modelSearchQuery) {
                val q = modelSearchQuery.trim()
                if (q.isEmpty()) {
                    preferences.cachedGeminiModels
                } else {
                    preferences.cachedGeminiModels.filter {
                        it.displayName.contains(q, ignoreCase = true) ||
                            it.modelId.contains(q, ignoreCase = true)
                    }
                }
            }
            filteredModels.forEach { model ->
                val selected = preferences.effectiveGeminiModelId == model.modelId
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSetSelectedGeminiModelId(model.modelId) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(model.displayName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(model.modelId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        SettingsSwitchRow(
            title = "Voice Auto-Send",
            subtitle = "Send spoken commands immediately",
            checked = preferences.voiceAutoSend,
            onCheckedChange = onSetVoiceAutoSend
        )
        SettingsSwitchRow(
            title = "Auto-Execute Tools",
            subtitle = "Skip tap-to-confirm on AI actions",
            checked = preferences.aiAutoExecuteTools,
            onCheckedChange = onSetAiAutoExecuteTools
        )

        SettingsGroupCard(title = "Smart AI & Caching") {
            Surface(
                onClick = onOpenAiProfileMemory,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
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
                            text = "AI Profile & Memory",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Tell FinFlow Coach your role, real income, and custom rules",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Session Token Savings",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${sessionTokenStats.totalTokens} tokens · ${sessionTokenStats.cacheHitPercent}% cached · ${sessionTokenStats.localFastPathCount} local (0 tok)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            SettingsSwitchRow(
                title = "Local Fast-Path (0 Tokens)",
                subtitle = "Run settings & balance commands instantly offline",
                checked = preferences.aiLocalFastPathEnabled,
                onCheckedChange = onSetAiLocalFastPathEnabled
            )
            SettingsSwitchRow(
                title = "Explicit Context Caching",
                subtitle = "Use cachedContents on large sessions (implicit prefix caching is always ON)",
                checked = preferences.aiExplicitCachingEnabled,
                onCheckedChange = onSetAiExplicitCachingEnabled
            )
            SettingsSwitchRow(
                title = "Proactive Money Prompts",
                subtitle = "Ask what to do after income & check in on spending",
                checked = preferences.aiProactivePromptsEnabled,
                onCheckedChange = onSetAiProactivePromptsEnabled
            )
            SettingsSwitchRow(
                title = "Home Money Studio Card",
                subtitle = "Show interactive plans, charts & table on Home",
                checked = preferences.homeShowMoneyStudio,
                onCheckedChange = onSetHomeShowMoneyStudio
            )
            SettingsSwitchRow(
                title = "Show Token & Cache Badges",
                subtitle = "Display tokens & cache hit % on replies",
                checked = preferences.aiShowTokenUsageBadge,
                onCheckedChange = onSetAiShowTokenUsageBadge
            )
        }
    }
}

@Composable
fun NavigationSettingsScreen(
    preferences: UserPreferences,
    onSetShowFloatingGeminiPill: (Boolean) -> Unit,
    onSetFloatingGeminiPillTransparent: (Boolean) -> Unit,
    onSetNavTabOrder: (List<NavTabId>) -> Unit,
    onSetNavTabVisible: (NavTabId, Boolean) -> Unit,
    onSetBalanceCardAnimation: (BalanceCardAnimation) -> Unit,
    onSetBalanceCardGradientPreset: (BalanceCardGradientPreset) -> Unit,
    onSetHomeSectionVisible: (HomeSection, Boolean) -> Unit,
    onSetHomeSectionOrder: (List<HomeSection>) -> Unit = {},
    onApplyHomeLayoutPreset: (Boolean) -> Unit = {},
    onSetConfirmBeforeDelete: (Boolean) -> Unit = {},
    onNavigateBack: () -> Unit
) {
    SettingsSubPageScaffold(title = "Home & Nav", onNavigateBack = onNavigateBack) {
        SettingsSwitchRow(
            title = "Floating Gemini Pill",
            subtitle = "Draggable quick assistant overlay",
            checked = preferences.showFloatingGeminiPill,
            onCheckedChange = onSetShowFloatingGeminiPill
        )
        SettingsSwitchRow(
            title = "Transparent Gemini Pill",
            subtitle = "Translucent glass-style floating AI pill",
            checked = preferences.floatingGeminiPillTransparent,
            onCheckedChange = onSetFloatingGeminiPillTransparent
        )
        SettingsSwitchRow(
            title = "Confirm Before Delete",
            subtitle = "Ask for confirmation before removing records",
            checked = preferences.confirmBeforeDelete,
            onCheckedChange = onSetConfirmBeforeDelete
        )

        SettingsGroupCard(title = "Bottom Bar Tabs (Hold & Drag)") {
            val density = LocalDensity.current
            val rowStepPx = with(density) { 58.dp.toPx() }
            var draggingIndex by remember { mutableStateOf<Int?>(null) }
            var dragOffsetY by remember { mutableFloatStateOf(0f) }
            var workingOrder by remember(preferences.navTabOrder) {
                mutableStateOf(preferences.navTabOrder)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                workingOrder.forEachIndexed { idx, tab ->
                    val visible = tab == NavTabId.DASHBOARD || tab !in preferences.hiddenNavTabs
                    val isDragging = draggingIndex == idx
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDragging) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        tonalElevation = if (isDragging) 6.dp else 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isDragging) 10f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) dragOffsetY else 0f
                                scaleX = if (isDragging) 1.02f else 1f
                                scaleY = if (isDragging) 1.02f else 1f
                            }
                            .pointerInput(workingOrder.size) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingIndex = workingOrder.indexOf(tab)
                                        dragOffsetY = 0f
                                    },
                                    onDragEnd = {
                                        val finalOrder = workingOrder
                                        draggingIndex = null
                                        dragOffsetY = 0f
                                        onSetNavTabOrder(finalOrder)
                                    },
                                    onDragCancel = {
                                        draggingIndex = null
                                        dragOffsetY = 0f
                                        workingOrder = preferences.navTabOrder
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val currentIdx = draggingIndex ?: return@detectDragGesturesAfterLongPress
                                        dragOffsetY += dragAmount.y
                                        val deltaSlots = (dragOffsetY / rowStepPx).toInt()
                                        val targetIdx = (currentIdx + deltaSlots).coerceIn(0, workingOrder.lastIndex)
                                        if (targetIdx != currentIdx) {
                                            val updated = workingOrder.toMutableList()
                                            val moved = updated.removeAt(currentIdx)
                                            updated.add(targetIdx, moved)
                                            workingOrder = updated
                                            draggingIndex = targetIdx
                                            dragOffsetY -= deltaSlots * rowStepPx
                                        }
                                    }
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DragHandle,
                                contentDescription = "Hold and drag to reorder ${tab.label}",
                                tint = if (isDragging) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDragging) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ExpressiveSwitch(
                                checked = visible,
                                enabled = tab != NavTabId.DASHBOARD,
                                onCheckedChange = { onSetNavTabVisible(tab, it) }
                            )
                        }
                    }
                }
            }
        }

        SettingsGroupCard(title = "Card Background Shape") {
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
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(BalanceCardAnimation.entries) { shapeOption ->
                    val selected = preferences.balanceCardAnimation == shapeOption
                    val shapePreview = shapeOption.toExpressiveShape()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSetBalanceCardAnimation(shapeOption) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(shapePreview)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                    )
                            )
                            Text(
                                text = shapeOption.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        SettingsGroupCard(title = "Dashboard Sections (Hold & Drag)") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onApplyHomeLayoutPreset(true) },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Minimal Preset", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = { onApplyHomeLayoutPreset(false) },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Show All", maxLines = 1)
                }
            }
            val density = LocalDensity.current
            val rowStepPx = with(density) { 64.dp.toPx() }
            var draggingSectionIdx by remember { mutableStateOf<Int?>(null) }
            var sectionDragOffsetY by remember { mutableFloatStateOf(0f) }
            var workingSectionOrder by remember(preferences.homeSectionOrder) {
                mutableStateOf(preferences.homeSectionOrder)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                workingSectionOrder.forEachIndexed { idx, section ->
                    val checked = when (section) {
                        HomeSection.BALANCE_CARD -> preferences.homeShowBalanceCard
                        HomeSection.MONEY_STUDIO -> preferences.homeShowMoneyStudio
                        HomeSection.PINNED_STUDIO -> preferences.homeShowPinnedStudio
                        HomeSection.QUICK_ACTIONS -> preferences.homeShowQuickActions
                        HomeSection.QUICK_METRICS -> preferences.homeShowQuickMetrics
                        HomeSection.SAFE_TO_SPEND -> preferences.homeShowSafeToSpend
                        HomeSection.SAVINGS_GOALS -> preferences.homeShowSavingsGoals
                        HomeSection.SMART_ADVISORY -> preferences.homeShowSmartAdvisory
                        HomeSection.MONTHLY_BUDGETS -> preferences.monthlyBudgetsEnabled
                        HomeSection.RECURRING_BILLS -> preferences.homeShowRecurringBills
                        HomeSection.DEBTS_SUMMARY -> preferences.homeShowDebtsSummary
                        HomeSection.SPENDING_CHART -> preferences.homeShowSpendingChart
                        HomeSection.CASH_FLOW_TREND -> preferences.homeShowCashFlowTrend
                        HomeSection.RECENT_ACTIVITY -> preferences.homeShowRecentActivity
                    }
                    val isDragging = draggingSectionIdx == idx
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDragging) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        tonalElevation = if (isDragging) 6.dp else 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isDragging) 10f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) sectionDragOffsetY else 0f
                                scaleX = if (isDragging) 1.02f else 1f
                                scaleY = if (isDragging) 1.02f else 1f
                            }
                            .pointerInput(workingSectionOrder.size) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingSectionIdx = workingSectionOrder.indexOf(section)
                                        sectionDragOffsetY = 0f
                                    },
                                    onDragEnd = {
                                        val finalOrder = workingSectionOrder
                                        draggingSectionIdx = null
                                        sectionDragOffsetY = 0f
                                        onSetHomeSectionOrder(finalOrder)
                                    },
                                    onDragCancel = {
                                        draggingSectionIdx = null
                                        sectionDragOffsetY = 0f
                                        workingSectionOrder = preferences.homeSectionOrder
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val currentIdx = draggingSectionIdx ?: return@detectDragGesturesAfterLongPress
                                        sectionDragOffsetY += dragAmount.y
                                        val deltaSlots = (sectionDragOffsetY / rowStepPx).toInt()
                                        val targetIdx = (currentIdx + deltaSlots).coerceIn(0, workingSectionOrder.lastIndex)
                                        if (targetIdx != currentIdx) {
                                            val updated = workingSectionOrder.toMutableList()
                                            val moved = updated.removeAt(currentIdx)
                                            updated.add(targetIdx, moved)
                                            workingSectionOrder = updated
                                            draggingSectionIdx = targetIdx
                                            sectionDragOffsetY -= deltaSlots * rowStepPx
                                        }
                                    }
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DragHandle,
                                contentDescription = "Hold and drag to reorder ${section.title}",
                                tint = if (isDragging) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                Text(
                                    section.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isDragging) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Text(
                                    section.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDragging) {
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            ExpressiveSwitch(checked = checked, onCheckedChange = { onSetHomeSectionVisible(section, it) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DataSecuritySettingsScreen(
    preferences: UserPreferences,
    onSetCurrency: (String, String) -> Unit,
    onSetBiometricLock: (Boolean) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onExportSqliteBackup: (Uri) -> Unit,
    onImportSqliteBackup: (Uri) -> Unit,
    onCreateLocalBackupNow: (() -> Unit) -> Unit = {},
    onRestoreLocalBackup: (File, () -> Unit) -> Unit = { _, _ -> },
    onDeleteLocalBackup: (File, () -> Unit) -> Unit = { _, _ -> },
    onOpenWallets: () -> Unit = {},
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val canUseBiometrics = remember(context) { BiometricHelper.canAuthenticate(context) }

    var backupRefreshTick by remember { mutableIntStateOf(0) }
    val localBackups = remember(context, backupRefreshTick) {
        LocalAutoBackupManager.listBackups(context)
    }
    val totalBackupBytes = remember(localBackups) {
        localBackups.sumOf { it.length() }
    }
    var pendingRestoreFile by remember { mutableStateOf<File?>(null) }

    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) onExportBackup(uri)
    }
    val importJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportBackup(uri)
    }
    val exportSqliteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) onExportSqliteBackup(uri)
    }
    val importSqliteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportSqliteBackup(uri)
    }

    SettingsSubPageScaffold(title = "Data & Lock", onNavigateBack = onNavigateBack) {
        Surface(
            onClick = onOpenWallets,
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wallets & Accounts",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Manage Cash, Bank, Mobile Wallet & internal transfers",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        SettingsGroupCard(title = "Currency") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DefaultCurrencyOptions) { opt ->
                    val selected = preferences.currencyCode == opt.code
                    Surface(
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.clip(CircleShape).clickable { onSetCurrency(opt.symbol, opt.code) }
                    ) {
                        Text(
                            text = "${opt.symbol} ${opt.code}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (canUseBiometrics) {
            SettingsSwitchRow(
                title = "Biometric Lock",
                subtitle = "Require fingerprint or face on launch",
                checked = preferences.biometricLockEnabled,
                onCheckedChange = { enabled ->
                    if (!enabled && activity != null) {
                        BiometricHelper.authenticate(
                            activity = activity,
                            title = "Disable Biometric Lock",
                            subtitle = "Verify identity",
                            onSuccess = { onSetBiometricLock(false) },
                            onError = {}
                        )
                    } else {
                        onSetBiometricLock(enabled)
                    }
                }
            )
        }

        SettingsGroupCard(title = "Backup & Restore") {
            Text(
                text = "Cloud backup is disabled for privacy. FinFlow saves automatic local SQLite snapshots when you close the app and keeps the latest 7 files.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                    onClick = { exportJsonLauncher.launch("finflow_backup.json") },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export JSON")
                }
                OutlinedButton(
                    onClick = { importJsonLauncher.launch(arrayOf("application/json")) },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import JSON")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                    onClick = { exportSqliteLauncher.launch("finflow_db.sqlite") },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export SQLite")
                }
                OutlinedButton(
                    onClick = { importSqliteLauncher.launch(arrayOf("*/*")) },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import SQLite")
                }
            }
        }

        SettingsGroupCard(title = "Local Auto-Backups") {
            val totalKb = (totalBackupBytes / 1024L).coerceAtLeast(if (localBackups.isEmpty()) 0L else 1L)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${localBackups.size}/7 · ${totalKb} KB",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                FilledTonalButton(
                    onClick = { onCreateLocalBackupNow { backupRefreshTick++ } },
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Now")
                }
            }

            if (localBackups.isEmpty()) {
                Text(
                    text = "No automatic snapshots yet. Tap Save Now or close the app to create your first local backup.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val dateFmt = remember { SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    localBackups.forEach { file ->
                        val sizeKb = (file.length() / 1024L).coerceAtLeast(1L)
                        val timestampLabel = dateFmt.format(Date(file.lastModified()))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = timestampLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${sizeKb} KB · Local SQLite",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { pendingRestoreFile = file },
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Restore")
                                }
                                IconButton(
                                    onClick = { onDeleteLocalBackup(file) { backupRefreshTick++ } }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete snapshot",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingRestoreFile?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingRestoreFile = null },
            title = { Text("Restore local snapshot?") },
            text = {
                Text("This replaces your current ledger data with the selected local backup. Consider saving a new snapshot first.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingRestoreFile = null
                        onRestoreLocalBackup(target) { backupRefreshTick++ }
                    }
                ) {
                    Text("Restore", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreFile = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
