package com.rootlocalghost.finflow.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rootlocalghost.finflow.domain.model.AccentPalette
import com.rootlocalghost.finflow.domain.model.AppFontStyle
import com.rootlocalghost.finflow.domain.model.BackupPreferencesDto
import com.rootlocalghost.finflow.domain.model.BalanceCardAnimation
import com.rootlocalghost.finflow.domain.model.BalanceCardGradientPreset
import com.rootlocalghost.finflow.domain.model.CustomNotificationConfig
import com.rootlocalghost.finflow.domain.model.DefaultGeminiModels
import com.rootlocalghost.finflow.domain.model.GeminiModelOption
import com.rootlocalghost.finflow.domain.model.GeminiModelTier
import com.rootlocalghost.finflow.domain.model.HomeSection
import com.rootlocalghost.finflow.domain.model.NavTabId
import com.rootlocalghost.finflow.domain.model.PaletteStyle
import com.rootlocalghost.finflow.domain.model.SavingsGoal
import com.rootlocalghost.finflow.domain.model.ThemeMode
import com.rootlocalghost.finflow.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private val Context.finFlowDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "finflow_user_preferences"
)

class PreferencesDataStore(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AMOLED_BLACK = booleanPreferencesKey("amoled_black")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val PALETTE_STYLE = stringPreferencesKey("palette_style")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val USE_CUSTOM_PALETTE = booleanPreferencesKey("use_custom_palette")
        val CUSTOM_PRIMARY_HEX = longPreferencesKey("custom_primary_hex")
        val CUSTOM_SECONDARY_HEX = longPreferencesKey("custom_secondary_hex")
        val CUSTOM_TERTIARY_HEX = longPreferencesKey("custom_tertiary_hex")
        val HARMONIZE_CATEGORY_COLORS = booleanPreferencesKey("harmonize_category_colors")
        val GEMINI_MODEL_TIER = stringPreferencesKey("gemini_model_tier")
        val SELECTED_GEMINI_MODEL_ID = stringPreferencesKey("selected_gemini_model_id")
        val CACHED_GEMINI_MODELS = stringPreferencesKey("cached_gemini_models")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val FONT_WEIGHT_OFFSET = intPreferencesKey("font_weight_offset")
        val UNLOCK_HIGH_REFRESH_RATE = booleanPreferencesKey("unlock_high_refresh_rate")
        val AI_AUTO_EXECUTE_TOOLS = booleanPreferencesKey("ai_auto_execute_tools")
        val AI_EXPLICIT_CACHING_ENABLED = booleanPreferencesKey("ai_explicit_caching_enabled")
        val AI_SHOW_TOKEN_USAGE_BADGE = booleanPreferencesKey("ai_show_token_usage_badge")
        val AI_LOCAL_FAST_PATH_ENABLED = booleanPreferencesKey("ai_local_fast_path_enabled")
        val AI_PROACTIVE_PROMPTS_ENABLED = booleanPreferencesKey("ai_proactive_prompts_enabled")
        val VOICE_AUTO_SEND = booleanPreferencesKey("voice_auto_send")
        val SHOW_FLOATING_GEMINI_PILL = booleanPreferencesKey("show_floating_gemini_pill")
        val FLOATING_GEMINI_PILL_TRANSPARENT = booleanPreferencesKey("floating_gemini_pill_transparent")
        val CONFIRM_BEFORE_DELETE = booleanPreferencesKey("confirm_before_delete")
        val NAV_TAB_ORDER = stringPreferencesKey("nav_tab_order")
        val HIDDEN_NAV_TABS = stringSetPreferencesKey("hidden_nav_tabs")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val BIOMETRIC_LOCK_ENABLED = booleanPreferencesKey("biometric_lock_enabled")
        val MONTHLY_BUDGETS_ENABLED = booleanPreferencesKey("monthly_budgets_enabled")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_FREQUENCY_PER_DAY = intPreferencesKey("reminder_frequency_per_day")
        val QUIET_START_HOUR = intPreferencesKey("quiet_start_hour")
        val QUIET_START_MINUTE = intPreferencesKey("quiet_start_minute")
        val QUIET_END_HOUR = intPreferencesKey("quiet_end_hour")
        val QUIET_END_MINUTE = intPreferencesKey("quiet_end_minute")
        val CUSTOM_NOTIFICATION_CONFIG = stringPreferencesKey("custom_notification_config")
        val ALERTED_BUDGET_MILESTONES = stringSetPreferencesKey("alerted_budget_milestones")
        val LAST_SEEN_VERSION_CODE = intPreferencesKey("last_seen_version_code")
        val SAVINGS_GOALS = stringPreferencesKey("savings_goals")
        val BALANCE_CARD_ANIMATION = stringPreferencesKey("balance_card_animation")
        val BALANCE_CARD_GRADIENT_PRESET = stringPreferencesKey("balance_card_gradient_preset")
        val BALANCE_CARD_COLOR1_HEX = longPreferencesKey("balance_card_color1_hex")
        val BALANCE_CARD_COLOR2_HEX = longPreferencesKey("balance_card_color2_hex")
        val BALANCE_CARD_COLOR3_HEX = longPreferencesKey("balance_card_color3_hex")
        val BALANCE_CARD_USE_THREE_STOPS = booleanPreferencesKey("balance_card_use_three_stops")
        val BALANCE_CARD_ANGLE_DEG = floatPreferencesKey("balance_card_angle_deg")
        val HOME_SHOW_BALANCE_CARD = booleanPreferencesKey("home_show_balance_card")
        val HOME_SHOW_MONEY_STUDIO = booleanPreferencesKey("home_show_money_studio")
        val HOME_SHOW_PINNED_STUDIO = booleanPreferencesKey("home_show_pinned_studio")
        val HOME_SHOW_QUICK_ACTIONS = booleanPreferencesKey("home_show_quick_actions")
        val HOME_SHOW_QUICK_METRICS = booleanPreferencesKey("home_show_quick_metrics")
        val HOME_SHOW_SAFE_TO_SPEND = booleanPreferencesKey("home_show_safe_to_spend")
        val HOME_SHOW_SAVINGS_GOALS = booleanPreferencesKey("home_show_savings_goals")
        val HOME_SHOW_SMART_ADVISORY = booleanPreferencesKey("home_show_smart_advisory")
        val HOME_SHOW_RECURRING_BILLS = booleanPreferencesKey("home_show_recurring_bills")
        val HOME_SHOW_DEBTS_SUMMARY = booleanPreferencesKey("home_show_debts_summary")
        val HOME_SHOW_SPENDING_CHART = booleanPreferencesKey("home_show_spending_chart")
        val HOME_SHOW_CASH_FLOW_TREND = booleanPreferencesKey("home_show_cash_flow_trend")
        val HOME_SHOW_RECENT_ACTIVITY = booleanPreferencesKey("home_show_recent_activity")
        val HOME_SECTION_ORDER = stringPreferencesKey("home_section_order")
    }

    private fun parseFontStyle(raw: String?): AppFontStyle = when (raw) {
        "DEFAULT_SANS", "EDITORIAL_SERIF", "SPACE_GROTESK", "ROUNDED_EXPRESSIVE", null ->
            AppFontStyle.GOOGLE_SANS_FLEX
        else -> runCatching { AppFontStyle.valueOf(raw) }.getOrDefault(AppFontStyle.GOOGLE_SANS_FLEX)
    }

    private fun parseNavTabOrder(raw: String?): List<NavTabId> {
        val parsed = raw?.split(",")
            ?.mapNotNull { token -> runCatching { NavTabId.valueOf(token.trim()) }.getOrNull() }
            ?.distinct()
            .orEmpty()
        val missing = NavTabId.entries.filterNot { it in parsed }
        return parsed + missing
    }

    private fun parseHomeSectionOrder(raw: String?): List<HomeSection> {
        val parsed = raw?.split(",")
            ?.mapNotNull { token -> runCatching { HomeSection.valueOf(token.trim()) }.getOrNull() }
            ?.distinct()
            ?.toMutableList()
            ?: return HomeSection.entries
        if (HomeSection.PINNED_STUDIO !in parsed) {
            val studioIdx = parsed.indexOf(HomeSection.MONEY_STUDIO)
            if (studioIdx >= 0) {
                parsed.add(studioIdx + 1, HomeSection.PINNED_STUDIO)
            } else {
                val heroIdx = parsed.indexOf(HomeSection.BALANCE_CARD)
                parsed.add((heroIdx + 1).coerceAtLeast(0), HomeSection.PINNED_STUDIO)
            }
        }
        val missing = HomeSection.entries.filterNot { it in parsed }
        return parsed + missing
    }

    val preferencesFlow: Flow<UserPreferences> = context.finFlowDataStore.data.map { prefs ->
        val notifConfig = prefs[Keys.CUSTOM_NOTIFICATION_CONFIG]
            ?.let { raw ->
                runCatching {
                    json.decodeFromString(CustomNotificationConfig.serializer(), raw)
                }.getOrNull()
            } ?: CustomNotificationConfig()

        val cachedModels = prefs[Keys.CACHED_GEMINI_MODELS]
            ?.let { raw ->
                runCatching {
                    json.decodeFromString(ListSerializer(GeminiModelOption.serializer()), raw)
                }.getOrNull()
            }?.takeIf { it.isNotEmpty() } ?: DefaultGeminiModels

        val savingsGoals = prefs[Keys.SAVINGS_GOALS]
            ?.let { raw ->
                runCatching {
                    json.decodeFromString(ListSerializer(SavingsGoal.serializer()), raw)
                }.getOrNull()
            } ?: emptyList()

        val legacyTier = prefs[Keys.GEMINI_MODEL_TIER]
            ?.let { runCatching { GeminiModelTier.valueOf(it) }.getOrNull() }
            ?: GeminiModelTier.FLASH

        val selectedModelId = prefs[Keys.SELECTED_GEMINI_MODEL_ID]
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: legacyTier.modelId

        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            amoledBlack = prefs[Keys.AMOLED_BLACK] ?: false,
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            paletteStyle = prefs[Keys.PALETTE_STYLE]
                ?.let { runCatching { PaletteStyle.valueOf(it) }.getOrNull() }
                ?: PaletteStyle.TONAL_SPOT,
            accentPalette = prefs[Keys.ACCENT_PALETTE]
                ?.let { runCatching { AccentPalette.valueOf(it) }.getOrNull() }
                ?: AccentPalette.SIGNATURE_LIME,
            useCustomPalette = prefs[Keys.USE_CUSTOM_PALETTE] ?: false,
            customPrimaryHex = prefs[Keys.CUSTOM_PRIMARY_HEX] ?: 0xFFB8F229,
            customSecondaryHex = prefs[Keys.CUSTOM_SECONDARY_HEX] ?: 0xFF3B6300,
            customTertiaryHex = prefs[Keys.CUSTOM_TERTIARY_HEX] ?: 0xFF1E7E34,
            harmonizeCategoryColors = prefs[Keys.HARMONIZE_CATEGORY_COLORS] ?: true,
            geminiModelTier = legacyTier,
            selectedGeminiModelId = selectedModelId,
            cachedGeminiModels = cachedModels,
            fontStyle = parseFontStyle(prefs[Keys.FONT_STYLE]),
            fontWeightOffset = (prefs[Keys.FONT_WEIGHT_OFFSET] ?: 0).coerceIn(-200, 200),
            unlockHighRefreshRate = prefs[Keys.UNLOCK_HIGH_REFRESH_RATE] ?: true,
            aiAutoExecuteTools = prefs[Keys.AI_AUTO_EXECUTE_TOOLS] ?: false,
            aiExplicitCachingEnabled = prefs[Keys.AI_EXPLICIT_CACHING_ENABLED] ?: false,
            aiShowTokenUsageBadge = prefs[Keys.AI_SHOW_TOKEN_USAGE_BADGE] ?: true,
            aiLocalFastPathEnabled = prefs[Keys.AI_LOCAL_FAST_PATH_ENABLED] ?: true,
            aiProactivePromptsEnabled = prefs[Keys.AI_PROACTIVE_PROMPTS_ENABLED] ?: true,
            voiceAutoSend = prefs[Keys.VOICE_AUTO_SEND] ?: false,
            showFloatingGeminiPill = prefs[Keys.SHOW_FLOATING_GEMINI_PILL] ?: true,
            floatingGeminiPillTransparent = prefs[Keys.FLOATING_GEMINI_PILL_TRANSPARENT] ?: true,
            confirmBeforeDelete = prefs[Keys.CONFIRM_BEFORE_DELETE] ?: true,
            navTabOrder = parseNavTabOrder(prefs[Keys.NAV_TAB_ORDER]),
            hiddenNavTabs = prefs[Keys.HIDDEN_NAV_TABS]
                ?.mapNotNull { runCatching { NavTabId.valueOf(it) }.getOrNull() }
                ?.toSet()
                ?: emptySet(),
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "৳",
            currencyCode = prefs[Keys.CURRENCY_CODE] ?: "BDT",
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK_ENABLED] ?: false,
            monthlyBudgetsEnabled = prefs[Keys.MONTHLY_BUDGETS_ENABLED] ?: true,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            reminderFrequencyPerDay = (prefs[Keys.REMINDER_FREQUENCY_PER_DAY] ?: 3).coerceIn(1, 6),
            quietHoursStartHour = (prefs[Keys.QUIET_START_HOUR] ?: 23).coerceIn(0, 23),
            quietHoursStartMinute = (prefs[Keys.QUIET_START_MINUTE] ?: 0).coerceIn(0, 59),
            quietHoursEndHour = (prefs[Keys.QUIET_END_HOUR] ?: 8).coerceIn(0, 23),
            quietHoursEndMinute = (prefs[Keys.QUIET_END_MINUTE] ?: 0).coerceIn(0, 59),
            customNotificationConfig = notifConfig,
            alertedBudgetMilestones = prefs[Keys.ALERTED_BUDGET_MILESTONES] ?: emptySet(),
            lastSeenVersionCode = prefs[Keys.LAST_SEEN_VERSION_CODE] ?: 0,
            balanceCardAnimation = prefs[Keys.BALANCE_CARD_ANIMATION]
                ?.let { runCatching { BalanceCardAnimation.valueOf(it) }.getOrNull() }
                ?: BalanceCardAnimation.COOKIE_9,
            balanceCardGradientPreset = prefs[Keys.BALANCE_CARD_GRADIENT_PRESET]
                ?.let { runCatching { BalanceCardGradientPreset.valueOf(it) }.getOrNull() }
                ?: BalanceCardGradientPreset.THEME_PRIMARY,
            balanceCardColor1Hex = prefs[Keys.BALANCE_CARD_COLOR1_HEX] ?: 0xFF0B6E4F,
            balanceCardColor2Hex = prefs[Keys.BALANCE_CARD_COLOR2_HEX] ?: 0xFF0B5D8E,
            balanceCardColor3Hex = prefs[Keys.BALANCE_CARD_COLOR3_HEX] ?: 0xFF6B3FA0,
            balanceCardUseThreeStops = prefs[Keys.BALANCE_CARD_USE_THREE_STOPS] ?: false,
            balanceCardAngleDeg = (prefs[Keys.BALANCE_CARD_ANGLE_DEG] ?: 135f).coerceIn(0f, 360f),
            homeShowBalanceCard = prefs[Keys.HOME_SHOW_BALANCE_CARD] ?: true,
            homeShowMoneyStudio = prefs[Keys.HOME_SHOW_MONEY_STUDIO] ?: true,
            homeShowPinnedStudio = prefs[Keys.HOME_SHOW_PINNED_STUDIO] ?: true,
            homeShowQuickActions = prefs[Keys.HOME_SHOW_QUICK_ACTIONS] ?: true,
            homeShowQuickMetrics = prefs[Keys.HOME_SHOW_QUICK_METRICS] ?: true,
            homeShowSafeToSpend = prefs[Keys.HOME_SHOW_SAFE_TO_SPEND] ?: true,
            homeShowSavingsGoals = prefs[Keys.HOME_SHOW_SAVINGS_GOALS] ?: true,
            homeShowSmartAdvisory = prefs[Keys.HOME_SHOW_SMART_ADVISORY] ?: false,
            homeShowRecurringBills = prefs[Keys.HOME_SHOW_RECURRING_BILLS] ?: true,
            homeShowDebtsSummary = prefs[Keys.HOME_SHOW_DEBTS_SUMMARY] ?: true,
            homeShowSpendingChart = prefs[Keys.HOME_SHOW_SPENDING_CHART] ?: true,
            homeShowCashFlowTrend = prefs[Keys.HOME_SHOW_CASH_FLOW_TREND] ?: true,
            homeShowRecentActivity = prefs[Keys.HOME_SHOW_RECENT_ACTIVITY] ?: true,
            homeSectionOrder = parseHomeSectionOrder(prefs[Keys.HOME_SECTION_ORDER]),
            savingsGoals = savingsGoals
        )
    }

    suspend fun getPreferencesOnce(): UserPreferences = preferencesFlow.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.finFlowDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAmoledBlack(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.AMOLED_BLACK] = enabled }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setPaletteStyle(style: PaletteStyle) {
        context.finFlowDataStore.edit { it[Keys.PALETTE_STYLE] = style.name }
    }

    suspend fun setAccentPalette(palette: AccentPalette) {
        context.finFlowDataStore.edit {
            it[Keys.ACCENT_PALETTE] = palette.name
            it[Keys.USE_CUSTOM_PALETTE] = false
        }
    }

    suspend fun setCustomPaletteColors(
        useCustom: Boolean,
        primaryHex: Long,
        secondaryHex: Long,
        tertiaryHex: Long
    ) {
        context.finFlowDataStore.edit {
            it[Keys.USE_CUSTOM_PALETTE] = useCustom
            it[Keys.CUSTOM_PRIMARY_HEX] = primaryHex
            it[Keys.CUSTOM_SECONDARY_HEX] = secondaryHex
            it[Keys.CUSTOM_TERTIARY_HEX] = tertiaryHex
            if (useCustom) {
                it[Keys.USE_DYNAMIC_COLOR] = false
            }
        }
    }

    suspend fun setHarmonizeCategoryColors(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.HARMONIZE_CATEGORY_COLORS] = enabled }
    }

    suspend fun setGeminiModelTier(tier: GeminiModelTier) {
        context.finFlowDataStore.edit {
            it[Keys.GEMINI_MODEL_TIER] = tier.name
            it[Keys.SELECTED_GEMINI_MODEL_ID] = tier.modelId
        }
    }

    suspend fun setSelectedGeminiModelId(modelId: String) {
        val clean = modelId.trim().ifEmpty { GeminiModelTier.FLASH.modelId }
        context.finFlowDataStore.edit {
            it[Keys.SELECTED_GEMINI_MODEL_ID] = clean
            if (clean.contains("pro", ignoreCase = true)) {
                it[Keys.GEMINI_MODEL_TIER] = GeminiModelTier.PRO.name
            } else {
                it[Keys.GEMINI_MODEL_TIER] = GeminiModelTier.FLASH.name
            }
        }
    }

    suspend fun setCachedGeminiModels(models: List<GeminiModelOption>) {
        if (models.isEmpty()) return
        val encoded = json.encodeToString(ListSerializer(GeminiModelOption.serializer()), models)
        context.finFlowDataStore.edit {
            it[Keys.CACHED_GEMINI_MODELS] = encoded
        }
    }

    suspend fun markBudgetMilestoneAlerted(milestoneKey: String) {
        context.finFlowDataStore.edit { prefs ->
            val current = prefs[Keys.ALERTED_BUDGET_MILESTONES] ?: emptySet()
            prefs[Keys.ALERTED_BUDGET_MILESTONES] = (current + milestoneKey)
        }
    }

    suspend fun clearBudgetMilestonesForMonth(yearMonth: String) {
        context.finFlowDataStore.edit { prefs ->
            val current = prefs[Keys.ALERTED_BUDGET_MILESTONES] ?: emptySet()
            prefs[Keys.ALERTED_BUDGET_MILESTONES] = current.filterNot { it.startsWith("$yearMonth:") }.toSet()
        }
    }

    suspend fun clearBudgetMilestonesForCategory(yearMonth: String, categoryId: Long) {
        val prefix = "$yearMonth:$categoryId:"
        context.finFlowDataStore.edit { prefs ->
            val current = prefs[Keys.ALERTED_BUDGET_MILESTONES] ?: emptySet()
            prefs[Keys.ALERTED_BUDGET_MILESTONES] = current.filterNot { it.startsWith(prefix) }.toSet()
        }
    }

    suspend fun setLastSeenVersionCode(versionCode: Int) {
        context.finFlowDataStore.edit { it[Keys.LAST_SEEN_VERSION_CODE] = versionCode }
    }

    suspend fun setBalanceCardAnimation(animation: BalanceCardAnimation) {
        context.finFlowDataStore.edit { it[Keys.BALANCE_CARD_ANIMATION] = animation.name }
    }

    suspend fun setBalanceCardGradientPreset(preset: BalanceCardGradientPreset) {
        context.finFlowDataStore.edit {
            it[Keys.BALANCE_CARD_GRADIENT_PRESET] = preset.name
            if (preset != BalanceCardGradientPreset.CUSTOM) {
                it[Keys.BALANCE_CARD_COLOR1_HEX] = preset.color1Hex
                it[Keys.BALANCE_CARD_COLOR2_HEX] = preset.color2Hex
                it[Keys.BALANCE_CARD_COLOR3_HEX] = preset.color3Hex
                it[Keys.BALANCE_CARD_USE_THREE_STOPS] = preset.useThreeStops
                it[Keys.BALANCE_CARD_ANGLE_DEG] = preset.angleDeg
            }
        }
    }

    suspend fun setBalanceCardCustomGradient(
        color1Hex: Long,
        color2Hex: Long,
        color3Hex: Long,
        useThreeStops: Boolean,
        angleDeg: Float
    ) {
        context.finFlowDataStore.edit {
            it[Keys.BALANCE_CARD_GRADIENT_PRESET] = BalanceCardGradientPreset.CUSTOM.name
            it[Keys.BALANCE_CARD_COLOR1_HEX] = color1Hex
            it[Keys.BALANCE_CARD_COLOR2_HEX] = color2Hex
            it[Keys.BALANCE_CARD_COLOR3_HEX] = color3Hex
            it[Keys.BALANCE_CARD_USE_THREE_STOPS] = useThreeStops
            it[Keys.BALANCE_CARD_ANGLE_DEG] = angleDeg.coerceIn(0f, 360f)
        }
    }

    suspend fun setHomeSectionVisible(section: HomeSection, visible: Boolean) {
        context.finFlowDataStore.edit {
            when (section) {
                HomeSection.BALANCE_CARD -> it[Keys.HOME_SHOW_BALANCE_CARD] = visible
                HomeSection.MONEY_STUDIO -> it[Keys.HOME_SHOW_MONEY_STUDIO] = visible
                HomeSection.PINNED_STUDIO -> it[Keys.HOME_SHOW_PINNED_STUDIO] = visible
                HomeSection.QUICK_ACTIONS -> it[Keys.HOME_SHOW_QUICK_ACTIONS] = visible
                HomeSection.QUICK_METRICS -> it[Keys.HOME_SHOW_QUICK_METRICS] = visible
                HomeSection.SAFE_TO_SPEND -> it[Keys.HOME_SHOW_SAFE_TO_SPEND] = visible
                HomeSection.SAVINGS_GOALS -> it[Keys.HOME_SHOW_SAVINGS_GOALS] = visible
                HomeSection.SMART_ADVISORY -> it[Keys.HOME_SHOW_SMART_ADVISORY] = visible
                HomeSection.MONTHLY_BUDGETS -> it[Keys.MONTHLY_BUDGETS_ENABLED] = visible
                HomeSection.RECURRING_BILLS -> it[Keys.HOME_SHOW_RECURRING_BILLS] = visible
                HomeSection.DEBTS_SUMMARY -> it[Keys.HOME_SHOW_DEBTS_SUMMARY] = visible
                HomeSection.SPENDING_CHART -> it[Keys.HOME_SHOW_SPENDING_CHART] = visible
                HomeSection.CASH_FLOW_TREND -> it[Keys.HOME_SHOW_CASH_FLOW_TREND] = visible
                HomeSection.RECENT_ACTIVITY -> it[Keys.HOME_SHOW_RECENT_ACTIVITY] = visible
            }
        }
    }

    suspend fun setConfirmBeforeDelete(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.CONFIRM_BEFORE_DELETE] = enabled }
    }

    suspend fun applyHomeLayoutPreset(minimal: Boolean) {
        context.finFlowDataStore.edit {
            it[Keys.HOME_SHOW_BALANCE_CARD] = true
            it[Keys.HOME_SHOW_MONEY_STUDIO] = !minimal
            it[Keys.HOME_SHOW_PINNED_STUDIO] = true
            it[Keys.HOME_SHOW_QUICK_ACTIONS] = true
            it[Keys.HOME_SHOW_QUICK_METRICS] = true
            it[Keys.HOME_SHOW_SAFE_TO_SPEND] = !minimal
            it[Keys.HOME_SHOW_SAVINGS_GOALS] = !minimal
            it[Keys.HOME_SHOW_RECENT_ACTIVITY] = true
            if (minimal) {
                it[Keys.HOME_SHOW_SMART_ADVISORY] = false
                it[Keys.MONTHLY_BUDGETS_ENABLED] = false
                it[Keys.HOME_SHOW_RECURRING_BILLS] = false
                it[Keys.HOME_SHOW_DEBTS_SUMMARY] = false
                it[Keys.HOME_SHOW_SPENDING_CHART] = true
                it[Keys.HOME_SHOW_CASH_FLOW_TREND] = false
            } else {
                it[Keys.HOME_SHOW_SMART_ADVISORY] = true
                it[Keys.MONTHLY_BUDGETS_ENABLED] = true
                it[Keys.HOME_SHOW_RECURRING_BILLS] = true
                it[Keys.HOME_SHOW_DEBTS_SUMMARY] = true
                it[Keys.HOME_SHOW_SPENDING_CHART] = true
                it[Keys.HOME_SHOW_CASH_FLOW_TREND] = true
            }
        }
    }

    suspend fun setFontStyle(style: AppFontStyle) {
        context.finFlowDataStore.edit { it[Keys.FONT_STYLE] = style.name }
    }

    suspend fun setFontWeightOffset(offset: Int) {
        context.finFlowDataStore.edit { it[Keys.FONT_WEIGHT_OFFSET] = offset.coerceIn(-200, 200) }
    }

    suspend fun setUnlockHighRefreshRate(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.UNLOCK_HIGH_REFRESH_RATE] = enabled }
    }

    suspend fun setAiAutoExecuteTools(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.AI_AUTO_EXECUTE_TOOLS] = enabled }
    }

    suspend fun setAiExplicitCachingEnabled(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.AI_EXPLICIT_CACHING_ENABLED] = enabled }
    }

    suspend fun setAiShowTokenUsageBadge(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.AI_SHOW_TOKEN_USAGE_BADGE] = enabled }
    }

    suspend fun setAiLocalFastPathEnabled(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.AI_LOCAL_FAST_PATH_ENABLED] = enabled }
    }

    suspend fun setAiProactivePromptsEnabled(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.AI_PROACTIVE_PROMPTS_ENABLED] = enabled }
    }

    suspend fun setHomeShowMoneyStudio(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.HOME_SHOW_MONEY_STUDIO] = enabled }
    }

    suspend fun setVoiceAutoSend(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.VOICE_AUTO_SEND] = enabled }
    }

    suspend fun setShowFloatingGeminiPill(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.SHOW_FLOATING_GEMINI_PILL] = enabled }
    }

    suspend fun setFloatingGeminiPillTransparent(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.FLOATING_GEMINI_PILL_TRANSPARENT] = enabled }
    }

    suspend fun setNavTabOrder(order: List<NavTabId>) {
        val clean = (order + NavTabId.entries).distinct()
        context.finFlowDataStore.edit {
            it[Keys.NAV_TAB_ORDER] = clean.joinToString(",") { tab -> tab.name }
        }
    }

    suspend fun setNavTabVisible(tab: NavTabId, visible: Boolean) {
        if (tab == NavTabId.DASHBOARD && !visible) return // Keep Home always reachable
        context.finFlowDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_NAV_TABS]
                ?.mapNotNull { runCatching { NavTabId.valueOf(it) }.getOrNull() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (visible) current.remove(tab) else current.add(tab)
            prefs[Keys.HIDDEN_NAV_TABS] = current.map { it.name }.toSet()
        }
    }

    suspend fun setCurrency(symbol: String, code: String) {
        val cleanSymbol = symbol.trim().ifEmpty { "৳" }.take(4)
        val cleanCode = code.trim().ifEmpty { "BDT" }.take(6).uppercase()
        context.finFlowDataStore.edit {
            it[Keys.CURRENCY_SYMBOL] = cleanSymbol
            it[Keys.CURRENCY_CODE] = cleanCode
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.finFlowDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.BIOMETRIC_LOCK_ENABLED] = enabled }
    }

    suspend fun setMonthlyBudgetsEnabled(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.MONTHLY_BUDGETS_ENABLED] = enabled }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.finFlowDataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setReminderFrequency(timesPerDay: Int) {
        context.finFlowDataStore.edit {
            it[Keys.REMINDER_FREQUENCY_PER_DAY] = timesPerDay.coerceIn(1, 6)
        }
    }

    suspend fun setQuietHoursStart(hour: Int, minute: Int) {
        context.finFlowDataStore.edit {
            it[Keys.QUIET_START_HOUR] = hour.coerceIn(0, 23)
            it[Keys.QUIET_START_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setQuietHoursEnd(hour: Int, minute: Int) {
        context.finFlowDataStore.edit {
            it[Keys.QUIET_END_HOUR] = hour.coerceIn(0, 23)
            it[Keys.QUIET_END_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setCustomNotificationConfig(config: CustomNotificationConfig) {
        val encoded = json.encodeToString(CustomNotificationConfig.serializer(), config)
        context.finFlowDataStore.edit {
            it[Keys.CUSTOM_NOTIFICATION_CONFIG] = encoded
        }
    }

    suspend fun setSavingsGoals(goals: List<SavingsGoal>) {
        val encoded = json.encodeToString(ListSerializer(SavingsGoal.serializer()), goals)
        context.finFlowDataStore.edit {
            it[Keys.SAVINGS_GOALS] = encoded
        }
    }

    suspend fun setHomeSectionOrder(order: List<HomeSection>) {
        val normalized = (order.distinct() + HomeSection.entries.filterNot { it in order })
        context.finFlowDataStore.edit {
            it[Keys.HOME_SECTION_ORDER] = normalized.joinToString(",") { section -> section.name }
        }
    }

    suspend fun restoreFromBackup(dto: BackupPreferencesDto) {
        context.finFlowDataStore.edit {
            it[Keys.THEME_MODE] = dto.themeMode.name
            it[Keys.AMOLED_BLACK] = dto.amoledBlack
            it[Keys.USE_DYNAMIC_COLOR] = dto.useDynamicColor
            it[Keys.PALETTE_STYLE] = dto.paletteStyle.name
            it[Keys.ACCENT_PALETTE] = dto.accentPalette.name
            it[Keys.USE_CUSTOM_PALETTE] = dto.useCustomPalette
            it[Keys.CUSTOM_PRIMARY_HEX] = dto.customPrimaryHex
            it[Keys.CUSTOM_SECONDARY_HEX] = dto.customSecondaryHex
            it[Keys.CUSTOM_TERTIARY_HEX] = dto.customTertiaryHex
            it[Keys.HARMONIZE_CATEGORY_COLORS] = dto.harmonizeCategoryColors
            it[Keys.GEMINI_MODEL_TIER] = dto.geminiModelTier.name
            it[Keys.SELECTED_GEMINI_MODEL_ID] = dto.selectedGeminiModelId
            it[Keys.FONT_STYLE] = dto.fontStyle.name
            it[Keys.FONT_WEIGHT_OFFSET] = dto.fontWeightOffset.coerceIn(-200, 200)
            it[Keys.UNLOCK_HIGH_REFRESH_RATE] = dto.unlockHighRefreshRate
            it[Keys.CURRENCY_SYMBOL] = dto.currencySymbol
            it[Keys.CURRENCY_CODE] = dto.currencyCode
            it[Keys.REMINDERS_ENABLED] = dto.remindersEnabled
            it[Keys.REMINDER_FREQUENCY_PER_DAY] = dto.reminderFrequencyPerDay.coerceIn(1, 6)
            it[Keys.QUIET_START_HOUR] = dto.quietHoursStartHour.coerceIn(0, 23)
            it[Keys.QUIET_START_MINUTE] = dto.quietHoursStartMinute.coerceIn(0, 59)
            it[Keys.QUIET_END_HOUR] = dto.quietHoursEndHour.coerceIn(0, 23)
            it[Keys.QUIET_END_MINUTE] = dto.quietHoursEndMinute.coerceIn(0, 59)
            it[Keys.MONTHLY_BUDGETS_ENABLED] = dto.monthlyBudgetsEnabled
            it[Keys.BALANCE_CARD_ANIMATION] = dto.balanceCardAnimation.name
            it[Keys.BALANCE_CARD_GRADIENT_PRESET] = dto.balanceCardGradientPreset.name
            it[Keys.BALANCE_CARD_COLOR1_HEX] = dto.balanceCardColor1Hex
            it[Keys.BALANCE_CARD_COLOR2_HEX] = dto.balanceCardColor2Hex
            it[Keys.BALANCE_CARD_COLOR3_HEX] = dto.balanceCardColor3Hex
            it[Keys.BALANCE_CARD_USE_THREE_STOPS] = dto.balanceCardUseThreeStops
            it[Keys.BALANCE_CARD_ANGLE_DEG] = dto.balanceCardAngleDeg
            it[Keys.HOME_SHOW_BALANCE_CARD] = dto.homeShowBalanceCard
            it[Keys.HOME_SHOW_MONEY_STUDIO] = dto.homeShowMoneyStudio
            it[Keys.HOME_SHOW_PINNED_STUDIO] = dto.homeShowPinnedStudio
            it[Keys.HOME_SHOW_QUICK_ACTIONS] = dto.homeShowQuickActions
            it[Keys.HOME_SHOW_QUICK_METRICS] = dto.homeShowQuickMetrics
            it[Keys.HOME_SHOW_SAFE_TO_SPEND] = dto.homeShowSafeToSpend
            it[Keys.HOME_SHOW_SAVINGS_GOALS] = dto.homeShowSavingsGoals
            it[Keys.HOME_SHOW_SMART_ADVISORY] = dto.homeShowSmartAdvisory
            it[Keys.HOME_SHOW_RECURRING_BILLS] = dto.homeShowRecurringBills
            it[Keys.HOME_SHOW_DEBTS_SUMMARY] = dto.homeShowDebtsSummary
            it[Keys.HOME_SHOW_SPENDING_CHART] = dto.homeShowSpendingChart
            it[Keys.HOME_SHOW_CASH_FLOW_TREND] = dto.homeShowCashFlowTrend
            it[Keys.HOME_SHOW_RECENT_ACTIVITY] = dto.homeShowRecentActivity
            val normalizedHomeOrder = dto.homeSectionOrder
                .mapNotNull { name -> runCatching { HomeSection.valueOf(name) }.getOrNull() }
                .distinct()
                .let { parsed -> parsed + HomeSection.entries.filterNot { it in parsed } }
            it[Keys.HOME_SECTION_ORDER] = normalizedHomeOrder.joinToString(",") { it.name }
            val normalizedNavOrder = dto.navTabOrder
                .mapNotNull { name -> runCatching { NavTabId.valueOf(name) }.getOrNull() }
                .distinct()
                .let { parsed -> parsed + NavTabId.entries.filterNot { it in parsed } }
            it[Keys.NAV_TAB_ORDER] = normalizedNavOrder.joinToString(",") { it.name }
            it[Keys.HIDDEN_NAV_TABS] = dto.hiddenNavTabs
                .mapNotNull { name -> runCatching { NavTabId.valueOf(name) }.getOrNull() }
                .filter { it != NavTabId.DASHBOARD }
                .map { it.name }
                .toSet()
            it[Keys.BIOMETRIC_LOCK_ENABLED] = dto.biometricLockEnabled
            it[Keys.ONBOARDING_COMPLETED] = dto.onboardingCompleted
            it[Keys.AI_AUTO_EXECUTE_TOOLS] = dto.aiAutoExecuteTools
            it[Keys.AI_EXPLICIT_CACHING_ENABLED] = dto.aiExplicitCachingEnabled
            it[Keys.AI_SHOW_TOKEN_USAGE_BADGE] = dto.aiShowTokenUsageBadge
            it[Keys.AI_LOCAL_FAST_PATH_ENABLED] = dto.aiLocalFastPathEnabled
            it[Keys.AI_PROACTIVE_PROMPTS_ENABLED] = dto.aiProactivePromptsEnabled
            it[Keys.VOICE_AUTO_SEND] = dto.voiceAutoSend
            it[Keys.SHOW_FLOATING_GEMINI_PILL] = dto.showFloatingGeminiPill
            it[Keys.FLOATING_GEMINI_PILL_TRANSPARENT] = dto.floatingGeminiPillTransparent
            it[Keys.CONFIRM_BEFORE_DELETE] = dto.confirmBeforeDelete
            it[Keys.LAST_SEEN_VERSION_CODE] = dto.lastSeenVersionCode
            it[Keys.SAVINGS_GOALS] = json.encodeToString(ListSerializer(SavingsGoal.serializer()), dto.savingsGoals)
            dto.customNotificationConfig?.let { cfg ->
                it[Keys.CUSTOM_NOTIFICATION_CONFIG] =
                    json.encodeToString(CustomNotificationConfig.serializer(), cfg)
            }
        }
    }
}
