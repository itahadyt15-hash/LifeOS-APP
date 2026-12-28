package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import com.example.data.DocumentItem
import com.example.data.UiState
import com.example.ui.components.AiActivityBanner
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LifeOsPanel
import com.example.ui.components.MonoChip
import com.example.ui.l10n.LocalLifeOsStrings
import com.example.ui.theme.LocalLifeOsColors
import com.example.ui.viewmodel.AiOperationState

@Composable
fun DocumentsHubScreen(
    docsState: UiState<List<DocumentItem>>,
    aiState: AiOperationState,
    onAnalyzeDocument: (String, String, String) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onDismissError: () -> Unit,
) {
    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current

    var showComposer by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    val docs = (docsState as? UiState.Success)?.data.orEmpty()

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
                    Text(
                        s.docsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        s.docsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { showComposer = !showComposer },
                    modifier = Modifier.testTag("docs_add_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.docsAnalyzeButton, maxLines = 1)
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
            AnimatedVisibility(visible = showComposer) {
                LifeOsPanel(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(s.docsTitleField) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("doc_title_input"),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text(s.docsSubjectField) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text(s.docsContentField) },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth().testTag("doc_content_input"),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                onAnalyzeDocument(title, subject, content)
                                title = ""
                                subject = ""
                                content = ""
                                showComposer = false
                            },
                            enabled = content.isNotBlank() && !aiState.busy,
                            modifier = Modifier.weight(1f).testTag("doc_submit_analyze"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(s.docsSaveButton, maxLines = 1)
                        }
                        OutlinedButton(onClick = { showComposer = false }, shape = RoundedCornerShape(12.dp)) {
                            Text(s.cancelLabel)
                        }
                    }
                }
            }
        }

        if (docs.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.MenuBook,
                    title = s.emptyDocsTitle,
                    body = s.emptyDocsBody,
                    ctaLabel = s.actionStudy,
                    onCta = { showComposer = true },
                    ctaTestTag = "docs_empty_cta",
                )
            }
        } else {
            items(docs, key = { it.id }) { doc ->
                LifeOsPanel {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.School, contentDescription = null, tint = c.violetAccent, modifier = Modifier.size(16.dp))
                                if (doc.subject.isNotBlank()) MonoChip(doc.subject, tint = c.violetOnContainer)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(doc.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = { onDeleteDocument(doc.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = s.cdDeleteDoc, tint = c.danger, modifier = Modifier.size(19.dp))
                        }
                    }
                    if (doc.summary.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(doc.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (doc.outline.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(s.docsOutlineLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        doc.outline.forEachIndexed { idx, item ->
                            Text("${idx + 1}. $item", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                        }
                    }
                    if (doc.keyPoints.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(s.docsKeyPointsLabel, style = MaterialTheme.typography.labelSmall, color = c.verified)
                        Spacer(Modifier.height(4.dp))
                        doc.keyPoints.forEach { kp ->
                            Text("• $kp", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
