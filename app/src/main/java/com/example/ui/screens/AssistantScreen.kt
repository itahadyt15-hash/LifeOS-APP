package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ai.ProposedToolAction
import com.example.data.AssistantMessageItem
import com.example.data.UiState
import com.example.ui.components.AiActivityBanner
import com.example.ui.components.MonoChip
import com.example.ui.components.ToolApprovalCard
import com.example.ui.l10n.LocalLifeOsStrings
import com.example.ui.theme.LocalLifeOsColors
import com.example.ui.viewmodel.AiOperationState

@Composable
fun AssistantScreen(
    messagesState: UiState<List<AssistantMessageItem>>,
    streamingReply: String?,
    pendingAction: ProposedToolAction?,
    aiState: AiOperationState,
    onSendMessage: (String) -> Unit,
    onApproveAction: () -> Unit,
    onDismissAction: () -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
) {
    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current

    var input by remember { mutableStateOf("") }
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streamingReply?.length) {
        if (messages.isNotEmpty() || !streamingReply.isNullOrEmpty()) {
            listState.animateScrollToItem((messages.size).coerceAtLeast(0))
        }
    }

    val previewOrb = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_assistant_orb_1798489649802)
    } else null

    val starterPrompts = s.starterPrompts

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(s.assistantTitle, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                Text(s.aiDisclaimer, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
            }
            if (messages.isNotEmpty()) {
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("assistant_clear_chat"),
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = s.cdClearChat, tint = c.textMuted)
                }
            }
        }

        // Messages area
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (messages.isEmpty() && streamingReply == null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AsyncImage(
                            model = R.drawable.img_assistant_orb_1798489649802,
                            contentDescription = stringResource(R.string.cd_assistant_orb),
                            placeholder = previewOrb,
                            error = previewOrb,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(132.dp)
                                .clip(CircleShape)
                                .border(1.dp, c.cardBorderStrong, CircleShape),
                        )
                        Spacer(Modifier.height(18.dp))
                        Text(s.assistantWelcome, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            s.assistantSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = 380.dp),
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                ) {
                    Surface(
                        modifier = Modifier.widthIn(max = 310.dp),
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp,
                        ),
                        color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else c.cardBorder,
                        ),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (!isUser) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = c.violetAccent, modifier = Modifier.size(13.dp))
                                    Text("LifeOS", style = MaterialTheme.typography.labelSmall, color = c.violetAccent)
                                }
                                Spacer(Modifier.height(4.dp))
                            }
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            )
                            if (msg.toolActionSummary.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                MonoChip(msg.toolActionSummary, tint = c.violetOnContainer)
                            }
                        }
                    }
                }
            }

            if (!streamingReply.isNullOrEmpty()) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Surface(
                            modifier = Modifier.widthIn(max = 310.dp),
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = 4.dp,
                                bottomEnd = 18.dp,
                            ),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, c.violetAccent.copy(alpha = 0.4f)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(s.assistantStreamingLabel, style = MaterialTheme.typography.labelSmall, color = c.violetAccent)
                                Spacer(Modifier.height(4.dp))
                                Text(streamingReply, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            if (pendingAction != null) {
                item {
                    ToolApprovalCard(
                        action = pendingAction,
                        onApprove = onApproveAction,
                        onDismiss = onDismissAction,
                    )
                }
            }

            item {
                AiActivityBanner(
                    busy = aiState.busy && streamingReply.isNullOrEmpty(),
                    label = aiState.label,
                    error = aiState.error,
                    onDismissError = onDismissError,
                )
            }
        }

        // Starter prompt chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            starterPrompts.forEach { prompt ->
                AssistChip(
                    onClick = { onSendMessage(prompt) },
                    enabled = !aiState.busy,
                    label = { Text(prompt, maxLines = 1) },
                )
            }
        }

        // Input Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(s.assistantPlaceholder) },
                maxLines = 4,
                modifier = Modifier
                    .weight(1f)
                    .testTag("assistant_input"),
                shape = RoundedCornerShape(16.dp),
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (input.isNotBlank() && !aiState.busy) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                contentAlignment = Alignment.Center,
            ) {
                IconButton(
                    onClick = {
                        val toSend = input
                        input = ""
                        onSendMessage(toSend)
                    },
                    enabled = input.isNotBlank() && !aiState.busy,
                    modifier = Modifier.testTag("assistant_send_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = s.cdSendMessage,
                        tint = if (input.isNotBlank() && !aiState.busy) MaterialTheme.colorScheme.onPrimary else c.textMuted,
                    )
                }
            }
        }
    }
}
