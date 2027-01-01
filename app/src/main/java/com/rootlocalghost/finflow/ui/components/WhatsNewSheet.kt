package com.rootlocalghost.finflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.BuildConfig
import com.rootlocalghost.finflow.R
import com.rootlocalghost.finflow.ui.theme.JetBrainsMonoFamily

private data class ChangelogHighlight(
    val icon: ImageVector,
    val title: String,
    val description: String
)

private data class ChangelogRelease(
    val versionTag: String,
    val dateLabel: String,
    val items: List<ChangelogHighlight>
)

private val ChangelogReleases = listOf(
    ChangelogRelease(
        versionTag = "v2.1.0",
        dateLabel = "Current Release",
        items = listOf(
            ChangelogHighlight(
                icon = Icons.Rounded.Insights,
                title = "Home Money Studio & Expense Plans",
                description = "A dedicated Home section renders interactive Pie, Bars (Planned vs Actual), Table, and Notes views. Reply multiple times to refine saved Room plans and apply them to budgets with one tap."
            ),
            ChangelogHighlight(
                icon = Icons.Rounded.AutoAwesome,
                title = "Proactive Prompts & Inline Replies",
                description = "FinFlow asks what you want to do after income is logged and checks in on spending. Reply directly from the notification shade or on Home."
            ),
            ChangelogHighlight(
                icon = Icons.Rounded.Security,
                title = "Scoped AI, 0-Token Fast-Path & Caching",
                description = "Settings commands never read or send finance data. Deterministic commands run offline with 0 tokens, and Gemini prefix caching + compact tables cut token usage."
            )
        )
    ),
    ChangelogRelease(
        versionTag = "v2.0.0",
        dateLabel = "Previous Release",
        items = listOf(
            ChangelogHighlight(
                icon = Icons.Rounded.Brush,
                title = "Signature Lime Theme & Black Mode",
                description = "Signature Lime is now the default palette across Light, Dark, and pure Black modes. You can enable wallpaper dynamic colors anytime in Settings."
            ),
            ChangelogHighlight(
                icon = Icons.Rounded.FontDownload,
                title = "Offline-First Bundled Fonts",
                description = "Plus Jakarta Sans, Inter, and JetBrains Mono are bundled locally in the app. Google Sans Rounded stays as the default, with System Default supported."
            ),
            ChangelogHighlight(
                icon = Icons.Rounded.Security,
                title = "Local Auto-Backup & Stronger Vault",
                description = "Cloud backup is disabled for strict local-only privacy. FinFlow saves automatic SQLite snapshots locally when you leave the app and removes old backups automatically."
            )
        )
    ),
    ChangelogRelease(
        versionTag = "v1.6.3",
        dateLabel = "Previous Release",
        items = listOf(
            ChangelogHighlight(
                icon = Icons.Rounded.AutoAwesome,
                title = "FinFlow Coach & Full Tooling",
                description = "Improved AI studio header, Gemini Flash-Lite Latest default, searchable model picker, and full management for bills, debts, income, and categories."
            ),
            ChangelogHighlight(
                icon = Icons.Rounded.Insights,
                title = "Overdraft Tools & Swipeable Months",
                description = "Swipe balance cards to switch months, filter with Bento toggles, and resolve negative balances from savings, income, or debts."
            )
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewBottomSheet(
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 22.dp)
                .testTag("whats_new_sheet"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.whats_new_title, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.whats_new_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ChangelogReleases.forEach { release ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = release.versionTag,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = release.dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    release.items.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("whats_new_done_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.whats_new_done),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
