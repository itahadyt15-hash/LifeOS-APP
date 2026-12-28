package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.InboxCategory
import com.example.data.InboxItem
import com.example.data.UiState
import com.example.integrations.CapturedNotificationPreview
import com.example.ui.components.AiActivityBanner
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LifeOsPanel
import com.example.ui.components.MonoChip
import com.example.ui.components.RiskBadge
import com.example.ui.components.SectionHeader
import com.example.ui.l10n.LocalLifeOsStrings
import com.example.ui.l10n.ltrIsolate
import com.example.ui.theme.LocalLifeOsColors
import com.example.ui.viewmodel.AiOperationState

@Composable
fun InboxScreen(
    inboxState: UiState<List<InboxItem>>,
    aiState: AiOperationState,
    notificationPreviews: List<CapturedNotificationPreview>,
    initialSharedText: String?,
    onConsumeSharedText: () -> Unit,
    onTriageText: (String, String) -> Unit,
    onImportNotification: (CapturedNotificationPreview) -> Unit,
    onToggleRead: (InboxItem) -> Unit,
    onArchive: (InboxItem) -> Unit,
    onConvertToTask: (InboxItem) -> Unit,
    onInspectInSecurity: (InboxItem) -> Unit,
    onDelete: (String) -> Unit,
    onDismissError: () -> Unit,
) {
    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current

    var selectedCategory by remember { mutableStateOf<InboxCategory?>(null) }
    var showTriageComposer by remember(initialSharedText) { mutableStateOf(!initialSharedText.isNullOrBlank()) }
    var draftText by remember(initialSharedText) { mutableStateOf(initialSharedText.orEmpty()) }
    var senderHint by remember { mutableStateOf("") }

    val items = (inboxState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(items, selectedCategory) {
        if (selectedCategory == null) items.filter { it.categoryEnum != InboxCategory.ARCHIVED }
        else items.filter { it.categoryEnum == selectedCategory }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.navInbox, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text(
                        s.inboxSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { showTriageComposer = !showTriageComposer },
                    modifier = Modifier.testTag("inbox_toggle_triage_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.actionTriage, maxLines = 1)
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

        item {
            AnimatedVisibility(visible = showTriageComposer) {
                LifeOsPanel(
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                ) {
                    Text(
                        s.inboxPastePrompt,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = senderHint,
                        onValueChange = { senderHint = it },
                        label = { Text(s.inboxSenderOptional) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inbox_sender_input"),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        label = { Text(s.inboxMessageContent) },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inbox_message_input"),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                onTriageText(draftText, senderHint)
                                draftText = ""
                                senderHint = ""
                                showTriageComposer = false
                                onConsumeSharedText()
                            },
                            enabled = draftText.isNotBlank() && !aiState.busy,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("inbox_submit_triage"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(s.triageButton, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                showTriageComposer = false
                                onConsumeSharedText()
                            },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(s.cancelLabel, maxLines = 1)
                        }
                    }
                }
            }
        }

        if (notificationPreviews.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(
                        title = s.inboxCapturedTitle,
                        subtitle = s.inboxCapturedSubtitle,
                    )
                    notificationPreviews.take(3).forEach { preview ->
                        LifeOsPanel(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = c.violetAccent, modifier = Modifier.size(18.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(preview.title.ifBlank { preview.appPackage }, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(preview.text, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(onClick = { onImportNotification(preview) }, shape = RoundedCornerShape(10.dp)) {
                                    Text(s.inboxImportShort, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(s.inboxFilterActive, maxLines = 1) },
                )
                InboxCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(s.label(cat), maxLines = 1) },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Inbox,
                    title = s.emptyInboxTitle,
                    body = s.emptyInboxBody,
                    ctaLabel = s.actionTriage,
                    onCta = { showTriageComposer = true },
                    ctaTestTag = "inbox_empty_cta",
                )
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                LifeOsPanel(
                    borderColor = if (!item.read) MaterialTheme.colorScheme.primary.copy(alpha = 0.38f) else c.cardBorder,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            MonoChip(s.label(item.categoryEnum))
                            RiskBadge(item.riskEnum)
                        }
                        if (item.source.isNotBlank()) {
                            Text(item.source, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 1)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = item.subject,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (!item.read) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = item.sender + if (item.senderAddress.isNotBlank()) " · ${ltrIsolate(item.senderAddress)}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.preview.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.preview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (item.reason.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = s.inboxWhyPrefix + item.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        IconButton(onClick = { onToggleRead(item) }) {
                            Icon(Icons.Rounded.MarkEmailRead, contentDescription = s.cdMarkRead, modifier = Modifier.size(19.dp))
                        }
                        IconButton(onClick = { onConvertToTask(item) }) {
                            Icon(Icons.Rounded.AddTask, contentDescription = s.cdConvertToTask, modifier = Modifier.size(19.dp))
                        }
                        IconButton(onClick = { onInspectInSecurity(item) }) {
                            Icon(Icons.Rounded.Shield, contentDescription = s.cdInspectSecurity, modifier = Modifier.size(19.dp))
                        }
                        IconButton(onClick = { onArchive(item) }) {
                            Icon(Icons.Rounded.Archive, contentDescription = s.cdArchive, modifier = Modifier.size(19.dp))
                        }
                        IconButton(onClick = { onDelete(item.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = s.cdDelete, tint = c.danger, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
