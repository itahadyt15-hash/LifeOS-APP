package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ai.GeminiNanoChecker
import com.example.integrations.NotificationPreviewBridge
import com.example.ui.components.LifeOsPanel
import com.example.ui.components.MonoChip
import com.example.ui.components.SectionHeader
import com.example.ui.l10n.LocalLifeOsStrings
import com.example.ui.l10n.ltrIsolate
import com.example.ui.theme.LocalLifeOsColors

@Composable
fun IntegrationsScreen() {
    val context = LocalContext.current
    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current

    val nanoStatus = remember { GeminiNanoChecker.check(context) }
    val listenerEnabled = remember { NotificationPreviewBridge.isListenerEnabled(context) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(s.navIntegrations, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                Text(
                    s.integrationsSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
            }
        }

        // On-Device Intelligence (Gemini Nano / AICore)
        item {
            SectionHeader(title = s.intSectionRuntime)
        }
        item {
            IntegrationCard(
                icon = Icons.Rounded.Memory,
                tint = if (nanoStatus.aiCoreInstalled) c.verified else c.warning,
                title = ltrIsolate("Gemini Nano / Android AICore"),
                badge = if (nanoStatus.aiCoreInstalled) s.intBadgePresent else s.intBadgeFallback,
                description = "${nanoStatus.summary}\n${nanoStatus.recommendation}",
            )
        }
        item {
            IntegrationCard(
                icon = Icons.Rounded.CloudDone,
                tint = c.verified,
                title = ltrIsolate("Firebase AI Logic & Firestore"),
                badge = s.intBadgeConnected,
                description = s.intFirebaseDesc,
            )
        }

        // Native Android Capabilities
        item {
            SectionHeader(title = s.intSectionNative)
        }
        item {
            LifeOsPanel {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = if (listenerEnabled) c.verified else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                s.intNotifTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            val notifBadge = if (listenerEnabled) s.intBadgeEnabled else s.intBadgeOff
                            MonoChip(
                                notifBadge,
                                tint = if (listenerEnabled) c.verified else c.warning,
                                isolateLtr = notifBadge.all { it.code < 128 },
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            s.intNotifDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier.testTag("open_notification_listener_settings"),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(s.intOpenAndroidSettings)
                        }
                    }
                }
            }
        }
        item {
            IntegrationCard(
                icon = Icons.Rounded.Share,
                tint = MaterialTheme.colorScheme.primary,
                title = s.intShareTitle,
                badge = s.intBadgeActive,
                description = s.intShareDesc,
            )
        }

        // External Services (honest status!)
        item {
            SectionHeader(title = s.intSectionExternal)
        }
        item {
            IntegrationCard(
                icon = Icons.Rounded.CalendarMonth,
                tint = c.unverified,
                title = ltrIsolate("Google Calendar"),
                badge = s.intBadgeOauth,
                description = s.intCalendarDesc,
            )
        }
        item {
            IntegrationCard(
                icon = Icons.Rounded.FolderShared,
                tint = c.unverified,
                title = ltrIsolate("Google Drive"),
                badge = s.intBadgeOauth,
                description = s.intDriveDesc,
            )
        }
        item {
            IntegrationCard(
                icon = Icons.Rounded.Chat,
                tint = c.unverified,
                title = ltrIsolate("WhatsApp & Messaging"),
                badge = s.intBadgeShareOnly,
                description = s.intWhatsAppDesc,
            )
        }
        item {
            IntegrationCard(
                icon = Icons.Rounded.Wallet,
                tint = c.textMuted,
                title = ltrIsolate("Google Wallet"),
                badge = s.intBadgePartner,
                description = s.intWalletDesc,
            )
        }
        item {
            IntegrationCard(
                icon = Icons.Rounded.DirectionsTransit,
                tint = c.textMuted,
                title = ltrIsolate("Moovit"),
                badge = s.intBadgePending,
                description = s.intMoovitDesc,
            )
        }

        // Personalized Service Recommendations (public info, zero banking data, labeled clearly)
        item {
            SectionHeader(
                title = s.intSectionRecs,
                subtitle = s.intRecsSubtitle,
            )
        }
        item {
            LifeOsPanel(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                Text(
                    s.intRecsCloudTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    s.intRecsCloudDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun IntegrationCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    badge: String,
    description: String,
) {
    val c = LocalLifeOsColors.current
    LifeOsPanel {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    MonoChip(badge, tint = tint, isolateLtr = badge.all { it.code < 128 })
                }
                Spacer(Modifier.height(6.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
            }
        }
    }
}
