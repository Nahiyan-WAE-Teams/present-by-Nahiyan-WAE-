package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppSettings
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onResetAllProgress: () -> Unit,
    onBack: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = VoidNavy,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = CoolWhite) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = CoolWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VoidNavy)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Audio & Feedback", style = MaterialTheme.typography.labelMedium, color = SignalCyan)

            Surface(
                color = DeepSlate,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SignalSettingToggleRow(
                        icon = Icons.Rounded.MusicNote,
                        iconTint = SignalCyan,
                        title = "Background Music",
                        subtitle = "Atmospheric dark soundtrack during investigations",
                        checked = settings.musicEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(musicEnabled = it)) },
                        testTag = "music_switch"
                    )
                    if (settings.musicEnabled) {
                        HorizontalDivider(modifier = Modifier.padding(start = 62.dp, end = 16.dp), thickness = 0.5.dp, color = SubtleDivider)
                        Column(
                            modifier = Modifier.padding(start = 62.dp, end = 16.dp, top = 10.dp, bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Music Volume", style = MaterialTheme.typography.bodyMedium, color = CoolWhite)
                                Text("${(settings.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = SignalCyan)
                            }
                            Slider(
                                value = settings.musicVolume,
                                onValueChange = { onUpdateSettings(settings.copy(musicVolume = it)) },
                                valueRange = 0.05f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = SignalCyan,
                                    activeTrackColor = SignalCyan
                                )
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(start = 62.dp, end = 16.dp), thickness = 0.5.dp, color = SubtleDivider)
                    SignalSettingToggleRow(
                        icon = Icons.Rounded.NotificationsActive,
                        iconTint = SignalViolet,
                        title = "Sound Cues",
                        subtitle = "Subtle synthesized message ticks and chimes",
                        checked = settings.soundEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
                        testTag = "sound_switch"
                    )
                }
            }

            Text("Appearance & Accessibility", style = MaterialTheme.typography.labelMedium, color = SignalCyan)

            Surface(
                color = DeepSlate,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SignalSettingToggleRow(
                        icon = Icons.Rounded.MotionPhotosOff,
                        iconTint = WarningAmber,
                        title = "Reduce Motion",
                        subtitle = "Disables glitch bursts, packet sweeps, and slide transitions",
                        checked = settings.reduceMotion,
                        onCheckedChange = { onUpdateSettings(settings.copy(reduceMotion = it)) },
                        testTag = "reduced_motion_switch"
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 62.dp, end = 16.dp), thickness = 0.5.dp, color = SubtleDivider)
                    SignalSettingToggleRow(
                        icon = Icons.Rounded.FormatSize,
                        iconTint = VerifiedTeal,
                        title = "Large Text",
                        subtitle = "Scales chat typography and monospace logs for readability",
                        checked = settings.largeText,
                        onCheckedChange = { onUpdateSettings(settings.copy(largeText = it)) },
                        testTag = "large_text_switch"
                    )
                }
            }

            Text("Privacy & Local Data", style = MaterialTheme.typography.labelMedium, color = SignalCyan)

            Surface(
                color = DeepSlate,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(VerifiedTeal.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = VerifiedTeal, modifier = Modifier.size(18.dp))
                        }
                        Text("Offline Local Persistence", style = MaterialTheme.typography.titleSmall, color = CoolWhite)
                    }
                    Text(
                        text = "Your profile, XP, badges, journal entries, and active mission progress stay exclusively on this device. Zero accounts, zero analytics, and zero real network operations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted
                    )
                    Text(
                        text = "All IPs (192.0.2.0/24, 198.51.100.0/24, 203.0.113.0/24) and domains (.test, .example) are RFC-compliant simulated training data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateDim
                    )
                }
            }

            Surface(
                color = DeepSlate,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { showResetDialog = true }
                    .testTag("reset_progress_button")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AlertCoral.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = AlertCoral, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text("Reset All Progress", style = MaterialTheme.typography.titleSmall, color = AlertCoral, fontWeight = FontWeight.SemiBold)
                        Text("Clear callsign, XP, badges, and local case logs", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = ElevatedSlate,
            titleContentColor = CoolWhite,
            textContentColor = SlateMuted,
            title = { Text("Reset all local progress?") },
            text = {
                Text("This clears your callsign, XP, earned badges, field journal, and mission history from this device.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetAllProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCoral, contentColor = VoidNavy),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Reset Everything", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = SlateMuted)
                }
            }
        )
    }
}

@Composable
private fun SignalSettingToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = CoolWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = VoidNavy,
                checkedTrackColor = SignalCyan
            )
        )
    }
}
