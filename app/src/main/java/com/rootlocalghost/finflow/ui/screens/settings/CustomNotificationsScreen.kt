package com.rootlocalghost.finflow.ui.screens.settings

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import com.rootlocalghost.finflow.ui.components.ExpressiveSwitch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rootlocalghost.finflow.domain.model.CustomNotificationConfig
import com.rootlocalghost.finflow.domain.model.CustomReminderSchedule
import com.rootlocalghost.finflow.domain.model.NotificationQuickAction
import com.rootlocalghost.finflow.domain.util.Formatters
import java.util.Calendar
import java.util.UUID

private val DayChips = listOf(
    Calendar.SUNDAY to "Sun",
    Calendar.MONDAY to "Mon",
    Calendar.TUESDAY to "Tue",
    Calendar.WEDNESDAY to "Wed",
    Calendar.THURSDAY to "Thu",
    Calendar.FRIDAY to "Fri",
    Calendar.SATURDAY to "Sat"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun CustomNotificationsScreen(
    remindersEnabled: Boolean,
    config: CustomNotificationConfig,
    onSetRemindersEnabled: (Boolean) -> Unit,
    onUpdateConfig: (CustomNotificationConfig) -> Unit,
    onSendTestReminder: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var addingNewTime by remember { mutableStateOf(false) }
    var editingScheduleId by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = com.rootlocalghost.finflow.ui.theme.FinFlowSpacing.maxContentWidth)
                .testTag("custom_notifications_screen"),
            contentPadding = com.rootlocalghost.finflow.ui.theme.FinFlowSpacing.topLevelScreenPadding,
            verticalArrangement = Arrangement.spacedBy(com.rootlocalghost.finflow.ui.theme.FinFlowSpacing.sectionGap)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("custom_notifications_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Settings"
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Custom Notifications",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Exact times, days, custom message & notification actions",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Master Schedule Mode Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Notifications Active",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Master toggle for all reminder schedules",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ExpressiveSwitch(
                                checked = remindersEnabled,
                                onCheckedChange = onSetRemindersEnabled
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Use Custom Scheduled Times",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (config.customSchedulesEnabled) {
                                        "Fires strictly at your exact times & weekdays below"
                                    } else {
                                        "Currently using Smart Auto-Interval spacing"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ExpressiveSwitch(
                                checked = config.customSchedulesEnabled,
                                onCheckedChange = {
                                    onUpdateConfig(config.copy(customSchedulesEnabled = it))
                                },
                                modifier = Modifier.testTag("custom_schedules_mode_switch")
                            )
                        }
                    }
                }
            }

            // Custom Times & Days Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Scheduled Times (${config.schedules.count { it.enabled }} active)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalButton(
                        onClick = { addingNewTime = true },
                        shape = CircleShape,
                        modifier = Modifier.testTag("add_custom_schedule_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Time")
                    }
                }
            }

            items(config.schedules, key = { it.id }) { sched ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(
                            fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { editingScheduleId = sched.id }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = "Edit time",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = Formatters.formatHourMinute(sched.hour, sched.minute),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ExpressiveSwitch(
                                    checked = sched.enabled,
                                    onCheckedChange = { checked ->
                                        val updated = config.schedules.map {
                                            if (it.id == sched.id) it.copy(enabled = checked) else it
                                        }
                                        onUpdateConfig(config.copy(schedules = updated))
                                    }
                                )
                                if (config.schedules.size > 1) {
                                    IconButton(
                                        onClick = {
                                            val updated = config.schedules.filterNot { it.id == sched.id }
                                            onUpdateConfig(config.copy(schedules = updated))
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove schedule",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            DayChips.forEach { (calDay, label) ->
                                val selected = calDay in sched.daysOfWeek
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        val nextDays = if (selected) {
                                            (sched.daysOfWeek - calDay).ifEmpty { setOf(calDay) }
                                        } else {
                                            sched.daysOfWeek + calDay
                                        }
                                        val updated = config.schedules.map {
                                            if (it.id == sched.id) it.copy(daysOfWeek = nextDays) else it
                                        }
                                        onUpdateConfig(config.copy(schedules = updated))
                                    },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            // Custom Payload Editor + Live Preview
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Notification Payload",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = config.customTitle,
                            onValueChange = { if (it.length <= 60) onUpdateConfig(config.copy(customTitle = it)) },
                            label = { Text("Notification Title") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_notif_title_input")
                        )

                        OutlinedTextField(
                            value = config.customBody,
                            onValueChange = { if (it.length <= 160) onUpdateConfig(config.copy(customBody = it)) },
                            label = { Text("Notification Message Body") },
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_notif_body_input")
                        )

                        Text(
                            text = "Action Buttons (up to 3 shown)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NotificationQuickAction.entries.forEach { action ->
                                val active = action in config.enabledActions
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        val next = if (active) {
                                            config.enabledActions - action
                                        } else {
                                            (config.enabledActions + action).take(3).toSet()
                                        }
                                        onUpdateConfig(config.copy(enabledActions = next))
                                    },
                                    label = { Text(action.label) }
                                )
                            }
                        }

                        // Preview Card
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.NotificationsActive,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = config.customTitle.ifBlank { "Check in with FinFlow" },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = config.customBody.ifBlank { "Did you spend or save anything recently?" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (config.enabledActions.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        config.enabledActions.take(3).forEach { act ->
                                            Text(
                                                text = act.label.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = onSendTestReminder,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("test_custom_notification_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Preview Notification in Tray", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (addingNewTime) {
        val state = rememberTimePickerState(initialHour = 18, initialMinute = 0, is24Hour = false)
        AlertDialog(
            onDismissRequest = { addingNewTime = false },
            title = { Text("Add Scheduled Reminder") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val added = CustomReminderSchedule(
                            id = UUID.randomUUID().toString(),
                            hour = state.hour,
                            minute = state.minute
                        )
                        onUpdateConfig(
                            config.copy(
                                customSchedulesEnabled = true,
                                schedules = config.schedules + added
                            )
                        )
                        addingNewTime = false
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { addingNewTime = false }) { Text("Cancel") }
            }
        )
    }

    editingScheduleId?.let { id ->
        val target = config.schedules.firstOrNull { it.id == id }
        if (target != null) {
            val state = rememberTimePickerState(
                initialHour = target.hour,
                initialMinute = target.minute,
                is24Hour = false
            )
            AlertDialog(
                onDismissRequest = { editingScheduleId = null },
                title = { Text("Update Reminder Time") },
                text = { TimePicker(state = state) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val updated = config.schedules.map {
                                if (it.id == id) it.copy(hour = state.hour, minute = state.minute) else it
                            }
                            onUpdateConfig(config.copy(schedules = updated))
                            editingScheduleId = null
                        }
                    ) { Text("Save") }
                },
                dismissButton = {
                    TextButton(onClick = { editingScheduleId = null }) { Text("Cancel") }
                }
            )
        }
    }
}
