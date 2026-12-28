package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CalendarEventItem
import com.example.data.EventCategory
import com.example.data.TaskItem
import com.example.data.TaskPriority
import com.example.data.TaskStatus
import com.example.data.UiState
import com.example.ui.components.AiActivityBanner
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LifeOsPanel
import com.example.ui.components.MonoChip
import com.example.ui.components.PriorityPill
import com.example.ui.l10n.LocalLifeOsStrings
import com.example.ui.l10n.ltrIsolate
import com.example.ui.theme.LocalLifeOsColors
import com.example.ui.viewmodel.AiOperationState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TasksCalendarScreen(
    tasksState: UiState<List<TaskItem>>,
    eventsState: UiState<List<CalendarEventItem>>,
    aiState: AiOperationState,
    initialTab: Int = 0,
    onCreateTask: (String, String, String, TaskPriority, String) -> Unit,
    onToggleTask: (TaskItem) -> Unit,
    onGeneratePlan: (TaskItem) -> Unit,
    onDeleteTask: (String) -> Unit,
    onCreateEvent: (String, String, String, String, String, EventCategory) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onDismissError: () -> Unit,
) {
    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var showEventDialog by remember { mutableStateOf(false) }
    var showCompleted by remember { mutableStateOf(true) }

    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val events = (eventsState as? UiState.Success)?.data.orEmpty()
    val visibleTasks = remember(tasks, showCompleted) {
        if (showCompleted) tasks else tasks.filter { it.statusEnum != TaskStatus.DONE }
    }

    val conflictingDates = remember(events) {
        events.groupBy { it.dateIso }.filterValues { it.size >= 2 }.keys
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (selectedTab == 0) s.tabTasks else s.tabCalendar,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Button(
                    onClick = { if (selectedTab == 0) showTaskDialog = true else showEventDialog = true },
                    modifier = Modifier.testTag(if (selectedTab == 0) "add_task_button" else "add_event_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (selectedTab == 0) s.tabTasks else s.tabCalendar, maxLines = 1)
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("tab_tasks"),
                ) {
                    Text("${s.tabTasks} (${tasks.count { it.statusEnum != TaskStatus.DONE }})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("tab_calendar"),
                ) {
                    Text("${s.tabCalendar} (${events.size})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        item {
            AiActivityBanner(
                busy = aiState.busy,
                label = aiState.label,
                error = aiState.error,
                onDismissError = onDismissError,
            )
        }

        if (selectedTab == 0) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showCompleted,
                        onClick = { showCompleted = false },
                        label = { Text(s.filterActiveOnly, maxLines = 1) },
                    )
                    FilterChip(
                        selected = showCompleted,
                        onClick = { showCompleted = true },
                        label = { Text(s.filterShowAll, maxLines = 1) },
                    )
                }
            }

            if (visibleTasks.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.CheckCircle,
                        title = s.emptyTasksTitle,
                        body = s.emptyTasksBody,
                        ctaLabel = s.actionNewTask,
                        onCta = { showTaskDialog = true },
                        ctaTestTag = "tasks_empty_cta",
                    )
                }
            } else {
                items(visibleTasks, key = { it.id }) { task ->
                    LifeOsPanel {
                        Row(verticalAlignment = Alignment.Top) {
                            IconButton(
                                onClick = { onToggleTask(task) },
                                modifier = Modifier.testTag("task_toggle_${task.id}"),
                            ) {
                                Icon(
                                    imageVector = when (task.statusEnum) {
                                        TaskStatus.DONE -> Icons.Rounded.CheckCircle
                                        TaskStatus.IN_PROGRESS -> Icons.Rounded.Schedule
                                        TaskStatus.TODO -> Icons.Rounded.RadioButtonUnchecked
                                    },
                                    contentDescription = s.cdCycleTask,
                                    tint = when (task.statusEnum) {
                                        TaskStatus.DONE -> c.verified
                                        TaskStatus.IN_PROGRESS -> c.warning
                                        TaskStatus.TODO -> MaterialTheme.colorScheme.primary
                                    },
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        textDecoration = if (task.statusEnum == TaskStatus.DONE) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PriorityPill(task.priorityEnum)
                                    if (task.subject.isNotBlank()) MonoChip(task.subject)
                                    if (task.dueDateLabel.isNotBlank()) {
                                        MonoChip(task.dueDateLabel, tint = MaterialTheme.colorScheme.primary, isolateLtr = true)
                                    }
                                }
                                if (task.details.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(task.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (task.suggestedPlan.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    LifeOsPanel(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
                                        Text(
                                            s.suggestedWorkPlan,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.violetAccent,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(task.suggestedPlan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (task.suggestedPlan.isBlank() && task.statusEnum != TaskStatus.DONE) {
                                        OutlinedButton(
                                            onClick = { onGeneratePlan(task) },
                                            enabled = !aiState.busy,
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text(s.aiWorkPlanButton, maxLines = 1)
                                        }
                                    } else {
                                        Text(
                                            task.sourceLabel.ifBlank { s.manualSourceLabel },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = c.textMuted,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteTask(task.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = s.cdDeleteTask, tint = c.danger, modifier = Modifier.size(19.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (conflictingDates.isNotEmpty()) {
                item {
                    LifeOsPanel(
                        containerColor = c.warningContainer.copy(alpha = 0.6f),
                        borderColor = c.warning.copy(alpha = 0.45f),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = c.warning, modifier = Modifier.size(18.dp))
                            Text(
                                s.busyDateOverlapPrefix + ltrIsolate(conflictingDates.joinToString(", ")),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.warningOnContainer,
                            )
                        }
                    }
                }
            }

            if (events.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.CalendarMonth,
                        title = s.emptyEventsTitle,
                        body = s.emptyEventsBody,
                        ctaLabel = s.addEventButton,
                        onCta = { showEventDialog = true },
                        ctaTestTag = "calendar_empty_cta",
                    )
                }
            } else {
                items(events, key = { it.id }) { event ->
                    val isBusyDate = event.dateIso in conflictingDates
                    LifeOsPanel(
                        borderColor = if (isBusyDate) c.warning.copy(alpha = 0.45f) else c.cardBorder,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    MonoChip(event.dateIso, tint = MaterialTheme.colorScheme.primary, isolateLtr = true)
                                    if (event.timeLabel.isNotBlank()) MonoChip(event.timeLabel, isolateLtr = true)
                                    MonoChip(s.label(event.categoryEnum))
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(event.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                if (event.location.isNotBlank()) {
                                    Text(event.location, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                                }
                                if (event.notes.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(event.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = { onDeleteEvent(event.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = s.cdDeleteEvent, tint = c.danger, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showTaskDialog) {
        NewTaskDialog(
            onDismiss = { showTaskDialog = false },
            onSave = { title, subject, details, priority, due ->
                onCreateTask(title, subject, details, priority, due)
                showTaskDialog = false
            },
        )
    }

    if (showEventDialog) {
        NewEventDialog(
            onDismiss = { showEventDialog = false },
            onSave = { title, dateIso, time, loc, notes, cat ->
                onCreateEvent(title, dateIso, time, loc, notes, cat)
                showEventDialog = false
            },
        )
    }
}

@Composable
private fun NewTaskDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, TaskPriority, String) -> Unit,
) {
    val s = LocalLifeOsStrings.current
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.actionNewTask) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(s.fieldTaskTitle) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_task_title"),
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text(s.fieldSubjectProject) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text(s.fieldDueDate) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text(s.fieldDetails) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(s.label(p), maxLines = 1) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, subject, details, priority, dueDate) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("dialog_task_save"),
            ) {
                Text(s.saveLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancelLabel) }
        },
    )
}

@Composable
private fun NewEventDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, EventCategory) -> Unit,
) {
    val s = LocalLifeOsStrings.current
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var title by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf(today) }
    var timeLabel by remember { mutableStateOf("10:00") }
    var location by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(EventCategory.MEETING) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.newEventTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(s.fieldEventTitle) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_event_title"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateIso,
                        onValueChange = { dateIso = it },
                        label = { Text(ltrIsolate("YYYY-MM-DD")) },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f),
                    )
                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it },
                        label = { Text(s.fieldTime) },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f),
                    )
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text(s.fieldLocation) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(s.fieldNotes) },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, dateIso, timeLabel, location, notes, category) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("dialog_event_save"),
            ) {
                Text(s.saveLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancelLabel) }
        },
    )
}
