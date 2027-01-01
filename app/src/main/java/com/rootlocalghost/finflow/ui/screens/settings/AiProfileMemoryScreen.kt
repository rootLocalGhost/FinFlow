package com.rootlocalghost.finflow.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.AiMemoryFact
import com.rootlocalghost.finflow.domain.model.IncomeStability
import com.rootlocalghost.finflow.domain.model.LivingSituation
import com.rootlocalghost.finflow.domain.model.UserFinancialProfile
import com.rootlocalghost.finflow.domain.model.UserFinancialRole
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeDp
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType

private val MemoryCategories = listOf("income", "expense", "debt", "goal", "habit", "general")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiProfileMemoryScreen(
    profile: UserFinancialProfile,
    memoryFacts: List<AiMemoryFact>,
    onSaveProfile: (UserFinancialProfile) -> Unit,
    onAddMemoryFact: (text: String, category: String) -> Unit,
    onDeleteMemoryFact: (factId: String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    var role by remember(profile.role) { mutableStateOf(profile.role) }
    var living by remember(profile.livingSituation) { mutableStateOf(profile.livingSituation) }
    var stability by remember(profile.incomeStability) { mutableStateOf(profile.incomeStability) }
    var incomeNote by remember(profile.typicalMonthlyIncomeNote) { mutableStateOf(profile.typicalMonthlyIncomeNote) }
    var fixedNote by remember(profile.fixedObligationsNote) { mutableStateOf(profile.fixedObligationsNote) }
    var goalNote by remember(profile.primaryFinancialGoal) { mutableStateOf(profile.primaryFinancialGoal) }
    var customRules by remember(profile.customInstructions) { mutableStateOf(profile.customInstructions) }

    var newFactText by remember { mutableStateOf("") }
    var newFactCategory by remember { mutableStateOf("income") }

    SettingsSubPageScaffold(title = "AI Profile & Memory", onNavigateBack = onNavigateBack) {
        // Privacy info banner
        Surface(
            shape = RoundedCornerShape(CornerExtraLargeDp),
            color = colors.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Stored offline in your device backup. FinFlow Coach & Money Studio use this context so they do not confuse loans, gifts, or one-time cash with regular income.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onPrimaryContainer
                )
            }
        }

        // Structured profile card
        SettingsGroupCard(title = "Your Financial Context") {
            Text("Role", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UserFinancialRole.entries.forEach { option ->
                    val selected = role == option
                    Surface(
                        shape = CircleShape,
                        color = if (selected) colors.primary else colors.surfaceContainerHigh,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { role = if (selected) null else option }
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colors.onPrimary else colors.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Text("Living Situation", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LivingSituation.entries.forEach { option ->
                    val selected = living == option
                    Surface(
                        shape = CircleShape,
                        color = if (selected) colors.primary else colors.surfaceContainerHigh,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { living = if (selected) null else option }
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colors.onPrimary else colors.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Text("Income Stability", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IncomeStability.entries.forEach { option ->
                    val selected = stability == option
                    Surface(
                        shape = CircleShape,
                        color = if (selected) colors.primary else colors.surfaceContainerHigh,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { stability = if (selected) null else option }
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colors.onPrimary else colors.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = incomeNote,
                onValueChange = { incomeNote = it },
                label = { Text("Typical Monthly Income") },
                placeholder = { Text("e.g. 7,000 freelance + occasional family support") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = fixedNote,
                onValueChange = { fixedNote = it },
                label = { Text("Fixed Costs & Obligations") },
                placeholder = { Text("e.g. Rent 4,500, Wi-Fi 1,000, no car/EMI") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = goalNote,
                onValueChange = { goalNote = it },
                label = { Text("Primary Financial Goal") },
                placeholder = { Text("e.g. Build a 30k emergency fund while studying") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = customRules,
                onValueChange = { customRules = it },
                label = { Text("Custom AI Instructions") },
                placeholder = { Text("e.g. Always keep advice realistic and reply in Bangla") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSaveProfile(
                        UserFinancialProfile(
                            role = role,
                            livingSituation = living,
                            incomeStability = stability,
                            typicalMonthlyIncomeNote = incomeNote.trim(),
                            fixedObligationsNote = fixedNote.trim(),
                            primaryFinancialGoal = goalNote.trim(),
                            customInstructions = customRules.trim()
                        )
                    )
                },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Financial Profile")
            }
        }

        // Durable memory facts card
        SettingsGroupCard(title = "AI Memory Rules (${memoryFacts.size})") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MemoryCategories.forEach { cat ->
                    val selected = newFactCategory == cat
                    Surface(
                        shape = CircleShape,
                        color = if (selected) colors.secondaryContainer else colors.surfaceContainerHigh,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { newFactCategory = cat }
                    ) {
                        Text(
                            text = cat.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = newFactText,
                onValueChange = { newFactText = it },
                label = { Text("Add a memory rule") },
                placeholder = { Text("e.g. 12,000 from Sajib sir was loan repayment, not salary") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            FilledTonalButton(
                onClick = {
                    val clean = newFactText.trim()
                    if (clean.isNotEmpty()) {
                        onAddMemoryFact(clean, newFactCategory)
                        newFactText = ""
                    }
                },
                enabled = newFactText.isNotBlank(),
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Memory Rule")
            }

            if (memoryFacts.isEmpty()) {
                Text(
                    text = "No saved memories yet. Add facts above or ask FinFlow Coach to remember one.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            } else {
                memoryFacts.forEach { fact ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceContainerHigh,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.primaryContainer
                                ) {
                                    Text(
                                        text = fact.category.uppercase(),
                                        style = FinFlowEmphasizedType.labelSmall,
                                        color = colors.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = fact.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurface
                                )
                            }
                            IconButton(onClick = { onDeleteMemoryFact(fact.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete memory",
                                    tint = colors.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
