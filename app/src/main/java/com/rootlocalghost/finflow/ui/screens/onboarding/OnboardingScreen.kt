package com.rootlocalghost.finflow.ui.screens.onboarding

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.rootlocalghost.finflow.domain.model.AccentPalette
import com.rootlocalghost.finflow.domain.model.DefaultCurrencyOptions
import com.rootlocalghost.finflow.domain.model.UserPreferences
import com.rootlocalghost.finflow.security.BiometricHelper
import com.rootlocalghost.finflow.ui.components.ExpressiveButton
import com.rootlocalghost.finflow.ui.components.ExpressiveSwitch
import com.rootlocalghost.finflow.ui.components.ExpressiveTonalButton
import com.rootlocalghost.finflow.ui.components.FinFlowAnimatedLogoMark
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeDp
import com.rootlocalghost.finflow.ui.theme.CornerLargeIncreasedDp
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeBurst
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeClover
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeFlower
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeGem
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeHexScallop
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgePuffy
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeSunny
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import com.rootlocalghost.finflow.worker.ReminderNotificationHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@SuppressLint("BatteryLife")
@Composable
fun OnboardingScreen(
    preferences: UserPreferences,
    onSelectCurrency: (symbol: String, code: String) -> Unit,
    onSelectPalette: (AccentPalette) -> Unit,
    onToggleUseDynamicColor: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onFinishOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    var hasNotifications by remember {
        mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(context))
    }
    var isIgnoringBattery by remember {
        mutableStateOf(checkIgnoringBatteryOptimizations(context))
    }
    val canUseBiometrics = remember(context) { BiometricHelper.canAuthenticate(context) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasNotifications = ReminderNotificationHelper.hasNotificationPermission(context)
        isIgnoringBattery = checkIgnoringBatteryOptimizations(context)
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifications = granted || ReminderNotificationHelper.hasNotificationPermission(context)
    }

    fun requestBatteryExemption() {
        runCatching {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(horizontal = 22.dp, vertical = 14.dp)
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
                    FinFlowAnimatedLogoMark(size = 34.dp)
                    Text(
                        text = "FinFlow",
                        style = FinFlowEmphasizedType.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / 3",
                            style = FinFlowEmphasizedType.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    TextButton(
                        onClick = onFinishOnboarding,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_skip_button")
                    ) {
                        Text("Skip", style = FinFlowEmphasizedType.labelLarge)
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> WelcomeCurrencyPage(
                        preferences = preferences,
                        onSelectCurrency = onSelectCurrency
                    )
                    1 -> PermissionsSetupPage(
                        hasNotifications = hasNotifications,
                        isIgnoringBattery = isIgnoringBattery,
                        onRequestNotifications = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                hasNotifications = true
                            }
                        },
                        onRequestBatteryExemption = { requestBatteryExemption() }
                    )
                    2 -> SecurityAndStylePage(
                        preferences = preferences,
                        canUseBiometrics = canUseBiometrics,
                        onToggleBiometric = { wantEnable ->
                            if (!wantEnable) {
                                onToggleBiometric(false)
                            } else if (activity != null && canUseBiometrics) {
                                BiometricHelper.authenticate(
                                    activity = activity,
                                    title = "Enable FinFlow Lock",
                                    subtitle = "Confirm biometrics to protect your finances",
                                    onSuccess = { onToggleBiometric(true) },
                                    onError = { }
                                )
                            }
                        },
                        onSelectPalette = { palette ->
                            onToggleUseDynamicColor(false)
                            onSelectPalette(palette)
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { idx ->
                        val active = pagerState.currentPage == idx
                        val width by animateDpAsState(
                            targetValue = if (active) 32.dp else 10.dp,
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                            label = "indicator_width"
                        )
                        val color by animateColorAsState(
                            targetValue = if (active) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "indicator_color"
                        )
                        Box(
                            modifier = Modifier
                                .height(10.dp)
                                .width(width)
                                .clip(if (active) ExpressiveBadgeScallop else CircleShape)
                                .background(color)
                        )
                    }
                }

                ExpressiveButton(
                    onClick = {
                        if (pagerState.currentPage < 2) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            onFinishOnboarding()
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("onboarding_next_button")
                ) {
                    Text(
                        text = if (pagerState.currentPage < 2) "Continue" else "Start",
                        style = FinFlowEmphasizedType.titleMedium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Kinetic Material 3 Expressive Shape Stage replacing static photos.
 */
@Composable
private fun ExpressiveShapeHeroStage(
    containerColor: Color,
    contentColor: Color,
    primaryShape: Shape,
    secondaryShape: Shape,
    tertiaryShape: Shape,
    centerIcon: ImageVector,
    badgeLabel: String? = null,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "onboarding_shape_stage")
    val rotSlow by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rot_slow"
    )
    val rotCounter by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rot_counter"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    Surface(
        shape = RoundedCornerShape(CornerExtraLargeDp),
        color = containerColor,
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Top-left floating expressive shape
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-24).dp, y = (-24).dp)
                    .size(132.dp)
                    .graphicsLayer {
                        rotationZ = rotSlow
                        scaleX = breathe
                        scaleY = breathe
                    }
                    .clip(secondaryShape)
                    .background(contentColor.copy(alpha = 0.12f))
            )

            // Bottom-right floating expressive shape
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 28.dp, y = 28.dp)
                    .size(156.dp)
                    .graphicsLayer {
                        rotationZ = rotCounter
                        scaleX = 2f - breathe
                        scaleY = 2f - breathe
                    }
                    .clip(tertiaryShape)
                    .background(contentColor.copy(alpha = 0.14f))
            )

            // Center hero kinetic emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.align(Alignment.Center)
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .graphicsLayer {
                            rotationZ = rotSlow * 0.5f
                            scaleX = breathe
                            scaleY = breathe
                        }
                        .clip(primaryShape)
                        .background(contentColor.copy(alpha = 0.18f))
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(secondaryShape)
                        .background(contentColor)
                ) {
                    Icon(
                        imageVector = centerIcon,
                        contentDescription = null,
                        tint = containerColor,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            if (!badgeLabel.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = contentColor.copy(alpha = 0.14f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        style = FinFlowEmphasizedType.labelMedium,
                        color = contentColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun WelcomeCurrencyPage(
    preferences: UserPreferences,
    onSelectCurrency: (symbol: String, code: String) -> Unit
) {
    val numericFont = LocalNumericFontFamily.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        ExpressiveShapeHeroStage(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            primaryShape = ExpressiveBadgeBurst,
            secondaryShape = ExpressiveBadgeScallop,
            tertiaryShape = ExpressiveBadgeClover,
            centerIcon = Icons.Rounded.AccountBalanceWallet,
            badgeLabel = "${preferences.currencySymbol} ${preferences.currencyCode}"
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Money, clearly.",
                style = FinFlowEmphasizedType.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Offline-first ledger, budgets & AI coach.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Currency",
                style = FinFlowEmphasizedType.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DefaultCurrencyOptions.forEachIndexed { idx, option ->
                    val selected = preferences.currencyCode == option.code
                    val containerColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "currency_bg_${option.code}"
                    )
                    val corner by animateDpAsState(
                        targetValue = if (selected) CornerLargeIncreasedDp else 24.dp,
                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "currency_corner_${option.code}"
                    )
                    Surface(
                        shape = RoundedCornerShape(corner),
                        color = containerColor,
                        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(corner))
                            .clickable { onSelectCurrency(option.symbol, option.code) }
                            .testTag("onboarding_currency_${option.code}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(if (idx % 2 == 0) ExpressiveBadgeScallop else ExpressiveBadgeClover)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceContainerHighest
                                    )
                            ) {
                                Text(
                                    text = option.symbol,
                                    style = FinFlowEmphasizedType.labelLarge.copy(fontFamily = numericFont),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = option.code,
                                style = FinFlowEmphasizedType.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionsSetupPage(
    hasNotifications: Boolean,
    isIgnoringBattery: Boolean,
    onRequestNotifications: () -> Unit,
    onRequestBatteryExemption: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ExpressiveShapeHeroStage(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            primaryShape = ExpressiveBadgeFlower,
            secondaryShape = ExpressiveBadgeSunny,
            tertiaryShape = ExpressiveBadgePuffy,
            centerIcon = Icons.Rounded.NotificationsActive
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Stay in rhythm.",
                style = FinFlowEmphasizedType.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Bill alerts and daily reminders on time.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PermissionCard(
            icon = Icons.Rounded.NotificationsActive,
            title = "Smart Reminders",
            description = "Budget alerts & bill due dates",
            granted = hasNotifications,
            buttonLabel = "Allow Notifications",
            tag = "onboarding_allow_notifications_button",
            badgeShape = ExpressiveBadgeScallop,
            onClick = onRequestNotifications
        )

        PermissionCard(
            icon = Icons.Rounded.BatteryChargingFull,
            title = "Reliable Sync",
            description = "Keep scheduled reminders accurate",
            granted = isIgnoringBattery,
            buttonLabel = "Allow Background",
            tag = "onboarding_allow_battery_button",
            badgeShape = ExpressiveBadgeClover,
            onClick = onRequestBatteryExemption
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun SecurityAndStylePage(
    preferences: UserPreferences,
    canUseBiometrics: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onSelectPalette: (AccentPalette) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ExpressiveShapeHeroStage(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            primaryShape = ExpressiveBadgeGem,
            secondaryShape = ExpressiveBadgeHexScallop,
            tertiaryShape = ExpressiveBadgeBurst,
            centerIcon = Icons.Rounded.Shield
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Make it yours.",
                style = FinFlowEmphasizedType.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Lock your vault and pick a signature tone.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(ExpressiveBadgeClover)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Biometric Lock",
                        style = FinFlowEmphasizedType.titleMedium
                    )
                    Text(
                        text = if (canUseBiometrics) "Protect with fingerprint or PIN" else "Set screen lock to enable",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ExpressiveSwitch(
                    checked = preferences.biometricLockEnabled,
                    onCheckedChange = onToggleBiometric,
                    enabled = canUseBiometrics,
                    modifier = Modifier.testTag("onboarding_biometric_switch")
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Color Tone",
                    style = FinFlowEmphasizedType.titleMedium
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AccentPalette.entries.forEach { palette ->
                    val selected = !preferences.useDynamicColor && preferences.accentPalette == palette
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectPalette(palette) }
                            .testTag("onboarding_palette_${palette.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(ExpressiveBadgeScallop)
                                    .background(Color(palette.seedHex))
                            )
                            Text(
                                text = palette.label,
                                style = FinFlowEmphasizedType.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    buttonLabel: String,
    tag: String,
    badgeShape: Shape,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(badgeShape)
                        .background(
                            if (granted) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer
                        )
                ) {
                    Icon(
                        imageVector = if (granted) Icons.Rounded.CheckCircle else icon,
                        contentDescription = null,
                        tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = FinFlowEmphasizedType.titleMedium
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = !granted,
                enter = expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec())
            ) {
                ExpressiveTonalButton(
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(tag)
                ) {
                    Text(buttonLabel, style = FinFlowEmphasizedType.labelLarge)
                }
            }
        }
    }
}

fun checkIgnoringBatteryOptimizations(context: Context): Boolean {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
    return powerManager.isIgnoringBatteryOptimizations(context.packageName)
}
