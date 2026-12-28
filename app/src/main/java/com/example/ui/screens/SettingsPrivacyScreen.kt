package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.LifeOsPanel
import com.example.ui.components.MonoChip
import com.example.ui.components.SectionHeader
import com.example.ui.l10n.AppLanguage
import com.example.ui.l10n.LocalLifeOsStrings
import com.example.ui.l10n.ltrIsolate
import com.example.ui.theme.LocalLifeOsColors

@Composable
fun SettingsPrivacyScreen(
    userEmail: String,
    userDisplayName: String,
    darkMode: Boolean,
    currentLanguage: AppLanguage,
    reducedMotion: Boolean,
    localFirstOnly: Boolean,
    allowCloudAiFallback: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleLocalFirst: (Boolean) -> Unit,
    onToggleCloudAi: (Boolean) -> Unit,
    onDeleteAllData: () -> Unit,
    onSignOut: () -> Unit,
) {
    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(s.settingsTitle, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        }

        // Account Card
        item {
            LifeOsPanel {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(userDisplayName.ifBlank { s.googleAccountFallback }, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(ltrIsolate(userEmail), style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().testTag("settings_sign_out"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.signOut)
                }
            }
        }

        // Appearance & Language
        item { SectionHeader(title = s.settingsAppearance) }
        item {
            LifeOsPanel {
                SettingToggleRow(
                    title = s.settingsDarkMode,
                    subtitle = s.settingsDarkModeSub,
                    checked = darkMode,
                    tag = "toggle_dark_mode",
                    onCheckedChange = onToggleDarkMode,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenLanguagePicker)
                        .padding(vertical = 8.dp)
                        .testTag("settings_language_selector"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                s.settingsLanguage,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                s.settingsLanguageSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textMuted,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    "${currentLanguage.nativeName} · ${currentLanguage.englishName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                MonoChip(
                                    text = if (currentLanguage.isRtl) "RTL" else "LTR",
                                    tint = if (currentLanguage.isRtl) c.violetAccent else c.verified,
                                    isolateLtr = true,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = s.cdChangeLanguage,
                        tint = c.textMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                SettingToggleRow(
                    title = s.settingsReducedMotion,
                    subtitle = s.settingsReducedMotionSub,
                    checked = reducedMotion,
                    tag = "toggle_reduced_motion",
                    onCheckedChange = onToggleReducedMotion,
                )
            }
        }

        // AI & Privacy
        item { SectionHeader(title = s.settingsAiPrivacy) }
        item {
            LifeOsPanel {
                SettingToggleRow(
                    title = s.settingsLocalFirst,
                    subtitle = s.settingsLocalFirstSub,
                    checked = localFirstOnly,
                    tag = "toggle_local_first",
                    onCheckedChange = onToggleLocalFirst,
                )
                Spacer(Modifier.height(12.dp))
                SettingToggleRow(
                    title = s.settingsCloudFallback,
                    subtitle = s.settingsCloudFallbackSub,
                    checked = allowCloudAiFallback,
                    tag = "toggle_cloud_ai",
                    onCheckedChange = onToggleCloudAi,
                )
            }
        }

        // Privacy Commitments
        item {
            LifeOsPanel(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                borderColor = c.verified.copy(alpha = 0.3f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = c.verified, modifier = Modifier.size(18.dp))
                    Text(
                        s.settingsPrivacyBoundariesTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    s.settingsPrivacyBoundariesBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
            }
        }

        // Data Deletion
        item {
            OutlinedButton(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_delete_all_data"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, c.danger.copy(alpha = 0.55f)),
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = c.danger, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.settingsDeleteData, color = c.danger)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(s.settingsDeleteData) },
            text = { Text(s.settingsDeleteConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.danger),
                    modifier = Modifier.testTag("confirm_delete_all_data"),
                ) {
                    Text(s.settingsDeleteConfirmAction)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(s.cancelLabel) }
            },
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LocalLifeOsColors.current.textMuted)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}
