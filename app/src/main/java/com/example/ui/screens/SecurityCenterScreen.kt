package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.RiskLevel
import com.example.data.ScanFeedback
import com.example.data.SecurityScanItem
import com.example.data.UiState
import com.example.ui.components.AiActivityBanner
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LifeOsPanel
import com.example.ui.components.MonoChip
import com.example.ui.components.RiskBadge
import com.example.ui.components.SectionHeader
import com.example.ui.l10n.LocalLifeOsStrings
import com.example.ui.l10n.ltrIsolate
import com.example.ui.theme.LocalLifeOsColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.AiOperationState

@Composable
fun SecurityCenterScreen(
    scansState: UiState<List<SecurityScanItem>>,
    aiState: AiOperationState,
    prefillText: String?,
    prefillSender: String?,
    onConsumePrefill: () -> Unit,
    onRunScan: (String, String, String, String) -> Unit,
    onFeedback: (String, ScanFeedback) -> Unit,
    onDeleteScan: (String) -> Unit,
    onDismissError: () -> Unit,
) {
    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    var messageText by remember(prefillText) { mutableStateOf(prefillText.orEmpty()) }
    var senderName by remember(prefillSender) { mutableStateOf(prefillSender.orEmpty()) }
    var senderAddress by remember { mutableStateOf("") }
    var urlInput by remember { mutableStateOf("") }

    val scans = (scansState as? UiState.Success)?.data.orEmpty()
    val verifiedCount = remember(scans) { scans.count { it.riskEnum == RiskLevel.VERIFIED } }
    val unverifiedCount = remember(scans) { scans.count { it.riskEnum == RiskLevel.UNVERIFIED } }
    val suspiciousCount = remember(scans) { scans.count { it.riskEnum == RiskLevel.SUSPICIOUS } }
    val highRiskCount = remember(scans) { scans.count { it.riskEnum == RiskLevel.HIGH_RISK } }

    val previewShield = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_security_shield_1798489649589)
    } else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero Security Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
            ) {
                AsyncImage(
                    model = R.drawable.img_security_shield_1798489649589,
                    contentDescription = stringResource(R.string.cd_security_art),
                    placeholder = previewShield,
                    error = previewShield,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                val scrimColors = if (isRtl) {
                    listOf(Color.Transparent, Color(0x66070B14), Color(0xDA070B14))
                } else {
                    listOf(Color(0xDA070B14), Color(0x66070B14), Color.Transparent)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(scrimColors))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp)
                        .fillMaxWidth(0.75f),
                ) {
                    Text(
                        ltrIsolate("SECURITY CENTER"),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = c.verified,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        s.securityBannerTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFF2F6FF),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        s.securityBannerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFBAC8E4),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 4-Category Risk Breakdown Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RiskSummaryTile(s.label(RiskLevel.VERIFIED), verifiedCount, c.verified, c.verifiedContainer)
                RiskSummaryTile(s.label(RiskLevel.UNVERIFIED), unverifiedCount, c.unverified, c.unverifiedContainer)
                RiskSummaryTile(s.label(RiskLevel.SUSPICIOUS), suspiciousCount, c.warning, c.warningContainer)
                RiskSummaryTile(s.label(RiskLevel.HIGH_RISK), highRiskCount, c.danger, c.dangerContainer)
            }
        }

        // Scanner Composer
        item {
            LifeOsPanel(borderColor = c.cardBorderStrong) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = c.verified, modifier = Modifier.size(18.dp))
                    Text(
                        s.securityComposeTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = senderName,
                        onValueChange = { senderName = it },
                        label = { Text(s.securityDisplayName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    )
                    OutlinedTextField(
                        value = senderAddress,
                        onValueChange = { senderAddress = it },
                        label = { Text(s.securityAddressNumber, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text(s.securityUrlHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("security_url_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    label = { Text(s.securityMessageHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("security_message_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onRunScan(messageText, senderName, senderAddress, urlInput)
                        messageText = ""
                        senderName = ""
                        senderAddress = ""
                        urlInput = ""
                        onConsumePrefill()
                    },
                    enabled = (messageText.isNotBlank() || urlInput.isNotBlank()) && !aiState.busy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("security_scan_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.scanAnalyzeButton)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                    Text(s.securityDisclaimer, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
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
            SectionHeader(
                title = s.securityRecentTitle,
                subtitle = String.format(s.language.toJavaLocale(), s.securitySavedCountFormat, scans.size),
            )
        }

        if (scans.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.GppGood,
                    title = s.emptySecurityTitle,
                    body = s.emptySecurityBody,
                )
            }
        } else {
            items(scans, key = { it.id }) { scan ->
                SecurityScanCard(
                    scan = scan,
                    onFeedback = { fb -> onFeedback(scan.id, fb) },
                    onDelete = { onDeleteScan(scan.id) },
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun RiskSummaryTile(
    label: String,
    count: Int,
    accent: Color,
    container: Color,
) {
    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(container.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            count.toString(),
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = accent,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = accent.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SecurityScanCard(
    scan: SecurityScanItem,
    onFeedback: (ScanFeedback) -> Unit,
    onDelete: () -> Unit,
) {
    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current
    val borderColor = when (scan.riskEnum) {
        RiskLevel.HIGH_RISK -> c.danger.copy(alpha = 0.45f)
        RiskLevel.SUSPICIOUS -> c.warning.copy(alpha = 0.4f)
        RiskLevel.VERIFIED -> c.verified.copy(alpha = 0.35f)
        RiskLevel.UNVERIFIED -> c.cardBorder
    }

    LifeOsPanel(borderColor = borderColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                RiskBadge(scan.riskEnum)
                MonoChip(
                    String.format(s.language.toJavaLocale(), s.securityConfFormat, scan.confidenceScore),
                    isolateLtr = true,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = s.cdDeleteScan, tint = c.danger, modifier = Modifier.size(19.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            scan.sourceText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (scan.url.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            MonoChip(scan.url, tint = c.warning, isolateLtr = true)
        }
        Spacer(Modifier.height(10.dp))
        // Clear separation between identity verification and content analysis
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                s.securityIdentityPrefix + scan.identitySummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                s.securityContentPrefix + scan.contentSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (scan.indicators.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            scan.indicators.forEach { ind ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 2.dp),
                ) {
                    Icon(Icons.Rounded.GppMaybe, contentDescription = null, tint = c.warning, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                    Text(ind, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(ScanFeedback.CORRECT, ScanFeedback.FALSE_POSITIVE, ScanFeedback.CONFIRMED_THREAT).forEach { fb ->
                FilterChip(
                    selected = scan.feedbackEnum == fb,
                    onClick = { onFeedback(fb) },
                    label = { Text(s.label(fb), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }
    }
}
