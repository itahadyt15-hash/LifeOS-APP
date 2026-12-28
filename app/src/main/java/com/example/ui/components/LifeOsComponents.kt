package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.ProposedToolAction
import com.example.data.RiskLevel
import com.example.data.TaskPriority
import com.example.ui.l10n.LocalLifeOsStrings
import com.example.ui.l10n.ltrIsolate
import com.example.ui.theme.LocalLifeOsColors
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.MonoFontFamily

@Composable
fun LifeOsPanel(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    borderColor: Color = LocalLifeOsColors.current.cardBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val reducedMotion = LocalReducedMotion.current
    val shape = RoundedCornerShape(18.dp)
    val baseMod = modifier
        .fillMaxWidth()
        .clip(shape)
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )
        .then(
            if (!reducedMotion) Modifier.animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            else Modifier
        )
    Surface(
        modifier = baseMod,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalLifeOsColors.current.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun RiskBadge(riskLevel: RiskLevel, modifier: Modifier = Modifier) {
    val c = LocalLifeOsColors.current
    val s = LocalLifeOsStrings.current
    val label = s.label(riskLevel)
    val (bg, fg, icon) = when (riskLevel) {
        RiskLevel.VERIFIED -> Triple(c.verifiedContainer, c.verified, Icons.Rounded.GppGood)
        RiskLevel.UNVERIFIED -> Triple(c.unverifiedContainer, c.unverified, Icons.Rounded.Shield)
        RiskLevel.SUSPICIOUS -> Triple(c.warningContainer, c.warning, Icons.Rounded.WarningAmber)
        RiskLevel.HIGH_RISK -> Triple(c.dangerContainer, c.danger, Icons.Rounded.GppMaybe)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(13.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PriorityPill(priority: TaskPriority, modifier: Modifier = Modifier) {
    val c = LocalLifeOsColors.current
    val s = LocalLifeOsStrings.current
    val (bg, fg) = when (priority) {
        TaskPriority.HIGH -> c.dangerContainer to c.danger
        TaskPriority.MEDIUM -> c.warningContainer to c.warning
        TaskPriority.LOW -> c.unverifiedContainer to c.unverified
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = s.label(priority),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
fun MonoChip(
    text: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    isolateLtr: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = if (isolateLtr) ltrIsolate(text) else text,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    body: String,
    ctaLabel: String? = null,
    onCta: (() -> Unit)? = null,
    ctaTestTag: String = "empty_cta",
    modifier: Modifier = Modifier,
) {
    val c = LocalLifeOsColors.current
    LifeOsPanel(modifier = modifier, containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                c.violetContainer,
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(6.dp))
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = c.textMuted,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
            if (ctaLabel != null && onCta != null) {
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onCta,
                    modifier = Modifier.testTag(ctaTestTag),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(ctaLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun AiActivityBanner(
    busy: Boolean,
    label: String,
    error: String?,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalLifeOsColors.current
    val s = LocalLifeOsStrings.current
    if (busy) {
        LifeOsPanel(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(label.ifBlank { s.processingLabel }, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(99.dp)),
            )
        }
    } else if (!error.isNullOrBlank()) {
        LifeOsPanel(
            modifier = modifier,
            containerColor = c.dangerContainer,
            borderColor = c.danger.copy(alpha = 0.4f),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = c.danger, modifier = Modifier.size(20.dp))
                Text(
                    error,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.dangerOnContainer,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onDismissError,
                modifier = Modifier.align(Alignment.End),
                border = BorderStroke(1.dp, c.danger.copy(alpha = 0.5f)),
            ) {
                Text(s.dismissLabel, color = c.dangerOnContainer)
            }
        }
    }
}

@Composable
fun ToolApprovalCard(
    action: ProposedToolAction,
    onApprove: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current
    LifeOsPanel(
        modifier = modifier,
        containerColor = c.violetContainer.copy(alpha = 0.65f),
        borderColor = c.violetAccent.copy(alpha = 0.45f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = c.violetAccent, modifier = Modifier.size(18.dp))
            Text(
                text = when (action.type) {
                    "CREATE_TASK" -> s.proposedTaskLabel
                    "CREATE_EVENT" -> s.proposedEventLabel
                    else -> s.proposedScanLabel
                },
                style = MaterialTheme.typography.labelSmall,
                color = c.violetOnContainer,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(action.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        if (action.dateOrDue.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            MonoChip(action.dateOrDue, tint = c.violetOnContainer, isolateLtr = true)
        }
        if (action.details.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                action.details,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onApprove,
                modifier = Modifier
                    .weight(1f)
                    .testTag("approve_tool_action"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.approveLabel, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_tool_action"),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(s.dismissLabel, maxLines = 1)
            }
        }
    }
}
