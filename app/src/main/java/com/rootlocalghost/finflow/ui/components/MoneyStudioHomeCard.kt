package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.data.local.PersistedPinnedCard
import com.rootlocalghost.finflow.domain.model.ExpensePlanWithActuals
import com.rootlocalghost.finflow.domain.model.PlanVisualMode
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeDp
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.JetBrainsMonoFamily
import com.rootlocalghost.finflow.ui.theme.LocalFinanceColors
import java.io.File
import java.util.Locale

data class StudioTurnNote(
    val isUser: Boolean,
    val text: String,
    val badge: String? = null
)

data class MoneyStudioUiState(
    val activePlan: ExpensePlanWithActuals? = null,
    val selectedVisualMode: PlanVisualMode = PlanVisualMode.PIE,
    val proactivePromptText: String? = null,
    val isLoading: Boolean = false,
    val errorText: String? = null,
    val lastBadge: String? = null,
    val recentNotes: List<StudioTurnNote> = emptyList(),
    val pinnedPlanIds: Set<Long> = emptySet(),
    val pinnedCards: List<PersistedPinnedCard> = emptyList()
)

private val QuickStudioChips = listOf(
    "Plan my salary",
    "Next month income",
    "Move 1000 to savings",
    "What did I spend?"
)

/**
 * Generates chart colors dynamically from the active Material 3 color scheme
 * so charts always match Light, Dark, Black, Accent Palette, and Dynamic Colors.
 */
@Composable
private fun rememberThemeChartPalette(): List<Color> {
    val colors = MaterialTheme.colorScheme
    val finance = LocalFinanceColors.current
    return remember(colors, finance) {
        listOf(
            colors.primary,
            colors.tertiary,
            finance.savings,
            colors.secondary,
            finance.income,
            finance.warning,
            lerp(colors.primary, colors.tertiary, 0.5f),
            lerp(colors.secondary, finance.savings, 0.45f)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun MoneyStudioHomeCard(
    state: MoneyStudioUiState,
    currencySymbol: String,
    showTokenBadge: Boolean,
    onSendPrompt: (String) -> Unit,
    onSendAudioPrompt: (File, Int) -> Unit,
    onSelectVisualMode: (PlanVisualMode) -> Unit,
    onApplyPlan: (Long) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onTogglePinPlan: (Long) -> Unit,
    onPinNoteCard: (title: String, markdown: String) -> Unit,
    onDismissProactivePrompt: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme
    val planData = state.activePlan
    val hasAiResponse = (planData != null && planData.items.isNotEmpty()) ||
        state.recentNotes.any { !it.isUser }

    val audioRecorder = rememberAudioClipRecorder(
        onAudioCaptured = { file, seconds ->
            onSendAudioPrompt(file, seconds)
        }
    )

    val studioBrush = Brush.linearGradient(
        colors = listOf(
            lerp(colors.surfaceContainerHigh, colors.primaryContainer, 0.42f),
            colors.surfaceContainerLow,
            lerp(colors.surfaceContainerHigh, colors.tertiaryContainer, 0.32f)
        )
    )

    Surface(
        shape = RoundedCornerShape(CornerExtraLargeDp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = lerp(colors.outlineVariant, colors.primary, 0.28f)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(studioBrush)
        ) {
            // Subtle ambient studio glow distinct from the Hero Balance Card
            Canvas(
                modifier = Modifier
                    .matchParentSize()
            ) {
                drawCircle(
                    color = colors.primary.copy(alpha = 0.09f),
                    radius = size.minDimension * 0.45f,
                    center = Offset(size.width * 0.92f, size.height * 0.08f)
                )
                drawCircle(
                    color = colors.tertiary.copy(alpha = 0.08f),
                    radius = size.minDimension * 0.38f,
                    center = Offset(size.width * 0.06f, size.height * 0.92f)
                )
            }
            Column(
                modifier = Modifier.padding(FinFlowSpacing.cardPaddingLarge),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(ExpressiveBadgeScallop)
                        .background(colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Money Studio",
                        style = FinFlowEmphasizedType.titleMedium,
                        color = colors.onSurface
                    )
                    Text(
                        text = planData?.plan?.title ?: "Interactive plans, charts & replies",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showTokenBadge && !state.lastBadge.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer
                    ) {
                        Text(
                            text = state.lastBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.onPrimaryContainer,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Proactive allocation / check-in prompt banner
            if (!state.proactivePromptText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = state.proactivePromptText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onDismissProactivePrompt,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("Later", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Interactive visual plan canvas
            if (planData != null && planData.items.isNotEmpty()) {
                val isPinned = planData.plan.id in state.pinnedPlanIds
                // View mode selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val modes = listOf(
                        PlanVisualMode.PIE to Icons.Rounded.PieChart,
                        PlanVisualMode.BAR to Icons.Rounded.BarChart,
                        PlanVisualMode.TABLE to Icons.Rounded.TableChart,
                        PlanVisualMode.REPLY to Icons.Rounded.ChatBubbleOutline
                    )
                    modes.forEach { (mode, icon) ->
                        val selected = state.selectedVisualMode == mode
                        Surface(
                            shape = if (selected) CircleShape else RoundedCornerShape(12.dp),
                            color = if (selected) colors.primary else colors.surfaceContainerLow,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .clip(if (selected) CircleShape else RoundedCornerShape(12.dp))
                                .clickable { onSelectVisualMode(mode) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = mode.label,
                                    tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = state.selectedVisualMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "money_studio_visual_mode"
                ) { mode ->
                    when (mode) {
                        PlanVisualMode.PIE -> PlanPieChartView(planData, currencySymbol)
                        PlanVisualMode.BAR -> PlanBarChartView(planData, currencySymbol)
                        PlanVisualMode.TABLE -> PlanTableView(planData, currencySymbol)
                        PlanVisualMode.REPLY -> PlanNotesView(planData, state.recentNotes, onPinNoteCard)
                    }
                }

                // Plan action bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onApplyPlan(planData.plan.id) },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (planData.plan.isApplied) "Re-apply Plan" else "Apply to Budgets",
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = { onTogglePinPlan(planData.plan.id) }) {
                        Icon(
                            imageVector = if (isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (isPinned) "Unpin plan from Home" else "Pin plan to Home",
                            tint = if (isPinned) colors.primary else colors.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeletePlan(planData.plan.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = if (isPinned) {
                                "Clear from Studio (keeps pinned card)"
                            } else {
                                "Delete plan"
                            },
                            tint = if (isPinned) colors.onSurfaceVariant else colors.error
                        )
                    }
                }
            } else if (state.recentNotes.isNotEmpty()) {
                PlanNotesView(null, state.recentNotes, onPinNoteCard)
            }

            // Hide pre-added suggestion chips once an AI response or plan exists
            AnimatedVisibility(visible = !hasAiResponse && !state.isLoading) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickStudioChips.forEach { chip ->
                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceContainerLow,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(enabled = !state.isLoading) { onSendPrompt(chip) }
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Error display (AI or microphone)
            val combinedError = state.errorText ?: audioRecorder.errorMessage
            if (!combinedError.isNullOrBlank()) {
                Text(
                    text = combinedError,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error
                )
            }

            // Multi-turn inline reply bar with direct audio recording to Gemini
            if (audioRecorder.isRecording) {
                val mins = audioRecorder.recordedSeconds / 60
                val secs = audioRecorder.recordedSeconds % 60
                val timerText = String.format(Locale.US, "%d:%02d", mins, secs)
                Surface(
                    shape = CircleShape,
                    color = colors.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(colors.error)
                        )
                        Text(
                            text = "Recording audio · $timerText",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { audioRecorder.cancelRecording() },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel recording",
                                tint = colors.onErrorContainer
                            )
                        }
                        FilledIconButton(
                            onClick = { audioRecorder.stopAndSubmit() },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = colors.error,
                                contentColor = colors.onError
                            ),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "Send voice clip to AI",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = {
                            Text(
                                text = if (planData != null) {
                                    "Reply to adjust plan..."
                                } else {
                                    "Ask for a plan or log spending..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outlineVariant
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                val clean = draft.trim()
                                if (clean.isNotEmpty() && !state.isLoading) {
                                    onSendPrompt(clean)
                                    draft = ""
                                }
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    // Direct audio recording sent straight to Gemini AI
                    FilledIconButton(
                        onClick = { audioRecorder.startRecording() },
                        enabled = !state.isLoading,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Record voice prompt for AI"
                        )
                    }
                    FilledIconButton(
                        onClick = {
                            val clean = draft.trim()
                            if (clean.isNotEmpty() && !state.isLoading) {
                                onSendPrompt(clean)
                                draft = ""
                            }
                        },
                        enabled = !state.isLoading && draft.isNotBlank(),
                        modifier = Modifier.size(48.dp)
                    ) {
                        if (state.isLoading) {
                            LoadingIndicator(modifier = Modifier.size(22.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "Send to Money Studio"
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

/**
 * Renders pinned Money Studio artifacts (plans and markdown insights) directly on the Home UI
 * outside the Money Studio composer card, with Open in Studio, Modify, and Unpin actions.
 */
@Composable
fun PinnedStudioArtifactsSection(
    pinnedPlans: List<ExpensePlanWithActuals>,
    pinnedCards: List<PersistedPinnedCard>,
    currencySymbol: String,
    isLoading: Boolean,
    onUnpinPlan: (Long) -> Unit,
    onUnpinCard: (String) -> Unit,
    onReopenPlanInStudio: (Long) -> Unit = {},
    onReopenCardInStudio: (PersistedPinnedCard) -> Unit = {},
    onModifyPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (pinnedPlans.isEmpty() && pinnedCards.isEmpty()) return

    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        pinnedPlans.forEach { planData ->
            var showModify by remember(planData.plan.id) { mutableStateOf(false) }
            var modifyDraft by remember(planData.plan.id) { mutableStateOf("") }
            Surface(
                shape = RoundedCornerShape(CornerExtraLargeDp),
                color = colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(FinFlowSpacing.cardPaddingLarge),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = planData.plan.title,
                                style = FinFlowEmphasizedType.titleSmall,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Pinned Plan · ${planData.plan.yearMonth}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { showModify = !showModify }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Modify pinned plan",
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { onUnpinPlan(planData.plan.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Unpin plan",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    PlanPieChartView(planData, currencySymbol)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onReopenPlanInStudio(planData.plan.id) },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open in Studio", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }

                    if (showModify) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = modifyDraft,
                                onValueChange = { modifyDraft = it },
                                placeholder = { Text("Adjust this pinned plan...", style = MaterialTheme.typography.bodySmall) },
                                singleLine = true,
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            )
                            FilledIconButton(
                                onClick = {
                                    val clean = modifyDraft.trim()
                                    if (clean.isNotEmpty() && !isLoading) {
                                        onModifyPrompt("Modify pinned plan '${planData.plan.title}': $clean")
                                        modifyDraft = ""
                                        showModify = false
                                    }
                                },
                                enabled = modifyDraft.isNotBlank() && !isLoading
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Apply adjustment")
                            }
                        }
                    }
                }
            }
        }

        pinnedCards.forEach { card ->
            var showModify by remember(card.id) { mutableStateOf(false) }
            var modifyDraft by remember(card.id) { mutableStateOf("") }
            Surface(
                shape = RoundedCornerShape(CornerExtraLargeDp),
                color = colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(FinFlowSpacing.cardPaddingLarge),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = card.title,
                            style = FinFlowEmphasizedType.titleSmall,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showModify = !showModify }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Modify pinned card",
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { onUnpinCard(card.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Unpin card",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    ExpressiveMarkdownText(
                        markdown = card.markdown,
                        contentColor = colors.onSurface,
                        baseTextStyle = MaterialTheme.typography.bodySmall
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        FilledTonalButton(
                            onClick = { onReopenCardInStudio(card) },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open in Studio", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }

                    if (showModify) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = modifyDraft,
                                onValueChange = { modifyDraft = it },
                                placeholder = { Text("Ask AI to update this...", style = MaterialTheme.typography.bodySmall) },
                                singleLine = true,
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            )
                            FilledIconButton(
                                onClick = {
                                    val clean = modifyDraft.trim()
                                    if (clean.isNotEmpty() && !isLoading) {
                                        onModifyPrompt("Update '${card.title}': $clean")
                                        modifyDraft = ""
                                        showModify = false
                                    }
                                },
                                enabled = modifyDraft.isNotBlank() && !isLoading
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Update pinned card")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlanPieChartView(
    planData: ExpensePlanWithActuals,
    currencySymbol: String
) {
    val total = planData.totalPlanned.coerceAtLeast(1.0)
    val colors = MaterialTheme.colorScheme
    val palette = rememberThemeChartPalette()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(124.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(116.dp)) {
                val stroke = 20.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                var startAngle = -90f
                planData.items.forEachIndexed { idx, entry ->
                    val sliceColor = palette[idx % palette.size]
                    val sweep = ((entry.item.plannedAmount / total) * 360.0).toFloat()
                    drawArc(
                        color = sliceColor,
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TOTAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = Formatters.formatMoney(planData.totalPlanned, currencySymbol),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.onSurface,
                    maxLines = 1
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            planData.items.take(5).forEachIndexed { idx, entry ->
                val sliceColor = palette[idx % palette.size]
                val pct = ((entry.item.plannedAmount / total) * 100.0).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(sliceColor)
                    )
                    Text(
                        text = entry.item.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanBarChartView(
    planData: ExpensePlanWithActuals,
    currencySymbol: String
) {
    val colors = MaterialTheme.colorScheme
    val financeColors = LocalFinanceColors.current
    val palette = rememberThemeChartPalette()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        planData.items.forEachIndexed { idx, entry ->
            val progress = entry.progressFraction.coerceIn(0f, 1f)
            val barColor = when {
                entry.isOverBudget -> colors.error
                progress >= 0.8f -> financeColors.warning
                else -> palette[idx % palette.size]
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = entry.item.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${Formatters.formatMoney(entry.actualAmount, currencySymbol)} / ${Formatters.formatMoney(entry.item.plannedAmount, currencySymbol)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = if (entry.isOverBudget) colors.error else colors.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceContainerHigh)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = progress.coerceAtLeast(if (entry.actualAmount > 0.0) 0.04f else 0f))
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(barColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanTableView(
    planData: ExpensePlanWithActuals,
    currencySymbol: String
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceContainerLow)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text("ITEM", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(1.4f))
            Text("PLAN", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = colors.onSurfaceVariant, modifier = Modifier.weight(0.9f))
            Text("ACTUAL", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = colors.onSurfaceVariant, modifier = Modifier.weight(0.9f))
            Text("LEFT", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = colors.onSurfaceVariant, modifier = Modifier.weight(0.9f))
        }
        HorizontalDivider(color = colors.outlineVariant)
        planData.items.forEach { entry ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.item.label,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1.4f)
                )
                Text(
                    text = Formatters.formatMoney(entry.item.plannedAmount, currencySymbol),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    maxLines = 1,
                    modifier = Modifier.weight(0.9f)
                )
                Text(
                    text = Formatters.formatMoney(entry.actualAmount, currencySymbol),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    maxLines = 1,
                    modifier = Modifier.weight(0.9f)
                )
                Text(
                    text = Formatters.formatMoney(entry.remainingAmount, currencySymbol),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (entry.isOverBudget) colors.error else colors.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(0.9f)
                )
            }
        }
    }
}

@Composable
private fun PlanNotesView(
    planData: ExpensePlanWithActuals?,
    recentNotes: List<StudioTurnNote>,
    onPinNoteCard: (title: String, markdown: String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (planData != null && planData.plan.aiRationale.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                ExpressiveMarkdownText(
                    markdown = planData.plan.aiRationale,
                    contentColor = colors.onSurface,
                    baseTextStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
        recentNotes.takeLast(4).forEach { note ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (note.isUser) colors.secondaryContainer else colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (note.isUser) "You" else "FinFlow Studio",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (note.isUser) colors.onSecondaryContainer else colors.onSurfaceVariant
                        )
                        if (!note.isUser) {
                            IconButton(
                                onClick = { onPinNoteCard("Money Studio Note", note.text) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PushPin,
                                    contentDescription = "Pin note to Home",
                                    tint = colors.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    if (note.isUser) {
                        Text(
                            text = note.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSecondaryContainer
                        )
                    } else {
                        ExpressiveMarkdownText(
                            markdown = note.text,
                            contentColor = colors.onSurface,
                            baseTextStyle = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
