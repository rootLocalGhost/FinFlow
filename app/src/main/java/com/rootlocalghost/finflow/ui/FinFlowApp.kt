package com.rootlocalghost.finflow.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rootlocalghost.finflow.BuildConfig
import com.rootlocalghost.finflow.FinFlowApplication
import com.rootlocalghost.finflow.R
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.NavTabId
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.util.Formatters
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.rounded.Chat
import com.rootlocalghost.finflow.ui.components.BiometricLockScreen
import com.rootlocalghost.finflow.ui.components.ExpressiveFloatingNavigationBar
import com.rootlocalghost.finflow.ui.components.ExpressiveInAppNotificationHost
import com.rootlocalghost.finflow.ui.components.FinFlowAnimatedLaunchScreen
import com.rootlocalghost.finflow.ui.components.FloatingNavDestination
import com.rootlocalghost.finflow.ui.components.GeminiFloatingWidget
import com.rootlocalghost.finflow.ui.components.InAppAlertTone
import com.rootlocalghost.finflow.ui.components.OverdraftFundingBottomSheet
import com.rootlocalghost.finflow.ui.components.QuickEntryBottomSheet
import com.rootlocalghost.finflow.ui.components.WhatsNewBottomSheet
import com.rootlocalghost.finflow.ui.components.rememberExpressiveNotificationController
import com.rootlocalghost.finflow.ui.navigation.AiProfileMemoryRoute
import com.rootlocalghost.finflow.ui.navigation.AiSettingsRoute
import com.rootlocalghost.finflow.ui.navigation.AnalyticsRoute
import com.rootlocalghost.finflow.ui.navigation.AppearanceSettingsRoute
import com.rootlocalghost.finflow.ui.navigation.AssistantRoute
import com.rootlocalghost.finflow.ui.navigation.BudgetSettingsRoute
import com.rootlocalghost.finflow.ui.navigation.ConversationsRoute
import com.rootlocalghost.finflow.ui.navigation.CustomNotificationsRoute
import com.rootlocalghost.finflow.ui.navigation.DashboardRoute
import com.rootlocalghost.finflow.ui.navigation.DataSecurityRoute
import com.rootlocalghost.finflow.ui.navigation.DisplaySettingsRoute
import com.rootlocalghost.finflow.ui.navigation.IncomeSourcesRoute
import com.rootlocalghost.finflow.ui.navigation.NavigationSettingsRoute
import com.rootlocalghost.finflow.ui.navigation.OwedMoneyRoute
import com.rootlocalghost.finflow.ui.navigation.RecurringBillsRoute
import com.rootlocalghost.finflow.ui.navigation.WalletsRoute
import com.rootlocalghost.finflow.ui.navigation.SettingsRoute
import com.rootlocalghost.finflow.ui.navigation.TransactionsRoute
import com.rootlocalghost.finflow.ui.screens.analytics.AnalyticsScreen
import com.rootlocalghost.finflow.ui.screens.assistant.AssistantScreen
import com.rootlocalghost.finflow.ui.screens.assistant.ConversationsScreen
import com.rootlocalghost.finflow.ui.screens.assistant.FinFlowChatViewModel
import com.rootlocalghost.finflow.ui.screens.bills.RecurringBillsScreen
import com.rootlocalghost.finflow.ui.screens.dashboard.DashboardScreen
import com.rootlocalghost.finflow.ui.screens.income.IncomeSourcesScreen
import com.rootlocalghost.finflow.ui.screens.onboarding.OnboardingScreen
import com.rootlocalghost.finflow.ui.screens.owed.OwedMoneyScreen
import com.rootlocalghost.finflow.ui.screens.settings.AiProfileMemoryScreen
import com.rootlocalghost.finflow.ui.screens.settings.AiSettingsScreen
import com.rootlocalghost.finflow.ui.screens.settings.AppearanceSettingsScreen
import com.rootlocalghost.finflow.ui.screens.settings.BudgetSettingsScreen
import com.rootlocalghost.finflow.ui.screens.settings.CustomNotificationsScreen
import com.rootlocalghost.finflow.ui.screens.settings.DataSecuritySettingsScreen
import com.rootlocalghost.finflow.ui.screens.settings.DisplaySettingsScreen
import com.rootlocalghost.finflow.ui.screens.settings.NavigationSettingsScreen
import com.rootlocalghost.finflow.ui.screens.settings.SettingsScreen
import com.rootlocalghost.finflow.ui.screens.transactions.TransactionsScreen
import com.rootlocalghost.finflow.ui.screens.wallets.WalletsScreen
import com.rootlocalghost.finflow.ui.theme.FinFlowTheme
import com.rootlocalghost.finflow.ui.viewmodel.FinFlowViewModel
import com.rootlocalghost.finflow.ui.viewmodel.UiEvent

private data class NavTabItem(
    val labelRes: Int,
    val route: Any,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private fun routeTabIndex(
    destination: NavDestination?,
    tabOrder: List<NavTabId> = NavTabId.entries
): Int {
    if (destination == null) return 0
    val navTabId = when {
        destination.hasRoute(DashboardRoute::class) -> NavTabId.DASHBOARD
        destination.hasRoute(AnalyticsRoute::class) -> NavTabId.DASHBOARD
        destination.hasRoute(TransactionsRoute::class) -> NavTabId.TRANSACTIONS
        destination.hasRoute(IncomeSourcesRoute::class) -> NavTabId.INCOME
        destination.hasRoute(OwedMoneyRoute::class) -> NavTabId.OWED
        else -> null
    }
    if (navTabId != null) {
        val idx = tabOrder.indexOf(navTabId)
        return if (idx >= 0) idx else 0
    }
    return when {
        destination.hasRoute(AssistantRoute::class) -> tabOrder.size
        destination.hasRoute(ConversationsRoute::class) -> tabOrder.size
        destination.hasRoute(SettingsRoute::class) -> tabOrder.size + 1
        destination.hasRoute(DisplaySettingsRoute::class) -> tabOrder.size + 1
        destination.hasRoute(AppearanceSettingsRoute::class) -> tabOrder.size + 1
        destination.hasRoute(AiSettingsRoute::class) -> tabOrder.size + 1
        destination.hasRoute(NavigationSettingsRoute::class) -> tabOrder.size + 1
        destination.hasRoute(DataSecurityRoute::class) -> tabOrder.size + 1
        destination.hasRoute(BudgetSettingsRoute::class) -> tabOrder.size + 1
        destination.hasRoute(CustomNotificationsRoute::class) -> tabOrder.size + 1
        destination.hasRoute(RecurringBillsRoute::class) -> tabOrder.size + 1
        else -> 0
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FinFlowApp(
    viewModel: FinFlowViewModel,
    launchQuickLogSignal: Int,
    launchChatSignal: Int = 0,
    launchDebtsSignal: Int = 0
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val quickEntryState by viewModel.quickEntrySheet.collectAsStateWithLifecycle()
    val pendingOverdraftPrompt by viewModel.pendingOverdraftPrompt.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val notificationController = rememberExpressiveNotificationController()
    var pendingOpenSettingsSignal by remember { mutableIntStateOf(0) }
    var showWhatsNewSheet by rememberSaveable { mutableStateOf(false) }
    var hasAutoCheckedWhatsNew by rememberSaveable { mutableStateOf(false) }
    var hasShownOverdueAlert by rememberSaveable { mutableStateOf(false) }
    var showAnimatedLaunch by rememberSaveable {
        mutableStateOf(launchQuickLogSignal == 0 && launchChatSignal == 0 && launchDebtsSignal == 0)
    }

    LaunchedEffect(
        uiState.isPreferencesLoaded,
        uiState.preferences.onboardingCompleted,
        uiState.preferences.lastSeenVersionCode
    ) {
        if (uiState.isPreferencesLoaded && uiState.preferences.onboardingCompleted && !hasAutoCheckedWhatsNew) {
            hasAutoCheckedWhatsNew = true
            if (uiState.preferences.lastSeenVersionCode < BuildConfig.VERSION_CODE) {
                showWhatsNewSheet = true
            }
        }
    }

    LaunchedEffect(launchQuickLogSignal, launchChatSignal, launchDebtsSignal) {
        if (launchQuickLogSignal > 0 || launchChatSignal > 0 || launchDebtsSignal > 0) {
            showAnimatedLaunch = false
        }
        if (launchQuickLogSignal > 0) {
            viewModel.openQuickEntry()
        }
    }

    LaunchedEffect(
        uiState.isPreferencesLoaded,
        uiState.debtsOwed,
        showAnimatedLaunch
    ) {
        if (uiState.isPreferencesLoaded && !showAnimatedLaunch && !hasShownOverdueAlert) {
            val overdue = uiState.debtsOwed.filter {
                it.direction == DebtDirection.OWED_BY_OTHERS && it.isOverdue()
            }
            if (overdue.isNotEmpty()) {
                hasShownOverdueAlert = true
                val total = Formatters.formatMoney(overdue.sumOf { it.remainingAmount }, uiState.preferences.currencySymbol)
                notificationController.show(
                    title = "${overdue.size} Overdue Receivable${if (overdue.size > 1) "s" else ""}",
                    message = "$total uncollected past 30 days",
                    tone = InAppAlertTone.WARNING,
                    durationMillis = 5000L
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    notificationController.show(
                        title = event.message,
                        tone = InAppAlertTone.SUCCESS
                    )
                }
                is UiEvent.TransactionDeleted -> {
                    notificationController.show(
                        title = "Transaction deleted",
                        message = "Tap Undo to restore",
                        tone = InAppAlertTone.WARNING,
                        actionLabel = "Undo",
                        onAction = { viewModel.restoreDeletedTransaction(event.deleted) },
                        durationMillis = 4500L
                    )
                }
            }
        }
    }

    FinFlowTheme(preferences = uiState.preferences) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (uiState.isPreferencesLoaded) {
                when {
                    !uiState.preferences.onboardingCompleted -> {
                        OnboardingScreen(
                            preferences = uiState.preferences,
                            onSelectCurrency = viewModel::setCurrency,
                            onSelectPalette = viewModel::setAccentPalette,
                            onToggleUseDynamicColor = viewModel::setUseDynamicColor,
                            onToggleBiometric = viewModel::setBiometricLockEnabled,
                            onFinishOnboarding = viewModel::completeOnboarding
                        )
                    }
                    uiState.preferences.biometricLockEnabled && !isUnlocked -> {
                        BiometricLockScreen(onUnlocked = viewModel::markUnlocked)
                    }
                    else -> {
                        MainAdaptiveShell(
                            viewModel = viewModel,
                            snackbarHostState = snackbarHostState,
                            launchChatSignal = launchChatSignal,
                            launchDebtsSignal = launchDebtsSignal,
                            openSettingsSignal = pendingOpenSettingsSignal,
                            onOpenWhatsNew = { showWhatsNewSheet = true }
                        )

                        if (quickEntryState.isVisible) {
                            QuickEntryBottomSheet(
                                categories = uiState.categories,
                                currencySymbol = uiState.preferences.currencySymbol,
                                initialType = quickEntryState.initialType,
                                editingTransaction = quickEntryState.editingTransaction,
                                hasGeminiKey = uiState.hasGeminiKey,
                                onParseVoiceSmart = viewModel::parseVoiceSmart,
                                onParseVoiceAudio = viewModel::parseVoiceAudioFile,
                                onScanReceipt = viewModel::parseReceiptFromUri,
                                onOpenSettings = {
                                    viewModel.closeQuickEntry()
                                    pendingOpenSettingsSignal++
                                },
                                onDismiss = viewModel::closeQuickEntry,
                                onSave = { id, amount, type, categoryId, note, timestamp, refundId, fxCode, fxAmt, fxRate ->
                                    viewModel.saveTransaction(
                                        id = id,
                                        amount = amount,
                                        type = type,
                                        categoryId = categoryId,
                                        note = note,
                                        timestamp = timestamp,
                                        refundOfTransactionId = refundId,
                                        originalCurrencyCode = fxCode,
                                        originalAmount = fxAmt,
                                        exchangeRate = fxRate
                                    )
                                },
                                onAddCustomCategory = viewModel::addCustomCategory
                            )
                        }

                        pendingOverdraftPrompt?.let { prompt ->
                            OverdraftFundingBottomSheet(
                                prompt = prompt,
                                currencySymbol = uiState.preferences.currencySymbol,
                                onDismiss = viewModel::dismissOverdraftPrompt,
                                onResolve = viewModel::resolveOverdraft
                            )
                        }

                        if (showWhatsNewSheet && !showAnimatedLaunch) {
                            WhatsNewBottomSheet(
                                onDismiss = {
                                    showWhatsNewSheet = false
                                    viewModel.markWhatsNewSeen()
                                }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = !uiState.isPreferencesLoaded || showAnimatedLaunch,
                enter = EnterTransition.None,
                exit = fadeOut(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec()) +
                    scaleOut(
                        targetScale = 1.05f,
                        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                    )
            ) {
                FinFlowAnimatedLaunchScreen(
                    isReadyToDismiss = uiState.isPreferencesLoaded,
                    onLaunchAnimationFinished = { showAnimatedLaunch = false }
                )
            }

            ExpressiveInAppNotificationHost(
                controller = notificationController,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun MainAdaptiveShell(
    viewModel: FinFlowViewModel,
    snackbarHostState: SnackbarHostState,
    launchChatSignal: Int,
    launchDebtsSignal: Int,
    openSettingsSignal: Int,
    onOpenWhatsNew: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val moneyStudioState by viewModel.moneyStudioState.collectAsStateWithLifecycle()
    val pinnedExpensePlans by viewModel.pinnedExpensePlans.collectAsStateWithLifecycle()
    val sessionTokenStats by viewModel.sessionTokenStats.collectAsStateWithLifecycle()
    val application = LocalContext.current.applicationContext as FinFlowApplication
    val chatViewModel: FinFlowChatViewModel = viewModel(
        factory = remember(application) { FinFlowChatViewModel.Factory(application) }
    )
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    var isGeminiChatOpen by remember { mutableStateOf(false) }

    val tabs = remember(uiState.preferences.navTabOrder, uiState.preferences.hiddenNavTabs) {
        val byId = mapOf(
            NavTabId.DASHBOARD to NavTabItem(
                labelRes = R.string.nav_dashboard,
                route = DashboardRoute,
                selectedIcon = Icons.Rounded.Dashboard,
                unselectedIcon = Icons.Outlined.Dashboard,
                testTag = "nav_dashboard"
            ),
            NavTabId.TRANSACTIONS to NavTabItem(
                labelRes = R.string.nav_transactions,
                route = TransactionsRoute,
                selectedIcon = Icons.AutoMirrored.Rounded.ReceiptLong,
                unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                testTag = "nav_transactions"
            ),
            NavTabId.INCOME to NavTabItem(
                labelRes = R.string.nav_income_sources,
                route = IncomeSourcesRoute,
                selectedIcon = Icons.Rounded.AccountBalanceWallet,
                unselectedIcon = Icons.Outlined.AccountBalanceWallet,
                testTag = "nav_income_sources"
            ),
            NavTabId.OWED to NavTabItem(
                labelRes = R.string.nav_owed,
                route = OwedMoneyRoute,
                selectedIcon = Icons.Rounded.Group,
                unselectedIcon = Icons.Outlined.Group,
                testTag = "nav_owed"
            )
        )
        uiState.preferences.navTabOrder
            .filter { it == NavTabId.DASHBOARD || it !in uiState.preferences.hiddenNavTabs }
            .mapNotNull { byId[it] }
    }

    fun navigateToTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(launchChatSignal, uiState.preferences.showFloatingGeminiPill) {
        if (launchChatSignal > 0) {
            if (uiState.preferences.showFloatingGeminiPill) {
                isGeminiChatOpen = true
            } else {
                navigateToTab(AssistantRoute)
            }
        }
    }

    LaunchedEffect(launchDebtsSignal) {
        if (launchDebtsSignal > 0) {
            navigateToTab(OwedMoneyRoute)
        }
    }

    LaunchedEffect(openSettingsSignal) {
        if (openSettingsSignal > 0) {
            navigateToTab(SettingsRoute)
        }
    }

    val isAssistantRoute = currentDestination?.hasRoute(AssistantRoute::class) == true
    val isSettingsRoute = currentDestination?.hasRoute(SettingsRoute::class) == true ||
        currentDestination?.hasRoute(DisplaySettingsRoute::class) == true ||
        currentDestination?.hasRoute(AppearanceSettingsRoute::class) == true ||
        currentDestination?.hasRoute(AiSettingsRoute::class) == true ||
        currentDestination?.hasRoute(NavigationSettingsRoute::class) == true ||
        currentDestination?.hasRoute(DataSecurityRoute::class) == true ||
        currentDestination?.hasRoute(BudgetSettingsRoute::class) == true ||
        currentDestination?.hasRoute(CustomNotificationsRoute::class) == true
    val isBillsRoute = currentDestination?.hasRoute(RecurringBillsRoute::class) == true
    val showQuickLogAction = !isAssistantRoute && !isSettingsRoute && !isBillsRoute

    val motionScheme = MaterialTheme.motionScheme
    val intOffsetSpatialSpec = motionScheme.defaultSpatialSpec<IntOffset>()
    val floatSpatialSpec = motionScheme.fastSpatialSpec<Float>()
    val defaultEffectsSpec = motionScheme.defaultEffectsSpec<Float>()
    val fastEffectsSpec = motionScheme.fastEffectsSpec<Float>()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp
        val imeVisible = WindowInsets.isImeVisible

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    header = {
                        if (showQuickLogAction) {
                            FloatingToolbarDefaults.VibrantFloatingActionButton(
                                onClick = { viewModel.openQuickEntry() },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .padding(top = 8.dp, bottom = 8.dp)
                                    .size(56.dp)
                                    .testTag("rail_quick_log_fab")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.fab_quick_log)
                                )
                            }
                        }
                    }
                ) {
                    tabs.forEach { tab ->
                        val selected = currentDestination?.hasRoute(tab.route::class) == true
                        val railScale by animateFloatAsState(
                            targetValue = if (selected) 1.12f else 1.0f,
                            animationSpec = floatSpatialSpec,
                            label = "rail_scale_${tab.testTag}"
                        )
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = stringResource(tab.labelRes),
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = railScale
                                        scaleY = railScale
                                    }
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) },
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
                    NavigationRailItem(
                        selected = isSettingsRoute,
                        onClick = { navigateToTab(SettingsRoute) },
                        icon = {
                            Icon(
                                imageVector = if (isSettingsRoute) Icons.Rounded.Settings else Icons.Outlined.Settings,
                                contentDescription = "Settings"
                            )
                        },
                        label = { Text("Settings") },
                        modifier = Modifier.testTag("nav_settings_rail")
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = if (useNavigationRail) 12.dp else 84.dp)
                        )
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = DashboardRoute,
                        enterTransition = {
                            val order = uiState.preferences.navTabOrder
                            val fromIdx = routeTabIndex(initialState.destination, order)
                            val toIdx = routeTabIndex(targetState.destination, order)
                            if (fromIdx != toIdx) {
                                val dir = if (toIdx > fromIdx) {
                                    AnimatedContentTransitionScope.SlideDirection.Left
                                } else {
                                    AnimatedContentTransitionScope.SlideDirection.Right
                                }
                                slideIntoContainer(towards = dir, animationSpec = intOffsetSpatialSpec) +
                                    fadeIn(animationSpec = defaultEffectsSpec)
                            } else {
                                fadeIn(animationSpec = defaultEffectsSpec) +
                                    scaleIn(initialScale = 0.96f, animationSpec = floatSpatialSpec)
                            }
                        },
                        exitTransition = {
                            val order = uiState.preferences.navTabOrder
                            val fromIdx = routeTabIndex(initialState.destination, order)
                            val toIdx = routeTabIndex(targetState.destination, order)
                            if (fromIdx != toIdx) {
                                val dir = if (toIdx > fromIdx) {
                                    AnimatedContentTransitionScope.SlideDirection.Left
                                } else {
                                    AnimatedContentTransitionScope.SlideDirection.Right
                                }
                                slideOutOfContainer(towards = dir, animationSpec = intOffsetSpatialSpec) +
                                    fadeOut(animationSpec = fastEffectsSpec)
                            } else {
                                fadeOut(animationSpec = fastEffectsSpec)
                            }
                        },
                        popEnterTransition = {
                            val order = uiState.preferences.navTabOrder
                            val fromIdx = routeTabIndex(initialState.destination, order)
                            val toIdx = routeTabIndex(targetState.destination, order)
                            if (fromIdx != toIdx) {
                                val dir = if (toIdx > fromIdx) {
                                    AnimatedContentTransitionScope.SlideDirection.Left
                                } else {
                                    AnimatedContentTransitionScope.SlideDirection.Right
                                }
                                slideIntoContainer(towards = dir, animationSpec = intOffsetSpatialSpec) +
                                    fadeIn(animationSpec = defaultEffectsSpec)
                            } else {
                                fadeIn(animationSpec = defaultEffectsSpec) +
                                    scaleIn(initialScale = 0.96f, animationSpec = floatSpatialSpec)
                            }
                        },
                        popExitTransition = {
                            val order = uiState.preferences.navTabOrder
                            val fromIdx = routeTabIndex(initialState.destination, order)
                            val toIdx = routeTabIndex(targetState.destination, order)
                            if (fromIdx != toIdx) {
                                val dir = if (toIdx > fromIdx) {
                                    AnimatedContentTransitionScope.SlideDirection.Left
                                } else {
                                    AnimatedContentTransitionScope.SlideDirection.Right
                                }
                                slideOutOfContainer(towards = dir, animationSpec = intOffsetSpatialSpec) +
                                    fadeOut(animationSpec = fastEffectsSpec)
                            } else {
                                fadeOut(animationSpec = fastEffectsSpec) +
                                    scaleOut(targetScale = 0.96f, animationSpec = floatSpatialSpec)
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable<DashboardRoute> {
                            DashboardScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onJumpCurrentMonth = viewModel::jumpToCurrentMonth,
                                onQuickAddType = { type -> viewModel.openQuickEntry(initialType = type) },
                                onAddBalanceAdjustment = viewModel::addBalanceAdjustment,
                                onRefreshAiAdvisory = viewModel::refreshAiAdvisoryInsight,
                                onRefineAiAdvisory = viewModel::refineAiAdvisory,
                                onEditTransaction = { tx -> viewModel.openQuickEntry(editing = tx) },
                                onManageBudgets = { navController.navigate(BudgetSettingsRoute) },
                                onHideBudgets = { viewModel.setMonthlyBudgetsEnabled(false) },
                                onOpenOwedMoney = { navigateToTab(OwedMoneyRoute) },
                                onOpenIncomeSources = { navigateToTab(IncomeSourcesRoute) },
                                onOpenRecurringBills = { navController.navigate(RecurringBillsRoute) },
                                onOpenSettings = { navigateToTab(SettingsRoute) },
                                onViewAllTransactions = { navigateToTab(TransactionsRoute) },
                                onViewAnalytics = { navController.navigate(AnalyticsRoute) },
                                onUpsertSavingsGoal = viewModel::upsertSavingsGoal,
                                onContributeSavingsGoal = viewModel::contributeToSavingsGoal,
                                onDeleteSavingsGoal = viewModel::deleteSavingsGoal,
                                moneyStudioState = moneyStudioState,
                                pinnedExpensePlans = pinnedExpensePlans,
                                onSendMoneyStudioPrompt = viewModel::sendMoneyStudioPrompt,
                                onSendMoneyStudioAudioPrompt = viewModel::sendMoneyStudioAudioPrompt,
                                onSelectMoneyStudioVisualMode = viewModel::selectMoneyStudioVisualMode,
                                onApplyExpensePlan = viewModel::applyExpensePlan,
                                onDeleteExpensePlan = viewModel::deleteExpensePlan,
                                onTogglePinExpensePlan = viewModel::togglePinExpensePlan,
                                onReopenPinnedPlanInStudio = viewModel::reopenPinnedPlanInStudio,
                                onReopenPinnedCardInStudio = viewModel::reopenPinnedCardInStudio,
                                onPinStudioCard = viewModel::pinStudioCard,
                                onUnpinStudioCard = viewModel::unpinStudioCard,
                                onDismissProactiveMoneyPrompt = viewModel::dismissProactiveMoneyPrompt
                            )
                        }
                        composable<AnalyticsRoute> {
                            AnalyticsScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onJumpCurrentMonth = viewModel::jumpToCurrentMonth,
                                onEditTransaction = { tx -> viewModel.openQuickEntry(editing = tx) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable<TransactionsRoute> {
                            TransactionsScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onJumpCurrentMonth = viewModel::jumpToCurrentMonth,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onFilterTypeChange = viewModel::updateLedgerFilter,
                                onEditTransaction = { tx -> viewModel.openQuickEntry(editing = tx) },
                                onDeleteTransaction = viewModel::deleteTransaction,
                                onSplitTransaction = { personName, splitAmount, note ->
                                    viewModel.saveDebtOwed(
                                        personName = personName,
                                        totalAmount = splitAmount,
                                        direction = DebtDirection.OWED_BY_OTHERS,
                                        note = note
                                    )
                                },
                                onRefundTransaction = viewModel::recordExpenseRefund,
                                onOpenSettings = { navigateToTab(SettingsRoute) }
                            )
                        }
                        composable<IncomeSourcesRoute> {
                            val monthLabel = Formatters.formatMonthYear(
                                uiState.selectedMonth.year,
                                uiState.selectedMonth.month
                            )
                            IncomeSourcesScreen(
                                summaries = uiState.incomeSourceSummaries,
                                totalExpectedMonthly = uiState.totalExpectedMonthlyIncome,
                                totalReceivedThisMonth = uiState.totalReceivedIncomeSources,
                                currencySymbol = uiState.preferences.currencySymbol,
                                selectedMonthLabel = monthLabel,
                                onSaveIncomeSource = viewModel::saveIncomeSource,
                                onDeleteIncomeSource = viewModel::deleteIncomeSource,
                                onLogPayment = { source, amount, receivedAt, note, alsoLogToLedger ->
                                    viewModel.logIncomeSourcePayment(
                                        source = source,
                                        amount = amount,
                                        receivedAt = receivedAt,
                                        note = note,
                                        alsoLogToLedger = alsoLogToLedger
                                    )
                                },
                                onDeletePayment = viewModel::deleteIncomeSourcePayment
                            )
                        }
                        composable<OwedMoneyRoute> {
                            OwedMoneyScreen(
                                debts = uiState.debtsOwed,
                                debtPaymentsByDebtId = uiState.debtPaymentsByDebtId,
                                totalOwedToMe = uiState.totalOwedToMe,
                                totalIOweOthers = uiState.totalIOweOthers,
                                currencySymbol = uiState.preferences.currencySymbol,
                                onSaveDebt = viewModel::saveDebtOwed,
                                onRecordPayment = { debt, amount, note, alsoLogToLedger ->
                                    viewModel.recordDebtPayment(
                                        debt = debt,
                                        paymentAmount = amount,
                                        note = note,
                                        alsoLogToLedger = alsoLogToLedger
                                    )
                                },
                                onReopenDebt = viewModel::reopenDebt,
                                onDeleteDebt = viewModel::deleteDebtOwed
                            )
                        }
                        composable<ConversationsRoute> {
                            ConversationsScreen(
                                chatViewModel = chatViewModel,
                                liveFinancialSnapshot = uiState.buildFinancialContextSnapshot(),
                                currencySymbol = uiState.preferences.currencySymbol,
                                onOpenGeminiChat = { isGeminiChatOpen = true },
                                onOpenSettings = { navigateToTab(SettingsRoute) }
                            )
                        }
                        composable<AssistantRoute> {
                            AssistantScreen(
                                chatViewModel = chatViewModel,
                                liveFinancialSnapshot = uiState.buildFinancialContextSnapshot(),
                                currencySymbol = uiState.preferences.currencySymbol,
                                bottomBarClearance = if (useNavigationRail || imeVisible) 0.dp else 84.dp,
                                onOpenSettings = { navigateToTab(SettingsRoute) },
                                onOpenAiProfileMemory = { navController.navigate(AiProfileMemoryRoute) }
                            )
                        }
                        composable<SettingsRoute> {
                            SettingsScreen(
                                preferences = uiState.preferences,
                                activeBudgetCount = uiState.rawBudgetsByCategoryId.size,
                                activeRecurringBillsCount = uiState.recurringBills.count { it.bill.isActive },
                                hasGeminiKey = uiState.hasGeminiKey,
                                onSetUnlockHighRefreshRate = viewModel::setUnlockHighRefreshRate,
                                onSetUseDynamicColor = viewModel::setUseDynamicColor,
                                onSetAmoledBlack = viewModel::setAmoledBlack,
                                onSetRemindersEnabled = viewModel::setRemindersEnabled,
                                onSetMonthlyBudgetsEnabled = viewModel::setMonthlyBudgetsEnabled,
                                onSetShowFloatingGeminiPill = viewModel::setShowFloatingGeminiPill,
                                onSetVoiceAutoSend = viewModel::setVoiceAutoSend,
                                onSetAiAutoExecuteTools = viewModel::setAiAutoExecuteTools,
                                onOpenDisplaySettings = { navController.navigate(DisplaySettingsRoute) },
                                onOpenAppearanceSettings = { navController.navigate(AppearanceSettingsRoute) },
                                onOpenAiSettings = { navController.navigate(AiSettingsRoute) },
                                onOpenNavigationSettings = { navController.navigate(NavigationSettingsRoute) },
                                onOpenBudgetSettings = { navController.navigate(BudgetSettingsRoute) },
                                onOpenCustomNotifications = { navController.navigate(CustomNotificationsRoute) },
                                onOpenRecurringBills = { navController.navigate(RecurringBillsRoute) },
                                onOpenDataSecurity = { navController.navigate(DataSecurityRoute) },
                                onOpenWhatsNew = onOpenWhatsNew
                            )
                        }
                        composable<DisplaySettingsRoute> {
                            DisplaySettingsScreen(
                                preferences = uiState.preferences,
                                onSetUnlockHighRefreshRate = viewModel::setUnlockHighRefreshRate,
                                onSetFontStyle = viewModel::setFontStyle,
                                onSetFontWeightOffset = viewModel::setFontWeightOffset,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable<AppearanceSettingsRoute> {
                            AppearanceSettingsScreen(
                                preferences = uiState.preferences,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetAmoledBlack = viewModel::setAmoledBlack,
                                onSetUseDynamicColor = viewModel::setUseDynamicColor,
                                onSetPaletteStyle = viewModel::setPaletteStyle,
                                onSetAccentPalette = viewModel::setAccentPalette,
                                onSetHarmonizeCategoryColors = viewModel::setHarmonizeCategoryColors,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable<AiSettingsRoute> {
                            AiSettingsScreen(
                                preferences = uiState.preferences,
                                hasGeminiKey = uiState.hasGeminiKey,
                                maskedGeminiKeyPreview = uiState.maskedGeminiKeyPreview,
                                geminiTestState = uiState.geminiKeyTestStatus,
                                isRefreshingGeminiModels = uiState.isRefreshingGeminiModels,
                                onSaveGeminiApiKey = viewModel::saveGeminiApiKey,
                                onClearGeminiApiKey = viewModel::clearGeminiApiKey,
                                onTestGeminiConnection = viewModel::testGeminiConnection,
                                onRefreshGeminiModels = { viewModel.refreshGeminiModels(silent = false) },
                                onSetSelectedGeminiModelId = viewModel::setSelectedGeminiModelId,
                                onSetVoiceAutoSend = viewModel::setVoiceAutoSend,
                                onSetAiAutoExecuteTools = viewModel::setAiAutoExecuteTools,
                                sessionTokenStats = sessionTokenStats,
                                onSetAiExplicitCachingEnabled = viewModel::setAiExplicitCachingEnabled,
                                onSetAiShowTokenUsageBadge = viewModel::setAiShowTokenUsageBadge,
                                onSetAiLocalFastPathEnabled = viewModel::setAiLocalFastPathEnabled,
                                onSetAiProactivePromptsEnabled = viewModel::setAiProactivePromptsEnabled,
                                onSetHomeShowMoneyStudio = viewModel::setHomeShowMoneyStudio,
                                onOpenAiProfileMemory = { navController.navigate(AiProfileMemoryRoute) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable<AiProfileMemoryRoute> {
                            val persistedAi by viewModel.aiStateSnapshot.collectAsStateWithLifecycle()
                            AiProfileMemoryScreen(
                                profile = persistedAi.financialProfile,
                                memoryFacts = persistedAi.aiMemoryFacts,
                                onSaveProfile = viewModel::saveFinancialProfile,
                                onAddMemoryFact = viewModel::addAiMemoryFact,
                                onDeleteMemoryFact = viewModel::deleteAiMemoryFact,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable<NavigationSettingsRoute> {
                            NavigationSettingsScreen(
                                preferences = uiState.preferences,
                                onSetShowFloatingGeminiPill = viewModel::setShowFloatingGeminiPill,
                                onSetFloatingGeminiPillTransparent = viewModel::setFloatingGeminiPillTransparent,
                                onSetNavTabOrder = viewModel::setNavTabOrder,
                                onSetNavTabVisible = viewModel::setNavTabVisible,
                                onSetBalanceCardAnimation = viewModel::setBalanceCardAnimation,
                                onSetBalanceCardGradientPreset = viewModel::setBalanceCardGradientPreset,
                                onSetHomeSectionVisible = viewModel::setHomeSectionVisible,
                                onSetHomeSectionOrder = viewModel::setHomeSectionOrder,
                                onApplyHomeLayoutPreset = viewModel::applyHomeLayoutPreset,
                                onSetConfirmBeforeDelete = viewModel::setConfirmBeforeDelete,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable<DataSecurityRoute> {
                            DataSecuritySettingsScreen(
                                preferences = uiState.preferences,
                                onSetCurrency = viewModel::setCurrency,
                                onSetBiometricLock = viewModel::setBiometricLockEnabled,
                                onExportBackup = viewModel::exportBackup,
                                onImportBackup = viewModel::importBackup,
                                onExportSqliteBackup = viewModel::exportSqliteBackup,
                                onImportSqliteBackup = viewModel::importSqliteBackup,
                                onCreateLocalBackupNow = viewModel::createLocalAutoBackupNow,
                                onRestoreLocalBackup = viewModel::restoreLocalAutoBackup,
                                onDeleteLocalBackup = viewModel::deleteLocalAutoBackup,
                                onOpenWallets = { navController.navigate(WalletsRoute) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable<WalletsRoute> {
                            val walletBalances by viewModel.walletBalances.collectAsStateWithLifecycle()
                            val transfers by viewModel.allWalletTransfers.collectAsStateWithLifecycle()
                            WalletsScreen(
                                walletBalances = walletBalances,
                                transfers = transfers,
                                currencySymbol = uiState.preferences.currencySymbol,
                                onSaveWallet = viewModel::saveWallet,
                                onSetDefaultWallet = viewModel::setDefaultWallet,
                                onDeleteWallet = viewModel::deleteWallet,
                                onRecordTransfer = viewModel::recordWalletTransfer,
                                onDeleteTransfer = viewModel::deleteWalletTransfer,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable<BudgetSettingsRoute> {
                            val spentByCat = remember(uiState.monthTransactions) {
                                uiState.monthTransactions
                                    .filter { it.transaction.type == TransactionType.EXPENSE }
                                    .groupBy { it.transaction.categoryId }
                                    .mapValues { (_, list) -> list.sumOf { it.transaction.amount } }
                            }
                            BudgetSettingsScreen(
                                budgetsEnabled = uiState.preferences.monthlyBudgetsEnabled,
                                categories = uiState.categories,
                                existingBudgets = uiState.rawBudgetsByCategoryId,
                                budgetStatuses = uiState.categoryBudgets,
                                spentByCategoryId = spentByCat,
                                currencySymbol = uiState.preferences.currencySymbol,
                                onToggleBudgetsEnabled = viewModel::setMonthlyBudgetsEnabled,
                                onSaveBudget = viewModel::saveCategoryBudget,
                                onRemoveBudget = viewModel::removeCategoryBudget,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable<CustomNotificationsRoute> {
                            CustomNotificationsScreen(
                                remindersEnabled = uiState.preferences.remindersEnabled,
                                config = uiState.preferences.customNotificationConfig,
                                onSetRemindersEnabled = viewModel::setRemindersEnabled,
                                onUpdateConfig = viewModel::updateCustomNotificationConfig,
                                onSendTestReminder = viewModel::sendTestReminderNow,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable<RecurringBillsRoute> {
                            RecurringBillsScreen(
                                bills = uiState.recurringBills,
                                categories = uiState.categories,
                                currencySymbol = uiState.preferences.currencySymbol,
                                onSaveBill = viewModel::saveRecurringBill,
                                onToggleActive = viewModel::toggleRecurringBillActive,
                                onToggleAutoLog = viewModel::toggleRecurringBillAutoLog,
                                onDeleteBill = viewModel::deleteRecurringBill,
                                onLogNow = viewModel::logRecurringBillNow,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }

                // Material 3 Expressive Floating Navigation Bar with smoothly animated docked FAB
                // Hide completely on Casual Chat (AssistantRoute) and when floating chat overlay is open.
                if (!useNavigationRail && !imeVisible && !isAssistantRoute && !isGeminiChatOpen) {
                    val destinations = tabs.map { tab ->
                        FloatingNavDestination(
                            label = stringResource(tab.labelRes),
                            selectedIcon = tab.selectedIcon,
                            unselectedIcon = tab.unselectedIcon,
                            testTag = tab.testTag,
                            selected = currentDestination?.hasRoute(tab.route::class) == true,
                            onClick = { navigateToTab(tab.route) }
                        )
                    }

                    ExpressiveFloatingNavigationBar(
                        destinations = destinations,
                        showFab = showQuickLogAction,
                        floatingActionButton = {
                            androidx.compose.material3.Surface(
                                onClick = { viewModel.openQuickEntry() },
                                shape = com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop,
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                tonalElevation = 4.dp,
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .size(56.dp)
                                    .testTag("quick_log_fab")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.fab_quick_log)
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 12.dp, start = 12.dp, end = 12.dp)
                    )
                }

                // Draggable Edge-Snapping Floating Gemini Assistant Pill + Overlay
                if (uiState.preferences.showFloatingGeminiPill && !isAssistantRoute) {
                    GeminiFloatingWidget(
                        chatViewModel = chatViewModel,
                        liveFinancialSnapshot = uiState.buildFinancialContextSnapshot(),
                        currencySymbol = uiState.preferences.currencySymbol,
                        isOpen = isGeminiChatOpen,
                        isTransparent = uiState.preferences.floatingGeminiPillTransparent,
                        onToggleOpen = { isGeminiChatOpen = it },
                        onOpenSettings = { navigateToTab(SettingsRoute) }
                    )
                }
            }
        }
    }
}
