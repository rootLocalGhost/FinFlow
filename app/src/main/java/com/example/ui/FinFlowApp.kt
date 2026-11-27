package com.example.ui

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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.ReceiptLong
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
import com.example.BuildConfig
import com.example.FinFlowApplication
import com.example.R
import com.example.domain.model.TransactionType
import com.example.domain.util.Formatters
import com.example.ui.components.BiometricLockScreen
import com.example.ui.components.ExpressiveFloatingNavigationBar
import com.example.ui.components.FinFlowAnimatedLaunchScreen
import com.example.ui.components.FloatingNavDestination
import com.example.ui.components.QuickEntryBottomSheet
import com.example.ui.components.WhatsNewBottomSheet
import com.example.ui.navigation.AnalyticsRoute
import com.example.ui.navigation.AssistantRoute
import com.example.ui.navigation.BudgetSettingsRoute
import com.example.ui.navigation.CustomNotificationsRoute
import com.example.ui.navigation.DashboardRoute
import com.example.ui.navigation.IncomeSourcesRoute
import com.example.ui.navigation.OwedMoneyRoute
import com.example.ui.navigation.RecurringBillsRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.TransactionsRoute
import com.example.ui.screens.analytics.AnalyticsScreen
import com.example.ui.screens.assistant.AssistantScreen
import com.example.ui.screens.assistant.FinFlowChatViewModel
import com.example.ui.screens.bills.RecurringBillsScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.income.IncomeSourcesScreen
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.screens.owed.OwedMoneyScreen
import com.example.ui.screens.settings.BudgetSettingsScreen
import com.example.ui.screens.settings.CustomNotificationsScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.transactions.TransactionsScreen
import com.example.ui.theme.FinFlowTheme
import com.example.ui.viewmodel.FinFlowViewModel
import com.example.ui.viewmodel.UiEvent

private data class NavTabItem(
    val labelRes: Int,
    val route: Any,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private fun routeTabIndex(destination: NavDestination?): Int = when {
    destination == null -> 0
    destination.hasRoute(DashboardRoute::class) -> 0
    destination.hasRoute(AnalyticsRoute::class) -> 0
    destination.hasRoute(TransactionsRoute::class) -> 1
    destination.hasRoute(IncomeSourcesRoute::class) -> 2
    destination.hasRoute(OwedMoneyRoute::class) -> 3
    destination.hasRoute(AssistantRoute::class) -> 4
    destination.hasRoute(SettingsRoute::class) -> 5
    destination.hasRoute(BudgetSettingsRoute::class) -> 5
    destination.hasRoute(CustomNotificationsRoute::class) -> 5
    destination.hasRoute(RecurringBillsRoute::class) -> 5
    else -> 0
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
    val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingOpenSettingsSignal by remember { mutableIntStateOf(0) }
    var showWhatsNewSheet by rememberSaveable { mutableStateOf(false) }
    var hasAutoCheckedWhatsNew by rememberSaveable { mutableStateOf(false) }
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

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                }
                is UiEvent.TransactionDeleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = "Transaction deleted",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Long
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreDeletedTransaction(event.deleted)
                    }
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
                                onSave = viewModel::saveTransaction,
                                onAddCustomCategory = viewModel::addCustomCategory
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
    val application = LocalContext.current.applicationContext as FinFlowApplication
    val chatViewModel: FinFlowChatViewModel = viewModel(
        factory = remember(application) { FinFlowChatViewModel.Factory(application) }
    )
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val tabs = remember {
        listOf(
            NavTabItem(
                labelRes = R.string.nav_dashboard,
                route = DashboardRoute,
                selectedIcon = Icons.Rounded.Dashboard,
                unselectedIcon = Icons.Outlined.Dashboard,
                testTag = "nav_dashboard"
            ),
            NavTabItem(
                labelRes = R.string.nav_transactions,
                route = TransactionsRoute,
                selectedIcon = Icons.Rounded.ReceiptLong,
                unselectedIcon = Icons.Outlined.ReceiptLong,
                testTag = "nav_transactions"
            ),
            NavTabItem(
                labelRes = R.string.nav_income_sources,
                route = IncomeSourcesRoute,
                selectedIcon = Icons.Rounded.AccountBalanceWallet,
                unselectedIcon = Icons.Outlined.AccountBalanceWallet,
                testTag = "nav_income_sources"
            ),
            NavTabItem(
                labelRes = R.string.nav_owed,
                route = OwedMoneyRoute,
                selectedIcon = Icons.Rounded.Group,
                unselectedIcon = Icons.Outlined.Group,
                testTag = "nav_owed"
            ),
            NavTabItem(
                labelRes = R.string.nav_assistant,
                route = AssistantRoute,
                selectedIcon = Icons.Rounded.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome,
                testTag = "nav_assistant"
            ),
            NavTabItem(
                labelRes = R.string.nav_settings,
                route = SettingsRoute,
                selectedIcon = Icons.Rounded.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = "nav_settings"
            )
        )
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

    LaunchedEffect(launchChatSignal) {
        if (launchChatSignal > 0) {
            navigateToTab(AssistantRoute)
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
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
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
                            val fromIdx = routeTabIndex(initialState.destination)
                            val toIdx = routeTabIndex(targetState.destination)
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
                            val fromIdx = routeTabIndex(initialState.destination)
                            val toIdx = routeTabIndex(targetState.destination)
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
                            val fromIdx = routeTabIndex(initialState.destination)
                            val toIdx = routeTabIndex(targetState.destination)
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
                            val fromIdx = routeTabIndex(initialState.destination)
                            val toIdx = routeTabIndex(targetState.destination)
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
                                onEditTransaction = { tx -> viewModel.openQuickEntry(editing = tx) },
                                onManageBudgets = { navController.navigate(BudgetSettingsRoute) },
                                onHideBudgets = { viewModel.setMonthlyBudgetsEnabled(false) },
                                onOpenOwedMoney = { navigateToTab(OwedMoneyRoute) },
                                onOpenIncomeSources = { navigateToTab(IncomeSourcesRoute) },
                                onOpenRecurringBills = { navController.navigate(RecurringBillsRoute) },
                                onOpenSettings = { navigateToTab(SettingsRoute) },
                                onViewAllTransactions = { navigateToTab(TransactionsRoute) },
                                onViewAnalytics = { navController.navigate(AnalyticsRoute) }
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
                                onDeleteTransaction = viewModel::deleteTransaction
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
                                onToggleActive = viewModel::toggleIncomeSourceActive,
                                onDeleteIncomeSource = viewModel::deleteIncomeSource,
                                onLogPayment = viewModel::logIncomeSourcePayment,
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
                                onRecordPayment = viewModel::recordDebtPayment,
                                onReopenDebt = viewModel::reopenDebt,
                                onDeleteDebt = viewModel::deleteDebtOwed
                            )
                        }
                        composable<AssistantRoute> {
                            AssistantScreen(
                                chatViewModel = chatViewModel,
                                liveFinancialSnapshot = uiState.buildFinancialContextSnapshot(),
                                currencySymbol = uiState.preferences.currencySymbol,
                                bottomBarClearance = if (useNavigationRail || imeVisible) 0.dp else 84.dp,
                                onOpenSettings = { navigateToTab(SettingsRoute) }
                            )
                        }
                        composable<SettingsRoute> {
                            SettingsScreen(
                                preferences = uiState.preferences,
                                activeBudgetCount = uiState.rawBudgetsByCategoryId.size,
                                activeRecurringBillsCount = uiState.recurringBills.count { it.bill.isActive },
                                hasGeminiKey = uiState.hasGeminiKey,
                                maskedGeminiKeyPreview = uiState.maskedGeminiKeyPreview,
                                geminiTestState = uiState.geminiKeyTestStatus,
                                isRefreshingGeminiModels = uiState.isRefreshingGeminiModels,
                                onSaveGeminiApiKey = viewModel::saveGeminiApiKey,
                                onClearGeminiApiKey = viewModel::clearGeminiApiKey,
                                onTestGeminiConnection = viewModel::testGeminiConnection,
                                onDismissGeminiTestStatus = viewModel::dismissGeminiTestStatus,
                                onRefreshGeminiModels = { viewModel.refreshGeminiModels(silent = false) },
                                onSetSelectedGeminiModelId = viewModel::setSelectedGeminiModelId,
                                onSetMonthlyBudgetsEnabled = viewModel::setMonthlyBudgetsEnabled,
                                onSetHomeSectionVisible = viewModel::setHomeSectionVisible,
                                onApplyHomeLayoutPreset = viewModel::applyHomeLayoutPreset,
                                onOpenBudgetSettings = { navController.navigate(BudgetSettingsRoute) },
                                onOpenRecurringBills = { navController.navigate(RecurringBillsRoute) },
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetAmoledBlack = viewModel::setAmoledBlack,
                                onSetUseDynamicColor = viewModel::setUseDynamicColor,
                                onSetHarmonizeCategoryColors = viewModel::setHarmonizeCategoryColors,
                                onSetAccentPalette = viewModel::setAccentPalette,
                                onSetCustomPaletteColors = viewModel::setCustomPaletteColors,
                                onSetBalanceCardAnimation = viewModel::setBalanceCardAnimation,
                                onSetBalanceCardGradientPreset = viewModel::setBalanceCardGradientPreset,
                                onSetBalanceCardCustomGradient = viewModel::setBalanceCardCustomGradient,
                                onSetFontStyle = viewModel::setFontStyle,
                                onSetCurrency = viewModel::setCurrency,
                                onSetRemindersEnabled = viewModel::setRemindersEnabled,
                                onSetReminderFrequency = viewModel::setReminderFrequency,
                                onSetQuietHoursStart = viewModel::setQuietHoursStart,
                                onSetQuietHoursEnd = viewModel::setQuietHoursEnd,
                                onOpenCustomNotifications = { navController.navigate(CustomNotificationsRoute) },
                                onSendTestReminder = viewModel::sendTestReminderNow,
                                onSetBiometricLock = viewModel::setBiometricLockEnabled,
                                onExportBackup = viewModel::exportBackup,
                                onImportBackup = viewModel::importBackup,
                                onExportSqliteBackup = viewModel::exportSqliteBackup,
                                onImportSqliteBackup = viewModel::importSqliteBackup,
                                onOpenWhatsNew = onOpenWhatsNew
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
                if (!useNavigationRail && !imeVisible) {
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
                            FloatingToolbarDefaults.VibrantFloatingActionButton(
                                onClick = { viewModel.openQuickEntry() },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .size(56.dp)
                                    .testTag("quick_log_fab")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.fab_quick_log)
                                )
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 12.dp, start = 12.dp, end = 12.dp)
                    )
                }
            }
        }
    }
}
