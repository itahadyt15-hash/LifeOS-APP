package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CalendarEventItem
import com.example.data.InboxItem
import com.example.data.RiskLevel
import com.example.data.SecurityScanItem
import com.example.data.TaskItem
import com.example.data.TaskPriority
import com.example.data.TaskStatus
import com.example.data.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LifeOsPanel
import com.example.ui.components.MonoChip
import com.example.ui.components.PriorityPill
import com.example.ui.components.RiskBadge
import com.example.ui.components.SectionHeader
import com.example.ui.l10n.LocalLifeOsStrings
import com.example.ui.theme.LocalLifeOsColors
import com.example.ui.theme.MonoFontFamily
import java.util.Calendar

@Composable
fun HomeScreen(
    displayName: String,
    tasksState: UiState<List<TaskItem>>,
    inboxState: UiState<List<InboxItem>>,
    eventsState: UiState<List<CalendarEventItem>>,
    scansState: UiState<List<SecurityScanItem>>,
    onOpenTriage: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenAssistant: () -> Unit,
    onToggleTaskDone: (TaskItem) -> Unit,
) {
    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current

    val greeting = remember(s) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> s.greetingMorning
            hour < 18 -> s.greetingAfternoon
            else -> s.greetingEvening
        }
    }

    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val inbox = (inboxState as? UiState.Success)?.data.orEmpty()
    val events = (eventsState as? UiState.Success)?.data.orEmpty()
    val scans = (scansState as? UiState.Success)?.data.orEmpty()

    val openTasks = remember(tasks) { tasks.filter { it.statusEnum != TaskStatus.DONE } }
    val highPriorityCount = remember(openTasks) { openTasks.count { it.priorityEnum == TaskPriority.HIGH } }
    val unreadInboxCount = remember(inbox) { inbox.count { !it.read } }
    val flaggedScans = remember(scans) {
        scans.filter { it.riskEnum == RiskLevel.HIGH_RISK || it.riskEnum == RiskLevel.SUSPICIOUS }
    }

    val firstName = displayName.substringBefore(" ").ifBlank { "" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = if (firstName.isNotEmpty()) "$greeting, $firstName" else greeting,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = s.dashboardSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textMuted,
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                MaterialTheme.colorScheme.surfaceContainer,
                                c.violetContainer.copy(alpha = 0.5f),
                            )
                        )
                    )
                    .border(1.dp, c.cardBorderStrong, RoundedCornerShape(22.dp))
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    PulseMetric(
                        value = openTasks.size.toString(),
                        label = s.metricOpen,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenTasks),
                    )
                    PulseDivider()
                    PulseMetric(
                        value = unreadInboxCount.toString(),
                        label = s.metricUnread,
                        accent = c.violetAccent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenTriage),
                    )
                    PulseDivider()
                    PulseMetric(
                        value = flaggedScans.size.toString(),
                        label = s.metricFlagged,
                        accent = if (flaggedScans.isNotEmpty()) c.danger else c.verified,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenSecurity),
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = s.quickActions)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.Inbox,
                        label = s.actionTriage,
                        tint = MaterialTheme.colorScheme.primary,
                        tag = "quick_triage",
                        onClick = onOpenTriage,
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Shield,
                        label = s.actionScan,
                        tint = c.verified,
                        tag = "quick_scan",
                        onClick = onOpenSecurity,
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.AddTask,
                        label = s.actionNewTask,
                        tint = c.violetAccent,
                        tag = "quick_task",
                        onClick = onOpenTasks,
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.MenuBook,
                        label = s.actionStudy,
                        tint = c.warning,
                        tag = "quick_study",
                        onClick = onOpenDocuments,
                    )
                }
            }
        }

        if (flaggedScans.isNotEmpty()) {
            item {
                val latest = flaggedScans.first()
                LifeOsPanel(
                    containerColor = if (latest.riskEnum == RiskLevel.HIGH_RISK) {
                        c.dangerContainer.copy(alpha = 0.65f)
                    } else {
                        c.warningContainer.copy(alpha = 0.6f)
                    },
                    borderColor = if (latest.riskEnum == RiskLevel.HIGH_RISK) {
                        c.danger.copy(alpha = 0.45f)
                    } else {
                        c.warning.copy(alpha = 0.45f)
                    },
                    onClick = onOpenSecurity,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (latest.riskEnum == RiskLevel.HIGH_RISK) c.danger else c.warning,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                s.securityOverview,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        RiskBadge(latest.riskEnum)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = latest.contentSummary.ifBlank { latest.sourceText },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = s.todayPriorities,
                subtitle = if (highPriorityCount > 0) String.format(s.highPriorityCountFormat, highPriorityCount) else null,
                actionLabel = if (tasks.isNotEmpty()) s.viewAll else null,
                onAction = onOpenTasks,
            )
        }

        if (openTasks.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.CheckCircle,
                    title = s.emptyTasksTitle,
                    body = s.emptyTasksBody,
                    ctaLabel = s.actionNewTask,
                    onCta = onOpenTasks,
                    ctaTestTag = "home_empty_task_cta",
                )
            }
        } else {
            items(openTasks.take(4), key = { it.id }) { task ->
                LifeOsPanel(onClick = onOpenTasks) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        IconButton(
                            onClick = { onToggleTaskDone(task) },
                            modifier = Modifier.testTag("home_toggle_task_${task.id}"),
                        ) {
                            Icon(
                                imageVector = if (task.statusEnum == TaskStatus.DONE) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.RadioButtonUnchecked
                                },
                                contentDescription = s.cdToggleTask,
                                tint = if (task.statusEnum == TaskStatus.DONE) c.verified else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (task.statusEnum == TaskStatus.DONE) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PriorityPill(task.priorityEnum)
                                if (task.dueDateLabel.isNotBlank()) {
                                    MonoChip(task.dueDateLabel, isolateLtr = true)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = s.upcomingEvents,
                actionLabel = s.tabCalendar,
                onAction = onOpenCalendar,
            )
        }

        if (events.isEmpty()) {
            item {
                LifeOsPanel(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    onClick = onOpenCalendar,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.emptyEventsTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(s.emptyEventsBody, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        } else {
            items(events.take(3), key = { it.id }) { event ->
                LifeOsPanel(onClick = onOpenCalendar) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(event.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            if (event.location.isNotBlank()) {
                                Text(event.location, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        MonoChip(
                            text = listOf(event.dateIso, event.timeLabel).filter { it.isNotBlank() }.joinToString(" · "),
                            tint = MaterialTheme.colorScheme.primary,
                            isolateLtr = true,
                        )
                    }
                }
            }
        }

        item {
            LifeOsPanel(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                borderColor = c.cardBorderStrong,
                onClick = onOpenAssistant,
                modifier = Modifier.testTag("home_open_assistant_card"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(MaterialTheme.colorScheme.primary, c.violetAccent)
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            s.assistantTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            s.homeAssistantCardDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun PulseMetric(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = accent,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PulseDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(40.dp)
            .background(LocalLifeOsColors.current.cardBorder),
    )
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    tag: String,
    onClick: () -> Unit,
) {
    val c = LocalLifeOsColors.current
    Surface(
        modifier = Modifier
            .width(116.dp)
            .testTag(tag),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, c.cardBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
